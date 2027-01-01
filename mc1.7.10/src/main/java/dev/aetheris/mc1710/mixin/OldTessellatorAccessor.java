package dev.aetheris.mc1710.mixin;

import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_96603444.class})
public interface OldTessellatorAccessor {
   @Accessor("tesselating")
   void aetheris$drawing(boolean var1);

   @Invoker("clearF")
   void aetheris$reset();
}
