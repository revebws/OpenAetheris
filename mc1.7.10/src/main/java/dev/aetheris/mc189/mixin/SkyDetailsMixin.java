package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc1710.DiscardedDraw;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_24384787.class})
public abstract class SkyDetailsMixin {
   private static VideoSettings aetheris$video() {
      AetherisCore core = AetherisCore.get();
      return core == null ? null : core.modules.video;
   }

   private static boolean aetheris$sky() {
      VideoSettings v = aetheris$video();
      return v == null || v.sky.get();
   }

   private static boolean aetheris$sunMoon() {
      VideoSettings v = aetheris$video();
      return v == null || v.sunMoon.get();
   }

   @WrapWithCondition(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V",
         remap = false
      )}
   )
   private boolean aetheris$skyDomeList(int list) {
      return aetheris$sky();
   }

   @WrapOperation(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/renderer/OldTessellator;draw()I"
      )}
   )
   private int aetheris$sunrise(C_96603444 t, Operation<Integer> original) {
      return aetheris$sky() ? original.call(t) : DiscardedDraw.of(t);
   }

   @WrapOperation(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lnet/minecraft/client/renderer/OldTessellator;draw()I"
      )}
   )
   private int aetheris$sun(C_96603444 t, Operation<Integer> original) {
      return aetheris$sunMoon() && Shaders.sun() ? original.call(t) : DiscardedDraw.of(t);
   }

   @WrapOperation(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lnet/minecraft/client/renderer/OldTessellator;draw()I"
      )}
   )
   private int aetheris$moon(C_96603444 t, Operation<Integer> original) {
      return aetheris$sunMoon() && Shaders.moon() ? original.call(t) : DiscardedDraw.of(t);
   }

   @ModifyExpressionValue(
      method = {"renderSky(F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;getStarBrightness(F)F"
      )}
   )
   private float aetheris$stars(float brightness) {
      VideoSettings v = aetheris$video();
      return v != null && !v.stars.get() ? 0.0F : brightness;
   }
}
