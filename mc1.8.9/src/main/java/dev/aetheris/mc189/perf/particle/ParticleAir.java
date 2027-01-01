package dev.aetheris.mc189.perf.particle;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.diag.ParticleShapes;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.mixin.particleair.EntityFireAccessor;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_28680650;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_83269146;

public final class ParticleAir {
   public static final boolean ON = Opt.enabled("particleair") && Opt.enabled("particlecollide");
   private static final boolean AB = Boolean.getBoolean("aetheris.diag.particleAirAB");
   public static final boolean COUNT = AB || Boolean.getBoolean("aetheris.diag.particleAirCount") || Boolean.getBoolean("aetheris.diag.particleAirCheck");
   public static final String HEADER = COUNT ? ",air_on,air_fast,air_block,air_other,air_checked,air_mismatches" : "";
   private static final int MAX_CELLS = 64;
   private static final ClassValue<Boolean> GAME_CLASS = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> type) {
         return type.getName().startsWith("net.minecraft.");
      }
   };
   private static C_64041439 world;
   private static int lowX;
   private static int highX;
   private static int lowZ;
   private static int highZ;
   private static int chunkX;
   private static int chunkZ;
   private static C_56057114[] sections;
   private static boolean on = !AB;
   private static int row;
   private static int gate;
   private static String off;
   private static boolean check = Boolean.getBoolean("aetheris.diag.particleAirCheck");
   private static long fast;
   private static long blocked;
   private static long other;
   private static long checked;
   private static long mismatches;
   private static final int FIELDS = 24;
   private static final double[] BEFORE = new double[24];
   private static final double[] AFTER = new double[24];
   private static final double[] VANILLA = new double[24];
   public static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.AmbienceMixin",
      "dev.aetheris.mc189.mixin.BlockParticleFilterMixin",
      "dev.aetheris.mc189.mixin.DynamicLightsEntityMixin",
      "dev.aetheris.mc189.mixin.FreeLookParticlesMixin",
      "dev.aetheris.mc189.mixin.HitParticlesMixin",
      "dev.aetheris.mc189.mixin.OwnMovementParticlesMixin",
      "dev.aetheris.mc189.mixin.RecordEffectsMixin",
      "dev.aetheris.mc189.mixin.RecordWorldMixin",
      "dev.aetheris.mc189.mixin.ReplayBorderMixin",
      "dev.aetheris.mc189.perf.mixin.activechunks.WorldActiveChunksMixin",
      "dev.aetheris.mc189.perf.mixin.activechunks.WorldClientRetainMixin",
      "dev.aetheris.mc189.perf.mixin.arcentity.EntityArcEntityMixin",
      "dev.aetheris.mc189.perf.mixin.boxmemo.EntityBoxMemoMixin",
      "dev.aetheris.mc189.perf.mixin.capfast.EntityCapFastMixin",
      "dev.aetheris.mc189.perf.mixin.chunkfill.ChunkChunkFillMixin",
      "dev.aetheris.mc189.perf.mixin.chunkfill.ExtendedBlockStorageChunkFillMixin",
      "dev.aetheris.mc189.perf.mixin.compat.EffectRendererCompatMixin",
      "dev.aetheris.mc189.perf.mixin.deadparticles.EffectRendererDeadParticlesMixin",
      "dev.aetheris.mc189.perf.mixin.deadparticles.EntityFXAddedMixin",
      "dev.aetheris.mc189.perf.mixin.diagparticle.EffectRendererParticleTimeMixin",
      "dev.aetheris.mc189.perf.mixin.diagparticle.WorldClientParticleTimeMixin",
      "dev.aetheris.mc189.perf.mixin.diagterrainonly.EffectRendererTerrainOnlyMixin",
      "dev.aetheris.mc189.perf.mixin.diagtick.WorldClientTickCostMixin",
      "dev.aetheris.mc189.perf.mixin.diaglight.ChunkLightCostMixin",
      "dev.aetheris.mc189.perf.mixin.diaglight.WorldLightCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagpairs.ChunkLightPairsAccessor",
      "dev.aetheris.mc189.perf.mixin.diagpairs.WorldClientLightPairsMixin",
      "dev.aetheris.mc189.perf.mixin.diagpairs.WorldLightPairsMixin",
      "dev.aetheris.mc189.perf.mixin.diagsection.ChunkSectionCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagsection.WorldClientSectionCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagsection.WorldSectionCostMixin",
      "dev.aetheris.mc189.perf.mixin.diagstand.WorldStandCountMixin",
      "dev.aetheris.mc189.perf.mixin.diagtick.EffectRendererTickPartsMixin",
      "dev.aetheris.mc189.perf.mixin.diagtick.EntityTickPartsMixin",
      "dev.aetheris.mc189.perf.mixin.diagtick.WorldTickPartsMixin",
      "dev.aetheris.mc189.perf.mixin.entcull.EntityCullFlagMixin",
      "dev.aetheris.mc189.perf.mixin.fastlight.WorldClientFastLightMixin",
      "dev.aetheris.mc189.perf.mixin.groupmemo.EntityGroupMemoMixin",
      "dev.aetheris.mc189.perf.mixin.idlestands.EntityIdleMixin",
      "dev.aetheris.mc189.perf.mixin.labelkeep.EntityLabelKeepMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.ChunkLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.EntityLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.ExtendedBlockStorageLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.WorldClientLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lighthooks.WorldLightHooksMixin",
      "dev.aetheris.mc189.perf.mixin.lightmemo.ChunkLightMemoMixin",
      "dev.aetheris.mc189.perf.mixin.lightmemo.EntityLightMemoMixin",
      "dev.aetheris.mc189.perf.mixin.lightmemo.ExtendedBlockStorageLightMemoMixin",
      "dev.aetheris.mc189.perf.mixin.lightsearch.WorldLightSearchMixin",
      "dev.aetheris.mc189.perf.mixin.nativemesh.ChunkNativeMeshDebugMixin",
      "dev.aetheris.mc189.perf.mixin.parallel.EntityParallelMixin",
      "dev.aetheris.mc189.perf.mixin.particleair.EffectRendererParticleAirMixin",
      "dev.aetheris.mc189.perf.mixin.particleair.EntityFXParticleAirMixin",
      "dev.aetheris.mc189.perf.mixin.particleair.EntityFireAccessor",
      "dev.aetheris.mc189.perf.mixin.particlecollide.EffectRendererParticleCollideMixin",
      "dev.aetheris.mc189.perf.mixin.particlecollide.WorldParticleCollideMixin",
      "dev.aetheris.mc189.perf.mixin.particlejob.EffectRendererParticleJobMixin",
      "dev.aetheris.mc189.perf.mixin.particlepack.EffectRendererParticlePackMixin",
      "dev.aetheris.mc189.perf.mixin.particlepack.EntityFXPackMixin",
      "dev.aetheris.mc189.perf.mixin.particleplayer.EffectRendererParticlePlayerMixin",
      "dev.aetheris.mc189.perf.mixin.particles.EffectRendererMixin",
      "dev.aetheris.mc189.perf.mixin.particles.EntityFXAccessor",
      "dev.aetheris.mc189.perf.mixin.quads.ParticleQuadMixin",
      "dev.aetheris.mc189.perf.mixin.rendermemo.EntityRenderMemoMixin",
      "dev.aetheris.mc189.perf.mixin.sectionskip.ChunkWalkMixin",
      "dev.aetheris.mc189.perf.mixin.shadowfast.EntityShadowFastMixin",
      "dev.aetheris.mc189.perf.mixin.tickscene.EntitySceneMixin"
   );

   private ParticleAir() {
   }

   public static void pair(boolean use) {
      on = use;
   }

   public static void begin(C_64041439 w) {
      world = null;
      sections = null;
      if (w != null && ON && on && !w.f_68173051.f_19273817 && w.m_59003592() != C_61837504.f_04417246 && open()) {
         C_28680650 border = w.m_03846112();
         if (border.m_71691499() == C_83269146.f_35040102) {
            lowX = C_45510667.m_80489169(border.m_73344432()) + 3;
            highX = C_45510667.m_80489169(border.m_74577425()) - 3;
            lowZ = C_45510667.m_80489169(border.m_74339605()) + 3;
            highZ = C_45510667.m_80489169(border.m_97514039()) - 3;
            world = w;
         }
      }
   }

   public static void end() {
      if (ParticleShapes.ON && world != null) {
         ParticleShapes.ticked(new long[]{fast, blocked, other});
      }

      world = null;
      sections = null;
   }

   public static boolean move(C_47540058 fx, double x, double y, double z) {
      C_64041439 w = world;
      if (w == null) {
         return false;
      } else if (fx.f_94306729 == w
         && !fx.f_95719371
         && !fx.m_96714220()
         && ParticleCollide.skip(w, fx)
         && GAME_CLASS.get(fx.getClass())
         && fx.f_78826675 > lowX
         && fx.f_78826675 < highX
         && fx.f_97691941 > lowZ
         && fx.f_97691941 < highZ
         && x == x
         && y == y
         && z == z) {
         EntityFireAccessor f = (EntityFireAccessor)fx;
         if (f.aetheris$fire() > 0) {
            other++;
            return false;
         } else {
            C_82690114 b = fx.m_41837471();
            int x0 = C_45510667.m_80489169(x < 0.0 ? b.f_87518512 + x : b.f_87518512);
            int x1 = C_45510667.m_80489169((x > 0.0 ? b.f_89130367 + x : b.f_89130367) + 1.0) - 1;
            int y0 = Math.min(C_45510667.m_80489169(y < 0.0 ? b.f_80314167 + y : b.f_80314167), C_45510667.m_80489169(b.f_80314167 + y - 0.2F)) - 1;
            int y1 = C_45510667.m_80489169((y > 0.0 ? b.f_98553650 + y : b.f_98553650) + 1.0) - 1;
            int z0 = C_45510667.m_80489169(z < 0.0 ? b.f_85940458 + z : b.f_85940458);
            int z1 = C_45510667.m_80489169((z > 0.0 ? b.f_24562106 + z : b.f_24562106) + 1.0) - 1;
            if (x0 >= lowX && x1 <= highX && z0 >= lowZ && z1 <= highZ && y0 >= 0 && y1 <= 255 && (x1 - x0 + 1L) * (y1 - y0 + 1L) * (z1 - z0 + 1L) <= 64L) {
               for (int cx = x0; cx <= x1; cx++) {
                  for (int cz = z0; cz <= z1; cz++) {
                     C_56057114[] s = sections(w, cx >> 4, cz >> 4);
                     if (s == null) {
                        other++;
                        return false;
                     }

                     for (int cy = y0; cy <= y1; cy++) {
                        C_56057114 e = s[cy >> 4];
                        if (e != null && e.m_62107772()[(cy & 15) << 8 | (cz & 15) << 4 | cx & 15] != 0) {
                           blocked++;
                           if (ParticleShapes.ON) {
                              ParticleShapes.near(w, fx, x, y, z, x0, x1, y0, y1, z0, z1);
                           }

                           return false;
                        }
                     }
                  }
               }

               if (check) {
                  read(fx, BEFORE);
               }

               b = new C_82690114(
                  b.f_87518512 + 0.0 + x + 0.0,
                  b.f_80314167 + y + 0.0 + 0.0,
                  b.f_85940458 + 0.0 + 0.0 + z,
                  b.f_89130367 + 0.0 + x + 0.0,
                  b.f_98553650 + y + 0.0 + 0.0,
                  b.f_24562106 + 0.0 + 0.0 + z
               );
               fx.m_19555511(b);
               fx.f_78826675 = (b.f_87518512 + b.f_89130367) / 2.0;
               fx.f_31030949 = b.f_80314167;
               fx.f_97691941 = (b.f_85940458 + b.f_24562106) / 2.0;
               fx.f_76585361 = false;
               fx.f_09676126 = false;
               fx.f_86800074 = false;
               fx.f_47825615 = false;
               if (y < 0.0) {
                  fx.f_80036488 = (float)(fx.f_80036488 - y);
               }

               f.aetheris$fire(-fx.f_46415554);
               fast++;
               return true;
            } else {
               other++;
               return false;
            }
         }
      } else {
         other++;
         return false;
      }
   }

   private static C_56057114[] sections(C_64041439 w, int cx, int cz) {
      if (sections == null || cx != chunkX || cz != chunkZ) {
         C_14917579 c = w.m_27928573(cx, cz);
         if (c.getClass() != C_14917579.class) {
            sections = null;
            return null;
         }

         chunkX = cx;
         chunkZ = cz;
         sections = c.m_38475086();
      }

      return sections;
   }

   public static boolean checking() {
      return check;
   }

   private static void read(C_47540058 fx, double[] out) {
      C_82690114 b = fx.m_41837471();
      double[] v = new double[]{
         b.f_87518512,
         b.f_80314167,
         b.f_85940458,
         b.f_89130367,
         b.f_98553650,
         b.f_24562106,
         fx.f_78826675,
         fx.f_31030949,
         fx.f_97691941,
         fx.f_24826402,
         fx.f_35148123,
         fx.f_21201587,
         fx.f_76585361 ? 1.0 : 0.0,
         fx.f_09676126 ? 1.0 : 0.0,
         fx.f_86800074 ? 1.0 : 0.0,
         fx.f_47825615 ? 1.0 : 0.0,
         fx.f_80036488,
         ((EntityFireAccessor)fx).aetheris$fire(),
         fx.m_96714220() ? 1.0 : 0.0,
         fx.f_42219270 ? 1.0 : 0.0,
         fx.f_37851489,
         fx.f_15876555,
         fx.f_91403686 ? 1.0 : 0.0,
         fx.f_02385719
      };
      System.arraycopy(v, 0, out, 0, 24);
   }

   public static void takeBack(C_47540058 fx) {
      read(fx, AFTER);
      double[] v = BEFORE;
      fx.m_19555511(new C_82690114(v[0], v[1], v[2], v[3], v[4], v[5]));
      fx.f_78826675 = v[6];
      fx.f_31030949 = v[7];
      fx.f_97691941 = v[8];
      fx.f_76585361 = v[12] != 0.0;
      fx.f_09676126 = v[13] != 0.0;
      fx.f_86800074 = v[14] != 0.0;
      fx.f_47825615 = v[15] != 0.0;
      fx.f_80036488 = (float)v[16];
      ((EntityFireAccessor)fx).aetheris$fire((int)v[17]);
   }

   public static void compare(C_47540058 fx) {
      read(fx, VANILLA);
      checked++;
      if (!Arrays.equals(VANILLA, AFTER) && mismatches++ < 5L) {
         AetherisClient.LOGGER
            .warn(
               "[particleair] {} differs: vanilla {}, fast {}, before {}",
               fx.getClass().getSimpleName(),
               Arrays.toString(VANILLA),
               Arrays.toString(AFTER),
               Arrays.toString(BEFORE)
            );
      }
   }

   public static String offReason() {
      return !ON ? "switched off by property" : (gate == 0 ? "never asked" : off);
   }

   public static void test(boolean use) {
      check = use || Boolean.getBoolean("aetheris.diag.particleAirCheck");
      mismatches = 0L;
      checked = 0L;
      other = 0L;
      blocked = 0L;
      fast = 0L;
   }

   public static long[] testCounts() {
      return new long[]{fast, blocked, other, checked, mismatches};
   }

   public static String finishRow() {
      String s = "," + (ON && on ? 1 : 0) + "," + fast + "," + blocked + "," + other + "," + checked + "," + mismatches;
      mismatches = 0L;
      checked = 0L;
      other = 0L;
      blocked = 0L;
      fast = 0L;
      if (AB) {
         row = row + 1 & 7;
         on = (60 >>> row & 1) != 0;
      }

      return s;
   }

   private static boolean open() {
      if (gate == 0) {
         String why = MixinTargets.changing(
            KNOWN,
            C_42232651.class,
            C_47540058.class,
            C_16190149.class,
            C_64041439.class,
            C_34399650.class,
            C_14917579.class,
            C_56057114.class,
            C_81592558.class,
            C_63816781.class,
            C_28680650.class,
            C_82690114.class
         );
         if (why == null && C_81592558.f_04547090.m_06589052(0) != C_53524147.f_11276734.m_52891069()) {
            why = "block state 0 is not air";
         }

         gate = why == null ? 1 : 2;
         off = why;
         if (why == null) {
            AetherisClient.LOGGER.info("[particleair] on: only known mixins on the classes of a particle's move");
         } else {
            AetherisClient.LOGGER.info("[particleair] off, particles move the vanilla way: {}", why);
         }
      }

      return gate == 1;
   }
}
