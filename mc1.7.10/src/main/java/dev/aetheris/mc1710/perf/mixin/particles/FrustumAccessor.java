package dev.aetheris.mc1710.perf.mixin.particles;

import net.minecraft.unmapped.C_59676445;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_59676445.class})
public interface FrustumAccessor {
   @Accessor("instance")
   static C_59676445 aetheris$instance() {
      throw new AssertionError();
   }
}
