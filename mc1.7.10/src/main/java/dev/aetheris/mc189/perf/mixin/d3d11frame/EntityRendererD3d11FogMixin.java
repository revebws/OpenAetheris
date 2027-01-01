package dev.aetheris.mc189.perf.mixin.d3d11frame;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.arc.ArcFrame;
import net.minecraft.unmapped.C_03140863;
import org.lwjgl.opengl.ContextCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
public abstract class EntityRendererD3d11FogMixin {
   @WrapOperation(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GLContext;getCapabilities()Lorg/lwjgl/opengl/ContextCapabilities;",
         remap = false
      )}
   )
   private ContextCapabilities aetheris$d3d11FogCaps(Operation<ContextCapabilities> original) {
      return ArcFrame.glCaps();
   }
}
