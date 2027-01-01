package dev.aetheris.mc189.perf.mixin.fboblit;

import dev.aetheris.mc189.perf.fbo.FboBlit;
import dev.aetheris.mc189.replay.ExportSize;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Minecraft.class})
public abstract class MinecraftFboBlitMixin {
   @Redirect(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/shader/Framebuffer;framebufferRender(II)V"
      )}
   )
   private void aetheris$present(C_06196994 framebuffer, int width, int height) {
      if (!ExportSize.show(framebuffer)) {
         FboBlit.present(framebuffer, ExportSize.shownWidth(width), ExportSize.shownHeight(height));
      }
   }
}
