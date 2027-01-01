package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_87711245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_87711245.class})
public abstract class SlotLockContainerMixin {
   private static final int DROP = 4;

   @WrapWithCondition(
      method = {"keyTyped"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/inventory/GuiContainer;handleMouseClick(Lnet/minecraft/inventory/Slot;III)V"
      )}
   )
   private boolean aetheris$mayDrop(C_87711245 screen, C_12356698 slot, int slotId, int button, int type) {
      return type != 4 || !Features.SLOT_LOCK.keeps(slot, Minecraft.m_20213497().f_28396371.f_29439708);
   }
}
