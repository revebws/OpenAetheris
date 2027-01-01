package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.arc.EntityMods;
import dev.aetheris.mc189.render.HurtTint;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_71252617.class})
public abstract class RendererLivingEntityArcEntityMixin {
   @Shadow
   protected abstract int m_42124033(C_74425583 var1, float var2, float var3);

   @Inject(
      method = {"setBrightness"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcBrightness(C_74425583 entity, float partialTicks, boolean combineTextures, CallbackInfoReturnable<Boolean> cir) {
      EntityCapture cap = EntityCapture.recording();
      if (cap != null) {
         int c = CaptureFast.ON ? 0 : this.m_42124033(entity, entity.m_95186532(partialTicks), partialTicks);
         boolean multiplier = (c >> 24 & 0xFF) > 0;
         boolean hurt = entity.f_51635995 > 0 || entity.f_74213954 > 0;
         if (multiplier || hurt && combineTextures) {
            if (EntityMods.TINT) {
               cap.abort("another mod changes the colour");
               cir.setReturnValue(false);
            } else {
               if (hurt) {
                  cap.overlay(HurtTint.r, HurtTint.g, HurtTint.b, HurtTint.a);
               } else {
                  cap.overlay((c >> 16 & 0xFF) / 255.0F, (c >> 8 & 0xFF) / 255.0F, (c & 0xFF) / 255.0F, 1.0F - (c >> 24 & 0xFF) / 255.0F);
               }

               cir.setReturnValue(true);
            }
         } else {
            cir.setReturnValue(false);
         }
      }
   }

   @Inject(
      method = {"unsetBrightness"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcUnsetBrightness(CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.clearOverlay();
         ci.cancel();
      }
   }
}
