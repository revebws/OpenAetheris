package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_77505663;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_77505663.class})
public interface EntityTrackerEntryAccessor {
   @Invoker("createSpawnPacket")
   C_03562565 aetheris$spawnPacket();
}
