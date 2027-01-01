package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_50148095;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_50148095.class})
public abstract class LayerCustomHeadParallelMixin {
   @Redirect(
      method = {"doRenderLayer"},
      at = {@At(
         value = "FIELD",
         opcode = 178,
         target = "Lnet/minecraft/client/renderer/tileentity/TileEntitySkullRenderer;instance:Lnet/minecraft/client/renderer/tileentity/TileEntitySkullRenderer;"
      )}
   )
   private C_29751036 aetheris$parSkull() {
      return ParallelEntities.window ? ParallelEntities.skullRenderer() : C_29751036.f_94471882;
   }
}
