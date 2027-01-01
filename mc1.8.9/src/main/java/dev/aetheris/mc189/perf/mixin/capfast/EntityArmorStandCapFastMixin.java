package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.KeptFlags;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_61027059;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_32974152.class})
public abstract class EntityArmorStandCapFastMixin {
   @Redirect(
      method = {"isSmall", "hasNoGravity", "getShowArms", "hasNoBasePlate", "hasMarker"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/DataWatcher;getWatchableObjectByte(I)B"
      )}
   )
   private byte aetheris$keptStandFlags(C_61027059 watcher, int id) {
      return ((KeptFlags)this).aetheris$keptByte10(watcher, id);
   }
}
