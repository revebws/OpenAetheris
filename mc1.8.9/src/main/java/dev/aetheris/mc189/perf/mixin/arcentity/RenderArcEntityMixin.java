package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.ArcEntityKind;
import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_53593123.class})
public abstract class RenderArcEntityMixin implements ArcEntityKind {
   @Unique
   private int aetheris$arcKind;

   @Override
   public int aetheris$arcKind() {
      return this.aetheris$arcKind;
   }

   @Override
   public void aetheris$setArcKind(int kind) {
      this.aetheris$arcKind = kind;
   }

   @Inject(
      method = {"doRender"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcEndCapture(C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.end();
         if (c.aborted() || EntityCapture.noVanilla) {
            ci.cancel();
         }
      }
   }
}
