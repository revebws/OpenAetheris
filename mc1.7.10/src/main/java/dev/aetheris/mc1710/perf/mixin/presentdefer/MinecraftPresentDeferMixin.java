package dev.aetheris.mc1710.perf.mixin.presentdefer;

import dev.aetheris.mc1710.perf.present.PresentDefer;
import dev.aetheris.mc189.AetherisClient;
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
   @Shadow
   public String f_97146310;

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;checkWindowResize()V"
      )}
   )
   private void aetheris$markLoopFrame(CallbackInfo ci) {
      PresentDefer.markLoopFrame(AetherisClient.renderedThisLoop());
   }

   @Redirect(
      method = {"checkWindowResize"},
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

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/Minecraft;debug:Ljava/lang/String;",
         opcode = 181,
         shift = Shift.AFTER
      )}
   )
   private void aetheris$presentsLine(CallbackInfo ci) {
      this.f_97146310 = PresentDefer.debugInfo(this.f_97146310);
   }
}
