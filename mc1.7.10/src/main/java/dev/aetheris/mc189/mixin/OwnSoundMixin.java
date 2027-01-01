package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.features.OwnSounds;
import java.net.URL;
import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_22168528;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({C_03111506.class})
public abstract class OwnSoundMixin {
   @WrapMethod(
      method = {"getURLForSoundResource"}
   )
   private static URL aetheris$ownFile(C_22168528 location, Operation<URL> original) {
      URL own = OwnSounds.url(location);
      return own != null ? own : original.call(location);
   }
}
