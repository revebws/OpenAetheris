package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_03140863.class})
public interface EntityRendererFovAccessor {
   @Invoker("getFOVModifier")
   float aetheris$fov(float var1, boolean var2);
}
