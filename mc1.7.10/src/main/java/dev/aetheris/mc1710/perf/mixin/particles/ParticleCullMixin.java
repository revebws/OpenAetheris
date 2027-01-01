package dev.aetheris.mc1710.perf.mixin.particles;

import dev.aetheris.mc1710.perf.cull.ParticleCull;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_47540058.class})
public abstract class ParticleCullMixin {
   @Shadow
   protected float f_11203543;

   @Inject(
      method = {"renderParticle(Lnet/minecraft/client/renderer/OldTessellator;FFFFFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$cull(C_96603444 tesselator, float tickDelta, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY, CallbackInfo ci) {
      C_47540058 self = (C_47540058)(Object)this;
      float x = (float)(self.f_59999765 + (self.f_78826675 - self.f_59999765) * tickDelta - C_47540058.f_37914722);
      float y = (float)(self.f_90348373 + (self.f_31030949 - self.f_90348373) * tickDelta - C_47540058.f_59479165);
      float z = (float)(self.f_88346412 + (self.f_97691941 - self.f_88346412) * tickDelta - C_47540058.f_68501249);
      if (!ParticleCull.visible(FrustumAccessor.aetheris$instance(), x, y, z, this.f_11203543)) {
         ci.cancel();
      }
   }
}
