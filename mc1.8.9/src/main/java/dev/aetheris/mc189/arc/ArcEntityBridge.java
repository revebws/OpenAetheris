package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.bench.BenchReport;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.ShadowBatch;
import dev.aetheris.mc189.diag.FrameProf;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.limits.NameTagBatch;
import dev.aetheris.mc189.perf.mixin.arcentity.RenderArcEntityInvoker;
import dev.aetheris.mc189.perf.mixin.arcentity.RenderManagerArcEntityAccessor;
import dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityLayersAccessor;
import dev.aetheris.mc189.shaders.Shaders;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_05222927;
import net.minecraft.unmapped.C_06091680;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_12714726;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_17762847;
import net.minecraft.unmapped.C_19880201;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_27290461;
import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_32362277;
import net.minecraft.unmapped.C_34786702;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_39014057;
import net.minecraft.unmapped.C_39829762;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42537896;
import net.minecraft.unmapped.C_49712220;
import net.minecraft.unmapped.C_50148095;
import net.minecraft.unmapped.C_51278398;
import net.minecraft.unmapped.C_52013671;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_54316295;
import net.minecraft.unmapped.C_54379560;
import net.minecraft.unmapped.C_57445049;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_62577213;
import net.minecraft.unmapped.C_64763561;
import net.minecraft.unmapped.C_65477414;
import net.minecraft.unmapped.C_67935091;
import net.minecraft.unmapped.C_70527805;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_77236621;
import net.minecraft.unmapped.C_79350730;
import net.minecraft.unmapped.C_81523983;
import net.minecraft.unmapped.C_82248221;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_83623978;
import net.minecraft.unmapped.C_85855981;
import net.minecraft.unmapped.C_86719536;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89907410;
import net.minecraft.unmapped.C_93214432;
import net.minecraft.unmapped.C_95534957;
import net.minecraft.unmapped.C_96556091;

public final class ArcEntityBridge {
   private static final boolean TIMING = System.getProperty("aetheris.bench") != null;
   private static final int RESERVE = 256;
   private static final int UNKNOWN = 0;
   private static final int UNSUPPORTED = -1;
   private static final int LIVING = 1;
   private static final int ITEM = 2;
   private static final int MOB = 3;
   private static final Set<Class<?>> LIVING_RENDERERS = Set.of(
      C_27290461.class, C_34859172.class, C_96556091.class, C_06091680.class, C_39829762.class, C_89907410.class, C_34786702.class
   );
   private static final Set<Class<?>> MOB_RENDERERS = Set.of(
      C_51278398.class,
      C_39014057.class,
      C_32362277.class,
      C_54379560.class,
      C_95534957.class,
      C_57445049.class,
      C_79350730.class,
      C_70527805.class,
      C_85855981.class,
      C_65477414.class,
      C_49712220.class
   );
   private static final boolean MOBS = !"false".equalsIgnoreCase(System.getProperty("aetheris.arcentity.mobs"));
   private static final boolean MOB_GATE = !MOBS || EntityCapture.MOBS_AB;
   private static int tick;
   private static int spectatorFlags = 32;
   private static boolean classified;
   private static final boolean VANILLA_WHY = Boolean.getBoolean("aetheris.diag.vanillaWhy");
   private static final Map<String, long[]> WHY = new TreeMap<>();
   private static long whyFrames;
   private static long whyNext;
   private static final boolean TILE_SKULLS = !"false".equalsIgnoreCase(System.getProperty("aetheris.arcentity.tileskulls"));
   private static final boolean GLINT = !"false".equalsIgnoreCase(System.getProperty("aetheris.arcentity.glint"));
   private static final Set<Class<?>> OPAQUE_TILES = Set.of(
      C_54316295.class, C_83623978.class, C_64763561.class, C_05222927.class, C_29751036.class, C_82248221.class
   );
   private static Minecraft mc;
   private static ArcRenderer arc;
   private static ArcEntity entity;
   private static volatile boolean active;
   private static boolean inLoop;
   private static boolean inTiles;
   static boolean forceVanilla;
   private static int[] all = new int[16384];
   private static boolean lastRecorded;
   private static C_53593123<C_42232651>[] shadowRender = new C_53593123[64];
   private static C_42232651[] shadowEntity = new C_42232651[64];
   private static double[] shadowPos = new double[192];
   private static float[] shadowYaw = new float[64];
   private static float[] shadowLight = new float[128];
   private static float[] shadowSize = new float[64];
   private static TickScene.Slot[] shadowSlot = new TickScene.Slot[64];
   private static float shadowPartialTicks;
   private static int shadows;
   private static final Set<String> LOGGED = new HashSet<>();
   private static long statFrames;
   private static long statCaptured;
   private static long statVanilla;
   private static long statAborts;
   private static long statTiles;
   private static long statTileAborts;
   private static long statTilePasses;
   private static long statNs;
   static long statShadowsSkipped;
   private static final List<Runnable> BOXES = new ArrayList<>();
   private static final List<float[]> BOX_LIGHT = new ArrayList<>();

   private ArcEntityBridge() {
   }

   static void start(Minecraft minecraft, ArcRenderer r) {
      ArcEntity e = r.entity();
      if (e == null) {
         AetherisClient.LOGGER.warn("[arc] entity pass unavailable: entities render the vanilla way");
      } else if (ModelMixins.partsOpen()) {
         mc = minecraft;
         arc = r;
         entity = e;
         EntityCapture.glintOn = GLINT && e.glint();
         ModelBake.start(e);
         CaptureFast.start();
         OverlayDraw.start(e);
         if (mc.m_11332062() instanceof C_67935091) {
            ((C_67935091)mc.m_11332062()).m_53526000(ArcEntityBridge::onResourceReload);
         }

         active = true;
         AetherisClient.LOGGER
            .info(
               "[arc] entities through ARC (armour stands, players, biped and common mobs, dropped items, skull blocks{})",
               EntityCapture.glintOn ? ", enchantment glint" : ""
            );
      }
   }

   public static boolean active() {
      return active && !Shaders.active();
   }

   static long aborts() {
      return statAborts;
   }

   static boolean inLoop() {
      return inLoop;
   }

   static boolean spectator() {
      return spectatorFlags != 0;
   }

   static boolean covers(C_53593123<C_42232651> render, C_42232651 e) {
      return inLoop && supported(render, e) ? !(e instanceof C_21461336) || !((C_21461336)e).m_58665741() : false;
   }

   private static void onResourceReload(C_52500310 rm) {
      modelsRebaked();
   }

   public static void modelsRebaked() {
      if (active) {
         ModelBake.releaseItems();
      }
   }

   static void onArcFailed() {
      if (active) {
         deactivate("ARC failed");
      }
   }

   private static void deactivate(String why) {
      if (RingDirect.ON) {
         RingDirect.abandon();
      }

      active = false;
      EntityCapture.glintOn = false;
      inLoop = false;
      inTiles = false;
      EntityCapture.MAIN.forceStop();
      ModelBake.stop();
      AetherisClient.LOGGER.warn("[arc] entities: {}; rendering them the vanilla way", why);
   }

   static void stop() {
      if (active) {
         active = false;
         ModelBake.releaseAll();
         ModelBake.stop();
      }

      inLoop = false;
      inTiles = false;
      entity = null;
      arc = null;
      EntityCapture.glintOn = false;
   }

   public static void beginLoop() {
      inLoop = false;
      if (!BOXES.isEmpty()) {
         BOXES.clear();
         BOX_LIGHT.clear();
      }

      if (active() && !forceVanilla) {
         ArcRenderer a = arc;
         if (a.inFrame() && !a.failed()) {
            int room = entity.instanceRoom() - 256;
            if (room > 0) {
               InstanceGroups.packet = PacketMode.enabled() && (EntityCapture.glOff || CompatGl.glOff);
               InstanceGroups.beginFrame();
               if (RingDirect.ON && RingDirect.begin(entity, 256, InstanceGroups.packet)) {
                  room = entity.instanceRoom() - 256;
               }

               EntityCapture.MAIN.budget = room;
               if (!classified) {
                  classifyAll();
               }

               C_57778754 p = mc.f_28396371;
               spectatorFlags = p != null && !p.m_13836848() ? 0 : 32;
               inLoop = true;
               if (CpuAb.AB) {
                  CpuAb.loopStart();
               }

               EntityCode.frame();
               if (TickScene.ON) {
                  EntityCapture.MAIN.budget = room - TickScene.begin(entity) / 64;
               }

               if (ParallelEntities.ON) {
                  ParallelEntities.open(mc);
               }
            }
         }
      }
   }

   public static void doRender(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z, float yaw, float partialTicks) {
      lastRecorded = false;
      if (TickScene.ON) {
         TickScene.beforeToday(e);
      }

      int t = ++tick;
      int kind = ((ArcEntityKind)render).aetheris$arcKind();
      ArcEntityFlags f = (ArcEntityFlags)e;
      int flags = f.aetheris$arcFlags();
      int mask = f.aetheris$arcMask();
      int odd = kind - 1 & -3
         | (flags | 256) & mask
         | flags & spectatorFlags
         | flags & mask >>> 4 & HoloSkip.route
         | (int)(-f.aetheris$arcFire() >>> 63)
         | (t & 0xFF) - 1 >>> 31;
      if (JitGate.AB) {
         odd |= JitGate.off;
      }

      if (inLoop ^ true | odd != 0 | fastSetup() ^ true) {
         doRenderSlow(render, e, x, y, z, yaw, partialTicks);
      } else if (((int)(-f.aetheris$arcArrows() >>> 63) | (t & 0xFF ^ 128) - 1 >>> 31) != 0) {
         doRenderSlow(render, e, x, y, z, yaw, partialTicks);
      } else {
         if (JitGate.COUNT) {
            JitGate.entityFast++;
            if (JitGate.CHECK && !supported(render, e)) {
               JitGate.entityMismatch(e.getClass().getSimpleName() + " with " + render.getClass().getSimpleName() + " (" + whyNot(render, e) + ")");
            }
         }

         long t0 = TIMING ? System.nanoTime() : 0L;
         boolean ok = ParallelEntities.ON && render == ParallelEntities.stand
            ? ParallelEntities.run(render, e, x, y, z, yaw, partialTicks)
            : EntityCapture.MAIN.run(render, e, x, y, z, yaw, partialTicks);
         if (TIMING) {
            long d = System.nanoTime() - t0;
            statNs += d;
            if (ParallelEntities.ON) {
               ParallelEntities.timed(render, d);
            }
         }

         if (EntityCapture.AB) {
            EntityCapture.countEntity(true, ok);
         }

         if (ok ^ true | (t & 0xFF ^ 64) - 1 >>> 31 != 0) {
            afterRun(ok, render, e, x, y, z, yaw, partialTicks);
         } else {
            statCaptured++;
            lastRecorded = true;
         }
      }
   }

   private static boolean fastSetup() {
      return EntityCapture.glintOn && !EntityCapture.GLINT_AB && !MOB_GATE && (EntityCapture.noVanilla || NameTagBatch.isActive());
   }

   private static void afterRun(boolean ok, C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z, float yaw, float partialTicks) {
      if (ok) {
         statCaptured++;
         lastRecorded = true;
      } else {
         statAborts++;
         String why = EntityCapture.MAIN.abortReason;
         if (VANILLA_WHY) {
            why("aborted: " + why + " " + render.getClass().getSimpleName());
         }

         if (EntityCapture.noVanilla) {
            ArcEntityLoop.skip(e, "recording aborted: " + why);
         } else {
            if (why != null && LOGGED.size() < 32 && LOGGED.add(why)) {
               AetherisClient.LOGGER.info("[arc] entities: {} drawn the vanilla way ({})", e.getClass().getSimpleName(), why);
            }

            render.m_58971924(e, x, y, z, yaw, partialTicks);
         }
      }
   }

   private static void doRenderSlow(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z, float yaw, float partialTicks) {
      if (JitGate.COUNT) {
         JitGate.entityFull++;
      }

      if (HoloSkip.route != 0 && HoloSkip.drawsNameOnly(render, e)) {
         long t0 = TIMING ? System.nanoTime() : 0L;
         if (HoloSkip.CHECK) {
            boolean ok = HoloSkip.checked(render, e, x, y, z, yaw, partialTicks);
            if (TIMING) {
               statNs = statNs + (System.nanoTime() - t0);
            }

            afterRun(ok, render, e, x, y, z, yaw, partialTicks);
         } else {
            HoloSkip.skip(render, e, x, y, z);
            if (TIMING) {
               statNs = statNs + (System.nanoTime() - t0);
            }

            statCaptured++;
            lastRecorded = true;
         }
      } else if (inLoop && supported(render, e)) {
         long t0 = TIMING ? System.nanoTime() : 0L;
         boolean ok = ParallelEntities.ON && render == ParallelEntities.stand
            ? ParallelEntities.run(render, e, x, y, z, yaw, partialTicks)
            : EntityCapture.MAIN.run(render, e, x, y, z, yaw, partialTicks);
         if (TIMING) {
            long d = System.nanoTime() - t0;
            statNs += d;
            if (ParallelEntities.ON) {
               ParallelEntities.timed(render, d);
            }
         }

         if (EntityCapture.AB) {
            EntityCapture.countEntity(true, ok);
         }

         afterRun(ok, render, e, x, y, z, yaw, partialTicks);
      } else {
         if (EntityCapture.AB && inLoop) {
            EntityCapture.countEntity(false, false);
         }

         if (VANILLA_WHY && inLoop) {
            why(whyNot(render, e) + " " + render.getClass().getSimpleName());
         }

         if (EntityCapture.noVanilla) {
            ArcEntityLoop.skip(e, "not covered by arcentity");
         } else {
            render.m_58971924(e, x, y, z, yaw, partialTicks);
            if (inLoop) {
               statVanilla++;
            }
         }
      }
   }

   public static void shadowAndFire(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z, float yaw, float partialTicks) {
      if (EntityCapture.noVanilla) {
         if (lastRecorded) {
            statShadowsSkipped++;
         }

         lastRecorded = false;
      } else if (lastRecorded && inLoop) {
         lastRecorded = false;
         int n = shadows;
         if (n == shadowEntity.length) {
            growShadows(n * 2);
         }

         shadowRender[n] = render;
         shadowEntity[n] = e;
         shadowPos[n * 3] = x;
         shadowPos[n * 3 + 1] = y;
         shadowPos[n * 3 + 2] = z;
         shadowYaw[n] = yaw;
         shadowSize[n] = ((RenderArcEntityInvoker)render).aetheris$arcShadowSize();
         shadowLight[n * 2] = EntityCapture.MAIN.lightS;
         shadowLight[n * 2 + 1] = EntityCapture.MAIN.lightT;
         shadowPartialTicks = partialTicks;
         shadows = n + 1;
         SceneShadows.left = -1;
      } else {
         render.m_33586647(e, x, y, z, yaw, partialTicks);
      }
   }

   private static void growShadows(int to) {
      shadowRender = Arrays.copyOf(shadowRender, to);
      shadowEntity = Arrays.copyOf(shadowEntity, to);
      shadowPos = Arrays.copyOf(shadowPos, to * 3);
      shadowYaw = Arrays.copyOf(shadowYaw, to);
      shadowLight = Arrays.copyOf(shadowLight, to * 2);
      shadowSize = Arrays.copyOf(shadowSize, to);
      shadowSlot = Arrays.copyOf(shadowSlot, to);
   }

   static void keptShadow(TickScene.Slot s) {
      int n = shadows;
      if (n == shadowEntity.length) {
         growShadows(n * 2);
      }

      shadowSlot[n] = s;
      shadows = n + 1;
   }

   static void sceneShadow(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z, float yaw, float partialTicks) {
      lastRecorded = true;
      shadowAndFire(render, e, x, y, z, yaw, partialTicks);
   }

   public static boolean boxAfter(Runnable box) {
      if (!inLoop) {
         return false;
      } else {
         BOXES.add(box);
         BOX_LIGHT.add(new float[]{EntityCapture.MAIN.lightS, EntityCapture.MAIN.lightT});
         return true;
      }
   }

   private static void drawBoxes() {
      float s = EntityCapture.MAIN.lightS;
      float t = EntityCapture.MAIN.lightT;

      try {
         for (int i = 0; i < BOXES.size(); i++) {
            float[] light = BOX_LIGHT.get(i);
            C_16155876.m_37892106(C_16155876.f_37399854, light[0], light[1]);
            BOXES.get(i).run();
         }
      } finally {
         BOXES.clear();
         BOX_LIGHT.clear();
         C_16155876.m_37892106(C_16155876.f_37399854, s, t);
      }
   }

   private static void drawShadows() {
      if (FrameProf.ON) {
         FrameProf.start("arc.shadows");
      }

      if (JoinTrace.Config.ON) {
         JoinTrace.begin(JoinTrace.Phase.SHADOWS);
      }

      int n = shadows;
      shadows = 0;
      C_82920792 textures = mc.m_65924382();
      boolean batch = ShadowBatch.ON && ShadowBatch.begin();

      try {
         int i = 0;

         while (i < n) {
            if (shadowSlot[i] != null) {
               i = SceneShadows.run(mc, shadowSlot, i, n);
            } else {
               drawShadow(i++, batch, textures);
            }
         }
      } finally {
         if (batch) {
            ShadowBatch.end(textures);
         }
      }

      if (JoinTrace.Config.ON) {
         JoinTrace.end(JoinTrace.Phase.SHADOWS);
      }

      if (FrameProf.ON) {
         FrameProf.end();
      }
   }

   private static void drawShadow(int i, boolean batch, C_82920792 textures) {
      C_16155876.m_37892106(C_16155876.f_37399854, shadowLight[i * 2], shadowLight[i * 2 + 1]);
      if (batch) {
         ShadowBatch.next(shadowLight[i * 2], shadowLight[i * 2 + 1], shadowEntity[i].m_80166531(), textures);
      }

      RenderArcEntityInvoker size = (RenderArcEntityInvoker)shadowRender[i];
      float was = size.aetheris$arcShadowSize();
      size.aetheris$arcSetShadowSize(shadowSize[i]);

      try {
         shadowRender[i].m_33586647(shadowEntity[i], shadowPos[i * 3], shadowPos[i * 3 + 1], shadowPos[i * 3 + 2], shadowYaw[i], shadowPartialTicks);
      } finally {
         size.aetheris$arcSetShadowSize(was);
         shadowRender[i] = null;
         shadowEntity[i] = null;
      }
   }

   public static void flush() {
      if (ParallelEntities.ON) {
         ParallelEntities.close();
      }

      if (inLoop) {
         inLoop = false;
         if (VANILLA_WHY) {
            whyFrame();
         }

         long t0 = TIMING ? System.nanoTime() : 0L;
         int groups = InstanceGroups.usedCount;
         if (groups > 0 || TickScene.ON && TickScene.live()) {
            if (FrameProf.ON) {
               FrameProf.start("arc.submitEntities");
            }

            if (JoinTrace.Config.ON) {
               JoinTrace.begin(JoinTrace.Phase.SUBMIT);
            }

            draw(groups);
            if (JoinTrace.Config.ON) {
               JoinTrace.end(JoinTrace.Phase.SUBMIT);
            }

            if (FrameProf.ON) {
               FrameProf.end();
            }
         }

         if (RingDirect.ON) {
            RingDirect.loopEnd(InstanceGroups.used, groups);
         }

         if (TickScene.ON) {
            TickScene.leave();
         }

         if (shadows > 0) {
            drawShadows();
         }

         if (SceneShadows.left >= 0) {
            SceneShadows.leaveLight();
         }

         if (!BOXES.isEmpty()) {
            drawBoxes();
         }

         if (TIMING) {
            statNs = statNs + (System.nanoTime() - t0);
            statFrames++;
         }

         if (CpuAb.AB) {
            CpuAb.loopEnd();
         }
      }
   }

   public static void endLoop() {
      if (ParallelEntities.ON) {
         ParallelEntities.close();
      }

      if (RingDirect.ON) {
         RingDirect.loopEnd(InstanceGroups.used, InstanceGroups.usedCount);
      }

      inLoop = false;
      lastRecorded = false;
      if (TickScene.ON) {
         TickScene.leave();
      }

      EntityCapture.MAIN.forceStop();
      if (shadows > 0) {
         drawShadows();
      }

      if (SceneShadows.left >= 0) {
         SceneShadows.leaveLight();
      }

      if (!BOXES.isEmpty()) {
         drawBoxes();
      }

      if (CpuAb.AB) {
         CpuAb.loopEnd();
      }

      endTiles();
   }

   public static void beginTiles() {
      inTiles = false;
      if (!TileBake.drawn()) {
         TileKeep.mode = 0;
      }

      int room = recordsTiles() && arc.inFrame() && !arc.failed() ? entity.instanceRoom() - 256 : -1;
      if (!TileKeep.loop(room > 0 ? room : -1)) {
         TileBake.takeBack();
      }

      if (room > 0) {
         InstanceGroups.packet = PacketMode.enabled() && (EntityCapture.glOff || CompatGl.glOff);
         InstanceGroups.beginFrame();
         EntityCapture.MAIN.budget = room;
         inTiles = true;
      }
   }

   static boolean mayBlend(C_40735137 te) {
      C_62577213<C_40735137> r = C_73390696.f_87512249.m_35890212(te);
      return r != null && !OPAQUE_TILES.contains(r.getClass());
   }

   static boolean recordsTiles() {
      return TILE_SKULLS && active() && !forceVanilla && !EntityCapture.noVanilla && !EntityCapture.TILE_SKULLS_AB;
   }

   public static void tile(C_62577213<C_40735137> r, C_40735137 te, double x, double y, double z, float partialTicks, int destroyStage) {
      if (inTiles && !EntityCapture.MAIN.capturing) {
         Class<?> c = r.getClass();
         if (c != C_29751036.class || destroyStage >= 0 || EntityCapture.TILE_SKULLS_AB && !EntityCapture.abOn) {
            if ((InstanceGroups.usedCount > 0 || TileKeep.mode != 0) && !OPAQUE_TILES.contains(c)) {
               if (InstanceGroups.usedCount > 0) {
                  drawTiles();
                  restartTiles();
               }

               if (TileKeep.mode != 0) {
                  TileKeep.before(te);
               }
            }
         } else {
            if (TileKeep.mode == 1 && TileKeep.crosses(te)) {
               if (InstanceGroups.usedCount > 0) {
                  drawTiles();
                  restartTiles();
               }

               TileKeep.crossed();
               if (!inTiles) {
                  r.m_72070956(te, x, y, z, partialTicks, destroyStage);
                  return;
               }
            }

            boolean ok = EntityCapture.MAIN.runTile(r, te, x, y, z, partialTicks);
            if (EntityCapture.TILE_SKULLS_AB) {
               EntityCapture.countEntity(true, ok);
            }

            if (ok) {
               statTiles++;
               return;
            }

            statTileAborts++;
            if (TileKeep.mode == 1) {
               TileKeep.refused(te);
            }

            String why = EntityCapture.MAIN.abortReason;
            if (why != null && LOGGED.size() < 32 && LOGGED.add("tile " + why)) {
               AetherisClient.LOGGER.info("[arc] entities: a skull block drawn the vanilla way ({})", why);
            }
         }

         r.m_72070956(te, x, y, z, partialTicks, destroyStage);
      } else {
         r.m_72070956(te, x, y, z, partialTicks, destroyStage);
      }
   }

   public static void endTiles() {
      if (inTiles) {
         drawTiles();
         inTiles = false;
      }

      TileKeep.end();
   }

   private static void drawTiles() {
      int groups = InstanceGroups.usedCount;
      if (groups != 0) {
         if (FrameProf.ON) {
            FrameProf.start("arc.submitTiles");
         }

         draw(groups);
         if (TileKeep.mode == 1) {
            TileKeep.drawn(InstanceGroups.used, groups);
         }

         statTilePasses++;
         if (FrameProf.ON) {
            FrameProf.end();
         }

         InstanceGroups.beginFrame();
      }
   }

   private static void restartTiles() {
      inTiles = false;
      if (active) {
         int room = entity.instanceRoom() - 256;
         if (room > 0 && arc.inFrame() && !arc.failed()) {
            EntityCapture.MAIN.budget = room;
            inTiles = true;
         } else {
            TileKeep.unknown("no room for more records");
         }
      }
   }

   static void drawKept(ArcEntity.DrawGroup[] groups, int size, double dx, double dy, double dz) {
      ArcEntity e = entity;
      if (active && size != 0) {
         if (!e.entityBegin(0)) {
            deactivate("no ARC frame for the kept heads");
         } else {
            ArcEntityLoop.sendView(e, dx, dy, dz);
            boolean fits = e.entityGroups(groups, size);
            if (!e.entityEnd() || !fits) {
               deactivate("kept heads rejected");
            }

            statTilePasses++;
         }
      }
   }

   private static void drawPacket(int groups) {
      ArcEntity e = entity;
      if (!e.entityBegin(0)) {
         deactivate("no ARC frame for the entity pass");
      } else {
         ArcEntityLoop.sendView(e);
         boolean scene = TickScene.ON && TickScene.live();
         if (scene) {
            TickScene.send(e);
         }

         EntityCapture.sendGlint(e);
         if (OverlayDraw.CHECK) {
            OverlayDraw.checkPass(InstanceGroups.used, groups);
         }

         long c0 = CpuAb.AB ? CpuAb.cycles() : 0L;
         boolean together = scene && TickScene.sendAll(e, InstanceGroups.used, groups);
         if (scene && !together) {
            TickScene.sendOpaque(e);
         }

         boolean fits = together
            || groups == 0
            || (RingDirect.open() ? e.entityGroupsInBlock(InstanceGroups.used, groups) : e.entityGroups(InstanceGroups.used, groups));
         if (CpuAb.AB) {
            CpuAb.packed(c0);
         }

         if (scene && !together) {
            TickScene.sendBlended(e);
         }

         boolean accepted = e.entityEnd();
         if (!fits || !accepted) {
            deactivate("entity packet rejected");
         }

         if (PacketMode.TRACE) {
            PacketMode.packets++;

            for (int i = 0; i < groups; i++) {
               int n = InstanceGroups.used[i].count;
               if (n == 1) {
                  PacketMode.singles++;
               }

               if (n > 0) {
                  PacketMode.groups++;
               }

               PacketMode.instances += n;
            }
         }
      }
   }

   private static void draw(int groups) {
      EntitySort.sort(InstanceGroups.used, groups);
      if (InstanceGroups.packet) {
         drawPacket(groups);
      } else {
         InstanceGroups.Group[] used = InstanceGroups.used;
         int total = 0;

         for (int i = 0; i < groups; i++) {
            total += used[i].count;
         }

         int[] a = all;
         if (a.length < total * 16) {
            a = new int[Integer.highestOneBit(total * 16) << 1];
            all = a;
         }

         int at = 0;

         for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < groups; i++) {
               InstanceGroups.Group g = used[i];
               if (rank(g.flags) == pass) {
                  System.arraycopy(g.data, 0, a, at, g.count * 16);
                  at += g.count * 16;
               }
            }
         }

         if (!EntityCapture.glOff && !CompatGl.glOff) {
            boolean wasCull = EntityCapture.MAIN.cull;
            boolean wasBlend = EntityCapture.MAIN.blend;
            boolean wasDepthMask = EntityCapture.MAIN.depthMask;
            C_37925375.m_79158255(C_16155876.f_46745136);
            int handback = mc.m_62864302().m_94041999();
            C_37925375.m_20466433(handback);
            C_37925375.m_62426402();
            C_37925375.m_85656715(515);
            C_37925375.m_94091499(true);
            C_37925375.m_96682108();
            C_37925375.m_72824863();
            C_37925375.m_55656894(770, 771, 1, 0);
            ArcEntity e = entity;
            String failure = null;
            if (!e.entityBegin(handback)) {
               failure = "no ARC frame for the entity pass";
            } else {
               ArcTerrainBridge.sendEntityView(e);
               EntityCapture.sendGlint(e);
               if (!e.entityInstances(a, 0, total)) {
                  e.entityEnd();
                  failure = "entity instances did not fit";
               } else {
                  int first = 0;

                  for (int pass = 0; pass < 3; pass++) {
                     for (int ix = 0; ix < groups; ix++) {
                        InstanceGroups.Group g = used[ix];
                        if (rank(g.flags) == pass && g.count > 0) {
                           e.entityDraw(g.model, g.texture, first, g.count, g.flags, 0.1F);
                           first += g.count;
                        }
                     }
                  }

                  if (!e.entityEnd()) {
                     failure = "ARC rejected the entity pass";
                  }
               }
            }

            if (wasCull) {
               C_37925375.m_15324905();
            }

            if (wasBlend) {
               C_37925375.m_94088189();
            }

            if (!wasDepthMask) {
               C_37925375.m_94091499(false);
            }

            if (failure != null) {
               deactivate(failure);
            }
         } else {
            drawOwned(groups, total, a);
         }
      }
   }

   private static void drawOwned(int groups, int total, int[] a) {
      InstanceGroups.Group[] used = InstanceGroups.used;
      ArcEntity e = entity;
      String failure = null;
      if (!e.entityBegin(0)) {
         failure = "no ARC frame for the entity pass";
      } else {
         ArcEntityLoop.sendView(e);
         EntityCapture.sendGlint(e);
         if (!e.entityInstances(a, 0, total)) {
            e.entityEnd();
            failure = "entity instances did not fit";
         } else {
            int first = 0;

            for (int pass = 0; pass < 3; pass++) {
               for (int i = 0; i < groups; i++) {
                  InstanceGroups.Group g = used[i];
                  if (rank(g.flags) == pass && g.count > 0) {
                     e.entityDraw(g.model, g.texture, first, g.count, g.flags, 0.1F);
                     first += g.count;
                  }
               }
            }

            if (!e.entityEnd()) {
               failure = "ARC rejected the entity pass";
            }
         }
      }

      if (failure != null) {
         deactivate(failure);
      }
   }

   private static int rank(int flags) {
      return (flags & 8) != 0 ? 2 : ((flags & 1) != 0 ? 1 : 0);
   }

   private static boolean supported(C_53593123<C_42232651> render, C_42232651 e) {
      ArcEntityKind k = (ArcEntityKind)render;
      int kind = k.aetheris$arcKind();
      if (kind == 0) {
         kind = classify(render);
         k.aetheris$setArcKind(kind);
      }

      if (kind != -1 && !e.m_52552341()) {
         if (kind != 3 || MOBS && (!EntityCapture.MOBS_AB || EntityCapture.abOn)) {
            boolean glint = EntityCapture.glintOn && (!EntityCapture.GLINT_AB || EntityCapture.abOn);
            if (kind == 2) {
               C_88708284 s = ((C_06774341)e).m_93160078();
               return s != null && (glint || !s.m_37020759());
            } else {
               C_74425583 l = (C_74425583)e;
               if (l.m_69151229() && !l.m_92789396(mc.f_28396371)) {
                  return false;
               } else if (l.m_43812093() > 0) {
                  return false;
               } else {
                  if (!glint) {
                     for (int i = 0; i < 5; i++) {
                        C_88708284 s = l.m_92665564(i);
                        if (s != null && s.m_37020759()) {
                           return false;
                        }
                     }
                  }

                  return EntityCapture.noVanilla || NameTagBatch.isActive() || !((RenderArcEntityInvoker)render).aetheris$arcCanRenderName(e);
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static String whyNot(C_53593123<C_42232651> render, C_42232651 e) {
      int kind = ((ArcEntityKind)render).aetheris$arcKind();
      if (kind == -1) {
         return "renderer";
      } else if (e.m_52552341()) {
         return "burning";
      } else if (kind == 3) {
         return "mobs off";
      } else if (kind == 2) {
         return "item glint";
      } else {
         C_74425583 l = (C_74425583)e;
         if (l.m_69151229() && !l.m_92789396(mc.f_28396371)) {
            return "translucent";
         } else if (l.m_43812093() > 0) {
            return "arrows";
         } else {
            if (!EntityCapture.glintOn || EntityCapture.GLINT_AB && !EntityCapture.abOn) {
               for (int i = 0; i < 5; i++) {
                  C_88708284 s = l.m_92665564(i);
                  if (s != null && s.m_37020759()) {
                     return i == 0 ? "held glint" : "armour glint";
                  }
               }
            }

            return "name tag order";
         }
      }
   }

   private static void why(String key) {
      long[] n = WHY.get(key);
      if (n == null) {
         WHY.put(key, n = new long[1]);
      }

      n[0]++;
   }

   private static void whyFrame() {
      whyFrames++;
      long now = System.nanoTime();
      if (whyNext == 0L) {
         whyNext = now + 10000000000L;
      } else if (now >= whyNext) {
         StringBuilder sb = new StringBuilder();

         for (Entry<String, long[]> en : WHY.entrySet()) {
            sb.append(String.format(Locale.ROOT, "%n  %.2f  %s", (double)en.getValue()[0] / whyFrames, en.getKey()));
         }

         AetherisClient.LOGGER.info("[arc] entities drawn the vanilla way per frame ({} frames):{}", whyFrames, sb);
         WHY.clear();
         whyFrames = 0L;
         whyNext = now + 10000000000L;
      }
   }

   private static void classifyAll() {
      classified = true;
      RenderManagerArcEntityAccessor rm = (RenderManagerArcEntityAccessor)mc.m_64046137();

      for (C_53593123<?> r : rm.aetheris$arcRenderers().values()) {
         classifyOnce(r);
      }

      for (C_53593123<?> r : rm.aetheris$arcSkins().values()) {
         classifyOnce(r);
      }
   }

   private static void classifyOnce(C_53593123<?> r) {
      if (r != null && ((ArcEntityKind)r).aetheris$arcKind() == 0) {
         ((ArcEntityKind)r).aetheris$setArcKind(classify(r));
      }
   }

   private static int classify(C_53593123<?> render) {
      Class<?> c = render.getClass();
      if (c == C_81523983.class) {
         return 2;
      } else {
         boolean mob = MOB_RENDERERS.contains(c);
         if ((mob || LIVING_RENDERERS.contains(c)) && !EntityMods.ANY_TINT) {
            for (C_19880201<?> layer : ((RendererLivingEntityLayersAccessor)render).aetheris$arcLayers()) {
               if (!(layer instanceof C_02954055)
                  && !(layer instanceof C_42537896)
                  && !(layer instanceof C_50148095)
                  && !(layer instanceof C_52013671)
                  && !(layer instanceof C_86719536)
                  && !(layer instanceof C_12714726)
                  && !(layer instanceof C_93214432)
                  && !(layer instanceof C_17762847)
                  && !(layer instanceof C_77236621)) {
                  AetherisClient.LOGGER.info("[arc] entities: {} has layer {}: drawn the vanilla way", c.getSimpleName(), layer.getClass().getName());
                  return -1;
               }
            }

            return mob ? 3 : 1;
         } else {
            return -1;
         }
      }
   }

   static void resetStats() {
      statShadowsSkipped = 0L;
      ArcEntityLoop.resetStats();
      statFrames = 0L;
      statCaptured = 0L;
      statVanilla = 0L;
      statAborts = 0L;
      statTiles = 0L;
      statTileAborts = 0L;
      statTilePasses = 0L;
      statNs = 0L;
   }

   static void fillReport(BenchReport report, ArcStats s, long frames) {
      if (entity != null || active) {
         long f = Math.max(1L, statFrames);
         report.arcEntity = active;
         report.arcEntityCapturedPerFrame = (double)statCaptured / f;
         report.arcEntityVanillaPerFrame = (double)statVanilla / f;
         report.arcEntityAbortsPerFrame = (double)statAborts / f;
         report.arcTileSkullsPerFrame = (double)statTiles / f;
         report.arcTileAbortsPerFrame = (double)statTileAborts / f;
         report.arcTilePassesPerFrame = (double)statTilePasses / f;
         report.arcEntityInstancesPerFrame = (double)s.entityInstances / frames;
         report.arcEntityDrawsPerFrame = (double)s.entityDraws / frames;
         report.arcEntityJavaUsPerFrame = statNs / 1000.0 / f;
         report.arcEntityNativeUsPerFrame = s.entityCpuNs / 1000.0 / frames;
         report.arcEntityGpuUsPerFrame = s.gpuFrames > 0L ? s.entityGpuNs / 1000.0 / s.gpuFrames : -1.0;
         report.arcEntityModels = s.modelsLive;
         report.arcEntityModelMiB = s.modelBytes / 1048576.0;
         if (ArcEntityLoop.frames > 0L) {
            long lf = ArcEntityLoop.frames;
            report.arcEntityMode = ArcEntityLoop.glOnly()
               ? "entity-only loop, GL parity aid (arcentity.only)"
               : (
                  Opt.vkFrameRequested()
                     ? (
                        ArcWorld.terrain()
                           ? "entity loop inside the Vulkan world pass, Vulkan owned frames (vk-frame)"
                           : "entity-only loop, Vulkan owned frames (vk-frame)"
                     )
                     : (
                        ArcWorld.terrain()
                           ? "entity loop inside the D3D11 world pass, D3D11 owned frames (d3d11-frame)"
                           : "entity-only loop, D3D11 owned frames (d3d11-frame)"
                     )
               );
            report.arcEntityBlockEntitiesSkippedPerFrame = (double)ArcEntityLoop.skippedBlockEntities / lf;
            report.arcEntityInViewPerFrame = (double)ArcEntityLoop.inView / lf;
            report.arcEntitySkippedPerFrame = (double)(ArcEntityLoop.skipped + ArcEntityLoop.skippedOther) / lf;
            report.arcEntityShadowsSkippedPerFrame = (double)statShadowsSkipped / lf;
            report.arcEntityLoopUsPerFrame = ArcEntityLoop.nanos / 1000.0 / lf;
         }
      }
   }
}
