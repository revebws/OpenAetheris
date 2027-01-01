package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.modules.HeightLimitHud;
import dev.aetheris.mc189.modules.PvpModules;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_34267874;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.util.BlockPos;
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
      C_40996800 player, C_64041439 world, C_88708284 held, int x, int y, int z, int side, C_94584382 hit, CallbackInfoReturnable<Boolean> cir
   ) {
      HeightLimitHud height = PvpModules.heightLimit();
      if (height != null) {
         height.placing(Minecraft.m_20213497(), held, new BlockPos(x, y, z), C_28786548.m_56354335(side));
      }
   }
}
