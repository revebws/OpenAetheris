package dev.aetheris.mc189.perf.cull;

import dev.aetheris.mc189.WorldEnd;
import net.minecraft.unmapped.C_42232651;

public final class CullHooks {
   public static C_42232651 nameOnlyTarget;

   private CullHooks() {
   }

   static {
      WorldEnd.onLeave(() -> nameOnlyTarget = null);
   }
}
