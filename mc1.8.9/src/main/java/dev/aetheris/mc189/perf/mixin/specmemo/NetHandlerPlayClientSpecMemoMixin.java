package dev.aetheris.mc189.perf.mixin.specmemo;

import dev.aetheris.mc189.perf.frame.SpecMemo;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class NetHandlerPlayClientSpecMemoMixin {
   @Inject(
      method = {"handlePlayerListItem"},
      at = {@At("RETURN")}
   )
   private void aetheris$listChanged(C_70759607 packet, CallbackInfo ci) {
      SpecMemo.listChanged();
   }
}
