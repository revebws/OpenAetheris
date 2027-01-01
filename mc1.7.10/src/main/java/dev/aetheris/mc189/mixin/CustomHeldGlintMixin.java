package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_35412243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_35412243.class})
public abstract class CustomHeldGlintMixin {
   @ModifyExpressionValue(
      method = {"renderItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;hasEffect()Z"
      )}
   )
   private boolean aetheris$glint(boolean has) {
      AetherisCore core = AetherisCore.get();
      return has && (core == null || core.modules.video.glint.get());
   }

   @WrapOperation(
      method = {"renderItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         remap = false
      )}
   )
   private void aetheris$color(float r, float g, float b, float a, Operation<Void> original) {
      original.call(Features.CUSTOM_GLINT.armorChannel(0, r), Features.CUSTOM_GLINT.armorChannel(1, g), Features.CUSTOM_GLINT.armorChannel(2, b), a);
   }

   @ModifyExpressionValue(
      method = {"renderItem"},
      expect = 2,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;getSystemTime()J"
      )}
   )
   private long aetheris$time(long time) {
      return Features.CUSTOM_GLINT.clock(time);
   }
}
