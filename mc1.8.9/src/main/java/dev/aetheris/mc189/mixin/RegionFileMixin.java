package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.world.ExitSave;
import net.minecraft.unmapped.C_89060550;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_89060550.class})
public abstract class RegionFileMixin {
   @Inject(
      method = {"write(II[BI)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$written(int x, int z, byte[] data, int length, CallbackInfo ci) {
      ExitSave.chunkWritten();
   }
}
