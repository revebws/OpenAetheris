package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.TypedKeys;
import java.util.List;
import net.minecraft.unmapped.C_23708450;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_23708450.class})
public abstract class UnknownKeysMixin {
   @Shadow
   @Final
   private static List<C_23708450> f_86625213;

   @Shadow
   public static void m_57566831(int keyCode, boolean pressed) {
      throw new AssertionError();
   }

   @Inject(
      method = {"setKeyBindState"},
      at = {@At("HEAD")}
   )
   private static void aetheris$release(int keyCode, boolean pressed, CallbackInfo ci) {
      if (TypedKeys.unknownReleased(keyCode, pressed)) {
         for (C_23708450 binding : f_86625213) {
            if (binding.m_31350030() > 256) {
               m_57566831(binding.m_31350030(), false);
            }
         }
      }
   }
}
