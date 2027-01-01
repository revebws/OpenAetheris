package dev.aetheris.mc189.perf.mixin.cutalloc;

import dev.aetheris.mc189.perf.alloc.CutAlloc;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95354761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_95354761.class})
public abstract class RenderItemFrameCutAllocMixin {
   @Redirect(
      method = {"renderItem"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/entity/item/EntityItem"
      )}
   )
   private C_06774341 aetheris$frameItem(C_64041439 world, double x, double y, double z, C_88708284 stack) {
      return CutAlloc.frameItem(world, x, y, z, stack);
   }
}
