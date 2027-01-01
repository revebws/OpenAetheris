package dev.aetheris.mc189.perf.mixin.arcentity;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_82837181;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({Minecraft.class})
public interface MinecraftTimerAccessor {
   @Accessor("timer")
   C_82837181 aetheris$timer();
}
