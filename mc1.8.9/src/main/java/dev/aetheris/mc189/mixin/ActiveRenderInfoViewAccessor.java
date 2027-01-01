package dev.aetheris.mc189.mixin;

import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_93577926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_93577926.class})
public interface ActiveRenderInfoViewAccessor {
   @Accessor("MODELVIEW")
   static FloatBuffer aetheris$viewModelview() {
      throw new AssertionError();
   }

   @Accessor("PROJECTION")
   static FloatBuffer aetheris$viewProjection() {
      throw new AssertionError();
   }
}
