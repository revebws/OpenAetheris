package dev.aetheris.mc189.mixin.fixes;

import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_23527099.class})
public interface PlayerEntryAccessor {
   @Accessor("playerInfo")
   C_97147141 aetheris$entry();
}
