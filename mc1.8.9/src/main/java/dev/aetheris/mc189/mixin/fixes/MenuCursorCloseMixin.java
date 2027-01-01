package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.MenuCursor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43177000;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class MenuCursorCloseMixin {
   @Shadow
   private Minecraft f_19313046;

   @Inject(
      method = {"handleCloseWindow"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityPlayerSP;closeScreenAndDropStack()V"
      )}
   )
   private void aetheris$cursor(C_43177000 packet, CallbackInfo ci) {
      MenuCursor.closing(this.f_19313046.f_70816363);
   }
}
