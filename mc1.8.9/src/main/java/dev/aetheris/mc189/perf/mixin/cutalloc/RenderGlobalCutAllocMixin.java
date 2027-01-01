package dev.aetheris.mc189.perf.mixin.cutalloc;

import dev.aetheris.mc189.perf.alloc.CutAlloc;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_24384787.class})
public abstract class RenderGlobalCutAllocMixin {
   @Redirect(
      method = {"renderEntities"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/util/BlockPos"
      )}
   )
   private C_32594356 aetheris$entityPos(C_42232651 entity) {
      return CutAlloc.entityPos(entity);
   }
}
