package dev.aetheris.mc189.perf.limits;

import dev.aetheris.mc189.perf.PerfConfig;

public final class EntityLimits {
   private static final boolean FAST = "fast".equalsIgnoreCase(System.getProperty("aetheris.entlimits.preset"));
   public static final double ARMOR_SQ = PerfConfig.distanceSq("aetheris.entlimits.armorDistance", FAST ? 48.0 : 0.0);
   public static final double HELD_SQ = PerfConfig.distanceSq("aetheris.entlimits.heldItemDistance", FAST ? 48.0 : 0.0);
   public static final double GLINT_SQ = PerfConfig.distanceSq("aetheris.entlimits.glintDistance", FAST ? 24.0 : 0.0);
   public static final double NAMETAG_SQ = PerfConfig.distanceSq("aetheris.entlimits.nameTagDistance", FAST ? 48.0 : 0.0);
   public static final double SHADOW_SQ = PerfConfig.distanceSq("aetheris.entlimits.shadowDistance", FAST ? 12.0 : 0.0);
   public static final boolean ANY = ARMOR_SQ != Double.POSITIVE_INFINITY
      || HELD_SQ != Double.POSITIVE_INFINITY
      || GLINT_SQ != Double.POSITIVE_INFINITY
      || NAMETAG_SQ != Double.POSITIVE_INFINITY
      || SHADOW_SQ != Double.POSITIVE_INFINITY;
   public static double currentDistSq;

   private EntityLimits() {
   }
}
