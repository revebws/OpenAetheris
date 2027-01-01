package dev.aetheris.mc189.perf.mixin.fontbatch;

import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_88095733.class})
public interface TextureUtilFontBatchInvoker {
   @Invoker("bindTexture")
   static void aetheris$bindTexture(int textureId) {
      throw new AssertionError();
   }
}
