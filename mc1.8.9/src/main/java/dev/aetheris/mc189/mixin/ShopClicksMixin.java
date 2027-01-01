package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_87711245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_87711245.class})
public abstract class ShopClicksMixin {
   private static final int PICK_UP = 0;
   private static final int MIDDLE = 3;
   private static final int GATHER = 6;

   @WrapOperation(
      method = {"mouseClicked", "mouseReleased"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/inventory/GuiContainer;handleMouseClick(Lnet/minecraft/inventory/Slot;III)V"
      )}
   )
   private void aetheris$shopClick(C_87711245 screen, C_12356698 slot, int slotId, int button, int type, Operation<Void> click) {
      if (button == 0 && (type == 0 || type == 6) && Features.SHOP_CLICKS.takes(screen, slot)) {
         if (type == 0) {
            click.call(screen, slot, slotId, 2, 3);
         }
      } else {
         click.call(screen, slot, slotId, button, type);
      }
   }
}
