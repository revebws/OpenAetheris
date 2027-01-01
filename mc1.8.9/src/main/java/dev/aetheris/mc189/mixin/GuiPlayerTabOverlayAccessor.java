package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_16311865;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_16311865.class})
public interface GuiPlayerTabOverlayAccessor {
   @Accessor("header")
   C_95231345 aetheris$header();

   @Accessor("footer")
   C_95231345 aetheris$footer();
}
