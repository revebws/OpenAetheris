package dev.aetheris.mc189.mixin;

import java.io.File;
import net.minecraft.unmapped.C_86148239;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_86148239.class})
public interface AbstractResourcePackAccessor {
   @Accessor("resourcePackFile")
   File aetheris$file();
}
