package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.modules.HeightLimitHud;
import dev.aetheris.mc189.modules.PvpModules;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34267874;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_34267874.class})
public abstract class BlockPlacingMixin {
   @Inject(
      method = {"onPlayerRightClick"},
      at = {@At("HEAD")}
   )
   private void aetheris$placing(
      C_57778754 player, C_34399650 world, C_88708284 held, C_32594356 at, C_28786548 side, C_94584382 hit, CallbackInfoReturnable<Boolean> cir
   ) {
      HeightLimitHud height = PvpModules.heightLimit();
      if (height != null) {
         height.placing(Minecraft.m_20213497(), held, at, side);
      }
   }
}
