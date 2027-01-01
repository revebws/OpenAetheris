package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import net.minecraft.unmapped.C_15723796;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_15723796.class})
public abstract class GuiAchievementD3d11FrameMixin {
   @Inject(
      method = {"updateAchievementWindow"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11FrameToast(CallbackInfo ci) {
      if (ArcFrame.replaced) {
         ci.cancel();
      }
   }
}
