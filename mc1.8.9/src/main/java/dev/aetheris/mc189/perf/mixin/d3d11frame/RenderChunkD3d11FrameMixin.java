package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.perf.Opt;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkD3d11FrameMixin {
   @Unique
   private static final boolean AETHERIS_LAZY_MATRIX = Opt.enabled("lazymatrix");
   @Shadow
   @Final
   @Mutable
   private FloatBuffer f_08102013;

   @Shadow
   private void m_35290162() {
      throw new AssertionError();
   }

   @Inject(
      method = {"initModelviewMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11FrameMatrix(CallbackInfo ci) {
      if (this.f_08102013 == null || ArcFrame.owned && (!AETHERIS_LAZY_MATRIX || !ArcFrame.full())) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"multModelviewMatrix"},
      at = {@At("HEAD")}
   )
   private void aetheris$ensureMatrix(CallbackInfo ci) {
      if (this.f_08102013 == null) {
         this.f_08102013 = C_02041937.m_39839129(16);
         this.m_35290162();
      }
   }
}
