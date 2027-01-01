package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.render.HurtTint;
import net.minecraft.unmapped.C_71252617;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_71252617.class})
public abstract class HitColorMixin {
   private static final String PUT = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;";

   @ModifyArg(
      method = {"setBrightness"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;",
         ordinal = 0
      )}
   )
   private float aetheris$red(float vanilla) {
      return HurtTint.r;
   }

   @ModifyArg(
      method = {"setBrightness"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;",
         ordinal = 1
      )}
   )
   private float aetheris$green(float vanilla) {
      return HurtTint.g;
   }

   @ModifyArg(
      method = {"setBrightness"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;",
         ordinal = 2
      )}
   )
   private float aetheris$blue(float vanilla) {
      return HurtTint.b;
   }

   @ModifyArg(
      method = {"setBrightness"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;",
         ordinal = 3
      )}
   )
   private float aetheris$alpha(float vanilla) {
      return HurtTint.a;
   }
}
