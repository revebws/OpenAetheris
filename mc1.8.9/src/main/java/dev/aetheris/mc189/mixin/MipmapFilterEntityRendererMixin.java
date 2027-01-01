package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.video.MipmapFilter;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class MipmapFilterEntityRendererMixin {
   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
         args = {"ldc=destroyProgress"}
      )}
   )
   private void aetheris$blockAtlas(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      MipmapFilter.beforeBlockDamage();
   }
}
