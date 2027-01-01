package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_76792751.C_92207510;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_92207510.class})
public interface GameOptionAccessor {
   @Accessor("valueMin")
   void aetheris$setValueMin(float var1);

   @Accessor("valueMin")
   float aetheris$valueMin();
}
