package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.render.WorldBlur;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_32594356;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class ShadersEntityRendererMixin {
   @Shadow
   @Final
   private Minecraft f_61271335;
   @Shadow
   private boolean f_73581010;
   @Shadow
   private float f_67645408;

   @Shadow
   protected abstract void m_38540407(float var1, int var2);

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/renderer/ActiveRenderInfo;updateRenderInfo(Lnet/minecraft/entity/player/EntityPlayer;Z)V"
      )}
   )
   private void aetheris$shadersBegin(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      Shaders.beginWorld(this.f_61271335, partialTicks, pass);
   }

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/renderer/RenderGlobal;renderWorldBorder(Lnet/minecraft/entity/Entity;F)V"
      )}
   )
   private void aetheris$shadersHand(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      if (Shaders.inWorld()) {
         Shaders.beforeTranslucent(this.f_73581010 ? () -> this.m_38540407(partialTicks, pass) : () -> {});
      }
   }

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
         args = {"ldc=hand"}
      )}
   )
   private void aetheris$shadersComposite(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      Shaders.composite();
      WorldBlur.beforeHand(this.f_61271335, partialTicks);
   }

   @WrapWithCondition(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;renderHand(FI)V"
      )}
   )
   private boolean aetheris$shadersVanillaHand(C_03140863 self, float partialTicks, int pass) {
      return !Shaders.skipVanillaHand();
   }

   @Inject(
      method = {"renderRainSnow"},
      at = {@At("HEAD")}
   )
   private void aetheris$shadersRainDepth(float partialTicks, CallbackInfo ci) {
      Shaders.rainDepth();
   }

   @Inject(
      method = {"setupCameraTransform"},
      at = {@At(
         value = "FIELD",
         opcode = 181,
         target = "Lnet/minecraft/client/renderer/EntityRenderer;farPlaneDistance:F",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$shadersFarPlane(float partialTicks, int pass, CallbackInfo ci) {
      this.f_67645408 = Shaders.farPlane(this.f_67645408, this.f_61271335);
   }

   @ModifyExpressionValue(
      method = {"setupCameraTransform", "renderWorldPass", "renderCloudsCheck"},
      at = {@At(
         value = "FIELD",
         opcode = 178,
         target = "Lnet/minecraft/util/MathHelper;SQRT_2:F"
      )}
   )
   private float aetheris$shadersClipDistance(float factor) {
      float clip = Shaders.clipDistance(this.f_67645408, this.f_61271335);
      return this.f_67645408 > 0.0F && clip > 0.0F ? clip / this.f_67645408 : factor;
   }

   @ModifyArg(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V",
         ordinal = 0
      )},
      index = 3
   )
   private float aetheris$shadersSkyFar(float far) {
      float clip = Shaders.clipDistance(this.f_67645408, this.f_61271335);
      return clip > 0.0F ? clip : far;
   }

   @ModifyArg(
      method = {"updateRenderer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;getLightBrightness(Lnet/minecraft/util/BlockPos;)F"
      )}
   )
   private C_32594356 aetheris$shadersFogLight(C_32594356 pos) {
      return Shaders.fogLightPos(pos, this.f_61271335.m_67314413());
   }

   @ModifyExpressionValue(
      method = {"updateRenderer"},
      at = {@At(
         value = "CONSTANT",
         args = {"floatValue=32.0"}
      )}
   )
   private float aetheris$shadersFogLightChunks(float chunks) {
      return Shaders.fogLightChunks(chunks, this.f_61271335.f_58088711.f_97289845);
   }

   @ModifyExpressionValue(
      method = {"setupFog"},
      at = {@At(
         value = "CONSTANT",
         args = {"floatValue=0.75"}
      )}
   )
   private float aetheris$shadersFogStart(float share) {
      return Shaders.fogStart(share);
   }

   @ModifyArg(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;setFogEnd(F)V",
         ordinal = 4
      )}
   )
   private float aetheris$shadersNetherFogEnd(float end) {
      return Shaders.netherFogEnd(end, this.f_67645408);
   }

   @Inject(
      method = {"renderHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V"
      )}
   )
   private void aetheris$shadersHandDepth(float partialTicks, int pass, CallbackInfo ci) {
      Shaders.handProjection();
   }
}
