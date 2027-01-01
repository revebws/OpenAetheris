package dev.aetheris.mc189.perf.mixin.quads;

import dev.aetheris.mc189.perf.vertex.QuadData;
import dev.aetheris.mc189.perf.vertex.QuadWriter;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin({C_47540058.class})
public abstract class ParticleQuadMixin {
   @Shadow
   protected float f_45507822;
   @Shadow
   protected float f_10605225;
   @Shadow
   protected float f_07440167;
   @Shadow
   protected float f_74699285;

   @Inject(
      method = {"renderParticle"},
      cancellable = true,
      require = 0,
      locals = LocalCapture.CAPTURE_FAILSOFT,
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/WorldRenderer;pos(DDD)Lnet/minecraft/client/renderer/WorldRenderer;"
      )}
   )
   private void aetheris$quad(
      C_93396801 wr,
      C_42232651 view,
      float delta,
      float rx,
      float uy,
      float rz,
      float ux,
      float uz,
      CallbackInfo ci,
      float u0,
      float u1,
      float v0,
      float v1,
      float scale,
      float x,
      float y,
      float z,
      int light,
      int high,
      int low
   ) {
      int[] data = QuadWriter.begin(wr, true);
      if (data != null) {
         int color = QuadData.color(this.f_45507822, this.f_10605225, this.f_07440167, this.f_74699285);
         float left = x - rx * scale;
         float right = x + rx * scale;
         float near = z - rz * scale;
         float far = z + rz * scale;
         float bottom = y - uy * scale;
         float top = y + uy * scale;
         float dx = ux * scale;
         float dz = uz * scale;
         light = high << 16 | low & 65535;
         QuadData.particle(data, 0, left - dx, bottom, near - dz, u1, v1, color, light);
         QuadData.particle(data, 7, left + dx, top, near + dz, u1, v0, color, light);
         QuadData.particle(data, 14, right + dx, top, far + dz, u0, v0, color, light);
         QuadData.particle(data, 21, right - dx, bottom, far - dz, u0, v1, color, light);
         if (QuadWriter.submit(wr, data)) {
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"renderParticle"},
      at = {@At("RETURN")}
   )
   private void aetheris$verify(C_93396801 wr, C_42232651 view, float delta, float rx, float uy, float rz, float ux, float uz, CallbackInfo ci) {
      if (QuadWriter.CHECK) {
         QuadWriter.verify(wr);
      }
   }
}
