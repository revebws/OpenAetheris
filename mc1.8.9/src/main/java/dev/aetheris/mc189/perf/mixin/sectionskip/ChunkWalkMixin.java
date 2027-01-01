package dev.aetheris.mc189.perf.mixin.sectionskip;

import dev.aetheris.mc189.perf.walk.SectionWalk;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_14917579.class})
public abstract class ChunkWalkMixin {
   @Shadow
   @Final
   private C_64041439 f_46737896;

   @Inject(
      method = {"addEntity"},
      at = {@At("RETURN")}
   )
   private void aetheris$walkEntityAdded(C_42232651 entity, CallbackInfo ci) {
      if (this.f_46737896 != null && this.f_46737896.f_50876584) {
         SectionWalk.entityAdded();
      }
   }
}
