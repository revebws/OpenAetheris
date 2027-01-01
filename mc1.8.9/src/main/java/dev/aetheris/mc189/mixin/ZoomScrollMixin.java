package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_87542771;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class ZoomScrollMixin {
   @WrapWithCondition(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/InventoryPlayer;changeCurrentItem(I)V"
      )}
   )
   private boolean aetheris$zoomScroll(C_87542771 inventory, int direction) {
      return !Features.ZOOM.scrolled(direction) && !Features.CHAT.scrolled(direction);
   }
}
