package dev.aetheris.mc189.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({MinecraftServer.class})
public interface MinecraftServerAccessor {
   @Accessor("currentTime")
   long aetheris$currentTime();

   @Accessor("serverThread")
   Thread aetheris$serverThread();
}
