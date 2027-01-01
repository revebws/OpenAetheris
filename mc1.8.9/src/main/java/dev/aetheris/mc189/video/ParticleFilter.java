package dev.aetheris.mc189.video;

import dev.aetheris.core.VideoSettings;
import dev.aetheris.core.setting.BooleanSetting;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.unmapped.C_53395757;

public final class ParticleFilter {
   private static final boolean[] SHOWN = new boolean[C_53395757.values().length];
   private static volatile boolean blocks = true;

   private ParticleFilter() {
   }

   public static void refresh(VideoSettings v) {
      Map<C_53395757, BooleanSetting> map = groups(v);

      for (C_53395757 t : C_53395757.values()) {
         BooleanSetting s = map.get(t);
         int id = t.m_95688027();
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

   private static Map<C_53395757, BooleanSetting> groups(VideoSettings v) {
      Map<C_53395757, BooleanSetting> m = new EnumMap<>(C_53395757.class);
      put(m, v.particleBlocks, C_53395757.f_81171346, C_53395757.f_36623439);
      put(m, v.particleCrits, C_53395757.f_80134774);
      put(m, v.particleEnchantedHits, C_53395757.f_15037322);
      put(m, v.particleExplosions, C_53395757.f_55047580, C_53395757.f_90499145, C_53395757.f_67722256);
      put(m, v.particleSmoke, C_53395757.f_48004966, C_53395757.f_87351005, C_53395757.f_77407737);
      put(m, v.particleFlames, C_53395757.f_08297449, C_53395757.f_31285650, C_53395757.f_88712817);
      put(
         m,
         v.particleWater,
         C_53395757.f_27207667,
         C_53395757.f_85838187,
         C_53395757.f_63077963,
         C_53395757.f_41314601,
         C_53395757.f_55905662,
         C_53395757.f_02422909
      );
      put(m, v.particleRain, C_53395757.f_63381364);
      put(m, v.particlePotions, C_53395757.f_62557606, C_53395757.f_27121340, C_53395757.f_11036874, C_53395757.f_88678479, C_53395757.f_36726722);
      put(m, v.particleFireworks, C_53395757.f_21110784);
      put(m, v.particlePortal, C_53395757.f_89496457);
      put(m, v.particleEnchanting, C_53395757.f_28483954);
      put(m, v.particleRedstone, C_53395757.f_05956287);
      put(m, v.particleHearts, C_53395757.f_36377144, C_53395757.f_79538982, C_53395757.f_29923449);
      put(m, v.particleNotes, C_53395757.f_04959610);
      put(m, v.particleItems, C_53395757.f_76502665);
      put(m, v.particleSnow, C_53395757.f_28839311, C_53395757.f_85514013, C_53395757.f_39368502);
      return m;
   }

   private static void put(Map<C_53395757, BooleanSetting> m, BooleanSetting s, C_53395757... types) {
      for (C_53395757 t : types) {
         m.put(t, s);
      }
   }

   static {
      Arrays.fill(SHOWN, true);
   }
}
