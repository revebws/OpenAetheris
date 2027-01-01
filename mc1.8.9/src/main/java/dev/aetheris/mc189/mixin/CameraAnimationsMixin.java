package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
public abstract class CameraAnimationsMixin {
   @Shadow
   private Minecraft f_61271335;
   @Unique
   private int aetheris$sneakEntity;
   @Unique
   private int aetheris$sneakTick;
   @Unique
   private float aetheris$sneakPrev;
   @Unique
   private float aetheris$sneakNow;

   @ModifyExpressionValue(
      method = {"orientCamera", "renderWorldDirections"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;getEyeHeight()F"
      )},
      require = 2
   )
   private float aetheris$sneakCamera(float eye, float partialTicks) {
      C_42232651 entity = this.f_61271335.m_67314413();
      AnimationsModule animations = AnimationsModule.active();
      if (animations != null && animations.sneak.get() && entity == this.f_61271335.f_28396371 && !this.f_61271335.f_28396371.m_18110524()) {
         boolean sneaking = entity.m_40164672();
         int tick = entity.f_41909716;
         if (this.aetheris$sneakEntity == entity.m_27036738() && tick >= this.aetheris$sneakTick && tick - this.aetheris$sneakTick <= 20) {
            for (int t = this.aetheris$sneakTick; t < tick; t++) {
               this.aetheris$sneakPrev = this.aetheris$sneakNow;
               this.aetheris$sneakNow = sneaking ? 0.08F : this.aetheris$sneakNow * 0.4F;
            }
         } else {
            this.aetheris$sneakPrev = this.aetheris$sneakNow = sneaking ? 0.08F : 0.0F;
         }

         this.aetheris$sneakEntity = entity.m_27036738();
         this.aetheris$sneakTick = tick;
         float offset = this.aetheris$sneakPrev + (this.aetheris$sneakNow - this.aetheris$sneakPrev) * partialTicks;
         return eye + (sneaking ? 0.08F : 0.0F) - offset;
      } else {
         this.aetheris$sneakEntity = 0;
         return eye;
      }
   }
}
