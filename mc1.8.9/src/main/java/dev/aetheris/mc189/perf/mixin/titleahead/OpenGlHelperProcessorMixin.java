package dev.aetheris.mc189.perf.mixin.titleahead;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.boot.TitleAhead;
import net.minecraft.unmapped.C_16155876;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.Processor;

@Mixin({C_16155876.class})
public abstract class OpenGlHelperProcessorMixin {
   @Shadow
   private static String f_07301156;

   @WrapOperation(
      method = {"initializeTextures"},
      at = {@At(
         value = "INVOKE",
         target = "Loshi/hardware/HardwareAbstractionLayer;getProcessors()[Loshi/hardware/Processor;",
         remap = false
      )}
   )
   private static Processor[] aetheris$beside(HardwareAbstractionLayer hardware, Operation<Processor[]> original) {
      TitleAhead.start(() -> {
         Processor[] all = original.call(hardware);
         return String.format("%dx %s", all.length, all[0]).replaceAll("\\s+", " ");
      });
      return new Processor[0];
   }

   @Inject(
      method = {"getCpu"},
      at = {@At("HEAD")}
   )
   private static void aetheris$processor(CallbackInfoReturnable<String> ci) {
      if (f_07301156 == null) {
         f_07301156 = TitleAhead.processor();
      }
   }
}
