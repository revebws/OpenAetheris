package dev.aetheris.mc189.perf.mixin.vertexfast;

import dev.aetheris.mc189.perf.vertex.VertexPlan;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_28271920;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_26773790.class})
public abstract class VertexFormatPlanMixin implements VertexPlan.Holder {
   @Unique
   private VertexPlan aetheris$kept;

   @Override
   public VertexPlan aetheris$plan() {
      VertexPlan p = this.aetheris$kept;
      if (p == null) {
         p = new VertexPlan((C_26773790)(Object)this);
         this.aetheris$kept = p;
      }

      return p;
   }

   @Inject(
      method = {"addElement"},
      at = {@At("RETURN")}
   )
   private void aetheris$added(C_28271920 element, CallbackInfoReturnable<C_26773790> cir) {
      this.aetheris$kept = null;
   }

   @Inject(
      method = {"clear"},
      at = {@At("RETURN")}
   )
   private void aetheris$cleared(CallbackInfo ci) {
      this.aetheris$kept = null;
   }

   @Inject(
      method = {"<init>(Lnet/minecraft/client/renderer/vertex/VertexFormat;)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$copied(C_26773790 from, CallbackInfo ci) {
      this.aetheris$kept = null;
   }
}
