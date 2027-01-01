package dev.aetheris.mc189.perf.mixin.d3d11frame;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({Minecraft.class})
public interface MinecraftD3d11FrameAccessor {
   @Accessor("fullscreen")
   void aetheris$d3d11SetFullscreen(boolean var1);

   @Invoker("resize")
   void aetheris$d3d11Resize(int var1, int var2);
}
