package dev.aetheris.mc189.perf.mixin.sounddecode;

import java.util.HashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import paulscode.sound.Library;
import paulscode.sound.SoundBuffer;

@Mixin(
   value = {Library.class},
   remap = false
)
public interface LibraryBuffersAccessor {
   @Accessor("bufferMap")
   HashMap<String, SoundBuffer> aetheris$buffers();
}
