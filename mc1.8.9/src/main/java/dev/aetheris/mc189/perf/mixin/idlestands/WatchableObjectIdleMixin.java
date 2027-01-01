package dev.aetheris.mc189.perf.mixin.idlestands;

import dev.aetheris.mc189.perf.entity.IdleStands;
import net.minecraft.unmapped.C_61027059.C_95179189;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_95179189.class})
public abstract class WatchableObjectIdleMixin implements IdleStands.Value {
   @Shadow
   @Final
   private int f_25754912;
   @Unique
   private IdleStands.Stand aetheris$stand;

   @Override
   public void aetheris$of(IdleStands.Stand stand) {
      this.aetheris$stand = stand;
   }

   @Inject(
      method = {"setObject"},
      at = {@At("HEAD")}
   )
   private void aetheris$written(Object value, CallbackInfo ci) {
      if (this.aetheris$stand != null) {
         this.aetheris$stand.aetheris$wake(this.f_25754912);
      }
   }
}
