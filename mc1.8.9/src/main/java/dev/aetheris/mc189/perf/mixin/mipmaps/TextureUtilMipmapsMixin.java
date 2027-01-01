package dev.aetheris.mc189.perf.mixin.mipmaps;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.perf.boot.Pictures;
import net.minecraft.unmapped.C_88095733;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({C_88095733.class})
public abstract class TextureUtilMipmapsMixin {
   @WrapMethod(
      method = {"generateMipmapData"}
   )
   private static int[][] aetheris$mipmaps(int levels, int width, int[][] data, Operation<int[][]> original) {
      int[][] all = Pictures.mipmaps(levels, width, data);
      if (Pictures.CHECK) {
         Pictures.compare("mipmaps", original.call(levels, width, data), all);
      }

      return all;
   }
}
