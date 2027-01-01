package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_64676926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_64676926.class})
public interface WorldInfoAccessor {
   @Accessor("hardcore")
   void aetheris$setHardcore(boolean var1);
}
