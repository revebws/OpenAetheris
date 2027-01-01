package dev.aetheris.mc1710.mixin;

import dev.aetheris.mc189.fixes.ServerPack;
import net.minecraft.unmapped.C_71803183;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.minecraft.util.HttpUtil__82258824"}
)
abstract class ServerPackScreenMixin {
   @Shadow
   @Final
   C_71803183 f_59125717;

   @Inject(
      method = {"run"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Throwable;printStackTrace()V"
      )}
   )
   private void aetheris$failed(CallbackInfo ci) {
      if (this.f_59125717 != null) {
         this.f_59125717.m_86381376();
      }

      ServerPack.tell();
   }
}
