package dev.aetheris.mc189.perf.mixin.lightmemo;

import dev.aetheris.mc189.perf.light.TileLight;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_73390696.class})
public abstract class TileEntityRendererDispatcherLightMemoMixin {
   @Redirect(
      method = {"renderTileEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;getCombinedLight(Lnet/minecraft/util/BlockPos;I)I"
      )}
   )
   private int aetheris$keptTileLight(C_64041439 world, C_32594356 pos, int lightValue, C_40735137 tile, float partialTicks, int destroyStage) {
      return ((TileLight)tile).aetheris$combinedLight(world, pos, lightValue);
   }
}
