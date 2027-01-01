package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.unmapped.C_61027059;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_61027059.C_95179189;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_61027059.class})
public abstract class MetadataTypeMixin {
   private static final int ITEM = 5;

   @WrapOperation(
      method = {"updateWatchedObjectsFromList"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/DataWatcher$WatchableObject;setObject(Ljava/lang/Object;)V"
      )}
   )
   private void aetheris$sameKind(C_95179189 entry, Object value, Operation<Void> original) {
      Object old = entry.m_25249027();
      if (entry.m_89539409() == 5 ? value == null || value instanceof C_88708284 : value != null && (old == null || old.getClass() == value.getClass())) {
         original.call(entry, value);
      }
   }
}
