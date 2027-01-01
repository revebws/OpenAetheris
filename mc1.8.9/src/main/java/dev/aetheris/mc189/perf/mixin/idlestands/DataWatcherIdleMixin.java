package dev.aetheris.mc189.perf.mixin.idlestands;

import dev.aetheris.mc189.perf.entity.IdleStands;
import java.util.Map;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_61027059;
import net.minecraft.unmapped.C_61027059.C_95179189;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_61027059.class})
public abstract class DataWatcherIdleMixin {
   @Shadow
   @Final
   private C_42232651 f_08112890;
   @Shadow
   @Final
   private Map<Integer, C_95179189> f_22320309;

   @Inject(
      method = {"addObject"},
      at = {@At("RETURN")}
   )
   private void aetheris$added(int id, Object value, CallbackInfo ci) {
      this.aetheris$tell(id);
   }

   @Inject(
      method = {"addObjectByDataType"},
      at = {@At("RETURN")}
   )
   private void aetheris$addedType(int id, int type, CallbackInfo ci) {
      this.aetheris$tell(id);
   }

   @Unique
   private void aetheris$tell(int id) {
      if (this.f_08112890 instanceof IdleStands.Stand stand) {
         ((IdleStands.Value)this.f_22320309.get(id)).aetheris$of(stand);
         stand.aetheris$wake(id);
      }
   }
}
