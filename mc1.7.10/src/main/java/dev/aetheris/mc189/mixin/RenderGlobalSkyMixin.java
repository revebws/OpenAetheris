package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc1710.DiscardedDraw;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24384787;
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
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/multiplayer/WorldClient;getRainStrength(F)F"
      )}
   )
   private void aetheris$customSky(float partialTicks, CallbackInfo ci) {
      this.aetheris$layersDrawn = Features.SKY.render(Minecraft.m_20213497(), partialTicks, 770, 1) && !aetheris$BELOW_PLANE;
   }

   @WrapWithCondition(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V",
         remap = false
      )}
   )
   private boolean aetheris$belowPlaneList(int list) {
      return !this.aetheris$layersDrawn;
   }

   @WrapOperation(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 4,
         target = "Lnet/minecraft/client/renderer/OldTessellator;draw()I"
      )}
   )
   private int aetheris$belowBox(C_96603444 t, Operation<Integer> original) {
      return this.aetheris$layersDrawn ? DiscardedDraw.of(t) : original.call(t);
   }

   @WrapWithCondition(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V",
         remap = false
      )}
   )
   private boolean aetheris$belowHorizon(int list) {
      return !this.aetheris$layersDrawn;
   }

   @WrapOperation(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"
      )}
   )
   private void aetheris$sun(C_82920792 tm, C_22168528 sun, Operation<Void> original, float partialTicks) {
      if (!Features.SKY.bindCelestial(true, partialTicks)) {
         original.call(tm, sun);
      }
   }

   @WrapOperation(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"
      )}
   )
   private void aetheris$moon(C_82920792 tm, C_22168528 moon, Operation<Void> original, float partialTicks) {
      if (!Features.SKY.bindCelestial(false, partialTicks)) {
         original.call(tm, moon);
      }
   }

   @Inject(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;getStarBrightness(F)F"
      )}
   )
   private void aetheris$celestialDone(float partialTicks, CallbackInfo ci) {
      Features.SKY.endCelestial();
   }

   @Inject(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lorg/lwjgl/opengl/GL11;glDepthMask(Z)V",
         remap = false
      )}
   )
   private void aetheris$customSkyEnd(float partialTicks, CallbackInfo ci) {
      Features.SKY.render(Minecraft.m_20213497(), 1.0F, 770, 771);
   }
}
