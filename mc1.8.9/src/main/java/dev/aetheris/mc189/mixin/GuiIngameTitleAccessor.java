package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_97866173.class})
public interface GuiIngameTitleAccessor {
   @Accessor("displayedTitle")
   String aetheris$title();

   @Accessor("displayedSubTitle")
   String aetheris$subtitle();

   @Accessor("titlesTimer")
   int aetheris$titleTicks();
}
