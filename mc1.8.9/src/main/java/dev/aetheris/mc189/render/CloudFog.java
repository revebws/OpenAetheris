package dev.aetheris.mc189.render;

import dev.aetheris.core.AetherisCore;

public final class CloudFog {
   public static boolean clouds;
   public static float lastEnd;

   private CloudFog() {
   }

   public static float blocks() {
      AetherisCore core = AetherisCore.get();
      return core == null ? 0.0F : core.modules.video.cloudDistance.getInt() * 16.0F;
   }
}
