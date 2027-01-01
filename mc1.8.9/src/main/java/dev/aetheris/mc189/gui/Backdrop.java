package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;

public final class Backdrop {
   private Backdrop() {
   }

   public static int alpha(int designed) {
      AetherisCore core = AetherisCore.get();
      int p = core == null ? 60 : core.modules.client.menuOpacity.getInt();
      int d = 75;
      if (p == d) {
         return designed;
      } else {
         return p < d ? Math.round((float)designed * p / d) : Math.round(designed + (float)(255 - designed) * (p - d) / (100 - d));
      }
   }

   public static int colour(int argb) {
      return alpha(argb >>> 24) << 24 | argb & 16777215;
   }
}
