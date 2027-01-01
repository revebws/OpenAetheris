package dev.aetheris.mc189.perf.mixin.diaggl;

import dev.aetheris.mc189.diag.GlCount;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerGlCountMixin {
   @Inject(
      at = {@At("HEAD")},
      require = 0,
      method = {"pushAttrib", "popAttrib", "disableAlpha", "enableAlpha", "alphaFunc", "enableLighting", "disableLighting", "enableLight", "disableLight", "enableColorMaterial", "disableColorMaterial", "colorMaterial", "disableDepth", "enableDepth", "depthFunc", "depthMask", "disableBlend", "enableBlend", "blendFunc", "tryBlendFuncSeparate", "enableFog", "disableFog", "setFog", "setFogDensity", "setFogStart", "setFogEnd", "enableCull", "disableCull", "cullFace", "enablePolygonOffset", "disablePolygonOffset", "doPolygonOffset", "enableColorLogic", "disableColorLogic", "colorLogicOp", "setActiveTexture", "enableTexture2D", "disableTexture2D", "deleteTexture", "bindTexture", "enableNormalize", "disableNormalize", "shadeModel", "enableRescaleNormal", "disableRescaleNormal", "viewport", "colorMask", "clearDepth", "clearColor", "clear", "matrixMode", "loadIdentity", "pushMatrix", "popMatrix", "getFloat", "ortho", "rotate", "scale(FFF)V", "scale(DDD)V", "translate(FFF)V", "translate(DDD)V", "multMatrix", "color(FFFF)V", "color(FFF)V", "resetColor", "callList"}
   )
   private static void aetheris$glCount(CallbackInfo ci) {
      GlCount.hit(ci.getId());
   }
}
