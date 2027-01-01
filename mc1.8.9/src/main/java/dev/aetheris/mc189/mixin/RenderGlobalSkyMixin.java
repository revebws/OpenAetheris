package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_54305154;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalSkyMixin {
   @Unique
   private static final boolean aetheris$BELOW_PLANE = Boolean.getBoolean("aetheris.customsky.belowplane");
   @Unique
   private boolean aetheris$layersDrawn;

   @Inject(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/multiplayer/WorldClient;getRainStrength(F)F"
      )}
   )
   private void aetheris$customSky(float partialTicks, int pass, CallbackInfo ci) {
      this.aetheris$layersDrawn = Features.SKY.render(Minecraft.m_20213497(), partialTicks, 770, 1) && !aetheris$BELOW_PLANE;
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lnet/minecraft/client/renderer/GlStateManager;callList(I)V"
      )}
   )
   private boolean aetheris$belowPlaneList(int list) {
      return !this.aetheris$layersDrawn;
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lnet/minecraft/client/renderer/vertex/VertexBuffer;drawArrays(I)V"
      )}
   )
   private boolean aetheris$belowPlaneVbo(C_54305154 vbo, int mode) {
      return !this.aetheris$layersDrawn;
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"
      )}
   )
   private boolean aetheris$belowBox(C_96603444 t) {
      if (this.aetheris$layersDrawn) {
         t.m_74061400().m_21091689();
         t.m_74061400().m_69412163();
      }

      return !this.aetheris$layersDrawn;
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lnet/minecraft/client/renderer/GlStateManager;callList(I)V"
      )}
   )
   private boolean aetheris$belowHorizon(int list) {
      return !this.aetheris$layersDrawn;
   }

   @WrapOperation(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"
      )}
   )
   private void aetheris$sun(C_82920792 tm, C_22168528 sun, Operation<Void> original, float partialTicks, int pass) {
      if (!Features.SKY.bindCelestial(true, partialTicks)) {
         original.call(tm, sun);
      }
   }

   @WrapOperation(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"
      )}
   )
   private void aetheris$moon(C_82920792 tm, C_22168528 moon, Operation<Void> original, float partialTicks, int pass) {
      if (!Features.SKY.bindCelestial(false, partialTicks)) {
         original.call(tm, moon);
      }
   }

   @Inject(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lnet/minecraft/client/renderer/GlStateManager;disableTexture2D()V"
      )}
   )
   private void aetheris$celestialDone(float partialTicks, int pass, CallbackInfo ci) {
      Features.SKY.endCelestial();
   }

   @Inject(
      method = {"renderSkyEnd"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/renderer/GlStateManager;depthMask(Z)V"
      )}
   )
   private void aetheris$customSkyEnd(CallbackInfo ci) {
      Features.SKY.render(Minecraft.m_20213497(), 1.0F, 770, 771);
   }
}
