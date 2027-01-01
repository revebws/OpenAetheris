package dev.aetheris.mc189.perf.mixin.entcull;

import dev.aetheris.mc189.perf.cull.CullFlag;
import dev.aetheris.mc189.perf.cull.EntityCuller;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_74087615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_40735137.class})
public abstract class TileEntityCullFlagMixin implements CullFlag {
   @Unique
   private boolean aetheris$occluded;

   @Override
   public boolean aetheris$isOccluded() {
      return this.aetheris$occluded;
   }

   @Override
   public void aetheris$setOccluded(boolean occluded) {
      this.aetheris$occluded = occluded;
   }

   @Inject(
      method = {"invalidate", "validate"},
      at = {@At("RETURN")}
   )
   private void aetheris$cullValid(CallbackInfo ci) {
      EntityCuller.tileChanged();
   }

   @Inject(
      method = {"setPos"},
      at = {@At("RETURN")}
   )
   private void aetheris$cullPos(C_32594356 pos, CallbackInfo ci) {
      EntityCuller.tileChanged();
   }

   @Inject(
      method = {"readFromNBT"},
      at = {@At("RETURN")}
   )
   private void aetheris$cullRead(C_74087615 tag, CallbackInfo ci) {
      EntityCuller.tileChanged();
   }
}
