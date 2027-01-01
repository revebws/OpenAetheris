package dev.aetheris.mc189.perf.mixin.blitskip;

import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.fbo.FboBlit;
import dev.aetheris.mc189.perf.present.PresentDefer;
import dev.aetheris.mc189.replay.ExportSize;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Minecraft.class})
public abstract class MinecraftBlitSkipMixin {
   @Unique
   private static final boolean FBOBLIT = PerfConfig.bool("aetheris.fboblit", false);

   @Redirect(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;clear(I)V"
      )}
   )
   private void aetheris$frameStartClear(int mask) {
      if (PresentDefer.decideFrame() || !C_16155876.m_16091954() || PresentDefer.blitSkipAbOff) {
         C_37925375.m_10221654(mask);
      }
   }

   @Redirect(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/shader/Framebuffer;framebufferRender(II)V"
      )}
   )
   private void aetheris$present(C_06196994 framebuffer, int width, int height) {
      if (PresentDefer.frameDeferred() && C_16155876.m_16091954() && !PresentDefer.blitSkipAbOff) {
         FboBlit.stateOnly(width, height);
         PresentDefer.countBlitSkip();
      } else if (!ExportSize.show(framebuffer)) {
         int shownWidth = ExportSize.shownWidth(width);
         int shownHeight = ExportSize.shownHeight(height);
         if (FBOBLIT) {
            FboBlit.present(framebuffer, shownWidth, shownHeight);
         } else {
            framebuffer.m_00265154(shownWidth, shownHeight);
         }
      }
   }
}
