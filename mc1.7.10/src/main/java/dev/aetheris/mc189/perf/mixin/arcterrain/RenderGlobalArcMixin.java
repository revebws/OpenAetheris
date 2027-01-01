package dev.aetheris.mc189.perf.mixin.arcterrain;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_24384787.class},
   priority = 500
)
public abstract class RenderGlobalArcMixin {
   @Shadow
   private C_68333747[] f_67276190;
   @Shadow
   private int f_82103577;
   @Shadow
   private int f_04209547;
   @Shadow
   private int f_36712546;
   @Shadow
   private int f_72694966;
   @Unique
   private final int[] aetheris$counted = new int[4];

   @Inject(
      method = {"renderChunks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$draw(int start, int end, int pass, double partialTicks, CallbackInfoReturnable<Integer> cir) {
      if (ArcTerrainBridge.active()) {
         int[] n = this.aetheris$counted;
         int drawn = ArcTerrainBridge.draw(this.f_67276190, pass, partialTicks, n);
         if (pass == 0) {
            this.f_82103577 = this.f_82103577 + n[0];
            this.f_04209547 = this.f_04209547 + n[1];
            this.f_36712546 = this.f_36712546 + n[2];
            this.f_72694966 = this.f_72694966 + n[3];
         }

         cir.setReturnValue(drawn);
      }
   }

   @ModifyExpressionValue(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/OpenGlCapabilities;glArbOcclusionQuery()Z"
      )}
   )
   private boolean aetheris$noQueries(boolean supported) {
      return supported && !ArcTerrainBridge.PLANNED;
   }
}
