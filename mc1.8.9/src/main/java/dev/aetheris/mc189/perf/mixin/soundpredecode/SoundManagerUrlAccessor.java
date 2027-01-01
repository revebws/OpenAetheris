package dev.aetheris.mc189.perf.mixin.soundpredecode;

import java.net.URL;
import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_22168528;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_03111506.class})
public interface SoundManagerUrlAccessor {
   @Invoker("getURLForSoundResource")
   static URL aetheris$url(C_22168528 location) {
      throw new AssertionError();
   }
}
