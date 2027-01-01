package dev.aetheris.mc1710.mixin;

import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_42232651.class})
public interface EntityFirstAccessor {
   @Accessor("firstUpdate")
   void aetheris$firstUpdate(boolean var1);
}
