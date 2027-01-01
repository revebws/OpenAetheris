package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.render.RenderScale;
import dev.aetheris.mc189.video.Antialiasing;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
public abstract class RenderScaleMixin {
   @Shadow
   private Minecraft f_61271335;

   @WrapOperation(
      method = {"renderWorld"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glViewport(IIII)V",
         remap = false
      )}
   )
   private void aetheris$worldViewport(int x, int y, int w, int h, Operation<Void> original) {
      Antialiasing.beginWorld(this.f_61271335);
      boolean region = RenderScale.beginWorld(this.f_61271335, x, y, w, h);
      original.call(x, y, region ? RenderScale.worldWidth(this.f_61271335) : w, region ? RenderScale.worldHeight(this.f_61271335) : h);
   }
}
