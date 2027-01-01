package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_53396390;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_03111506.class})
public interface SoundManagerAccessor {
   @Invoker("getNormalizedVolume")
   float aetheris$volume(C_53396390 var1, C_13152511 var2, C_28706180 var3);

   @Invoker("getNormalizedPitch")
   float aetheris$pitch(C_53396390 var1, C_13152511 var2);

   @Accessor("loaded")
   boolean aetheris$loaded();
}
