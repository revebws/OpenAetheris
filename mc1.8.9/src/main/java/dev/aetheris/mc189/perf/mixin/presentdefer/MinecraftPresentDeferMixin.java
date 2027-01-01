package dev.aetheris.mc189.perf.mixin.presentdefer;

import dev.aetheris.mc189.perf.present.PresentDefer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftPresentDeferMixin {
   @Shadow
   private static int f_78126936;

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;updateDisplay()V"
      )}
   )
   private void aetheris$markLoopFrame(CallbackInfo ci) {
      PresentDefer.markLoopFrame();
   }

   @Redirect(
      method = {"updateDisplay"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/Display;update()V",
         remap = false
      )}
   )
   private void aetheris$update() {
      PresentDefer.update((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/Minecraft;debugFPS:I",
         opcode = 179,
         shift = Shift.AFTER
      )}
   )
   private void aetheris$gpuFrames(CallbackInfo ci) {
      f_78126936 = PresentDefer.onDebugFps(f_78126936);
   }
}
