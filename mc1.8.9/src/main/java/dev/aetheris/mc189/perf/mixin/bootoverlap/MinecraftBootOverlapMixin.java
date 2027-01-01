package dev.aetheris.mc189.perf.mixin.bootoverlap;

import dev.aetheris.mc189.perf.boot.BootOverlap;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_32220415;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftBootOverlapMixin {
   @Redirect(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/init/Bootstrap;register()V"
      )}
   )
   private void aetheris$registerInBackground() {
      BootOverlap.start(C_32220415::m_84022598);
   }

   @Inject(
      method = {"startGame"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;createDisplay()V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$joinBootstrap(CallbackInfo ci) {
      BootOverlap.join();
   }
}
