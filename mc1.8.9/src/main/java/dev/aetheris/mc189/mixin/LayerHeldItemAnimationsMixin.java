package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.InventoryPose;
import dev.aetheris.mc189.OldItemPose;
import dev.aetheris.mc189.arc.ItemDirect;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_42537896;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_83604618.C_68196853;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_42537896.class})
public abstract class LayerHeldItemAnimationsMixin {
   @WrapWithCondition(
      method = {"doRenderLayer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms$TransformType;)V"
      )}
   )
   private boolean aetheris$oldPose(C_35412243 renderer, C_74425583 entity, C_88708284 stack, C_68196853 transform) {
      AnimationsModule a = AnimationsModule.active();
      return (
            a == null
               || !a.thirdPerson.get()
               || !(entity instanceof C_23527099)
               || !OldItemPose.thirdPerson(renderer, entity, stack, a, InventoryPose.active(entity))
         )
         && (!ItemDirect.ON || !ItemDirect.held(renderer, entity, stack, transform));
   }
}
