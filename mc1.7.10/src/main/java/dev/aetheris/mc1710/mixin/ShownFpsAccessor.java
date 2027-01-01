package dev.aetheris.mc1710.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({Minecraft.class})
public interface ShownFpsAccessor {
   @Accessor("debugFPS")
   static int aetheris$shownFps() {
      throw new AssertionError();
   }
}
