package dev.aetheris.mc189.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_82837181;
import net.minecraft.unmapped.C_87604186;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({Minecraft.class})
public interface MinecraftAccessor {
   @Invoker("resize")
   void aetheris$resize(int var1, int var2);

   @Accessor("timer")
   C_82837181 aetheris$timer();

   @Accessor("leftClickCounter")
   int aetheris$attackPause();

   @Accessor("leftClickCounter")
   void aetheris$setAttackPause(int var1);

   @Accessor("systemTime")
   long aetheris$lastTickTime();

   @Accessor("serverName")
   String aetheris$startServer();

   @Mutable
   @Accessor("session")
   void aetheris$setSession(C_87604186 var1);
}
