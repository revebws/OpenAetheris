package dev.aetheris.mc189.perf.mixin.skullprofile;

import java.util.UUID;
import net.minecraft.unmapped.C_07353186;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_07353186.class})
public abstract class NBTUtilProfileMixin {
   @Redirect(
      method = {"readGameProfileFromNBT"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/UUID;fromString(Ljava/lang/String;)Ljava/util/UUID;"
      )}
   )
   private static UUID aetheris$id(String id) {
      return id != null && !id.isEmpty() ? UUID.fromString(id) : null;
   }
}
