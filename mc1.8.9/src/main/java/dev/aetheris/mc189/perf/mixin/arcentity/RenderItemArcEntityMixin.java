package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_84615110.class})
public abstract class RenderItemArcEntityMixin {
   @Inject(
      method = {"renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/resources/model/IBakedModel;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcItem(C_88708284 stack, C_41102159 model, CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null && c.item((C_84615110)(Object)this, stack, model)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderModel(Lnet/minecraft/client/resources/model/IBakedModel;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcGlintLayer(C_41102159 model, int color, CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.glintItem(color);
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/resources/model/IBakedModel;)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$arcItemDone(C_88708284 stack, C_41102159 model, CallbackInfo ci) {
      EntityCapture.ctx().itemDone();
   }
}
