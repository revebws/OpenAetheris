package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.gui.ControlsSearch;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_36550219.C_66337664;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_66337664.class})
public abstract class ControlsRowMixin {
   @Shadow
   @Final
   private C_23708450 f_04704659;

   @ModifyExpressionValue(
      method = {"drawEntry"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/settings/GameSettings;getKeyDisplayString(I)Ljava/lang/String;"
      )}
   )
   private String aetheris$clientKeys(String key) {
      return ControlsSearch.marks(this.f_04704659) ? C_49122968.f_40250287 + key : key;
   }
}
