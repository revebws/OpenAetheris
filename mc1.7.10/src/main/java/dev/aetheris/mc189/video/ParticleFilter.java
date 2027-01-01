package dev.aetheris.mc189.video;

import dev.aetheris.core.VideoSettings;
import dev.aetheris.core.setting.BooleanSetting;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.util.EnumParticleTypes;

public final class ParticleFilter {
   private static final boolean[] SHOWN = new boolean[EnumParticleTypes.values().length];
   private static volatile boolean blocks = true;

   private ParticleFilter() {
   }

   public static void refresh(VideoSettings v) {
      Map<EnumParticleTypes, BooleanSetting> map = groups(v);

      for (EnumParticleTypes t : EnumParticleTypes.values()) {
         BooleanSetting s = map.get(t);
         int id = t.getParticleID();
         if (id >= 0 && id < SHOWN.length) {
            SHOWN[id] = s == null ? v.particleOther.get() : s.get();
         }
      }

      blocks = v.particleBlocks.get();
   }

   public static boolean shown(int particleId) {
      return particleId < 0 || particleId >= SHOWN.length || SHOWN[particleId];
   }

   public static boolean blocks() {
      return blocks;
   }

   private static Map<EnumParticleTypes, BooleanSetting> groups(VideoSettings v) {
      Map<EnumParticleTypes, BooleanSetting> m = new EnumMap<>(EnumParticleTypes.class);
      put(m, v.particleBlocks, EnumParticleTypes.BLOCK_CRACK, EnumParticleTypes.BLOCK_DUST);
      put(m, v.particleCrits, EnumParticleTypes.CRIT);
      put(m, v.particleEnchantedHits, EnumParticleTypes.CRIT_MAGIC);
      put(m, v.particleExplosions, EnumParticleTypes.EXPLOSION_NORMAL, EnumParticleTypes.EXPLOSION_LARGE, EnumParticleTypes.EXPLOSION_HUGE);
      put(m, v.particleSmoke, EnumParticleTypes.SMOKE_NORMAL, EnumParticleTypes.SMOKE_LARGE, EnumParticleTypes.CLOUD);
      put(m, v.particleFlames, EnumParticleTypes.FLAME, EnumParticleTypes.LAVA, EnumParticleTypes.DRIP_LAVA);
      put(
         m,
         v.particleWater,
         EnumParticleTypes.WATER_BUBBLE,
         EnumParticleTypes.WATER_SPLASH,
         EnumParticleTypes.WATER_WAKE,
         EnumParticleTypes.SUSPENDED,
         EnumParticleTypes.SUSPENDED_DEPTH,
         EnumParticleTypes.DRIP_WATER
      );
      put(m, v.particleRain, EnumParticleTypes.WATER_DROP);
      put(
         m,
         v.particlePotions,
         EnumParticleTypes.SPELL,
         EnumParticleTypes.SPELL_INSTANT,
         EnumParticleTypes.SPELL_MOB,
         EnumParticleTypes.SPELL_MOB_AMBIENT,
         EnumParticleTypes.SPELL_WITCH
      );
      put(m, v.particleFireworks, EnumParticleTypes.FIREWORKS_SPARK);
      put(m, v.particlePortal, EnumParticleTypes.PORTAL);
      put(m, v.particleEnchanting, EnumParticleTypes.ENCHANTMENT_TABLE);
      put(m, v.particleRedstone, EnumParticleTypes.REDSTONE);
      put(m, v.particleHearts, EnumParticleTypes.HEART, EnumParticleTypes.VILLAGER_ANGRY, EnumParticleTypes.VILLAGER_HAPPY);
      put(m, v.particleNotes, EnumParticleTypes.NOTE);
      put(m, v.particleItems, EnumParticleTypes.ITEM_CRACK);
      put(m, v.particleSnow, EnumParticleTypes.SNOWBALL, EnumParticleTypes.SNOW_SHOVEL, EnumParticleTypes.SLIME);
      return m;
   }

   private static void put(Map<EnumParticleTypes, BooleanSetting> m, BooleanSetting s, EnumParticleTypes... types) {
      for (EnumParticleTypes t : types) {
         m.put(t, s);
      }
   }

   static {
      Arrays.fill(SHOWN, true);
   }
}
