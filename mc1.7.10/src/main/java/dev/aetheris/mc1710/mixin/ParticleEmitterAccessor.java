package dev.aetheris.mc1710.mixin;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_60676429;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_60676429.class})
public interface ParticleEmitterAccessor {
   @Accessor("attachedEntity")
   C_42232651 aetheris$on();

   @Accessor("particleTypes")
   String aetheris$type();
}
