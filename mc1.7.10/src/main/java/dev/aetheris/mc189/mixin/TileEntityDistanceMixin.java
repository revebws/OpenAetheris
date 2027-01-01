package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.settings.ClientLimits;
import net.minecraft.unmapped.C_40735137;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(
   value = {C_40735137.class},
   priority = 500
)
public abstract class TileEntityDistanceMixin {
   @Overwrite
   public double m_63676680() {
      return Math.min(4096.0, ClientLimits.blockEntitySq);
   }
}
