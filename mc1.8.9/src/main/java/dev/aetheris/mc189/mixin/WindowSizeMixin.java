package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.ExportSize;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class WindowSizeMixin {
   @Shadow
   private boolean f_96101654;
   @Shadow
   public int f_31800787;
   @Shadow
   public int f_74192110;

   @Shadow
   protected abstract void m_60801884(int var1, int var2);

   @Inject(
      method = {"checkWindowResize"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$exportSize(CallbackInfo ci) {
      if (ExportSize.check((Minecraft)(Object)this)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"checkWindowResize"},
      at = {@At("TAIL")}
   )
   private void aetheris$realSize(CallbackInfo ci) {
      if (!this.f_96101654) {
         int w = Display.getWidth();
         int h = Display.getHeight();
         if ((w != this.f_31800787 || h != this.f_74192110) && w > 0 && h > 0) {
            this.m_60801884(w, h);
         }
      }
   }
}
