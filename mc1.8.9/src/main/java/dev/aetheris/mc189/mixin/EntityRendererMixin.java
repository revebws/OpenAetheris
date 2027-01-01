package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.render.FarPlane;
import dev.aetheris.mc189.render.Fullbright;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_93577926;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererMixin {
   @Shadow
   private Minecraft f_61271335;
   @Shadow
   @Final
   private int[] f_98724726;
   @Shadow
   private float f_67645408;

   @ModifyExpressionValue(
      method = {"setupCameraTransform", "renderWorldPass", "renderCloudsCheck"},
      at = {@At(
         value = "FIELD",
         opcode = 178,
         target = "Lnet/minecraft/util/MathHelper;SQRT_2:F"
      )}
   )
   private float aetheris$farPlane(float factor) {
      return FarPlane.factor(this.f_67645408, factor);
   }

   @Inject(
      method = {"updateLightmap"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;updateDynamicTexture()V"
      )}
   )
   private void aetheris$fullbright(float partialTicks, CallbackInfo ci) {
      Fullbright.beforeLightmapUpload(this.f_98724726);
   }

   @Inject(
      method = {"setupFog"},
      at = {@At("HEAD")}
   )
   private void aetheris$decideFog(int startCoords, float partialTicks, CallbackInfo ci) {
      AetherisCore core = AetherisCore.get();
      if (core != null && !core.modules.video.fog.get()) {
         C_42232651 view = this.f_61271335.m_67314413();
         boolean keep = false;
         if (view != null && this.f_61271335.f_26407825 != null) {
            if (view instanceof C_74425583 && ((C_74425583)view).m_27258118(C_26934808.f_80991810)) {
               keep = true;
            } else {
               C_81592558 block = C_93577926.m_96885764(this.f_61271335.f_26407825, view, partialTicks);
               C_89604096 material = block.m_80029306();
               keep = material == C_89604096.f_99458234 || material == C_89604096.f_70482856;
            }
         }

         AetherisClient.suppressFog = !keep;
      } else {
         AetherisClient.suppressFog = false;
      }
   }
}
