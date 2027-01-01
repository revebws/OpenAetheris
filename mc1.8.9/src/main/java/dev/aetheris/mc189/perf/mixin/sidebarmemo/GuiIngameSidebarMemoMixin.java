package dev.aetheris.mc189.perf.mixin.sidebarmemo;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.gui.HudKeep;
import dev.aetheris.mc189.perf.text.SidebarMemo;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GuiIngameSidebarMemoMixin {
   @Inject(
      method = {"renderScoreboard"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$keptSidebar(C_30593188 objective, C_43718703 res, CallbackInfo ci) {
      if (SidebarMemo.on()) {
         if (Features.SCOREBOARD.shown() && (!HudKeep.ON || !HudKeep.begin(6, objective, 0L))) {
            SidebarMemo.draw(((C_97866173)(Object)this).m_17352667(), objective, res);
            if (HudKeep.ON) {
               HudKeep.end(6);
            }
         }

         ci.cancel();
      }
   }
}
