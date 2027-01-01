package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.arc.ParallelEntities;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_97645581;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_02954055.class})
public abstract class LayerArmorBaseCapFastMixin {
   @Shadow
   private C_22168528 m_65756359(C_97645581 item, boolean legs, String suffix) {
      throw new AssertionError();
   }

   @Redirect(
      method = {"renderLayer", "getArmorResource(Lnet/minecraft/item/ItemArmor;Z)Lnet/minecraft/util/ResourceLocation;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/layers/LayerArmorBase;getArmorResource(Lnet/minecraft/item/ItemArmor;ZLjava/lang/String;)Lnet/minecraft/util/ResourceLocation;"
      )}
   )
   private C_22168528 aetheris$capArmorTexture(C_02954055 self, C_97645581 item, boolean legs, String suffix) {
      C_22168528 r = CaptureFast.armorTexture(item, legs, suffix);
      if (r == null) {
         if (ParallelEntities.onHelper()) {
            ParallelEntities.refuseShared("armour texture not looked up yet");
         }

         r = this.m_65756359(item, legs, suffix);
         CaptureFast.rememberArmorTexture(item, legs, suffix, r);
      }

      return r;
   }
}
