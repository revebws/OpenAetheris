package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.core.AetherisCore;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_84615110.class})
public abstract class GlintDetailsMixin {
   @ModifyExpressionValue(
      method = {"renderItemAndEffectIntoGUI", "renderF(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/client/render/texture/Sprite;IFFFF)V"},
      expect = 2,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;hasEffect()Z"
      )}
   )
   private boolean aetheris$glint(boolean has) {
      AetherisCore core = AetherisCore.get();
      return has && (core == null || core.modules.video.glint.get());
   }
}
