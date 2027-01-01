package dev.aetheris.mc189.arc;

import dev.aetheris.arc.SceneOrder;
import dev.aetheris.arc.SceneRows;
import dev.aetheris.arc.SceneWordsCheck;
import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.InventoryPose;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.features.CustomGlint;
import dev.aetheris.mc189.features.DynamicLights;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.Skins3D;
import dev.aetheris.mc189.perf.ForeignHooks;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.cull.CullFlag;
import dev.aetheris.mc189.perf.cull.EntityCuller;
import dev.aetheris.mc189.perf.light.LightMemo;
import dev.aetheris.mc189.perf.limits.EntityLimits;
import dev.aetheris.mc189.perf.limits.NameTagBatch;
import dev.aetheris.mc189.perf.mixin.arcentity.RenderArcEntityInvoker;
import dev.aetheris.mc189.perf.mixin.holoskip.RenderHoloSkipInvoker;
import dev.aetheris.mc189.perf.mixin.holoskip.RendererLivingEntityHoloSkipAccessor;
import dev.aetheris.mc189.perf.mixin.sectionskip.RenderInfoWalkAccessor;
import dev.aetheris.mc189.perf.mixin.sectionskip.ViewFrustumWalkAccessor;
import dev.aetheris.mc189.perf.mixin.tickscene.AbstractTextureSceneAccessor;
import dev.aetheris.mc189.perf.mixin.tickscene.FrustumSceneAccessor;
import dev.aetheris.mc189.perf.walk.SectionWalk;
import dev.aetheris.mc189.perf.walk.WalkStamp;
import dev.aetheris.mc189.perf.walk.WideWalk;
import dev.aetheris.mc189.render.HurtTint;
import dev.aetheris.mc189.settings.ClientLimits;
import dev.aetheris.module.AnimationsModule;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_52359403;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_76154632;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_88812351;
import net.minecraft.unmapped.C_93187338;
import net.minecraft.unmapped.C_97448347;

public final class TickScene {
   public static final boolean ON = Opt.tickSceneRequested();
   private static final boolean ASKED = Boolean.getBoolean("aetheris.opt.tickscene");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.tickSceneCheck");
   private static final int TEST_FULL = Integer.getInteger("aetheris.diag.tickSceneFull", 0);
   private static final boolean APART = Boolean.getBoolean("aetheris.diag.tickSceneApart");
   private static final boolean TEST_NOTES = Boolean.getBoolean("aetheris.diag.tickSceneNotes");
   public static final boolean COUNT = ON && (CHECK || CpuAb.AB || Boolean.getBoolean("aetheris.diag.tickSceneCount"));
   private static final int KEEP = 20;
   private static final int MAX_SECTIONS = 1024;
   private static final int E = 32;
   private static final int I = 16;
   private static final int C = 12;
   private static final int R = 8;
   private static final int LIGHT_S = 11;
   private static final int LIGHT_T = 13;
   private static final int OWN_LIGHT = 4;
   private static final int GLINT_AGE = 8;
   private static final double SAME = 2.0E-5;
   private static final double PIXELS = 0.05;
   private static Minecraft mc;
   private static int state;
   private static boolean rowOn = true;
   private static boolean pairOn = true;
   private static C_93187338 camera;
   private static float partial;
   private static List<?> infos;
   private static C_61390454 grid;
   private static boolean live;
   private static boolean pairsRest;
   private static boolean stateSet;
   private static C_34399650 world;
   private static int generation = -1;
   private static int epoch;
   private static boolean ticked = true;
   private static int viewer;
   private static boolean dirtyAll = true;
   private static int number;
   private static int lightEpoch;
   private static boolean reachedAny;
   private static double ox;
   private static double oy;
   private static double oz;
   private static TickScene.Slot[] slots = new TickScene.Slot[64];
   private static int n;
   private static TickScene.Slot[] next = new TickScene.Slot[64];
   private static int nextN;
   private static boolean changed;
   private static int newN;
   private static int remadeN;
   private static TickScene.Slot[] dirty = new TickScene.Slot[64];
   private static int dirtyN;
   private static int verifyAt;
   private static int[] entities = new int[32];
   private static int[] instances = new int[16];
   private static int instanceN;
   private static int[] capes = new int[12];
   private static int capeN;
   private static int[] rows = new int[8];
   private static int opaqueRows;
   private static int blendedRows;
   private static int glintKinds;
   private static final int[] VIEW = new int[60];
   private static boolean sendLayout;
   private static int entityFrom = Integer.MAX_VALUE;
   private static int entityTo;
   private static boolean sendCapes;
   private static final int[] SEC_X = new int[1024];
   private static final int[] SEC_Y = new int[1024];
   private static final int[] SEC_Z = new int[1024];
   private static final short[] SEC_TABLE = new short[4096];
   private static int sections;
   private static int sectionStamp = -1;
   private static final int[] SEC_AT = new int[1024];
   private static final int[] SEC_LISTED = new int[1024];
   private static final SceneOrder ORDER = new SceneOrder();
   private static final ModelDirect.Snapshot SNAP = new ModelDirect.Snapshot();
   private static final int[] REC = new int[32];
   private static final int[] CREC = new int[12];
   private static final double[] M = new double[12];
   private static final double[] B = new double[12];
   private static final double[] L = new double[12];
   private static final int KEYS = 14;
   private static final Object[] K = new Object[14];
   private static int kBits;
   private static int kDamage;
   private static float kYaw;
   public static boolean capturing;
   private static TickScene.Slot lastWide;
   private static TickScene.Slot lastSlim;
   private static final LeftBehind LEFT_BEHIND = new LeftBehind();
   private static final LeftState FOUND = new LeftState();
   private static final LeftState BEFORE = new LeftState();
   private static final LeftState AFTER = new LeftState();
   private static final SceneWordsCheck WORDS = new SceneWordsCheck();
   private static int testPairs;
   private static boolean spoil;
   private static long cLists;
   private static long cApart;
   private static long cWordsWrong;
   private static long rowLists;
   private static long rowApart;
   private static final LeftState.Target GL = new LeftState.Target() {
      @Override
      public void read(LeftState s) {
         TickScene.read(s);
      }

      @Override
      public void blend(int factors, int alpha) {
         C_37925375.m_55656894(factors >>> 16, factors & 65535, alpha >>> 16, alpha & 65535);
      }

      @Override
      public int alpha() {
         return CompatGl.blendAlpha();
      }

      @Override
      public void alpha(int factors) {
         CompatGl.blendAlpha(factors);
      }

      @Override
      public void color(float r, float g, float b, float a) {
         C_37925375.m_64365553(r, g, b, a);
      }
   };
   private static int heldFrom;
   private static int wornFrom;
   private static C_65241354[] textureOf = new C_65241354[16];
   private static int[] watched = new int[256];
   private static int watchedN;
   private static final int NOT_READY = 0;
   private static final int SETTINGS = 1;
   private static final int EMPTY = 2;
   private static final int NO_ROOM = 3;
   private static final int LISTENED = 4;
   private static final String[] WITHOUT = new String[]{"not ready", "settings", "nobody", "no room", "listened"};
   private static final long[] cWithout = new long[WITHOUT.length];
   private static final TreeMap<String, int[]> REFUSED = new TreeMap<>();
   private static long cOther;
   private static long cFrames;
   private static long cOwned;
   private static long cShown;
   private static long cToday;
   private static int todayNow;
   private static long cRefused;
   private static long cRebuilds;
   private static long cLayouts;
   private static long cCaptures;
   private static long cPatched;
   private static long cDropped;
   private static long cLate;
   private static long cRaced;
   private static long cRacedAgain;
   private static int racedAgain;
   private static int looksSeen;
   private static int settingsSeen;
   private static int checkFrame;
   private static final Map<String, int[]> RACED = new TreeMap<>();
   private static final Map<String, int[]> LEFT = new TreeMap<>();
   private static long cLeft;
   private static long cChecked;
   private static long cDiffs;
   private static long cNanos;
   private static double cWorst;
   private static double cWorstPx;
   private static int logged;
   private static final int MODEL_FLAGS = 122;
   private static int boneNow;
   private static final float[] GA = new float[16];
   private static final double[] G = new double[6];
   private static int tintsSeen;
   private static final SceneRows ROWS = new SceneRows();
   private static int rowsOut;
   private static int rowInstance;
   private static final Random MOMENTS = new Random(7L);
   private static final Map<String, int[]> KINDS = new HashMap<>();
   private static final int LINES = 4;
   private static long turnBefore;
   private static final String[] KEY_NAMES = new String[]{"held", "boots", "leggings", "chestplate", "head", "held tag", "skin", "cape"};

   private TickScene() {
   }

   public static void pair(boolean on) {
      pairOn = on;
      if (TEST_NOTES && on && state == 2 && cApart > 0L) {
         state = 0;
      }
   }

   static void pairFrame(boolean image) {
      if (TEST_NOTES && image == (testPairs % 2 == 0)) {
         spoil = true;
      }

      if (TEST_NOTES && image) {
         AetherisClient.LOGGER
            .info("[tickscene] test: pair {}, wrong notes in the {}", testPairs, testPairs % 2 == 0 ? "image's frame" : "frame before the image's");
         testPairs++;
      }
   }

   static void row(boolean on) {
      rowOn = on;
   }

   static boolean paysIntegrated(int processors, boolean labelList) {
      return labelList && processors <= 2;
   }

   private static boolean usable(ArcEntity a) {
      if (state == 0) {
         if (!EntityCode.ready()) {
            return false;
         }

         String off = SceneClasses.missing();
         String why = !a.scene()
            ? "the renderer has no scene pass"
            : (
               off != null
                  ? "opt " + off + " is off"
                  : (
                     !CaptureFast.ON
                        ? "opt capfast is off"
                        : (
                           !SectionWalk.ON
                              ? "opt sectionskip is off"
                              : (
                                 !LightMemo.on()
                                    ? "opt lightmemo is off"
                                    : (
                                       RingDirect.ON || ParallelEntities.ON || EntitySort.ON
                                          ? "opt ringdirect, parallel or entitysort is on"
                                          : (
                                             EntityLimits.ANY
                                                ? "entity limits are set"
                                                : (
                                                   ForeignHooks.entityLoop
                                                      ? "another mod has code in the entity loop"
                                                      : (
                                                         CompatRecorder.deferAvailable()
                                                               && !paysIntegrated(Runtime.getRuntime().availableProcessors(), ArcFrame.labelList)
                                                               && !ASKED
                                                            ? "integrated GPU with more than two processors or without the list of name tags (-Daetheris.opt.tickscene=true turns it on)"
                                                            : (
                                                               !EntityCapture.AB && !OverlayDraw.CHECK && !HoloSkip.CHECK
                                                                  ? (!EntityCapture.glintOn ? "item glint is off" : null)
                                                                  : "another comparison runs"
                                                            )
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            );
         state = why == null ? 1 : 2;
         AetherisClient.LOGGER
            .info("[tickscene] {}", why == null ? "on: other players and armour stands are drawn from a scene kept between ticks" : "off: " + why);
      }

      return state == 1;
   }

   public static void tick() {
      ticked = true;
      SceneCosts.tickSeen = true;
      if (world != null && mc.f_26407825 != world) {
         clear();
         world = null;
      }
   }

   static C_34399650 waiting() {
      return !ticked && !dirtyAll ? world : null;
   }

   static void dirtyAll() {
      dirtyAll = true;
   }

   static void mark(C_42232651 e) {
      if (e != null) {
         TickScene.Slot s = ((SceneHolder)e).aetheris$sceneSlot();
         if (s != null && s.drawn && !s.dirty) {
            s.dirty = true;
            if (dirtyN == dirty.length) {
               dirty = Arrays.copyOf(dirty, dirtyN * 2);
            }

            dirty[dirtyN++] = s;
         }
      }
   }

   public static void layer(boolean held) {
      int at = EntityCapture.MAIN.stagedCount();
      if (held) {
         heldFrom = at;
      } else {
         wornFrom = at;
      }
   }

   public static void enter(C_93187338 c, float partialTicks, List<?> renderInfos, C_61390454 frustum) {
      if (SceneClasses.REPORT) {
         SceneClasses.report();
      }

      if (COUNT) {
         SceneCosts.loopStarts();
      }

      camera = c;
      partial = partialTicks;
      infos = renderInfos;
      grid = frustum;
      live = false;
      if (SceneTags.ON) {
         SceneTags.enter();
      }
   }

   static int begin(ArcEntity a) {
      live = false;
      todayNow = 0;
      stateSet = false;
      if (!rowOn || !pairOn) {
         return 0;
      } else if (camera == null || grid == null || !InstanceGroups.packet || EntityCapture.noVanilla || !usable(a)) {
         return without(0);
      } else if (!EntityCode.quiet()) {
         return without(4);
      } else {
         if (mc == null) {
            mc = Minecraft.m_20213497();
         }

         C_32232284 rm = mc.m_64046137();
         if (mc.f_26407825 != null && mc.f_28396371 != null && !rm.m_06540705() && NameTagBatch.isActive() && !EntityCapture.MAIN.blend) {
            long t0 = COUNT ? System.nanoTime() : 0L;
            if (mc.f_26407825 != world || ModelBake.generation() != generation || InstanceGroups.epoch != epoch) {
               clear();
               world = mc.f_26407825;
               generation = ModelBake.generation();
            }

            int set = AetherisCore.get().modules.worldChanges();
            if (set != settingsSeen) {
               settingsSeen = set;
               staleAll();
               dirtyAll = true;
            }

            checkFrame++;
            if (CHECK) {
               turnBefore = -1L;

               for (int i = 0; i < n; i++) {
                  looksThen(slots[i]);
               }
            }

            C_42232651 eyes = mc.m_67314413();
            int now = eyes == null ? 0 : eyes.m_27036738();
            if (now != viewer) {
               viewer = now;
               dirtyAll = true;
            }

            if (!ticked && !dirtyAll) {
               patch();
            } else {
               long before = cCaptures;
               rebuild(rm);
               if (cCaptures != before) {
                  InstanceGroups.beginFrame();
               }
            }

            movingLights();
            if (n == 0) {
               return without(2);
            } else {
               if (SceneTags.ON) {
                  SceneTags.update(rm, slots, n, partial);
               }

               int bytes = 1024
                  + SceneShadows.bytes()
                  + SceneTags.bytes()
                  + (sendLayout ? instanceN * 16 * 4 + (opaqueRows + blendedRows) * 8 * 4 : 0)
                  + Math.max(0, entityTo - entityFrom) * 32 * 4
                  + (sendCapes ? capeN * 12 * 4 : 0);
               if (bytes <= (a.instanceRoom() - 512) * 64 && (TEST_FULL <= 0 || Math.floorMod(checkFrame * -1640531527, 100) >= TEST_FULL)) {
                  view(rm);
                  live = true;
                  if (!APART && OverlayDraw.live) {
                     OverlayDraw.live = false;
                     pairsRest = true;
                  }

                  if (CHECK) {
                     WORDS.begin();
                  }

                  if (COUNT) {
                     cNanos = cNanos + (System.nanoTime() - t0);
                     cFrames++;
                     cOwned = cOwned + n;
                  }

                  return bytes + 256 + (a.instanceRoom() * 64 - bytes) / 17;
               } else {
                  return without(3);
               }
            }
         } else {
            return without(1);
         }
      }
   }

   private static int without(int reason) {
      if (COUNT) {
         cWithout[reason]++;
      }

      return 0;
   }

   static boolean live() {
      return live;
   }

   static void send(ArcEntity a) {
      boolean ok = true;
      if (sendLayout) {
         ok = (instanceN == 0 || a.sceneWrite(1, 0, instances, 0, instanceN * 16)) && a.sceneRows(rows, opaqueRows + blendedRows);
      }

      if (ok && entityTo > entityFrom) {
         ok = a.sceneWrite(0, entityFrom * 32, entities, entityFrom * 32, (entityTo - entityFrom) * 32);
      }

      if (ok && sendCapes && capeN > 0) {
         ok = a.sceneWrite(2, 0, capes, 0, capeN * 12);
      }

      ok = ok && SceneShadows.send(a) && SceneTags.send(a);
      if (ok) {
         sendLayout = false;
         entityFrom = Integer.MAX_VALUE;
         entityTo = 0;
         sendCapes = false;
         ok = a.sceneView(VIEW, ORDER.list(), ORDER.count());
      }

      if (ok) {
         ORDER.sent();
      }

      if (!ok) {
         state = 2;
         live = false;
         AetherisClient.LOGGER.warn("[tickscene] off: the renderer did not take the scene");
      }
   }

   static boolean sendAll(ArcEntity a, InstanceGroups.Group[] used, int groups) {
      if (live && !APART) {
         if (CHECK) {
            wordsChecked(used, groups);
         }

         if (spoil) {
            spoilt(used, groups);
         }

         if (glintKinds != 0) {
            glintMatrices(a, 4);
         }

         if (a.sceneDrawWith(opaqueRows + blendedRows, used, groups)) {
            cLists++;
            return true;
         } else {
            apart();
            return false;
         }
      } else {
         return false;
      }
   }

   private static void apart() {
      cApart++;
      off("the order of the entities in one frame is not known");
   }

   private static void off(String why) {
      if (state != 2) {
         state = 2;
         AetherisClient.LOGGER.warn("[tickscene] off: {}", why);
      }
   }

   static void refusedList() {
      cApart++;
      off("the renderer refused a part of it");
   }

   private static void spoilt(InstanceGroups.Group[] used, int groups) {
      spoil = false;
      if (groups > 0) {
         used[0].close();
         used[0].placed = used[0].count + 1;
      }

      AetherisClient.LOGGER
         .info("[tickscene] test: {}", groups > 0 ? "the notes of one group of " + groups + " are spoilt" : "no record of today's path to spoil");
   }

   private static void wordsChecked(InstanceGroups.Group[] used, int groups) {
      String wrong = WORDS.compare(used, groups);
      if (wrong != null) {
         cDiffs++;
         if (cWordsWrong++ < 8L) {
            AetherisClient.LOGGER.warn("[tickscene] check: the order of today's records: {}", wrong);
         }
      }
   }

   static String lists() {
      return cLists
         + " frames as one list, "
         + cApart
         + " in an order not known"
         + (CHECK ? ", " + cWordsWrong + " with wrong notes" : "")
         + (APART ? " (drawn apart, as asked for)" : "");
   }

   static void sendOpaque(ArcEntity a) {
      if (live && opaqueRows > 0) {
         a.sceneDraw(0, opaqueRows);
      }
   }

   static void sendBlended(ArcEntity a) {
      if (live && blendedRows > 0) {
         if (glintKinds != 0) {
            glintMatrices(a, 0);
         }

         a.sceneDraw(opaqueRows, blendedRows);
      }
   }

   static void leave() {
      leftBehind();
      live = false;
      if (pairsRest) {
         pairsRest = false;
         OverlayDraw.live = true;
      }

      camera = null;
      infos = null;
      grid = null;
   }

   public static boolean owns(C_42232651 e) {
      if (!live) {
         return false;
      } else {
         TickScene.Slot s = ((SceneHolder)e).aetheris$sceneSlot();
         return s != null && s.drawn;
      }
   }

   private static void stray() {
      state = 2;
      live = false;
      AetherisClient.LOGGER.warn("[tickscene] off: the entity loop does not ask the scene (another mod changed it)");
   }

   static void beforeToday(C_42232651 e) {
      if (live) {
         if (owns(e)) {
            stray();
         }

         if (CHECK) {
            WORDS.entity(InstanceGroups.used, InstanceGroups.usedCount, InstanceGroups.at);
         }

         flagsLeftBehind();
         if (LEFT_BEHIND.some()) {
            long[] today = CHECK ? HoloSkip.Snap.take() : null;
            LEFT_BEHIND.beforeToday(GL);
            if (CHECK) {
               inAll("before " + e.getClass().getSimpleName() + " of today's path, the scene", today);
            }
         }

         if (COUNT) {
            countToday(e);
         }
      }
   }

   private static void countToday(C_42232651 e) {
      todayNow++;
      cToday++;
      if (((SceneHolder)e).aetheris$sceneSlot() == null) {
         cOther++;
      }
   }

   public static int today() {
      return todayNow;
   }

   public static int origin() {
      return number;
   }

   public static boolean between(C_32232284 rm, C_42232651 e, C_93187338 c, double camX, double camY, double camZ) {
      TickScene.Slot s = ((SceneHolder)e).aetheris$sceneSlot();
      C_53593123<C_42232651> render = (C_53593123<C_42232651>)s.rig.render;
      boolean player = s.player != null;
      if (s.s.n != 0) {
         InstanceGroups.at = s.index + 1;
      }

      if (!ClientLimits.tooFar(e, camX, camY, camZ) && (player ? playerInView(render, e, c, camX, camY, camZ) : standInView(render, e, c, camX, camY, camZ))) {
         float t = partial;
         boolean bodyShown = !EntityCuller.active || !((CullFlag)e).aetheris$isOccluded();
         if (!stateSet) {
            if (CHECK) {
               firstChecked(s, t, bodyShown);
            } else {
               firstShown();
            }
         }

         double x = e.f_09368719 + (e.f_78826675 - e.f_09368719) * t - rm.f_38088493;
         double y = e.f_93723721 + (e.f_31030949 - e.f_93723721) * t - rm.f_85335818;
         double z = e.f_84066837 + (e.f_97691941 - e.f_84066837) * t - rm.f_51446732;
         int light = entities[s.index * 32 + 7];
         C_16155876.m_37892106(C_16155876.f_37399854, light % 65536, light / 65536);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         boolean sneaks = player && e.m_40164672();
         double bodyY = sneaks ? y - 0.125 : y;
         if (CHECK) {
            if (!viewIsNow(rm, t)) {
               cDiffs++;
               difference(s, "the scene is drawn from another camera position");
            }

            LEFT_BEHIND.begins(GL);
            read(BEFORE);
            check(s, x, y, z, t, light);
            if (bodyShown) {
               SceneRounds.compared(e);
               inTurn(s);
            } else {
               BEFORE.set(GL);
            }
         }

         if (bodyShown) {
            leaves(s);
         } else {
            LEFT_BEHIND.hidden();
         }

         if (e.m_40164672()) {
            leftBehind();
         }

         if (CHECK && SceneTags.ON) {
            SceneTagCheck.entity(rm, s, x, bodyY, z);
         }

         if (!SceneTags.ON || !SceneTags.met(s)) {
            label(render, e, player, x, bodyY, z);
         }

         if (bodyShown && ((RenderArcEntityInvoker)render).aetheris$arcShadowSize() > 0.0F) {
            if (CHECK && SceneShadows.on()) {
               shadowChecked(s, t);
            }

            if (!SceneShadows.on() || !SceneShadows.shown(s, rm, light)) {
               ArcEntityBridge.sceneShadow(render, e, x, y, z, e.f_80130373, t);
            }
         }

         if (COUNT) {
            cShown++;
         }

         return true;
      } else {
         return false;
      }
   }

   private static void leftBehind() {
      flagsLeftBehind();
      stateLeftBehind();
   }

   private static void flagsLeftBehind() {
      if (lastWide != null) {
         setFlags(lastWide, entities[lastWide.index * 32 + 3]);
         lastWide = null;
      }

      if (lastSlim != null) {
         setFlags(lastSlim, entities[lastSlim.index * 32 + 3]);
         lastSlim = null;
      }
   }

   private static void stateLeftBehind() {
      if (LEFT_BEHIND.some()) {
         long[] today = CHECK ? HoloSkip.Snap.take() : null;
         LEFT_BEHIND.write(GL);
         if (CHECK) {
            inAll("the entities so far", today);
         }
      }
   }

   private static void read(LeftState s) {
      EntityCapture c = EntityCapture.MAIN;
      s.factors = c.blendSrc << 16 | c.blendDst;
      s.alpha = c.blendAlpha;
      s.glAlpha = CompatGl.blendAlpha();
      s.red = CompatGl.color(0);
      s.green = CompatGl.color(1);
      s.blue = CompatGl.color(2);
      s.opacity = CompatGl.color(3);
   }

   private static void leaves(TickScene.Slot s) {
      if (s.player != null) {
         if (s.rig.slim) {
            lastSlim = s;
         } else {
            lastWide = s;
         }
      }

      LEFT_BEHIND.shown(s.s.left, GL);
   }

   private static C_82280655 model(TickScene.Slot s) {
      return (C_82280655)((C_71252617)s.rig.render).m_90068197();
   }

   private static int flags(TickScene.Slot s) {
      C_82280655 m = model(s);
      return (m.f_12948580 ? 2 : 0)
         | (m.f_60604394 ? 8 : 0)
         | (m.f_73607057 ? 16 : 0)
         | (m.f_91462512 != 1 && m.f_91462512 != 3 ? 0 : 32)
         | (m.f_91462512 == 3 ? 64 : 0);
   }

   private static void setFlags(TickScene.Slot s, int f) {
      C_82280655 m = model(s);
      m.f_12948580 = (f & 2) != 0;
      m.f_60604394 = (f & 8) != 0;
      m.f_73607057 = (f & 16) != 0;
      m.f_91462512 = (f & 64) != 0 ? 3 : ((f & 32) != 0 ? 1 : 0);
   }

   private static void firstShown() {
      stateSet = true;
      HoloSkip.endState();
   }

   private static void firstChecked(TickScene.Slot s, float t, boolean body) {
      if (!SceneProof.done && !SceneProof.state()) {
         cDiffs++;
      }

      if (body) {
         int before = s.player != null ? flags(s) : 0;
         read(FOUND);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         run(s, 0.0, 0.0, 0.0, t);
         Arrays.fill(SNAP.groups, 0, SNAP.count, null);
         if (s.player != null) {
            setFlags(s, before);
         }
      }

      long[] today = HoloSkip.Snap.take();
      if (body) {
         FOUND.set(GL);
      }

      firstShown();
      if (body) {
         AFTER.copy(FOUND);
         AFTER.body(s.s.left);
         AFTER.set(GL);
      }

      inAll("the first entity", today);
      if (body) {
         FOUND.set(GL);
      }
   }

   private static void inAll(String who, long[] today) {
      Set<String> other = HoloSkip.Snap.differing(today, HoloSkip.Snap.take());
      if (!other.isEmpty()) {
         cLeft = cLeft + other.size();
         if (!SceneLooks.settled(looksSeen)) {
            cRaced++;
         } else {
            cDiffs++;
            int n = ++KINDS.computeIfAbsent(who + other, k -> new int[1])[0];
            if (n <= 4 || (n & n - 1) == 0) {
               AetherisClient.LOGGER
                  .warn(
                     "[tickscene] check: {} leave(s) another state: {}; colour {} {} {} {} (number {} of its kind)",
                     who,
                     other,
                     CompatGl.color(0),
                     CompatGl.color(1),
                     CompatGl.color(2),
                     CompatGl.color(3),
                     n
                  );
            }
         }
      }
   }

   private static boolean playerInView(C_53593123<C_42232651> render, C_42232651 e, C_93187338 c, double x, double y, double z) {
      return render.m_89292465(e, c, x, y, z);
   }

   private static boolean standInView(C_53593123<C_42232651> render, C_42232651 e, C_93187338 c, double x, double y, double z) {
      return render.m_89292465(e, c, x, y, z);
   }

   private static void shadowChecked(TickScene.Slot s, float t) {
      String what = SceneShadows.compare(world, s, t);
      if (what == null) {
         what = SceneShadows.compare(world, s, 1.0F - t);
      }

      if (what != null) {
         cDiffs++;
         difference(s, what);
      }
   }

   static float partial() {
      return partial;
   }

   static int lightOf(int index) {
      return entities[index * 32 + 7];
   }

   private static void label(C_53593123<C_42232651> render, C_42232651 e, boolean player, double x, double y, double z) {
      if (player) {
         playerLabel(render, e, x, y, z);
      } else {
         standLabel(render, e, x, y, z);
      }
   }

   static int sectionOf(TickScene.Slot s) {
      return entities[s.index * 32 + 31];
   }

   private static void playerLabel(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z) {
      ((RenderHoloSkipInvoker)render).aetheris$holoName(e, x, y, z);
   }

   private static void standLabel(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z) {
      ((RenderHoloSkipInvoker)render).aetheris$holoName(e, x, y, z);
   }

   private static void view(C_32232284 rm) {
      int[] v = VIEW;
      v[0] = bits(rm.f_38088493 - ox);
      v[1] = bits(rm.f_85335818 - oy);
      v[2] = bits(rm.f_51446732 - oz);
      v[3] = bits(partial);
      float[][] planes = camera instanceof C_60973827 ? ((FrustumSceneAccessor)camera).aetheris$sceneClipping().f_03140324 : null;

      for (int i = 0; i < 6; i++) {
         for (int k = 0; k < 4; k++) {
            v[4 + i * 4 + k] = bits(planes != null ? planes[i][k] : (k == 3 ? 1.0F : 0.0F));
         }
      }

      int stamp = SectionWalk.visit(infos);
      if (stamp != sectionStamp) {
         sectionStamp = stamp;
         sectionBits(stamp);
      }

      if (WideWalk.holds(infos)) {
         inView();
      }
   }

   private static void inView() {
      for (int i = 0; i < sections; i++) {
         int at = SEC_LISTED[i];
         if (at >= 0 && !WideWalk.inView(SEC_X[i] << 4, SEC_Y[i] << 4, SEC_Z[i] << 4)) {
            at = -1;
         }

         if (at != SEC_AT[i]) {
            SEC_AT[i] = at;
            VIEW[28 + (i >> 5)] = VIEW[28 + (i >> 5)] ^ 1 << (i & 31);
         }
      }
   }

   private static boolean viewIsNow(C_32232284 rm, float t) {
      return VIEW[0] == bits(rm.f_38088493 - ox) && VIEW[1] == bits(rm.f_85335818 - oy) && VIEW[2] == bits(rm.f_51446732 - oz) && VIEW[3] == bits(t);
   }

   static String describeView() {
      C_32232284 rm = mc.m_64046137();
      C_42232651 v = mc.m_67314413();
      StringBuilder b = new StringBuilder(
         String.format(
            Locale.ROOT,
            "on %s, sent camera %.4f %.4f %.4f at %.5f, origin %.0f %.0f %.0f, tick waits %s, pending %d-%d; viewer %.4f %.4f %.4f, last tick %.4f, before %.4f, now %.4f",
            pairOn,
            Float.intBitsToFloat(VIEW[0]) + ox,
            Float.intBitsToFloat(VIEW[1]) + oy,
            Float.intBitsToFloat(VIEW[2]) + oz,
            Float.intBitsToFloat(VIEW[3]),
            ox,
            oy,
            oz,
            ticked,
            entityFrom,
            entityTo,
            rm.f_38088493,
            rm.f_85335818,
            rm.f_51446732,
            v.f_09368719,
            v.f_59999765,
            v.f_78826675
         )
      );

      for (int i = 0; i < n; i++) {
         if (slots[i].player == null && slots[i].drawn) {
            C_42232651 e = slots[i].e;
            b.append(
               String.format(
                  Locale.ROOT,
                  "; stand %d sent %.4f %.4f %.4f, is %.4f %.4f %.4f",
                  i,
                  Float.intBitsToFloat(entities[i * 32]) + ox,
                  Float.intBitsToFloat(entities[i * 32 + 1]) + oy,
                  Float.intBitsToFloat(entities[i * 32 + 2]) + oz,
                  e.f_09368719,
                  e.f_93723721,
                  e.f_84066837
               )
            );
            break;
         }
      }

      return b.append("; ").append(SceneEcho.text()).toString();
   }

   private static void sectionBits(int stamp) {
      Arrays.fill(VIEW, 28, 60, 0);
      ViewFrustumWalkAccessor f = (ViewFrustumWalkAccessor)grid;
      C_68333747[] chunks = grid.f_18242127;
      int cx = f.aetheris$countX();
      int cy = f.aetheris$countY();
      int cz = f.aetheris$countZ();

      for (int i = 0; i < sections; i++) {
         int at = listed(i, stamp, chunks, cx, cy, cz);
         SEC_AT[i] = at;
         SEC_LISTED[i] = at;
         if (at >= 0) {
            VIEW[28 + (i >> 5)] = VIEW[28 + (i >> 5)] | 1 << (i & 31);
         }
      }

      ORDER.look(SEC_AT, sections);
   }

   private static int listed(int i, int stamp, C_68333747[] chunks, int cx, int cy, int cz) {
      int sx = SEC_X[i];
      int sy = SEC_Y[i];
      int sz = SEC_Z[i];
      if (sy >= cy) {
         return -1;
      } else {
         C_68333747 rc = chunks[(Math.floorMod(sz, cz) * cy + sy) * cx + Math.floorMod(sx, cx)];
         if (rc != null && ((WalkStamp)rc).aetheris$walkStamp() == stamp) {
            C_32594356 p = rc.m_08421318();
            return p.m_32364273() >> 4 == sx && p.m_62825721() >> 4 == sy && p.m_23514936() >> 4 == sz ? ((WalkStamp)rc).aetheris$walkIndex() : -1;
         } else {
            return -1;
         }
      }
   }

   private static void worldLeft() {
      if (ON) {
         clear();
      }

      world = null;
      camera = null;
      infos = null;
      grid = null;
      lastWide = null;
      lastSlim = null;
   }

   private static void clear() {
      for (int i = 0; i < n; i++) {
         TickScene.Slot s = slots[i];
         s.index = -1;
         s.drawn = false;
         ((SceneHolder)s.e).aetheris$setSceneSlot(null);
      }

      Arrays.fill(slots, null);
      Arrays.fill(next, null);
      Arrays.fill(dirty, null);
      Arrays.fill(textureOf, null);
      n = 0;
      nextN = 0;
      dirtyN = 0;
      watchedN = 0;
      dirtyAll = true;
      epoch = InstanceGroups.epoch;
      ORDER.forget();
      SceneShadows.clear();
      if (SceneTags.ON) {
         SceneTags.forget();
      }
   }

   private static void rebuild(C_32232284 rm) {
      ticked = false;
      dirtyAll = false;
      unmarkAll();
      looksSeen = SceneLooks.done();
      lightEpoch = LightMemo.epoch;
      number++;
      cRebuilds++;
      nextN = 0;
      changed = false;
      newN = 0;
      remadeN = 0;
      ox = Math.floor(rm.f_38088493);
      oy = Math.floor(rm.f_85335818);
      oz = Math.floor(rm.f_51446732);
      sections = 0;
      sectionStamp = -1;
      ORDER.renumber();
      Arrays.fill(SEC_TABLE, (short)0);
      textures();
      SceneRig.renew();
      int tints = tints();
      if (tints != tintsSeen) {
         tintsSeen = tints;
         staleAll();
      }

      long t0 = COUNT ? System.nanoTime() : 0L;
      verify();
      Iterator<Object> it = SectionWalk.allEntitySections(infos, world, grid);

      while (it.hasNext()) {
         section(((RenderInfoWalkAccessor)it.next()).aetheris$walkChunk().m_08421318(), rm);
      }

      for (int i = 0; i < n; i++) {
         keep(slots[i], rm);
      }

      if (COUNT) {
         t0 = SceneCosts.lap(0, t0);
      }

      if (changed || nextN != n || reordered()) {
         if (COUNT) {
            SceneCosts.laidOut(newN, remadeN, nextN < n + newN);
         }

         layout();
      }

      if (COUNT) {
         t0 = SceneCosts.lap(2, t0);
      }

      for (int i = 0; i < n; i++) {
         show(slots[i]);
      }

      if (COUNT) {
         t0 = SceneCosts.lap(3, t0);
      }

      if (SceneShadows.on()) {
         SceneShadows.update(world, rm, slots, n);
      }

      if (COUNT) {
         SceneCosts.lap(4, t0);
      }

      entityFrom = 0;
      entityTo = n;
      sendCapes = capeN > 0;
      SceneTags.changedAll();
   }

   private static void unmarkAll() {
      for (int i = 0; i < dirtyN; i++) {
         dirty[i].dirty = false;
         dirty[i] = null;
      }

      dirtyN = 0;
   }

   private static void section(C_32594356 p, C_32232284 rm) {
      for (C_42232651 e : world.m_41814513(p).m_47288479()[p.m_62825721() >> 4]) {
         meet(e, rm);
      }
   }

   private static void meet(C_42232651 e, C_32232284 rm) {
      TickScene.Slot s = slot(e);
      if (s != null) {
         s.met = number;
         consider(s, rm);
      }
   }

   private static void keep(TickScene.Slot s, C_32232284 rm) {
      if (stays(s)) {
         section(s.e.f_04365121, s.e.f_41825647, s.e.f_49167582, rm);
      }
   }

   private static boolean stays(TickScene.Slot s) {
      return s.seen != number && number - s.met < 20 && s.e.f_68256007 && !s.e.f_42219270 && s.e.f_94306729 == world;
   }

   private static void section(int x, int y, int z, C_32232284 rm) {
      if (y >= 0 && y <= 15) {
         for (C_42232651 e : world.m_27928573(x, z).m_47288479()[y]) {
            stay(e, rm);
         }
      }
   }

   private static void stay(C_42232651 e, C_32232284 rm) {
      TickScene.Slot s = ((SceneHolder)e).aetheris$sceneSlot();
      if (s != null && s.index >= 0 && stays(s)) {
         consider(s, rm);
      }
   }

   private static boolean reordered() {
      for (int i = 0; i < nextN; i++) {
         if (next[i] != slots[i]) {
            return true;
         }
      }

      return false;
   }

   private static void show(TickScene.Slot s) {
      s.drawn = true;
      write(s);
   }

   private static TickScene.Slot slot(C_42232651 e) {
      TickScene.Slot s = ((SceneHolder)e).aetheris$sceneSlot();
      return s != null ? s : newSlot(e);
   }

   private static TickScene.Slot newSlot(C_42232651 e) {
      Class<?> c = e.getClass();
      if (!SceneClasses.draws(c)) {
         return null;
      } else {
         TickScene.Slot s = new TickScene.Slot((C_74425583)e);
         ((SceneHolder)e).aetheris$setSceneSlot(s);
         return s;
      }
   }

   private static void consider(TickScene.Slot s, C_32232284 rm) {
      s.seen = number;
      if (!EntityCuller.active || !((CullFlag)s.e).aetheris$isOccluded()) {
         if (s.e.f_41909716 == 0) {
            s.e.f_09368719 = s.e.f_78826675;
            s.e.f_93723721 = s.e.f_31030949;
            s.e.f_84066837 = s.e.f_97691941;
         }

         if (!update(s, rm)) {
            refused(s.why == null ? "capture" : s.why);
         } else if (section(s.e) < 0) {
            s.stale = true;
            refused("sections");
         } else {
            if (nextN == next.length) {
               next = Arrays.copyOf(next, nextN * 2);
            }

            next[nextN++] = s;
         }
      }
   }

   private static void refused(String why) {
      cRefused++;
      if (COUNT) {
         REFUSED.computeIfAbsent(why, k -> new int[1])[0]++;
      }
   }

   private static boolean update(TickScene.Slot s, C_32232284 rm) {
      s.why = refusal(s);
      if (s.why != null) {
         return false;
      } else {
         C_53593123<?> render = rm.m_12262986(s.e);
         if (s.rig == null || s.rig.render != render || s.rig.old) {
            s.rig = SceneRig.of(render);
            s.stale = true;
         }

         if (s.rig.ok && !((RendererLivingEntityHoloSkipAccessor)render).aetheris$holoOutlines()) {
            key(s);
            if (s.stale || !sameKey(s) || (s.s == null || s.s.head) && number >= s.retry) {
               s.why = items();
               return s.why != null ? false : recapture(s);
            } else {
               return s.s != null;
            }
         } else {
            s.why = "renderer";
            return false;
         }
      }
   }

   private static boolean recapture(TickScene.Slot s) {
      if (COUNT) {
         SceneCosts.captured(reason(s));
      }

      s.stale = false;
      s.bits = kBits;
      s.damage = kDamage;
      s.plateYaw = kYaw;
      System.arraycopy(K, 0, s.key, 0, 14);
      TickScene.Structure q = capture(s, partial);
      if (q != null) {
         q.head = head(s.e, 0) || head(s.e, 4);
         if (s.index < 0) {
            changed = true;
            newN++;
         } else if (!q.same(s.s)) {
            changed = true;
            remadeN++;
         }
      }

      s.retry = number + (q != null ? 8 + (s.e.m_27036738() & 3) : 20);
      s.s = q;
      return q != null;
   }

   private static String reason(TickScene.Slot s) {
      if (s.s == null) {
         return s.retry == 0 ? "new" : "again after a refusal";
      } else if (s.stale) {
         return "marked";
      } else if (kBits != s.bits) {
         return "bits " + Integer.toHexString(kBits ^ s.bits);
      } else if (kDamage != s.damage) {
         return "item damage";
      } else if (kYaw != s.plateYaw) {
         return "base plate";
      } else {
         for (int i = 0; i < 14; i++) {
            if (K[i] != s.key[i]) {
               return i < 5 && C_88708284.m_43197284((C_88708284)K[i], (C_88708284)s.key[i]) ? "an equal item" : "key " + i;
            }
         }

         return "a player's head";
      }
   }

   private static boolean head(C_74425583 e, int slot) {
      C_88708284 stack = e.m_92665564(slot);
      return stack != null && stack.m_23235460() == C_97448347.f_53685217 && stack.m_30227787() == 3;
   }

   private static String refusal(TickScene.Slot s) {
      C_74425583 e = s.e;
      if (e == mc.m_67314413() || e == mc.f_28396371) {
         return "camera";
      } else if (e.m_52552341()) {
         return "burning";
      } else if (e.m_43812093() > 0) {
         return "arrows";
      } else if (e.m_69151229() && !hiddenFromUs(s)) {
         return "translucent";
      } else if (e.f_03824457 instanceof C_74425583 || e.f_31600557 == mc.f_28396371) {
         return "riding";
      } else if (s.player != null && playerOut(s.player)) {
         return "spectator or sleeping";
      } else if (InventoryPose.active(e)) {
         return "preview";
      } else if (!nameless(e.m_92665564(4)) && !nameless(e.m_92665564(0))) {
         return e.f_31030949 >= 0.0 && e.f_31030949 < 256.0 && !world.m_09893682(new C_32594356(e)) ? "not loaded" : null;
      } else {
         return "a head's owner is looked up";
      }
   }

   private static boolean nameless(C_88708284 stack) {
      return stack != null && stack.m_23235460() == C_97448347.f_53685217 && stack.m_85981349() && !stack.m_26390291().m_47517355("SkullOwner").isEmpty();
   }

   private static boolean playerOut(C_40996800 p) {
      return p.m_13836848() || p.m_18110524();
   }

   private static boolean hiddenFromUs(TickScene.Slot s) {
      return s.player != null ? s.player.m_92789396(mc.f_28396371) : ((C_32974152)s.e).m_92789396(mc.f_28396371);
   }

   private static void key(TickScene.Slot s) {
      C_74425583 e = s.e;
      Arrays.fill(K, null);
      kYaw = 0.0F;
      kDamage = 0;
      kBits = (e.m_69151229() ? 1 : 0)
         | (e.m_40164672() ? 2 : 0)
         | (e.m_38054694() ? 8 : 0)
         | (e.f_51635995 <= 0 && e.f_74213954 <= 0 ? 0 : 16)
         | (e.f_74213954 > 0 ? 32 : 0)
         | (e.m_82885919().m_26990188(10) & 255) << 16;
      if (s.player != null) {
         playerKey((C_23527099)s.player);
      } else {
         standKey((C_32974152)e);
      }
   }

   private static String items() {
      for (int i = 0; i < 5; i++) {
         if (K[i] != null && !SceneClasses.vanilla(((C_88708284)K[i]).m_23235460())) {
            return "another mod's item";
         }
      }

      return null;
   }

   private static void stackKey(int slot, C_88708284 stack) {
      if (stack != null) {
         K[slot] = stack;
         kDamage = kDamage * 31 + stack.m_30227787() + 1;
         if (slot == 0) {
            K[5] = stack.m_26390291();
         }
      }
   }

   private static void playerKey(C_23527099 p) {
      for (int i = 0; i < 5; i++) {
         stackKey(i, p.m_92665564(i));
      }

      K[6] = p.m_68930603();
      K[7] = p.m_73214921();
      K[8] = Skins3D.worn(p);
      int b = kBits | (p.m_44255174() ? 4 : 0) | (p.f_99754174 != null ? 512 : 0) | (p.m_51730379() ? 1024 : 0);
      kBits = p.m_91163182() > 0 ? b | useBits(p) : b;
   }

   private static int useBits(C_23527099 p) {
      C_88708284 held = (C_88708284)K[0];
      if (held != null && held.m_23235460() instanceof C_76154632) {
         int pulled = held.m_56605398() - p.m_91163182();
         return 64 | (pulled >= 18 ? 3 : (pulled > 13 ? 2 : (pulled > 0 ? 1 : 0))) << 7;
      } else {
         return 64;
      }
   }

   private static void standKey(C_32974152 a) {
      for (int i = 0; i < 5; i++) {
         stackKey(i, a.m_92665564(i));
      }

      K[6] = a.m_85295664();
      K[7] = a.m_91618411();
      K[8] = a.m_54867457();
      K[9] = a.m_92226634();
      K[10] = a.m_94791234();
      K[11] = a.m_69400882();
      if (a.m_44255174()) {
         kBits |= 4;
      }

      if ((kBits & 1) == 0 && !a.m_09073570()) {
         kYaw = a.f_80130373;
      }
   }

   private static boolean sameKey(TickScene.Slot s) {
      if (kBits == s.bits && kDamage == s.damage && kYaw == s.plateYaw) {
         Object[] a = s.key;
         Object[] b = K;

         for (int i = 0; i < 14; i++) {
            if (a[i] != b[i]) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void verify() {
      if (n != 0) {
         if (++verifyAt >= n) {
            verifyAt = 0;
         }

         TickScene.Slot s = slots[verifyAt];
         if (!s.stale && s.drawn && refusal(s) == null) {
            key(s);
            if (sameKey(s)) {
               if (COUNT) {
                  SceneCosts.captured("verify");
               }

               TickScene.Structure w = capture(s, partial);
               if (w == null || !w.same(s.s)) {
                  s.stale = true;
                  cLate++;
                  if (logged < 16) {
                     logged++;
                     AetherisClient.LOGGER
                        .warn(
                           "[tickscene] {} changed without a sign ({})",
                           s.e.getClass().getSimpleName(),
                           w == null ? s.why : w.n + " instances, " + s.s.n + " before"
                        );
                  }
               }
            }
         }
      }
   }

   private static boolean run(TickScene.Slot s, double x, double y, double z, float t) {
      EntityCapture c = EntityCapture.MAIN;
      boolean overlays = OverlayDraw.live;
      OverlayDraw.live = false;
      EntityCapture.noVanilla = true;
      capturing = true;
      heldFrom = Integer.MAX_VALUE;
      wornFrom = Integer.MAX_VALUE;

      boolean var10;
      try {
         var10 = c.runApart((C_53593123<C_42232651>)s.rig.render, s.e, x, y, z, t, SNAP);
      } finally {
         capturing = false;
         EntityCapture.noVanilla = false;
         OverlayDraw.live = overlays;
      }

      return var10;
   }

   private static TickScene.Structure capture(TickScene.Slot s, float t) {
      cCaptures++;
      if (!COUNT) {
         return captured(s, t);
      } else {
         long t0 = System.nanoTime();
         TickScene.Structure q = captured(s, t);
         SceneCosts.lap(1, t0);
         return q;
      }
   }

   private static TickScene.Structure captured(TickScene.Slot s, float t) {
      int before = s.player != null ? flags(s) : 0;
      EntityCapture c = EntityCapture.MAIN;
      float ls = c.lightS;
      float lt = c.lightT;
      c.lightS = 11.0F;
      c.lightT = 13.0F;
      TickScene.Structure q = new TickScene.Structure();
      read(FOUND);
      C_37925375.m_46595713();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      LeftState.record();

      boolean ok;
      try {
         ok = run(s, 0.0, 0.0, 0.0, t);
      } finally {
         c.lightS = ls;
         c.lightT = lt;
         q.left.recorded(CompatGl.color(0), CompatGl.color(1), CompatGl.color(2), CompatGl.color(3));
         FOUND.set(GL);
      }

      if (ok) {
         s.why = structure(s, q, t);
      } else {
         s.why = c.abortReason;
      }

      if (s.player != null) {
         setFlags(s, before);
      }

      Arrays.fill(SNAP.groups, 0, SNAP.count, null);
      return s.why == null ? q : null;
   }

   private static String structure(TickScene.Slot s, TickScene.Structure q, float t) {
      int count = SNAP.count;
      if (count > 256) {
         return "too many parts";
      } else {
         q.n = count;
         q.model = new int[count];
         q.texture = new int[count];
         q.flags = new int[count];
         q.w = new int[count * 16];
         q.pose = pose(s);
         record(s, q.pose, 0, REC, 0);
         cape(s.e, CREC, 0);
         double dy = s.player != null && s.e.m_40164672() ? -0.125 : 0.0;
         boneNow = -1;

         for (int i = 0; i < count; i++) {
            String why = part(s, q, i, dy, t);
            if (why != null) {
               return why;
            }
         }

         return null;
      }
   }

   private static String part(TickScene.Slot s, TickScene.Structure q, int i, double dy, float t) {
      int[] r = SNAP.records;
      InstanceGroups.Group g = SNAP.groups[i];
      int at = i * 16;
      int kind = -1;
      if ((g.flags & 8) != 0) {
         kind = glintKind(g.flags, r[at + 13], s, t);
         if (kind < 0) {
            return "an unknown glint";
         }
      }

      int b = 0;
      boolean body = false;
      if (s.rig.player) {
         b = s.rig.bone(g.model, Skins3D.worn((C_23527099)s.player));
         body = b >= 0;
         if (!body) {
            if (b == -2 || i < heldFrom) {
               return "a part the scene does not know";
            }

            b = i >= wornFrom ? 11 : (s.rig.slim ? 10 : 9);
         }

         q.cape |= b == 12;
      }

      for (int k = 0; k < 12; k++) {
         M[k] = Float.intBitsToFloat(r[at + k]);
      }

      M[7] = M[7] - dy;
      if (b != boneNow) {
         ScenePose.matrix(REC, 0, CREC, 0, b, t, B);
         boneNow = b;
      }

      if (!ScenePose.relative(B, M, L)) {
         return "flat matrix";
      } else if (body && !unit(s, b)) {
         return "pose";
      } else {
         q.model[i] = g.model;
         q.texture[i] = g.texture;
         q.flags[i] = kind < 0 ? g.flags : g.flags & -49 | kind << 4;

         for (int k = 0; k < 12; k++) {
            q.w[at + k] = bits(L[k]);
         }

         q.w[at + 12] = r[at + 12];
         q.w[at + 13] = b << 16 | i << 24;
         int flags = r[at + 15] & 3;
         if ((flags & 1) != 0) {
            q.overlay = r[at + 13];
         }

         if (kind >= 2) {
            flags |= 8;
         }

         if (r[at + 14] != 851979) {
            flags |= 4;
            q.w[at + 14] = r[at + 14];
         }

         q.w[at + 15] = flags;
         return null;
      }
   }

   private static int glintKind(int flags, int s, TickScene.Slot slot, float t) {
      EntityCapture.glintMatrix(flags >> 4 & 3, Float.intBitsToFloat(s), G);
      double scale = Math.sqrt(G[0] * G[0] + G[2] * G[2]);
      double turn = Math.toDegrees(Math.atan2(G[2], G[0]));
      int k;
      if (Math.abs(scale - 8.0) < 0.001) {
         k = Math.abs(turn + 50.0) < 0.01 ? 0 : (Math.abs(turn - 10.0) < 0.01 ? 1 : -1);
      } else if (Math.abs(scale - 0.33333334) < 1.0E-4) {
         k = Math.abs(turn - 30.0) < 0.01 ? 2 : (Math.abs(turn + 30.0) < 0.01 ? 3 : -1);
      } else {
         k = -1;
      }

      if (k < 0) {
         return -1;
      } else {
         if (k < 2) {
            double off = G[4] - itemScroll(k, Features.CUSTOM_GLINT.clock());
            if (Math.abs(off - Math.rint(off)) > 0.05 || Math.abs(G[5]) > 1.0E-6) {
               return -1;
            }
         } else {
            double y = (slot.e.f_41909716 + t) * armourStep(k);
            if (Math.abs(G[4] - G[1] * y) + Math.abs(G[5] - G[3] * y) > 1.0E-4 * Math.max(1.0, Math.abs(y))) {
               return -1;
            }
         }

         for (int i = 0; i < 4; i++) {
            GA[k * 4 + i] = (float)G[i];
         }

         return k;
      }
   }

   private static float itemScroll(int k, long clock) {
      return k == 0 ? (float)(clock % 3000L) / 3000.0F / 8.0F * 8.0F : -((float)(clock % 4873L) / 4873.0F / 8.0F) * 8.0F;
   }

   private static float armourStep(int k) {
      return Features.CUSTOM_GLINT.armorScroll((0.001F + (k - 2) * 0.003F) * 20.0F);
   }

   private static void glintMatrices(ArcEntity a, int from) {
      long clock = (glintKinds & 3) != 0 ? Features.CUSTOM_GLINT.clock() : 0L;

      for (int k = 0; k < 4; k++) {
         if ((glintKinds & 1 << k) != 0) {
            int o = k * 4;
            float w0 = k < 2 ? itemScroll(k, clock) : GA[o + 1] * armourStep(k);
            float w1 = k < 2 ? 0.0F : GA[o + 3] * armourStep(k);
            a.entityTexmat(from + k, GA[o], GA[o + 1], GA[o + 2], GA[o + 3], w0, w1);
         }
      }
   }

   private static int tints() {
      CustomGlint g = Features.CUSTOM_GLINT;
      int h = g.itemColor(-8372020);
      h = h * 31 + bits(g.armorChannel(0, 0.38F));
      h = h * 31 + bits(g.armorChannel(1, 0.19F));
      h = h * 31 + bits(g.armorChannel(2, 0.608F));
      h = h * 31 + bits(g.armorScroll(1.0F));
      h = h * 31 + bits(HurtTint.r);
      h = h * 31 + bits(HurtTint.g);
      h = h * 31 + bits(HurtTint.b);
      return h * 31 + bits(HurtTint.a);
   }

   private static void staleAll() {
      for (int i = 0; i < n; i++) {
         slots[i].stale = true;
      }
   }

   private static boolean unit(TickScene.Slot s, int bone) {
      double off = 0.0;

      for (int k = 0; k < 12; k++) {
         double want = k != 0 && k != 5 && k != 10 ? 0.0 : 1.0;
         off = Math.max(off, Math.abs(L[k] - want));
         L[k] = want;
      }

      if (off <= 2.0E-5) {
         return true;
      } else {
         if (logged < 16) {
            logged++;
            AetherisClient.LOGGER.warn("[tickscene] {}: bone {} is posed differently (by {})", s.e.getClass().getSimpleName(), bone, off);
         }

         return false;
      }
   }

   private static int pose(TickScene.Slot s) {
      C_74425583 e = s.e;
      int f = e.f_80637786 ? 512 : 0;
      if (s.player == null) {
         return f;
      } else {
         f |= flags(s) | (model(s).f_34563511 ? 1 : 0) | (e.m_40164672() ? 4 : 0);
         if ((f & 64) != 0) {
            AnimationsModule a = AnimationsModule.active();
            if (a != null && a.blockPose.get()) {
               f |= 128;
            }
         }

         if (e.f_74213954 <= 0) {
            String name = C_49122968.m_43649046(e.m_98997855());
            if (("Dinnerbone".equals(name) || "Grumm".equals(name)) && s.player.m_05104748(C_88812351.f_22798232)) {
               f |= 256;
            }
         }

         return f;
      }
   }

   private static int bits(double d) {
      return Float.floatToRawIntBits((float)d);
   }

   private static int bits(float f) {
      return Float.floatToRawIntBits(f);
   }

   private static float step(float from, float to) {
      float d = to - from;

      while (d < -180.0F) {
         d += 360.0F;
      }

      while (d >= 180.0F) {
         d -= 360.0F;
      }

      return d;
   }

   private static void write(TickScene.Slot s) {
      int o = s.index * 32;
      record(s, s.s.pose, s.s.overlay, entities, o);
      if (s.cape >= 0) {
         entities[o + 23] = s.cape;
         cape(s.e, capes, s.cape * 12);
      }
   }

   private static void record(TickScene.Slot s, int pose, int overlay, int[] w, int o) {
      C_74425583 e = s.e;
      boolean player = s.player != null;
      w[o] = bits(e.f_09368719 - ox);
      w[o + 1] = bits(e.f_93723721 - (player && (pose & 4) != 0 ? 0.125 : 0.0) - oy);
      w[o + 2] = bits(e.f_84066837 - oz);
      w[o + 3] = pose;
      w[o + 4] = bits(e.f_78826675 - e.f_09368719);
      w[o + 5] = bits(e.f_31030949 - e.f_93723721);
      w[o + 6] = bits(e.f_97691941 - e.f_84066837);
      w[o + 7] = e.m_81920515(1.0F);
      w[o + 8] = bits(e.f_14416847);
      w[o + 9] = bits(step(e.f_14416847, e.f_21972499));
      w[o + 10] = bits(e.f_28781883);
      w[o + 11] = bits(step(e.f_28781883, e.f_50412996));
      w[o + 12] = bits(e.f_45219594);
      w[o + 13] = bits(e.f_03549461 - e.f_45219594);
      float swing = e.f_19026405 - e.f_67244135;
      w[o + 14] = bits(e.f_67244135);
      w[o + 15] = bits(swing < 0.0F ? swing + 1.0F : swing);
      w[o + 16] = bits(e.f_00715684);
      w[o + 17] = bits(e.f_47083104);
      w[o + 18] = bits(e.f_18020014);
      w[o + 19] = bits((float)e.f_41909716);
      w[o + 20] = bits(s.rig.scale);
      w[o + 21] = !player ? 0 : bits((pose & 256) != 0 ? e.f_80245663 : e.f_74213954);
      w[o + 22] = overlay;
      w[o + 23] = 0;
      C_82690114 b = e.m_41837471();
      double edge = b.m_96315807();
      w[o + 27] = bits(range(s, edge));
      if (b.m_88345813() || edge == 0.0) {
         b = new C_82690114(e.f_78826675 - 2.0, e.f_31030949 - 2.0, e.f_97691941 - 2.0, e.f_78826675 + 2.0, e.f_31030949 + 2.0, e.f_97691941 + 2.0);
      }

      w[o + 24] = bits(b.f_87518512 - ox);
      w[o + 25] = bits(b.f_80314167 - oy);
      w[o + 26] = bits(b.f_85940458 - oz);
      w[o + 28] = bits(b.f_89130367 - b.f_87518512);
      w[o + 29] = bits(b.f_98553650 - b.f_80314167);
      w[o + 30] = bits(b.f_24562106 - b.f_85940458);
      w[o + 31] = Math.max(0, section(e));
   }

   private static float range(TickScene.Slot s, double edge) {
      double weight = s.e.f_46101576;
      if (s.edge != (float)edge || s.weight != (float)weight) {
         s.edge = (float)edge;
         s.weight = (float)weight;
         double d;
         if (s.player != null) {
            d = (Double.isNaN(edge) ? 1.0 : edge) * 64.0 * weight;
         } else {
            d = edge * 4.0;
            d = (!Double.isNaN(d) && d != 0.0 ? d : 4.0) * 64.0;
         }

         d *= d;
         s.range = s.e.m_42189360(d * 0.9999) && !s.e.m_42189360(d * 1.0001) ? (float)d : Float.MAX_VALUE;
      }

      double limit = s.player != null ? ClientLimits.entitySq : ClientLimits.frameSq;
      return limit < s.range ? (float)limit : s.range;
   }

   private static void cape(C_74425583 living, int[] w, int o) {
      if (living instanceof C_23527099 e) {
         double x = e.f_99890177 - e.f_59999765;
         double y = e.f_62909408 - e.f_90348373;
         double z = e.f_49011524 - e.f_88346412;
         w[o] = bits(x);
         w[o + 1] = bits(y);
         w[o + 2] = bits(z);
         w[o + 3] = bits(e.f_14416847);
         w[o + 4] = bits(e.f_22466577 - e.f_78826675 - x);
         w[o + 5] = bits(e.f_60272612 - e.f_31030949 - y);
         w[o + 6] = bits(e.f_22361063 - e.f_97691941 - z);
         w[o + 7] = bits(e.f_21972499 - e.f_14416847);
         w[o + 8] = bits(e.f_47980428);
         w[o + 9] = bits(e.f_37851489);
         w[o + 10] = bits(e.f_50213638);
         w[o + 11] = bits(e.f_03780072);
      }
   }

   private static int section(C_42232651 e) {
      int x = e.f_04365121;
      int y = e.f_41825647;
      int z = e.f_49167582;
      if (e.f_68256007 && y >= 0 && y <= 15) {
         int mask = SEC_TABLE.length - 1;
         int h = (x * -1640531527 ^ z * -2048144789 ^ y * -1028477387) >>> 16 & mask;

         while (true) {
            int k = SEC_TABLE[h];
            if (k == 0) {
               if (sections == 1024) {
                  return -1;
               }

               SEC_X[sections] = x;
               SEC_Y[sections] = y;
               SEC_Z[sections] = z;
               SEC_TABLE[h] = (short)(++sections);
               sectionStamp = -1;
               return sections - 1;
            }

            if (SEC_X[k - 1] == x && SEC_Y[k - 1] == y && SEC_Z[k - 1] == z) {
               return k - 1;
            }

            h = h + 1 & mask;
         }
      } else {
         return -1;
      }
   }

   private static void layout() {
      cLayouts++;

      for (int i = 0; i < n; i++) {
         slots[i].index = -1;
         slots[i].drawn = false;
      }

      TickScene.Slot[] was = slots;
      slots = next;
      next = was;
      int wasN = n;
      n = nextN;
      Arrays.fill(slots, n, slots.length, null);
      ROWS.clear();
      instanceN = 0;
      capeN = 0;

      for (int i = 0; i < n; i++) {
         enlist(slots[i], i);
      }

      room();
      int rowN = ROWS.size();
      rowsOut = 0;
      rowInstance = 0;
      watchedN = 0;

      for (int r = 0; r < rowN; r++) {
         row(r, 0);
      }

      opaqueRows = rowsOut;

      for (int r = 0; r < rowN; r++) {
         row(r, 1);
      }

      glintKinds = 0;

      for (int r = 0; r < rowN; r++) {
         row(r, 8);
      }

      blendedRows = rowsOut - opaqueRows;

      for (int i = 0; i < n; i++) {
         place(slots[i].s, i);
      }

      for (int i = 0; i < wasN; i++) {
         left(was[i]);
         was[i] = null;
      }

      sendLayout = true;
   }

   private static void enlist(TickScene.Slot s, int i) {
      TickScene.Structure q = s.s;
      s.index = i;
      s.cape = q.cape ? capeN++ : -1;

      for (int k = 0; k < q.n; k++) {
         ROWS.count(q.model[k], q.texture[k], q.flags[k]);
      }

      instanceN = instanceN + q.n;
   }

   private static void room() {
      if (entities.length < n * 32) {
         entities = new int[Math.max(entities.length * 2, n * 32)];
      }

      if (instances.length < instanceN * 16) {
         instances = new int[Math.max(instances.length * 2, instanceN * 16)];
      }

      if (capes.length < capeN * 12) {
         capes = new int[Math.max(capes.length * 2, capeN * 12)];
      }

      if (rows.length < ROWS.size() * 8) {
         rows = new int[Math.max(rows.length * 2, ROWS.size() * 8)];
      }
   }

   private static void row(int r, int kind) {
      int flags = ROWS.flags(r);
      if (((flags & 8) != 0 ? 8 : flags & 1) == kind) {
         if (kind == 8) {
            glintKinds |= 1 << (flags >> 4 & 3);
         }

         int texture = ROWS.texture(r);
         int count = ROWS.instances(r);
         int o = rowsOut++ * 8;
         rows[o] = ROWS.model(r);
         rows[o + 1] = texture;
         rows[o + 2] = rowInstance;
         rows[o + 3] = count;
         rows[o + 4] = flags;
         rows[o + 5] = bits(0.1F);
         rows[o + 6] = 0;
         rows[o + 7] = 0;
         ROWS.start(r, rowInstance);
         rowInstance += count;
         watch(texture);
      }
   }

   private static void place(TickScene.Structure q, int i) {
      for (int k = 0; k < q.n; k++) {
         int d = ROWS.place(q.model[k], q.texture[k], q.flags[k]) * 16;
         System.arraycopy(q.w, k * 16, instances, d, 16);
         instances[d + 13] = instances[d + 13] | i;
      }
   }

   private static void left(TickScene.Slot s) {
      if (s.index < 0) {
         s.stale = true;
      }
   }

   private static void watch(int name) {
      for (int i = 0; i < watchedN; i++) {
         if (watched[i] == name) {
            return;
         }
      }

      if (name >= textureOf.length) {
         textureOf = Arrays.copyOf(textureOf, Integer.highestOneBit(name) << 1);
      }

      C_65241354 t = textureOf[name];
      if (!named(t, name)) {
         t = null;

         for (C_65241354 o : ((CapFastTextures)mc.m_65924382()).aetheris$capTextures().values()) {
            if (named(o, name)) {
               t = o;
               break;
            }
         }

         textureOf[name] = t;
      }

      if (t != null) {
         if (watchedN == watched.length) {
            watched = Arrays.copyOf(watched, watchedN * 2);
         }

         watched[watchedN++] = name;
      }
   }

   private static boolean named(C_65241354 t, int name) {
      return t instanceof C_52359403 && ((AbstractTextureSceneAccessor)t).aetheris$sceneName() == name;
   }

   private static void textures() {
      for (int i = 0; i < watchedN; i++) {
         int name = watched[i];
         C_65241354 t = textureOf[name];
         if (t != null && (!named(t, name) || t.m_94041999() != name)) {
            renamed(name);
         }
      }
   }

   private static void renamed(int name) {
      textureOf[name] = null;

      for (int k = 0; k < n; k++) {
         if (uses(slots[k].s, name)) {
            slots[k].stale = true;
         }
      }
   }

   private static boolean uses(TickScene.Structure q, int name) {
      for (int j = 0; q != null && j < q.n; j++) {
         if (q.texture[j] == name) {
            return true;
         }
      }

      return false;
   }

   private static void patch() {
      for (int i = 0; i < dirtyN; i++) {
         TickScene.Slot s = dirty[i];
         dirty[i] = null;
         changedSlot(s);
         SceneTags.changed(s);
      }

      dirtyN = 0;
      int l = SceneLooks.done();
      if (l != looksSeen) {
         looksSeen = l;
         looks();
         SceneTags.looks();
      }

      int e = LightMemo.epoch;
      if (e != lightEpoch) {
         lightEpoch = e;

         for (int i = 0; i < n; i++) {
            relight(i);
         }

         if (SceneShadows.on()) {
            SceneShadows.update(world, mc.m_64046137(), slots, n);
         }
      }
   }

   private static void changedSlot(TickScene.Slot s) {
      s.dirty = false;
      if (s.drawn) {
         if (looksOther(s)) {
            drop(s);
         } else {
            write(s);
            sendCapes = sendCapes | s.cape >= 0;
            cPatched++;
            touch(s.index);
         }
      }
   }

   private static void drop(TickScene.Slot s) {
      s.drawn = false;
      s.stale = true;
      entities[s.index * 32 + 27] = bits(-1.0F);
      cDropped++;
      touch(s.index);
   }

   private static boolean looksOther(TickScene.Slot s) {
      key(s);
      return s.stale || refusal(s) != null || !sameKey(s) || mc.m_64046137().m_12262986(s.e) != s.rig.render;
   }

   private static void looks() {
      textures();

      for (int i = 0; i < n; i++) {
         look(slots[i]);
      }
   }

   private static void look(TickScene.Slot s) {
      if (s.drawn && looksOther(s)) {
         drop(s);
      }
   }

   private static void movingLights() {
      boolean lit = DynamicLights.lit();
      if (lit || reachedAny) {
         reachedAny = false;

         for (int i = 0; i < n; i++) {
            TickScene.Slot s = slots[i];
            boolean reached = lit && DynamicLights.reach(s.e);
            if (reached || s.reached) {
               relight(i);
            }

            s.reached = reached;
            reachedAny |= reached;
         }
      }
   }

   private static void relight(int i) {
      int light = slots[i].e.m_81920515(1.0F);
      int at = i * 32 + 7;
      if (entities[at] != light) {
         entities[at] = light;
         touch(i);
      }
   }

   private static void touch(int index) {
      entityFrom = Math.min(entityFrom, index);
      entityTo = Math.max(entityTo, index + 1);
   }

   private static void check(TickScene.Slot s, double x, double y, double z, float t, int light) {
      compareAt(s, x, y, z, t, light);
      BEFORE.set(GL);
      C_74425583 e = s.e;
      float o = MOMENTS.nextFloat();
      compareAt(
         s,
         x + (e.f_78826675 - e.f_09368719) * ((double)o - t),
         y + (e.f_31030949 - e.f_93723721) * ((double)o - t),
         z + (e.f_97691941 - e.f_84066837) * ((double)o - t),
         o,
         light
      );
   }

   private static void compareAt(TickScene.Slot s, double x, double y, double z, float t, int light) {
      int before = s.player != null ? flags(s) : 0;
      EntityCapture c = EntityCapture.MAIN;
      boolean otherState = false;
      int depth = c.depthFunc;
      read(FOUND);
      AFTER.copy(FOUND);
      AFTER.body(s.s.left);
      AFTER.set(GL);
      long[] state = HoloSkip.Snap.take();
      FOUND.set(GL);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      boolean ok = run(s, x, y, z, t);
      if (stateLeft(s, state)) {
         otherState = true;
         AFTER.set(GL);
         C_37925375.m_85656715(depth);
         HoloSkip.endState();
      }

      cChecked++;
      String what = ok ? compare(s, x, y, z, t, light) : "recording gave up: " + EntityCapture.MAIN.abortReason;
      if (s.player != null) {
         if (what == null && flags(s) != (entities[s.index * 32 + 3] & 122)) {
            what = "it leaves other flags in the model";
         }

         setFlags(s, before);
      }

      if (what == null && otherState) {
         what = "it leaves another GL state";
      }

      Arrays.fill(SNAP.groups, 0, SNAP.count, null);
      if (what != null) {
         boolean look = !otherState && (what.endsWith("): another texture") || what.contains(" instances, the scene has ") && what.endsWith(" at the end"));
         what = what + changedKey(s);
         judged(s, what + String.format(Locale.ROOT, "; moment %.2f", t), look && onlyLook(s));
      }
   }

   private static boolean stateLeft(TickScene.Slot s, long[] scene) {
      Set<String> other = HoloSkip.Snap.differing(scene, HoloSkip.Snap.take());

      for (String field : other) {
         cLeft++;
         int[] n = LEFT.computeIfAbsent(s.e.getClass().getSimpleName() + ": " + field, k -> new int[2]);
         n[0]++;
         if (++n[1] <= 2) {
            AetherisClient.LOGGER.warn("[tickscene] check: {} leaves another {}", s.e.getClass().getSimpleName(), field);
         }
      }

      return !other.isEmpty();
   }

   private static int bone(TickScene.Structure q, int i) {
      return q.w[i * 16 + 13] >>> 16 & 0xFF;
   }

   private static void inTurn(TickScene.Slot s) {
      long turn = (long)ORDER.place(entities[s.index * 32 + 31]) << 32 | s.index;
      if (turn <= turnBefore) {
         cDiffs++;
         difference(s, "the entity loop comes to it after one that the scene draws later");
      }

      turnBefore = turn;
   }

   private static void judged(TickScene.Slot s, String what, boolean lookOnly) {
      int v = s.late.judge(checkFrame, SceneLooks.settled(looksSeen), looksOtherThan(s), lookOnly);
      if (v == 0) {
         cDiffs++;
         difference(s, what);
      } else {
         if (v == 2) {
            cRacedAgain++;
            if (++racedAgain <= 20 || (racedAgain & racedAgain - 1) == 0) {
               AetherisClient.LOGGER.info("[tickscene] check: a second arrival for the same player in the next frame: {} (number {})", what, racedAgain);
            }
         } else {
            cRaced++;
         }

         RACED.computeIfAbsent((v == 2 ? "again " : "") + kind(s, what), k -> new int[1])[0]++;
      }
   }

   private static boolean onlyLook(TickScene.Slot s) {
      if (s.player != null && kBits == s.bits && kDamage == s.damage && kYaw == s.plateYaw && (K[6] != s.key[6] || K[7] != s.key[7])) {
         for (int i = 0; i < 14; i++) {
            if (i != 6 && i != 7 && K[i] != s.key[i]) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void looksThen(TickScene.Slot s) {
      if (s.player != null) {
         s.skinThen = ((C_23527099)s.player).m_68930603();
         s.capeThen = ((C_23527099)s.player).m_73214921();
      }
   }

   private static boolean looksOtherThan(TickScene.Slot s) {
      return s.player != null && (((C_23527099)s.player).m_68930603() != s.skinThen || ((C_23527099)s.player).m_73214921() != s.capeThen);
   }

   private static String kind(TickScene.Slot s, String what) {
      return s.e.getClass().getSimpleName() + ": " + what.replaceAll("[0-9.]+", "#");
   }

   private static void difference(TickScene.Slot s, String what) {
      String name = s.e.getClass().getSimpleName();
      int n = ++KINDS.computeIfAbsent(kind(s, what), k -> new int[1])[0];
      if (n <= 4 || (n & n - 1) == 0) {
         AetherisClient.LOGGER.warn("[tickscene] check: {}: {} (number {} of its kind)", name, what, n);
      }
   }

   private static String changedKey(TickScene.Slot s) {
      key(s);
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < 14; i++) {
         if (K[i] != s.key[i]) {
            b.append(b.length() == 0 ? "; changed since: " : ", ").append(i >= 6 && (s.player == null || i >= KEY_NAMES.length) ? "pose" : KEY_NAMES[i]);
         }
      }

      if (kBits != s.bits || kDamage != s.damage || kYaw != s.plateYaw) {
         b.append(b.length() == 0 ? "; changed since: " : ", ").append("state");
      }

      return b.toString();
   }

   private static String firstOther(TickScene.Structure q) {
      for (int i = 0; i < Math.min(q.n, SNAP.count); i++) {
         if (SNAP.groups[i].model != q.model[i]) {
            return " from instance " + i + " on (" + ScenePose.boneName(bone(q, i)) + ")";
         }
      }

      return " at the end";
   }

   private static double word(int i) {
      return Float.intBitsToFloat(entities[i]);
   }

   private static String compare(TickScene.Slot s, double x, double y, double z, float t, int light) {
      TickScene.Structure q = s.s;
      if (SNAP.count != q.n) {
         return SNAP.count + " instances, the scene has " + q.n + firstOther(q);
      } else {
         int o = s.index * 32;
         double px = word(o) + word(o + 4) * t - Float.intBitsToFloat(VIEW[0]);
         double py = word(o + 1) + word(o + 5) * t - Float.intBitsToFloat(VIEW[1]);
         double pz = word(o + 2) + word(o + 6) * t - Float.intBitsToFloat(VIEW[2]);
         double worst = 0.0;
         int[] r = SNAP.records;
         int i = 0;

         while (i < q.n) {
            InstanceGroups.Group g = SNAP.groups[i];
            int at = i * 16;
            int f = q.w[at + 15];
            int gf = g.flags;
            if ((gf & 8) != 0) {
               int kind = glintKind(gf, r[at + 13], s, t);
               if (kind < 0) {
                  return "instance " + i + " of " + q.n + ": the glint's motion";
               }

               gf = gf & -49 | kind << 4;
            }

            if (g.model == q.model[i] && g.texture == q.texture[i] && gf == q.flags[i]) {
               if (r[at + 12] == q.w[at + 12] && (r[at + 15] ^ f) << 30 == 0 && ((f & 1) == 0 || r[at + 13] == entities[o + 22])) {
                  if (r[at + 14] != ((f & 4) != 0 ? q.w[at + 14] : light)) {
                     return "instance " + i + " of " + q.n + ": light";
                  }

                  ScenePose.matrix(entities, o, capes, Math.max(0, s.cape) * 12, bone(q, i), t, B);
                  ScenePose.product(B, q.w, at, L);
                  L[3] = L[3] + px;
                  L[7] = L[7] + py;
                  L[11] = L[11] + pz;

                  for (int k = 0; k < 12; k++) {
                     worst = Math.max(worst, Math.abs(L[k] - Float.intBitsToFloat(r[at + k])));
                  }

                  i++;
                  continue;
               }

               return "instance " + i + " of " + q.n + ": colour";
            }

            return "instance "
               + i
               + " of "
               + q.n
               + " ("
               + ScenePose.boneName(bone(q, i))
               + "): another"
               + (g.model != q.model[i] ? " model" : "")
               + (g.texture != q.texture[i] ? " texture" : "")
               + (gf != q.flags[i] ? " flags" : "");
         }

         double far = Math.max(0.5, Math.sqrt(x * x + y * y + z * z) - 1.0);
         double pixels = worst / far * mc.f_74192110 * 0.866;
         cWorst = Math.max(cWorst, worst);
         cWorstPx = Math.max(cWorstPx, pixels);
         return pixels > 0.05 ? String.format(Locale.ROOT, "%.3f pixels off at %.1f blocks", pixels, far) : null;
      }
   }

   public static long[] testCounts() {
      return new long[]{cChecked, cDiffs, cRebuilds, cPatched};
   }

   public static boolean testDraws(C_42232651 e) {
      TickScene.Slot s = ((SceneHolder)e).aetheris$sceneSlot();
      return s != null && s.drawn;
   }

   public static String header() {
      return ",tick_scene,ts_owned,ts_shown,ts_today,ts_refused,ts_rebuilds,ts_layouts,ts_captures,ts_patched,ts_dropped,ts_late,ts_raced,ts_raced_again,ts_left,ts_us,ts_checked,ts_diffs,ts_worst_um,ts_worst_px,ts_views,ts_views_wrong,ts_view_off_um,ts_other,ts_lists,ts_apart,ts_frames,ts_without,ts_why"
         + SceneShadows.header()
         + SceneCosts.header();
   }

   private static String reasons() {
      long all = 0L;
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < WITHOUT.length; i++) {
         if (cWithout[i] > 0L) {
            b.append("frame ").append(WITHOUT[i]).append(':').append(cWithout[i]).append(';');
            all += cWithout[i];
            cWithout[i] = 0L;
         }
      }

      for (Entry<String, int[]> r : REFUSED.entrySet()) {
         b.append(r.getKey().replace(',', ' ').replace(';', ' ')).append(':').append(r.getValue()[0]).append(';');
      }

      REFUSED.clear();
      SceneCosts.reasons(b);

      for (Entry<String, int[]> r : RACED.entrySet()) {
         b.append("raced ").append(r.getKey().replace(',', ' ').replace(';', ' ')).append(':').append(r.getValue()[0]).append(';');
      }

      RACED.clear();

      for (Entry<String, int[]> r : LEFT.entrySet()) {
         if (r.getValue()[0] > 0) {
            b.append("left ").append(r.getKey().replace(':', ' ')).append(':').append(r.getValue()[0]).append(';');
            r.getValue()[0] = 0;
         }
      }

      return all + "," + b;
   }

   public static String finishRow() {
      double f = Math.max(1L, cFrames);
      String s = String.format(
            Locale.ROOT,
            ",%d,%.1f,%.1f,%.1f,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%.2f,%d,%d,%.2f,%.4f",
            cFrames > 0L ? 1 : 0,
            cOwned / f,
            cShown / f,
            cToday / f,
            cRefused,
            cRebuilds,
            cLayouts,
            cCaptures,
            cPatched,
            cDropped,
            cLate,
            cRaced,
            cRacedAgain,
            cLeft,
            cNanos / 1000.0 / f,
            cChecked,
            cDiffs,
            cWorst * 1000000.0,
            cWorstPx
         )
         + SceneEcho.columns()
         + String.format(Locale.ROOT, ",%.1f,%d,%d,%d,", cOther / f, cLists - rowLists, cApart - rowApart, cFrames)
         + reasons()
         + SceneShadows.finishRow(f)
         + SceneCosts.finishRow();
      rowLists = cLists;
      rowApart = cApart;
      cOther = 0L;
      cFrames = 0L;
      cOwned = 0L;
      cShown = 0L;
      cToday = 0L;
      cRefused = 0L;
      cRebuilds = 0L;
      cLayouts = 0L;
      cCaptures = 0L;
      cPatched = 0L;
      cDropped = 0L;
      cLate = 0L;
      cRaced = 0L;
      cRacedAgain = 0L;
      cLeft = 0L;
      cChecked = 0L;
      cDiffs = 0L;
      cNanos = 0L;
      cWorst = 0.0;
      cWorstPx = 0.0;
      return s;
   }

   static {
      WorldEnd.onLeave(TickScene::worldLeft);
   }

   public static final class Slot {
      final C_74425583 e;
      final C_40996800 player;
      int index = -1;
      boolean drawn;
      boolean dirty;
      boolean stale = true;
      boolean reached;
      int seen;
      int met;
      int retry;
      SceneRig rig;
      TickScene.Structure s;
      String why;
      int bits;
      int damage;
      float plateYaw;
      final Object[] key = new Object[14];
      float edge = -1.0F;
      float weight;
      float range;
      int cape = -1;
      int shade = -1;
      final LateLook late = new LateLook();
      Object skinThen;
      Object capeThen;

      Slot(C_74425583 e) {
         this.e = e;
         this.player = e instanceof C_40996800 ? (C_40996800)e : null;
      }
   }

   private static final class Structure {
      int n;
      int[] model;
      int[] texture;
      int[] flags;
      int[] w;
      int pose;
      int overlay;
      boolean cape;
      final LeftState.Body left = new LeftState.Body();
      boolean head;

      boolean same(TickScene.Structure o) {
         if (o != null && this.n == o.n && this.pose == o.pose && this.overlay == o.overlay && this.left.same(o.left)) {
            for (int i = 0; i < this.n; i++) {
               if (this.model[i] != o.model[i] || this.texture[i] != o.texture[i] || this.flags[i] != o.flags[i]) {
                  return false;
               }

               for (int k = 0; k < 16; k++) {
                  int a = this.w[i * 16 + k];
                  int b = o.w[i * 16 + k];
                  if (a != b && (k >= 12 || !(Math.abs(Float.intBitsToFloat(a) - Float.intBitsToFloat(b)) < 1.0E-4F))) {
                     return false;
                  }
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }
}
