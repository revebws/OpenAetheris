package dev.aetheris.mc189.perf.mixin.diagoverwrite;

import net.minecraft.unmapped.C_37925375;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin({C_37925375.class})
public abstract class GlStateManagerOverwriteTestMixin {
   @Overwrite
   public static void m_55305366() {
      GL11.glPushMatrix();
   }

   @Overwrite
   public static void m_77345436(float x, float y, float z) {
      GL11.glScalef(x, y, z);
   }
}
