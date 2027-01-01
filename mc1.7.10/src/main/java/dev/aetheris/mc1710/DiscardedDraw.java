package dev.aetheris.mc1710;

import dev.aetheris.mc1710.mixin.OldTessellatorAccessor;
import net.minecraft.unmapped.C_96603444;

public final class DiscardedDraw {
   private DiscardedDraw() {
   }

   public static int of(C_96603444 t) {
      OldTessellatorAccessor inside = (OldTessellatorAccessor)t;
      inside.aetheris$drawing(false);
      inside.aetheris$reset();
      return 0;
   }
}
