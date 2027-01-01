package dev.aetheris.mc189.perf.mixin.arcterrain;

import dev.aetheris.mc189.arc.ArcTerrainBridge;
import java.util.List;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_77523700;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_24384787.class})
public abstract class RenderGlobalArcMixin {
   @Shadow
   private List<?> f_68578288;
   @Shadow
   private C_17334338 f_43838812;
   @Shadow
   private double f_89698788;
   @Shadow
   private double f_95277524;
   @Shadow
   private double f_79275888;

   @Inject(
      method = {"renderBlockLayer(Lnet/minecraft/util/EnumWorldBlockLayer;DILnet/minecraft/entity/Entity;)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcTerrain(C_77523700 layer, double partialTicks, int pass, C_42232651 entity, CallbackInfoReturnable<Integer> cir) {
      if (ArcTerrainBridge.active()) {
         if (layer == C_77523700.f_89803079) {
            double dx = entity.f_78826675 - this.f_89698788;
            double dy = entity.f_31030949 - this.f_95277524;
            double dz = entity.f_97691941 - this.f_79275888;
            if (dx * dx + dy * dy + dz * dz > 1.0) {
               this.f_89698788 = entity.f_78826675;
               this.f_95277524 = entity.f_31030949;
               this.f_79275888 = entity.f_97691941;
               int i = 0;
               int n = 0;

               for (int size = this.f_68578288.size(); n < size; n++) {
                  C_68333747 rc = ((RenderInfoAccessor)this.f_68578288.get(n)).aetheris$renderChunk();
                  if (rc.f_58593050.m_52089444(layer) && i++ < 15) {
                     this.f_43838812.m_03065058(rc);
                  }
               }
            }
         }

         cir.setReturnValue(ArcTerrainBridge.renderLayer(this.f_68578288, layer, partialTicks, entity));
      }
   }
}
