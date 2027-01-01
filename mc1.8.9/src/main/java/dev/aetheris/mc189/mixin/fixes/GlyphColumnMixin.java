package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.GlyphSize;
import net.minecraft.unmapped.C_23014920;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
   value = {C_23014920.class},
   priority = 10000
)
public abstract class GlyphColumnMixin {
   @ModifyVariable(
      method = {"renderUnicodeChar"},
      at = {@At("STORE")},
      index = 4,
      require = 0
   )
   private int aetheris$drawnFrom(int column) {
      return GlyphSize.repaired(column);
   }

   @ModifyVariable(
      method = {"getCharWidth"},
      at = {@At("STORE")},
      index = 3,
      require = 0
   )
   private int aetheris$measuredFrom(int column) {
      return GlyphSize.repaired(column);
   }
}
