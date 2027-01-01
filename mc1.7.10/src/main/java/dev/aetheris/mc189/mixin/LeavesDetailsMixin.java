package dev.aetheris.mc189.mixin;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_24384787.class})
public abstract class LeavesDetailsMixin {
   @ModifyArg(
      method = {"loadRenderers"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/block/BlockLeaves;setGraphicsLevel(Z)V"
      )}
   )
   private boolean aetheris$leaves(boolean fancyGraphics) {
      AetherisCore core = AetherisCore.get();
      VideoSettings.Leaves mode = core == null ? VideoSettings.Leaves.GRAPHICS : core.modules.video.leaves.get();
      return mode == VideoSettings.Leaves.GRAPHICS ? fancyGraphics : mode == VideoSettings.Leaves.FANCY;
   }
}
