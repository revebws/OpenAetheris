package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_81523983;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_81523983.class})
public abstract class DropAnimationsMixin {
   @WrapWithCondition(
      method = {"m_34765557"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;rotate(FFFF)V"
      )}
   )
   private boolean aetheris$faceCamera(
      float angle, float x, float y, float z, C_06774341 entity, double dx, double dy, double dz, float partial, C_41102159 model
   ) {
      AnimationsModule a = AnimationsModule.active();
      if (a != null && a.drops.get() && !model.m_39719062()) {
         C_32232284 camera = Minecraft.m_20213497().m_64046137();
         C_37925375.m_51248307(180.0F - camera.f_72637476, 0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(-camera.f_56957493, 1.0F, 0.0F, 0.0F);
         C_37925375.m_77345436(1.0F, 1.0F, 0.01F);
         return false;
      } else {
         return true;
      }
   }
}
