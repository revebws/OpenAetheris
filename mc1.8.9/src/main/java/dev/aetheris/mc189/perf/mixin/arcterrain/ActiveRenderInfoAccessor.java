package dev.aetheris.mc189.perf.mixin.arcterrain;

import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_93577926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_93577926.class})
public interface ActiveRenderInfoAccessor {
   @Accessor("MODELVIEW")
   static FloatBuffer aetheris$modelview() {
      throw new AssertionError();
   }

   @Accessor("PROJECTION")
   static FloatBuffer aetheris$projection() {
      throw new AssertionError();
   }
}
