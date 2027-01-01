package dev.aetheris.mc189.mixin.skins3d;

import java.awt.image.BufferedImage;
import net.minecraft.unmapped.C_63022874;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_63022874.class})
public interface SkinPixelsAccessor {
   @Accessor("bufferedImage")
   BufferedImage aetheris$pixels();
}
