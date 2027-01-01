package dev.aetheris.mc1710.perf.mixin.glflush;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Minecraft.class})
public abstract class MinecraftGlFlushMixin {
   @Redirect(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glFlush()V",
         remap = false
      )}
   )
   private void aetheris$skipFlush() {
   }
}
