package dev.aetheris.mc189.arc;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.arc.api.ArcTerrain;
import dev.aetheris.bench.BenchReport;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.compat.GlLimits;
import dev.aetheris.mc189.compat.LateCloudDepth;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.mixin.RenderGlobalAccessor;
import dev.aetheris.mc189.mixin.RenderGlobalChunksAccessor;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.mixin.arcterrain.ActiveRenderInfoAccessor;
import dev.aetheris.mc189.perf.mixin.arcterrain.EntityRendererFogAccessor;
import dev.aetheris.mc189.perf.mixin.arcterrain.RenderInfoAccessor;
import dev.aetheris.mc189.perf.walk.TerrainWalk;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.mc189.shaders.ShadowView;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import org.lwjgl.opengl.GLContext;

public final class ArcTerrainBridge {
   public static final boolean DIRECTX_ONLY = false;
   private static final boolean TIMING = System.getProperty("aetheris.bench") != null;
   public static final boolean TRACK = Boolean.getBoolean("aetheris.uitest");
   private static final C_77523700[] LAYERS = C_77523700.values();
   private static final int SOLID = 0;
   private static final int CUTOUT_MIPPED = 1;
   private static final int CUTOUT = 2;
   private static final int TRANSLUCENT = 3;
   private static Minecraft mc;
   private static ArcTerrain terrain;
   private static volatile boolean active;
   private static boolean pendingReload;
   private static boolean radialFog;
   private static String path = "";
   public static float alphaRef = 0.1F;
   public static int fogMode = 2048;
   public static float fogStart;
   public static float fogEnd = 1.0F;
   public static float fogDensity = 1.0F;
   private static volatile boolean dirty = true;
   private static Object lastInfos;
   private static final int[][] lists = new int[4][1024];
   private static final int[] counts = new int[4];
   private static final int[][] sent = new int[4][1024];
   private static final int[] sentCounts = new int[]{-1, -1, -1, -1};
   private static final int[] nonEmpty = new int[4];
   private static final int[][] tileSent = new int[][]{new int[256], new int[256]};
   private static final int[] tileSentCounts = new int[]{-1, -1};
   private static C_78125257[] blockEntitySections = new C_78125257[64];
   private static int blockEntitySectionCount;
   private static final float[] projection = new float[16];
   private static final float[] modelview = new float[16];
   private static long javaNs;
   private static long javaFrames;
   private static boolean warned;
   private static final int[][] shadowLists = new int[][]{new int[256], new int[256], new int[256], new int[256]};
   private static final int[] shadowCounts = new int[4];
   private static int[] opaqueOrigins = new int[1536];
   private static int opaqueCount;
   private static final int[] opaqueBox = new int[6];

   private ArcTerrainBridge() {
   }

   private static void worldLeft() {
      lastInfos = null;
      blockEntitySectionCount = 0;
      Arrays.fill(blockEntitySections, null);
      dirty = true;
   }

   static void start(Minecraft minecraft, ArcRenderer arc) {
      ArcTerrain t = arc.terrain();
      if (t == null) {
         AetherisClient.LOGGER.warn("[arc] terrain pass unavailable: terrain renders the vanilla way");
      } else {
         mc = minecraft;
         terrain = t;
         radialFog = GLContext.getCapabilities().GL_NV_fog_distance;
         path = t.indirect() ? "gl43-mdi" : "gl33-per-draw";
         if (ArcFrame.REQUESTED) {
            String d = arc.describe();
            int at = d.indexOf("terrain: ");
            path = (Opt.vkFrameRequested() ? "vk " : "d3d11 ") + (at < 0 ? "?" : d.substring(at + 9, d.indexOf(44, at) > 0 ? d.indexOf(44, at) : d.length()));
         }

         active = true;
         AetherisClient.LOGGER.info("[arc] terrain through ARC ({}, fog distance {})", path, radialFog ? "radial" : "planar");
         if (minecraft.m_11332062() != null) {
            TileBake.start(minecraft, arc, t);
         }
      }
   }

   static void startTileBake(ArcRenderer arc) {
      if (active && terrain != null && !TileBake.active()) {
         TileBake.start(mc, arc, terrain);
      }
   }

   public static boolean active() {
      return active;
   }

   static void onArcFailed() {
      if (active) {
         deactivate("ARC failed");
      }

      if (pendingReload && mc != null && mc.f_48619021 != null) {
         pendingReload = false;
         mc.f_48619021.m_12518137();
      }
   }

   private static void deactivate(String why) {
      active = false;
      TileBake.stop();
      pendingReload = true;
      AetherisClient.LOGGER.warn("[arc] terrain: {}; rebuilding chunks the vanilla way", why);
   }

   static void stop() {
      active = false;
      terrain = null;
      TileBake.stop();
   }

   private static void warnOnce(String msg) {
      if (!warned) {
         warned = true;
         AetherisClient.LOGGER.warn("[arc] terrain: {}", msg);
      }
   }

   public static ListenableFuture<Object> upload(Queue<ListenableFutureTask<?>> queue, C_77523700 layer, C_93396801 worldRenderer, C_68333747 renderChunk) {
      ArcTerrain t = terrain;
      if (t != null && C_90362304.f_51724203.equals(worldRenderer.m_94117291())) {
         C_32594356 p = renderChunk.m_08421318();
         int handle = t.buildMesh(
            worldRenderer.m_95686520(), worldRenderer.m_34710145(), layer == C_77523700.f_89803079, p.m_32364273(), p.m_62825721(), p.m_23514936()
         );
         worldRenderer.m_57169809(0.0, 0.0, 0.0);
         if (handle < 0) {
            warnOnce("arc_mesh_build failed (" + handle + ") for a section; it stays empty");
            handle = 0;
         }

         int vertices = worldRenderer.m_34710145();
         if (mc.m_33616981()) {
            attach(renderChunk, layer.ordinal(), handle, vertices, p);
            return Futures.immediateFuture(null);
         } else {
            ArcTerrainBridge.PendingCommit commit = new ArcTerrainBridge.PendingCommit(renderChunk, layer.ordinal(), handle, vertices, p);
            ListenableFutureTask<Object> task = ListenableFutureTask.create(commit, null);
            commit.task = task;
            if (handle > 0) {
               task.addListener(commit::onDone, Runnable::run);
            }

            synchronized (queue) {
               queue.add(task);
               return task;
            }
         }
      } else {
         return null;
      }
   }

   private static void attach(C_68333747 renderChunk, int layer, int handle, int vertices, C_32594356 origin) {
      ArcTerrain t = terrain;
      ArcRenderChunk rc = (ArcRenderChunk)renderChunk;
      if (t != null) {
         if (active && !rc.aetheris$deleted()) {
            if (handle > 0) {
               int r = t.commitMesh(handle);
               if (r != 0) {
                  warnOnce("arc_mesh_commit failed (" + r + ")");
                  t.releaseMesh(handle);
                  handle = 0;
               }
            }

            int[] meshes = rc.aetheris$meshes();
            int old = meshes[layer];
            meshes[layer] = handle;
            if (old > 0) {
               t.releaseMesh(old);
            }

            int[] built = rc.aetheris$built();
            if (built != null) {
               built[4 * layer] = handle > 0 ? vertices : 0;
               built[4 * layer + 1] = origin.m_32364273();
               built[4 * layer + 2] = origin.m_62825721();
               built[4 * layer + 3] = origin.m_23514936();
            }

            dirty = true;
         } else {
            t.releaseMesh(handle);
         }
      }
   }

   public static void onCompiledChunk(C_68333747 renderChunk, C_78125257 compiled) {
      ArcTerrain t = terrain;
      if (t != null) {
         int[] meshes = ((ArcRenderChunk)renderChunk).aetheris$meshes();

         for (int l = 0; l < 4; l++) {
            if (meshes[l] > 0 && compiled.m_72421443(LAYERS[l])) {
               t.releaseMesh(meshes[l]);
               meshes[l] = 0;
            }
         }

         dirty = true;
      }
   }

   public static void onDelete(C_68333747 renderChunk) {
      ArcTerrain t = terrain;
      int[] meshes = ((ArcRenderChunk)renderChunk).aetheris$meshes();
      if (JoinTrace.Config.ON) {
         JoinTrace.begin(JoinTrace.Phase.ARCRELEASE);
      }

      for (int l = 0; l < 4; l++) {
         if (meshes[l] > 0 && t != null) {
            t.releaseMesh(meshes[l]);
         }

         meshes[l] = 0;
      }

      if (JoinTrace.Config.ON) {
         JoinTrace.end(JoinTrace.Phase.ARCRELEASE);
      }

      dirty = true;
   }

   public static void markDirty() {
      dirty = true;
   }

   public static void shadowPass(
      float[] projection, float[] modelview, int sections, double partialTicks, C_42232651 e, boolean translucent, Runnable beforeTranslucent
   ) {
      ArcTerrain t = terrain;
      C_61390454 vf = mc.f_48619021 == null ? null : ((RenderGlobalAccessor)mc.f_48619021).aetheris$viewFrustum();
      if (t != null && active && vf != null && vf.f_18242127 != null) {
         double x = e.f_09368719 + (e.f_78826675 - e.f_09368719) * partialTicks;
         double y = e.f_93723721 + (e.f_31030949 - e.f_93723721) * partialTicks;
         double z = e.f_84066837 + (e.f_97691941 - e.f_84066837) * partialTicks;
         double reach = 14.0;

         for (int l = 0; l < 4; l++) {
            shadowCounts[l] = 0;
         }

         Set<C_68333747> toUpdate = ((RenderGlobalChunksAccessor)mc.f_48619021).aetheris$chunksToUpdate();

         for (C_68333747 rc : vf.f_18242127) {
            C_32594356 p = rc.m_08421318();
            double cx = p.m_32364273() + 8 - x;
            double cy = p.m_62825721() + 8 - y;
            double cz = p.m_23514936() + 8 - z;
            if (ShadowView.inSections(sections, x, y, z, p.m_32364273(), p.m_62825721(), p.m_23514936())
               && ShadowView.sees(projection, modelview, cx, cy, cz, 14.0)) {
               if (rc.m_34795040() && toUpdate != null) {
                  toUpdate.add(rc);
               }

               int[] meshes = ((ArcRenderChunk)rc).aetheris$meshes();

               for (int l = 0; l < 4; l++) {
                  int h = meshes[l];
                  if (h > 0) {
                     int[] list = shadowLists[l];
                     if (shadowCounts[l] == list.length) {
                        shadowLists[l] = list = Arrays.copyOf(list, list.length * 2);
                     }

                     list[shadowCounts[l]++] = h;
                  }
               }
            }
         }

         int atlasGl = mc.m_62864302().m_94041999();
         int atlas = TextureMirror.handleOf(atlasGl);
         int bx = (int)Math.floor(x);
         int by = (int)Math.floor(y);
         int bz = (int)Math.floor(z);
         boolean sent = false;
         if (shadowCounts[0] + shadowCounts[1] + shadowCounts[2] > 0) {
            if (!shadowBegin(t, atlasGl, atlas, projection, modelview, x, y, z, bx, by, bz)) {
               beforeTranslucent.run();
               return;
            }

            sent = true;
            t.draw(0, -1.0F);
            t.draw(1, alphaRef);
            t.draw(2, alphaRef);
            if (!t.passEnd()) {
               deactivate("ARC rejected the shadow pass");
               beforeTranslucent.run();
               return;
            }
         }

         beforeTranslucent.run();
         if (translucent && shadowCounts[3] > 0) {
            if (!sent && !shadowBegin(t, atlasGl, atlas, projection, modelview, x, y, z, bx, by, bz)) {
               return;
            }

            if (sent && !t.passBegin(atlasGl)) {
               return;
            }

            if (sent) {
               shadowView(t, atlas, projection, modelview, x, y, z, bx, by, bz);
            }

            t.draw(3, alphaRef);
            if (!t.passEnd()) {
               deactivate("ARC rejected the shadow pass");
            }
         }
      } else {
         beforeTranslucent.run();
      }
   }

   private static boolean shadowBegin(
      ArcTerrain t, int atlasGl, int atlas, float[] projection, float[] modelview, double x, double y, double z, int bx, int by, int bz
   ) {
      if (!t.passBegin(atlasGl)) {
         return false;
      } else {
         for (int l = 0; l < 4; l++) {
            sentCounts[l] = -1;
            if (!t.list(l, shadowLists[l], shadowCounts[l])) {
               warnOnce("command ring full; shadow pass skipped");
               t.passEnd();
               return false;
            }
         }

         shadowView(t, atlas, projection, modelview, x, y, z, bx, by, bz);
         return true;
      }
   }

   private static void shadowView(ArcTerrain t, int atlas, float[] projection, float[] modelview, double x, double y, double z, int bx, int by, int bz) {
      EntityRendererFogAccessor fog = (EntityRendererFogAccessor)mc.f_19113424;
      t.solidHoles(Shaders.solidHoles());
      t.view(
         projection,
         modelview,
         bx,
         by,
         bz,
         (float)(x - bx),
         (float)(y - by),
         (float)(z - bz),
         0,
         0.0F,
         0.0F,
         0.0F,
         fog.aetheris$fogRed(),
         fog.aetheris$fogGreen(),
         fog.aetheris$fogBlue(),
         false
      );
      t.solidHoles(false);
      if (atlas > 0) {
         t.texture(atlas);
      }

      t.lightmap(ArcFrame.lightmapGlName());
   }

   public static int renderLayer(List<?> renderInfos, C_77523700 layer, double partialTicks, C_42232651 entity) {
      if (layer.ordinal() != 0) {
         return renderLayer0(renderInfos, layer, partialTicks, entity);
      } else {
         Features.DYNAMIC_LIGHTS.frame(entity, partialTicks);

         int var5;
         try {
            var5 = renderLayer0(renderInfos, layer, partialTicks, entity);
         } finally {
            CompatRecorder.opaqueTerrainNext = false;
            CompatRecorder.replayKept();
         }

         return var5;
      }
   }

   private static int renderLayer0(List<?> renderInfos, C_77523700 layer, double partialTicks, C_42232651 entity) {
      boolean owned = ArcFrame.owned;
      boolean glState = !owned || CompatGl.glOff;
      if (glState) {
         C_14999373.m_94129982();
      }

      int l = layer.ordinal();
      if (l != 1 && l != 2) {
         long t0 = TIMING ? System.nanoTime() : 0L;
         ArcTerrain t = terrain;
         boolean tileFrame = l == 0 && TileBake.active();
         if (l == 0) {
            TileBake.devCrackTest(mc);
         }

         if (tileFrame) {
            TileBake.beginFrame();
         }

         boolean listsChanged = l == 0 || dirty;
         if (listsChanged) {
            buildLists(renderInfos);
         }

         int tiles = tileFrame ? TileBake.collect(partialTicks, entity) : 0;
         boolean empty = l == 0 ? counts[0] + counts[1] + counts[2] + tiles == 0 : counts[3] == 0;
         if (empty) {
            if (TIMING) {
               javaNs = javaNs + (System.nanoTime() - t0);
               if (l == 0) {
                  javaFrames++;
               }
            }

            return nonEmpty[l];
         } else {
            int handback = 0;
            if (owned) {
               handback = mc.m_62864302().m_94041999();
               if (tiles > 0 && glState) {
                  C_37925375.m_20466433(handback);
               }
            } else if (tiles > 0) {
               handback = mc.m_62864302().m_94041999();
               C_37925375.m_20466433(handback);
            }

            if (l == 0 && CompatRecorder.keptCloudDepth()) {
               double x = entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * partialTicks;
               double y = entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * partialTicks;
               double z = entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * partialTicks;
               boolean pass = "pass".equals(LateCloudDepth.FORCE)
                  || !"fail".equals(LateCloudDepth.FORCE)
                     && LateCloudDepth.safe(
                        opaqueOrigins,
                        opaqueCount,
                        opaqueBox,
                        x,
                        y,
                        z,
                        ActiveRenderInfoAccessor.aetheris$projection(),
                        ActiveRenderInfoAccessor.aetheris$modelview()
                     );
               if (!pass) {
                  CompatRecorder.replayKeptDepth();
               }
            }

            CompatRecorder.opaqueTerrainNext = l == 0;
            Shaders.terrainStage(l != 0);
            boolean begun = t.passBegin(handback);
            CompatRecorder.opaqueTerrainNext = false;
            if (!begun) {
               return 0;
            } else {
               if (listsChanged) {
                  sendLists(t);
               }

               boolean tilesSent = tiles > 0 && sendTileLists(t);
               sendView(t, partialTicks, entity);
               if (owned) {
                  t.lightmap(ArcFrame.lightmapGlName());
               }

               if (glState) {
                  mc.f_19113424.m_72834990();
               }

               if (l == 0) {
                  t.draw(0, -1.0F);
                  t.draw(1, alphaRef);
                  t.draw(2, alphaRef);
                  if (tilesSent) {
                     t.texture(TileBake.atlasTexture());
                     if (TileBake.counts[0] > 0) {
                        t.draw(4, 0.1F);
                     }

                     if (TileBake.counts[1] > 0) {
                        t.draw(5, 0.1F);
                     }
                  }
               } else {
                  t.draw(3, alphaRef);
               }

               boolean ok = t.passEnd();
               if (glState) {
                  mc.f_19113424.m_43380338();
               }

               if (!ok) {
                  deactivate("ARC rejected the terrain pass");
               } else if (tilesSent) {
                  TileBake.markDrawn();
               }

               if (TIMING) {
                  javaNs = javaNs + (System.nanoTime() - t0);
                  if (l == 0) {
                     javaFrames++;
                  }
               }

               return nonEmpty[l];
            }
         }
      } else {
         return nonEmpty[l];
      }
   }

   private static void add(int layer, int handle) {
      int n = counts[layer];
      int[] a = lists[layer];
      if (n == a.length) {
         a = Arrays.copyOf(a, n * 2);
         lists[layer] = a;
      }

      a[n] = handle;
      counts[layer] = n + 1;
   }

   private static void buildLists(List<?> renderInfos) {
      if (renderInfos != lastInfos || dirty) {
         long listStart = TerrainWalk.COUNT && renderInfos != lastInfos ? System.nanoTime() : 0L;
         lastInfos = renderInfos;
         dirty = false;

         for (int l = 0; l < 4; l++) {
            counts[l] = 0;
            nonEmpty[l] = 0;
         }

         boolean tiles = TileBake.active();
         if (tiles) {
            TileBake.beginSections();
         }

         int before = blockEntitySectionCount;
         blockEntitySectionCount = 0;
         opaqueCount = 0;
         Arrays.fill(opaqueBox, 0, 3, Integer.MAX_VALUE);
         Arrays.fill(opaqueBox, 3, 6, Integer.MIN_VALUE);
         int i = 0;

         for (int n = renderInfos.size(); i < n; i++) {
            C_68333747 rc = ((RenderInfoAccessor)renderInfos.get(i)).aetheris$renderChunk();
            C_78125257 cc = rc.m_06437328();
            if (tiles) {
               TileBake.noteSection(cc);
            }

            boolean opaque = false;
            if (!cc.m_84877672().isEmpty()) {
               if (blockEntitySectionCount == blockEntitySections.length) {
                  blockEntitySections = Arrays.copyOf(blockEntitySections, blockEntitySectionCount * 2);
               }

               blockEntitySections[blockEntitySectionCount++] = cc;
               opaque = true;
            }

            int[] meshes = ((ArcRenderChunk)rc).aetheris$meshes();

            for (int l = 0; l < 4; l++) {
               if (!cc.m_72421443(LAYERS[l])) {
                  nonEmpty[l]++;
                  opaque |= l != 3;
                  if (meshes[l] > 0) {
                     add(l, meshes[l]);
                  }
               }
            }

            if (opaque) {
               if (3 * opaqueCount + 3 > opaqueOrigins.length) {
                  opaqueOrigins = Arrays.copyOf(opaqueOrigins, opaqueOrigins.length * 2);
               }

               C_32594356 p = rc.m_08421318();
               opaqueOrigins[3 * opaqueCount] = p.m_32364273();
               opaqueOrigins[3 * opaqueCount + 1] = p.m_62825721();
               opaqueOrigins[3 * opaqueCount + 2] = p.m_23514936();

               for (int a = 0; a < 3; a++) {
                  int at = opaqueOrigins[3 * opaqueCount + a];
                  opaqueBox[a] = Math.min(opaqueBox[a], at);
                  opaqueBox[a + 3] = Math.max(opaqueBox[a + 3], at);
               }

               opaqueCount++;
            }
         }

         if (blockEntitySectionCount < before) {
            Arrays.fill(blockEntitySections, blockEntitySectionCount, before, null);
         }

         if (tiles) {
            TileBake.endSections();
         }

         int[] tr = lists[3];
         int ix = 0;

         for (int j = counts[3] - 1; ix < j; j--) {
            int x = tr[ix];
            tr[ix] = tr[j];
            tr[j] = x;
            ix++;
         }

         if (listStart != 0L) {
            TerrainWalk.listCost(false, listStart);
         }
      }
   }

   static C_78125257[] blockEntitySections() {
      return blockEntitySections;
   }

   static int blockEntitySectionCount() {
      return blockEntitySectionCount;
   }

   private static void sendLists(ArcTerrain t) {
      for (int l = 0; l < 4; l++) {
         int n = counts[l];
         if (n != sentCounts[l] || !Arrays.equals(lists[l], 0, n, sent[l], 0, n)) {
            if (!t.list(l, lists[l], n)) {
               warnOnce("command ring full; draw list sent again next frame");
               sentCounts[l] = -1;
               dirty = true;
            } else {
               if (sent[l].length < n) {
                  sent[l] = new int[lists[l].length];
               }

               System.arraycopy(lists[l], 0, sent[l], 0, n);
               sentCounts[l] = n;
            }
         }
      }
   }

   private static boolean sendTileLists(ArcTerrain t) {
      for (int k = 0; k < 2; k++) {
         int n = TileBake.counts[k];
         int[] list = TileBake.lists[k];
         if (n != tileSentCounts[k] || !Arrays.equals(list, 0, n, tileSent[k], 0, n)) {
            if (!t.list(k == 0 ? 4 : 5, list, n)) {
               warnOnce("command ring full; block entities drawn the vanilla way this frame");
               tileSentCounts[0] = -1;
               tileSentCounts[1] = -1;
               return false;
            }

            if (tileSent[k].length < n) {
               tileSent[k] = new int[list.length];
            }

            System.arraycopy(list, 0, tileSent[k], 0, n);
            tileSentCounts[k] = n;
         }
      }

      return true;
   }

   private static void sendView(ArcTerrain t, double partialTicks, C_42232651 e) {
      double x = e.f_09368719 + (e.f_78826675 - e.f_09368719) * partialTicks;
      double y = e.f_93723721 + (e.f_31030949 - e.f_93723721) * partialTicks;
      double z = e.f_84066837 + (e.f_97691941 - e.f_84066837) * partialTicks;
      int bx = (int)Math.floor(x);
      int by = (int)Math.floor(y);
      int bz = (int)Math.floor(z);
      FloatBuffer p = ActiveRenderInfoAccessor.aetheris$projection();
      FloatBuffer m = ActiveRenderInfoAccessor.aetheris$modelview();

      for (int i = 0; i < 16; i++) {
         projection[i] = p.get(i);
         modelview[i] = m.get(i);
      }

      int mode = 0;
      if (!AetherisClient.suppressFog) {
         mode = fogMode == 9729 ? 1 : (fogMode == 2049 ? 3 : 2);
      }

      EntityRendererFogAccessor fog = (EntityRendererFogAccessor)mc.f_19113424;
      t.view(
         projection,
         modelview,
         bx,
         by,
         bz,
         (float)(x - bx),
         (float)(y - by),
         (float)(z - bz),
         mode,
         fogStart,
         fogEnd,
         fogDensity,
         GlLimits.unit(fog.aetheris$fogRed()),
         GlLimits.unit(fog.aetheris$fogGreen()),
         GlLimits.unit(fog.aetheris$fogBlue()),
         radialFog
      );
      Features.DYNAMIC_LIGHTS.send(t, x, y, z);
   }

   static void sendEntityView(ArcEntity e) {
      FloatBuffer p = ActiveRenderInfoAccessor.aetheris$projection();
      FloatBuffer m = ActiveRenderInfoAccessor.aetheris$modelview();

      for (int i = 0; i < 16; i++) {
         projection[i] = p.get(i);
         modelview[i] = m.get(i);
      }

      int mode = 0;
      if (!AetherisClient.suppressFog) {
         mode = fogMode == 9729 ? 1 : (fogMode == 2049 ? 3 : 2);
      }

      EntityRendererFogAccessor fog = (EntityRendererFogAccessor)mc.f_19113424;
      e.entityView(
         projection,
         modelview,
         mode,
         fogStart,
         fogEnd,
         fogDensity,
         GlLimits.unit(fog.aetheris$fogRed()),
         GlLimits.unit(fog.aetheris$fogGreen()),
         GlLimits.unit(fog.aetheris$fogBlue()),
         radialFog
      );
   }

   static void resetStats() {
      javaNs = 0L;
      javaFrames = 0L;
      TileBake.resetStats();
   }

   static void fillReport(BenchReport report, ArcStats s, long frames) {
      if (active || terrain != null) {
         report.arcTerrain = active;
         report.arcTerrainPath = active ? path : path + " (fell back to vanilla)";
         report.arcTerrainJavaUsPerFrame = javaNs / 1000.0 / Math.max(1L, javaFrames);
         report.arcTerrainNativeUsPerFrame = s.terrainCpuNs / 1000.0 / frames;
         report.arcTerrainGpuUsPerFrame = s.gpuFrames > 0L ? s.terrainGpuNs / 1000.0 / s.gpuFrames : -1.0;
         report.arcTerrainCmdsPerFrame = (double)s.terrainCmds / frames;
         report.arcTerrainCallsPerFrame = (double)s.terrainCalls / frames;
         report.arcTerrainQuadsPerFrame = (double)s.terrainQuads / frames;
         report.arcTerrainRebuildsPerFrame = (double)s.terrainRebuilds / frames;
         report.arcMeshBuilds = s.meshBuilds;
         report.arcMeshBuildUsAvg = s.meshBuilds > 0L ? s.meshBuildNs / 1000.0 / s.meshBuilds : 0.0;
         report.arcMeshCommits = s.meshCommits;
         report.arcMeshCommitUsAvg = s.meshCommits > 0L ? s.meshCommitNs / 1000.0 / s.meshCommits : 0.0;
         report.arcMeshUploadMiB = s.meshUploadBytes / 1048576.0;
         report.arcArenaUsedMiB = s.arenaUsedBytes / 1048576.0;
         report.arcArenaCapacityMiB = s.arenaCapacityBytes / 1048576.0;
         report.arcMeshesLive = s.meshesLive;
         TileBake.fillReport(report);
      }
   }

   static {
      WorldEnd.onLeave(ArcTerrainBridge::worldLeft);
   }

   private static final class PendingCommit extends AtomicBoolean implements Runnable {
      private final C_68333747 renderChunk;
      private final int layer;
      private final int handle;
      private final int vertices;
      private final C_32594356 origin;
      ListenableFutureTask<Object> task;

      PendingCommit(C_68333747 renderChunk, int layer, int handle, int vertices, C_32594356 origin) {
         this.renderChunk = renderChunk;
         this.layer = layer;
         this.handle = handle;
         this.vertices = vertices;
         this.origin = origin;
      }

      @Override
      public void run() {
         if (this.compareAndSet(false, true)) {
            ArcTerrainBridge.attach(this.renderChunk, this.layer, this.handle, this.vertices, this.origin);
         }
      }

      void onDone() {
         if (this.task.isCancelled() && this.compareAndSet(false, true)) {
            ArcTerrain t = ArcTerrainBridge.terrain;
            if (t != null) {
               t.releaseMesh(this.handle);
            }
         }
      }
   }
}
