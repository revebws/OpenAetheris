package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_63022874;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_63022874.class})
public abstract class SkinUploadJoinMixin {
   @Inject(
      method = {"loadTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/SimpleTexture;loadTexture(Lnet/minecraft/client/resources/IResourceManager;)V"
      )}
   )
   private void aetheris$beginDefault(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.PLACEHOLDER);
   }

   @Inject(
      method = {"loadTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/SimpleTexture;loadTexture(Lnet/minecraft/client/resources/IResourceManager;)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$endDefault(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.PLACEHOLDER);
   }

   @Inject(
      method = {"checkTextureUploaded"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginUpload(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.SKINUPLOAD);
   }

   @Inject(
      method = {"checkTextureUploaded"},
      at = {@At("RETURN")}
   )
   private void aetheris$endUpload(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.SKINUPLOAD);
   }
}
