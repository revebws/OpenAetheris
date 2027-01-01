package dev.aetheris.mc189.perf.mixin.tickscene;

import net.minecraft.unmapped.C_26019040;
import net.minecraft.unmapped.C_60973827;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_60973827.class})
public interface FrustumSceneAccessor {
   @Accessor("clippingHelper")
   C_26019040 aetheris$sceneClipping();
}
