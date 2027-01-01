package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.arc.WatchFallbacks;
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
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_61027059.class})
public abstract class DataWatcherCapFastMixin {
   @Shadow
   @Final
   private Map<Integer, C_95179189> f_22320309;
   @Shadow
   @Final
   private C_42232651 f_08112890;
   @Unique
   private C_95179189[] aetheris$byId;

   @Shadow
   private C_95179189 m_04047579(int id) {
      throw new AssertionError();
   }

   @Inject(
      method = {"addObject"},
      at = {@At("RETURN")}
   )
   private void aetheris$capIndex(int id, Object value, CallbackInfo ci) {
      this.aetheris$index(id);
   }

   @Inject(
      method = {"addObjectByDataType"},
      at = {@At("RETURN")}
   )
   private void aetheris$capIndexType(int id, int type, CallbackInfo ci) {
      this.aetheris$index(id);
   }

   @Unique
   private void aetheris$index(int id) {
      if (Thread.currentThread() == CaptureFast.clientThread && (id & -32) == 0) {
         C_95179189[] a = this.aetheris$byId;
         if (a == null) {
            a = new C_95179189[32];
            this.aetheris$byId = a;
         }

         a[id] = this.f_22320309.get(id);
      }
   }

   @Redirect(
      method = {"getWatchableObjectByte", "getWatchableObjectShort", "getWatchableObjectInt", "getWatchableObjectFloat", "getWatchableObjectString", "getWatchableObjectItemStack", "getWatchableObjectRotations", "updateObject"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/DataWatcher;getWatchedObject(I)Lnet/minecraft/entity/DataWatcher$WatchableObject;"
      )}
   )
   private C_95179189 aetheris$capRead(C_61027059 self, int id) {
      C_95179189[] a = this.aetheris$byId;
      if (a != null && (id & -32) == 0 && CaptureFast.reader(Thread.currentThread())) {
         C_95179189 w = a[id];
         if (w != null) {
            return w;
         }
      }

      if (WatchFallbacks.ON) {
         WatchFallbacks.count(a, id, this.f_08112890);
      }

      return this.m_04047579(id);
   }
}
