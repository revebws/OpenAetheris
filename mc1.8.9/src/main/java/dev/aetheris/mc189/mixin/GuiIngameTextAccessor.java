package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_97866173.class})
public interface GuiIngameTextAccessor {
   @Accessor("recordPlaying")
   String aetheris$actionBar();

   @Accessor("updateCounter")
   void aetheris$ticks(int var1);

   @Accessor("recordPlayingUpFor")
   int aetheris$actionBarTicks();
}
