package dev.aetheris.mc189.mixin;

import java.io.File;
import net.minecraft.unmapped.C_76792751;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_76792751.class})
public interface GameSettingsFileAccessor {
   @Accessor("optionsFile")
   File aetheris$optionsFile();

   @Accessor("optionsFile")
   void aetheris$setOptionsFile(File var1);
}
