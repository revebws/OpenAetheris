package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.gui.StartPicture;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class LoadingScreenMixin {
   @Inject(
      method = {"createDisplay"},
      at = {@At("RETURN")}
   )
   private void aetheris$window(CallbackInfo ci) {
      StartPicture.early();
   }

   @WrapMethod(
      method = {"drawSplashScreen"}
   )
   private void aetheris$landscape(C_82920792 textures, Operation<Void> original) {
      if (!StartPicture.show((Minecraft)(Object)this)) {
         original.call(textures);
      }
   }

   @Inject(
      method = {"startGame"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;checkGLError(Ljava/lang/String;)V"
      )},
      expect = 3
   )
   private void aetheris$step(CallbackInfo ci) {
      StartPicture.step();
   }
}
