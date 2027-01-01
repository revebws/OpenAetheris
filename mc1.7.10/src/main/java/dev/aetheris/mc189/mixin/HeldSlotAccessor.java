package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_34267874;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_34267874.class})
public interface HeldSlotAccessor {
   @Accessor("currentPlayerItem")
   int aetheris$toldSlot();
}
