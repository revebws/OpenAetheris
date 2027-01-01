package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_94760802.class})
public abstract class ModelListMixin {
   @Unique
   private static final boolean aetheris$virtualLists = Opt.enabled("modellists");

   @Redirect(
      method = {"compileDisplayList"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GLAllocation;generateDisplayLists(I)I"
      )}
   )
   private int aetheris$modelList(int count) {
      return aetheris$virtualLists && count == 1 && CompatRecorder.full() ? CompatRecorder.newModelId() : C_02041937.m_20884853(count);
   }
}
