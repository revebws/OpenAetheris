package dev.aetheris.mc189.perf.mixin.arcentity;

import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_93577926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_93577926.class})
public interface ActiveRenderInfoArcEntityAccessor {
   @Accessor("MODELVIEW")
   static FloatBuffer aetheris$arcModelview() {
      throw new AssertionError();
   }

   @Accessor("PROJECTION")
   static FloatBuffer aetheris$arcProjection() {
      throw new AssertionError();
   }
}
