package dev.aetheris.mc189.mixin;

import java.awt.image.BufferedImage;
import java.io.File;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_75889634;
import net.minecraft.unmapped.C_02398648.C_53553981;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_53553981.class})
public interface ResourcePackEntryAccessor {
   @Accessor("resourcePackFile")
   File aetheris$getFile();

   @Accessor("texturePackIcon")
   BufferedImage aetheris$getIconImage();

   @Accessor("locationTexturePackIcon")
   C_22168528 aetheris$getIcon();

   @Accessor("rePackMetadataSection")
   C_75889634 aetheris$getMetadata();
}
