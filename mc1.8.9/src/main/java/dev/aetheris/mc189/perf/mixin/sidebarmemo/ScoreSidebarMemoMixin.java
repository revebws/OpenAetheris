package dev.aetheris.mc189.perf.mixin.sidebarmemo;

import dev.aetheris.mc189.perf.text.SidebarMemo;
import net.minecraft.unmapped.C_25287165;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_25287165.class})
public abstract class ScoreSidebarMemoMixin {
   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void aetheris$sidebarScore(CallbackInfo ci) {
      SidebarMemo.changed();
   }
}
