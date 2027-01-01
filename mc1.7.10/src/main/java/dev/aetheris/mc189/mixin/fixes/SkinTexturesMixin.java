package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.fixes.OldSkins;
import java.util.Map;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_82920792.class})
public abstract class SkinTexturesMixin implements OldSkins.Textures {
   @Shadow
   @Final
   private Map<C_22168528, C_65241354> f_50449118;

   @Override
   public void aetheris$forget(C_22168528 location) {
      this.f_50449118.remove(location);
   }

   @ModifyExpressionValue(
      method = {"bindTexture"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/client/renderer/texture/SimpleTexture"
      )}
   )
   private C_45915694 aetheris$back(C_45915694 unknown, C_22168528 location) {
      C_45915694 skin = OldSkins.GAME.back(location);
      return skin != null ? skin : unknown;
   }
}
