package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_85740840.class})
public abstract class ClosedScreenInputMixin {
   @Shadow
   protected Minecraft f_78495264;
   @Unique
   private C_85740840 aetheris$open;

   @Inject(
      method = {"handleInput"},
      at = {@At("HEAD")}
   )
   private void aetheris$begin(CallbackInfo ci) {
      this.aetheris$open = this.f_78495264.f_70816363;
   }

   @WrapOperation(
      method = {"handleInput"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/input/Mouse;next()Z",
         remap = false
      ), @At(
         value = "INVOKE",
         target = "Lorg/lwjgl/input/Keyboard;next()Z",
         remap = false
      )}
   )
   private boolean aetheris$whileOpen(Operation<Boolean> next) {
      return this.f_78495264.f_70816363 == this.aetheris$open && next.call();
   }
}
