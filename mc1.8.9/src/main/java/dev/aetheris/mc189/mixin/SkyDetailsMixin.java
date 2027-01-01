package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_54305154;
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

   private static boolean aetheris$drawn(C_96603444 t, boolean draw) {
      if (!draw) {
         t.m_74061400().m_21091689();
         t.m_74061400().m_69412163();
      }

      return draw;
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/vertex/VertexBuffer;drawArrays(I)V"
      )}
   )
   private boolean aetheris$skyDome(C_54305154 vbo, int mode) {
      return aetheris$sky();
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/GlStateManager;callList(I)V"
      )}
   )
   private boolean aetheris$skyDomeList(int list) {
      return aetheris$sky();
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"
      )}
   )
   private boolean aetheris$sunrise(C_96603444 t) {
      return aetheris$drawn(t, aetheris$sky());
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"
      )}
   )
   private boolean aetheris$sun(C_96603444 t) {
      return aetheris$drawn(t, aetheris$sunMoon() && Shaders.sun());
   }

   @WrapWithCondition(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"
      )}
   )
   private boolean aetheris$moon(C_96603444 t) {
      return aetheris$drawn(t, aetheris$sunMoon() && Shaders.moon());
   }

   @ModifyExpressionValue(
      method = {"renderSky(FI)V"},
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
