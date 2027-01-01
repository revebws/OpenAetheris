package dev.aetheris.mc189.perf.mixin.leathermemo;

import dev.aetheris.mc189.perf.armor.LeatherMemo;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_02954055.class})
public abstract class LayerArmorBaseLeatherMemoMixin {
   @Redirect(
      method = {"renderLayer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemArmor;getColor(Lnet/minecraft/item/ItemStack;)I"
      )}
   )
   private int aetheris$leatherColour(C_97645581 armor, C_88708284 stack) {
      return LeatherMemo.color(armor, stack);
   }
}
