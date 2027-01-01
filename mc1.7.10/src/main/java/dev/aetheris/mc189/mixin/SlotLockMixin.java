package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_97929192;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class SlotLockMixin {
   @WrapWithCondition(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;dropOneItem(Z)Lnet/minecraft/entity/item/EntityItem;"
      )}
   )
   private boolean aetheris$mayDrop(C_97929192 player, boolean all) {
      return !Features.SLOT_LOCK.keepsHeld((Minecraft)(Object)this);
   }
}
