package dev.aetheris.mc189.perf.mixin.d3d11frame;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_03140863;
import org.lwjgl.opengl.ContextCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
public abstract class EntityRendererD3d11FogMixin {
   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glFog(ILjava/nio/FloatBuffer;)V",
         remap = false
      )}
   )
   private boolean aetheris$d3d11FogColour(int pname, FloatBuffer params) {
      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glNormal3f(FFF)V",
         remap = false
      )}
   )
   private boolean aetheris$d3d11FogNormal(float x, float y, float z) {
      return !ArcFrame.replaced;
   }

   @WrapOperation(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GLContext;getCapabilities()Lorg/lwjgl/opengl/ContextCapabilities;",
         remap = false
      )}
   )
   private ContextCapabilities aetheris$d3d11FogCaps(Operation<ContextCapabilities> original) {
      return ArcFrame.replaced ? null : ArcFrame.glCaps();
   }

   @WrapOperation(
      method = {"setupFog"},
      at = {@At(
         value = "FIELD",
         target = "Lorg/lwjgl/opengl/ContextCapabilities;GL_NV_fog_distance:Z",
         opcode = 180,
         remap = false
      )}
   )
   private boolean aetheris$d3d11FogDistance(ContextCapabilities caps, Operation<Boolean> original) {
      return caps != null && caps.GL_NV_fog_distance;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glFogi(II)V",
         remap = false
      )}
   )
   private boolean aetheris$d3d11FogI(int pname, int param) {
      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"
      )}
   )
   private boolean aetheris$d3d11FogColor4(float r, float g, float b, float a) {
      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;colorMaterial(II)V"
      )}
   )
   private boolean aetheris$d3d11FogColorMaterial(int face, int mode) {
      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;enableColorMaterial()V"
      )}
   )
   private boolean aetheris$d3d11FogEnableColorMaterial() {
      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;enableFog()V"
      )}
   )
   private boolean aetheris$d3d11FogEnable() {
      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;setFog(I)V"
      )}
   )
   private boolean aetheris$d3d11FogMode(int mode) {
      if (ArcFrame.replaced) {
         ArcTerrainBridge.fogMode = mode;
      }

      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;setFogStart(F)V"
      )}
   )
   private boolean aetheris$d3d11FogStart(float v) {
      if (ArcFrame.replaced) {
         ArcTerrainBridge.fogStart = v;
      }

      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;setFogEnd(F)V"
      )}
   )
   private boolean aetheris$d3d11FogEnd(float v) {
      if (ArcFrame.replaced) {
         ArcTerrainBridge.fogEnd = v;
      }

      return !ArcFrame.replaced;
   }

   @WrapWithCondition(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;setFogDensity(F)V"
      )}
   )
   private boolean aetheris$d3d11FogDensity(float v) {
      if (ArcFrame.replaced) {
         ArcTerrainBridge.fogDensity = v;
      }

      return !ArcFrame.replaced;
   }
}
