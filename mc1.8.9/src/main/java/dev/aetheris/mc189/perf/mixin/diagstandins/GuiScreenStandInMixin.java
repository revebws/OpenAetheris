package dev.aetheris.mc189.perf.mixin.diagstandins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.uitest.StandIns;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_85740840.class})
public abstract class GuiScreenStandInMixin implements StandIns.InPlace {
   @ModifyExpressionValue(
      method = {"openWebLink"},
      at = {@At(
         value = "CONSTANT",
         args = {"stringValue=java.awt.Desktop"}
      )}
   )
   private String aetheris$standIn(String desktop) {
      return StandIns.class.getName();
   }
}
