package dev.aetheris.mc189.perf.mixin.nativemesh;

import net.minecraft.unmapped.C_45510667;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_45510667.class})
public interface MathHelperNativeMeshAccessor {
   @Accessor("SIN_TABLE")
   static float[] aetheris$sinTable() {
      throw new AssertionError();
   }

   @Accessor("f_53330237")
   static double[] aetheris$asinTable() {
      throw new AssertionError();
   }

   @Accessor("f_89496003")
   static double[] aetheris$cosTable() {
      throw new AssertionError();
   }
}
