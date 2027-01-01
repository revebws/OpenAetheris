package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.arc.api.ArcTerrain;
import dev.aetheris.bench.BenchReport;
import dev.aetheris.mc1710.perf.chunks.ChunkList;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.mesh.WholeAtlas;
import dev.aetheris.mc189.perf.mesh.WholeSplit;
import dev.aetheris.mc189.perf.mesh.WholeSprites;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GLContext;

public final class ArcTerrainBridge {
   public static final boolean PLANNED = Opt.arcFrameTerrainRequested();
   public static final boolean DIRECTX_ONLY = true;
   private static final boolean TIMING = System.getProperty("aetheris.bench") != null;
   private static final int FROM = 8;
   private static final int TO = 7;
   private static Minecraft mc;
   private static ArcTerrain terrain;
   private static boolean active;
   private static boolean pendingReload;
   private static boolean radialFog;
   private static boolean warned;
   private static String path = "";
   private static C_68333747 building;
   private static int[] vertices = new int[28672];
   private static int vertexCount;
   private static ByteBuffer bytes = direct(vertices.length);
   private static IntBuffer ints = bytes.asIntBuffer();
   private static final int HOLED = 0;
   private static final int SHEER = 1;
   private static final int WHOLE = 2;
   public static final int KINDS = 3;
   private static final int[] LAYER = new int[]{1, 3, 0};
   private static final int[][] list = new int[3][1024];
   private static final int[] count = new int[3];
   private static final int[][] sent = new int[3][1024];
   private static final int[] sentCount = new int[]{-1, -1, -1};
   private static final ArcTerrainBridge.Split SPLIT = new ArcTerrainBridge.Split();
   public static boolean oneMesh;
   private static final float[] projection = new float[16];
   private static final float[] modelview = new float[16];
   private static long javaNs;
   private static long javaFrames;

   private ArcTerrainBridge() {
   }

   private static ByteBuffer direct(int ints) {
      return ByteBuffer.allocateDirect(4 * ints).order(ByteOrder.nativeOrder());
   }

   static void start(Minecraft minecraft, ArcRenderer arc) {
      ArcTerrain t = arc.terrain();
      if (t == null) {
         AetherisClient.LOGGER.warn("[arc] terrain pass unavailable: terrain renders the vanilla way");
      } else {
         mc = minecraft;
         terrain = t;
         radialFog = GLContext.getCapabilities().GL_NV_fog_distance;
         String d = arc.describe();
         int at = d.indexOf("terrain: ");
         int end = d.indexOf(44, Math.max(at, 0));
         path = at < 0 ? "?" : d.substring(at + 9, end > 0 ? end : d.length());
         active = true;
         AetherisClient.LOGGER.info("[arc] terrain through ARC ({}, fog distance {})", path, radialFog ? "radial" : "planar");
      }
   }

   static void startTileBake(ArcRenderer arc) {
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
      building = null;
      pendingReload = true;
      AetherisClient.LOGGER.warn("[arc] terrain: {}; rebuilding chunks the vanilla way", why);
   }

   static void stop() {
      active = false;
      building = null;
      terrain = null;
   }

   private static void warnOnce(String message) {
      if (!warned) {
         warned = true;
         AetherisClient.LOGGER.warn("[arc] terrain: {}", message);
      }
   }

   public static void begin(C_68333747 section) {
      building = section;
      vertexCount = 0;
      C_96603444 t = C_96603444.f_99414865;
      t.m_35940071();
      t.m_90845335(-section.f_15776200, -section.f_87776890, -section.f_10751561);
   }

   public static boolean building() {
      return building != null;
   }

   public static void vertices(int[] from, int n, boolean coloured, boolean lit) {
      int need = (vertexCount + n) * 7;
      if (need > vertices.length) {
         vertices = Arrays.copyOf(vertices, Math.max(need, 2 * vertices.length));
      }

      int[] to = vertices;
      int i = 0;
      int a = 0;

      for (int b = vertexCount * 7; i < n; b += 7) {
         to[b] = from[a];
         to[b + 1] = from[a + 1];
         to[b + 2] = from[a + 2];
         to[b + 3] = coloured ? from[a + 5] : -1;
         to[b + 4] = from[a + 3];
         to[b + 5] = from[a + 4];
         to[b + 6] = lit ? from[a + 7] : 0;
         i++;
         a += 8;
      }

      vertexCount += n;
   }

   public static void end(C_68333747 section, int pass) {
      C_96603444.f_99414865.m_90845335(0.0, 0.0, 0.0);
      building = null;
      if (terrain != null) {
         int[] meshes = ((SectionMeshes)section).aetheris$meshes();
         if (pass == 1) {
            put(meshes, 1, mesh(section, vertices, vertexCount, true));
         } else {
            int gone = SPLIT.take(vertices, vertexCount / 4);
            put(meshes, 2, mesh(section, SPLIT.taken(), 4 * gone, false));
            put(meshes, 0, mesh(section, vertices, vertexCount - 4 * gone, false));
         }
      }
   }

   private static int mesh(C_68333747 section, int[] from, int vertexCount, boolean keepOrder) {
      if (vertexCount == 0) {
         return 0;
      } else {
         ArcTerrain t = terrain;
         int n = vertexCount * 7;
         if (n > ints.capacity()) {
            bytes = direct(Math.max(n, 2 * ints.capacity()));
            ints = bytes.asIntBuffer();
         }

         ints.clear();
         ints.put(from, 0, n);
         int handle = t.buildMesh(bytes, vertexCount, keepOrder, section.f_15776200, section.f_87776890, section.f_10751561);
         if (handle < 0) {
            warnOnce("arc_mesh_build failed (" + handle + ") for a section; it stays empty");
            return 0;
         } else {
            int r = handle == 0 ? 0 : t.commitMesh(handle);
            if (r == 0) {
               return handle;
            } else {
               warnOnce("arc_mesh_commit failed (" + r + ")");
               t.releaseMesh(handle);
               return 0;
            }
         }
      }
   }

   public static String wholeQuads() {
      return SPLIT.left + " of " + SPLIT.seen + " quads";
   }

   private static void put(int[] meshes, int kind, int handle) {
      int old = meshes[kind];
      meshes[kind] = handle;
      if (old > 0 && terrain != null) {
         terrain.releaseMesh(old);
      }
   }

   public static void built(C_68333747 section) {
      int[] meshes = ((SectionMeshes)section).aetheris$meshes();
      if (section.f_73431419[0]) {
         put(meshes, 0, 0);
         put(meshes, 2, 0);
      }

      if (section.f_73431419[1]) {
         put(meshes, 1, 0);
      }
   }

   public static void release(C_68333747 section) {
      int[] meshes = ((SectionMeshes)section).aetheris$meshes();

      for (int kind = 0; kind < 3; kind++) {
         put(meshes, kind, 0);
      }
   }

   public static int draw(C_68333747[] sorted, int pass, double partialTicks, int[] counted) {
      long t0 = TIMING ? System.nanoTime() : 0L;

      int var7;
      try {
         var7 = draw0(sorted, pass, partialTicks, counted);
      } finally {
         if (pass == 0) {
            CompatRecorder.opaqueTerrainNext = false;
            CompatRecorder.replayKept();
         }

         if (TIMING) {
            javaNs = javaNs + (System.nanoTime() - t0);
            if (pass == 0) {
               javaFrames++;
            }
         }
      }

      return var7;
   }

   private static int draw0(C_68333747[] sorted, int pass, double partialTicks, int[] counted) {
      int drawn = collect(sorted, pass, counted);
      if (count[pass] != 0 || pass != 1 && count[2] != 0) {
         if (CompatGl.matrix(true, projection) && CompatGl.matrix(false, modelview)) {
            if (pass == 0) {
               Features.DYNAMIC_LIGHTS.frame(mc.f_63700667, partialTicks);
               CompatRecorder.replayKeptDepth();
               CompatRecorder.opaqueTerrainNext = true;
            }

            ArcTerrain t = terrain;
            boolean begun = t.passBegin(CompatGl.bound2d(0));
            CompatRecorder.opaqueTerrainNext = false;
            if (!begun) {
               return 0;
            } else {
               send(t, pass);
               if (pass == 0) {
                  send(t, 2);
               }

               view(t, partialTicks);
               t.lightmap(ArcFrame.lightmapGlName());
               mc.f_19113424.m_72834990(partialTicks);
               if (pass == 0) {
                  t.draw(0, -1.0F);
               }

               t.draw(LAYER[pass], CompatGl.alphaTest() ? CompatGl.alphaReference() : -1.0F);
               boolean ok = t.passEnd();
               mc.f_19113424.m_43380338(partialTicks);
               if (!ok) {
                  deactivate("ARC rejected the terrain pass");
               }

               return drawn;
            }
         } else {
            warnOnce("the camera's matrices are not known; nothing is drawn");
            return 0;
         }
      } else {
         return drawn;
      }
   }

   private static int collect(C_68333747[] sorted, int pass, int[] counted) {
      int[] to = list[pass];
      int[] whole = list[2];
      int n = 0;
      int w = 0;
      count[pass] = 0;
      if (pass == 0) {
         count[2] = 0;
      }

      if (sorted == null) {
         return 0;
      } else {
         C_68333747[] all = ChunkList.ENABLED ? ChunkList.forLayer(sorted, pass) : null;
         if (all == null) {
            all = sorted;
         }

         int empty = sorted.length - all.length;
         int hidden = 0;
         int drawn = 0;
         if (to.length < all.length) {
            to = list[pass] = new int[all.length];
         }

         if (whole.length < all.length) {
            whole = list[2] = new int[all.length];
         }

         for (int i = 0; i < all.length; i++) {
            C_68333747 section = all[pass == 0 ? i : all.length - 1 - i];
            if (section.f_73431419[pass]) {
               empty++;
            } else if (!section.f_09460685) {
               hidden++;
            } else {
               drawn++;
               int[] meshes = ((SectionMeshes)section).aetheris$meshes();
               if (meshes[pass] > 0) {
                  to[n++] = meshes[pass];
               }

               if (pass == 0 && meshes[2] > 0) {
                  whole[w++] = meshes[2];
               }
            }
         }

         count[pass] = n;
         if (pass == 0) {
            count[2] = w;
         }

         counted[0] = sorted.length;
         counted[1] = empty;
         counted[2] = hidden;
         counted[3] = drawn;
         return drawn;
      }
   }

   private static void send(ArcTerrain t, int kind) {
      int n = count[kind];
      int[] meshes = list[kind];
      if (n != sentCount[kind] || !Arrays.equals(meshes, 0, n, sent[kind], 0, n)) {
         if (!t.list(LAYER[kind], meshes, n)) {
            warnOnce("command ring full; draw list sent again next frame");
            sentCount[kind] = -1;
         } else {
            if (sent[kind].length < n) {
               sent[kind] = new int[meshes.length];
            }

            System.arraycopy(meshes, 0, sent[kind], 0, n);
            sentCount[kind] = n;
         }
      }
   }

   private static void view(ArcTerrain t, double partialTicks) {
      C_42232651 e = mc.f_63700667;
      double x = e.f_09368719 + (e.f_78826675 - e.f_09368719) * partialTicks;
      double y = e.f_93723721 + (e.f_31030949 - e.f_93723721) * partialTicks;
      double z = e.f_84066837 + (e.f_97691941 - e.f_84066837) * partialTicks;
      int bx = (int)Math.floor(x);
      int by = (int)Math.floor(y);
      int bz = (int)Math.floor(z);
      int mode = 0;
      if (CompatGl.fog() && !AetherisClient.suppressFog) {
         int gl = CompatGl.fogMode();
         mode = gl == 9729 ? 1 : (gl == 2049 ? 3 : 2);
      }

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
         CompatGl.fogStart(),
         CompatGl.fogEnd(),
         CompatGl.fogDensity(),
         CompatGl.fogColour(0),
         CompatGl.fogColour(1),
         CompatGl.fogColour(2),
         radialFog
      );
      Features.DYNAMIC_LIGHTS.send(t, x, y, z);
   }

   static void resetStats() {
      javaNs = 0L;
      javaFrames = 0L;
   }

   static void fillReport(BenchReport report, ArcStats s, long frames) {
      if (active || terrain != null) {
         report.arcTerrain = active;
         report.arcTerrainPath = active ? path : path + " (fell back to vanilla)";
         report.arcTerrainJavaUsPerFrame = javaNs / 1000.0 / Math.max(1L, javaFrames);
         report.arcTerrainNativeUsPerFrame = s.terrainCpuNs / 1000.0 / frames;
         report.arcTerrainGpuUsPerFrame = s.gpuFrames > 0L ? s.terrainGpuNs / 1000.0 / s.gpuFrames : -1.0;
         report.arcTerrainQuadsPerFrame = (double)s.terrainQuads / frames;
         report.arcMeshBuilds = s.meshBuilds;
         report.arcMeshBuildUsAvg = s.meshBuilds > 0L ? s.meshBuildNs / 1000.0 / s.meshBuilds : 0.0;
         report.arcMeshesLive = s.meshesLive;
      }
   }

   private static final class Split extends WholeSplit {
      private long seen;
      private long left;

      Split() {
         super(new int[0]);
      }

      int take(int[] from, int quads) {
         WholeSprites s = WholeAtlas.sprites();
         this.begin();
         if (s != null && quads != 0 && !ArcTerrainBridge.oneMesh) {
            this.part = from;
            this.split(s, quads);
            this.seen += quads;
            this.left = this.left + this.moved;
            return this.moved;
         } else {
            return 0;
         }
      }

      int[] taken() {
         return this.move;
      }
   }
}
