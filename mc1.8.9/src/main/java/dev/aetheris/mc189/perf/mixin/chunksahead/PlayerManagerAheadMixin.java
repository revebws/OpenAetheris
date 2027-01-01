package dev.aetheris.mc189.perf.mixin.chunksahead;

import dev.aetheris.mc189.perf.boot.ChunksAhead;
import net.minecraft.unmapped.C_17889813;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_70668269;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_17889813.class})
public abstract class PlayerManagerAheadMixin {
   @Shadow
   @Final
   private C_70668269 f_86859956;
   @Shadow
   private int f_10031960;

   @Inject(
      method = {"addPlayer"},
      at = {@At("HEAD")}
   )
   private void aetheris$start(C_49202226 player, CallbackInfo ci) {
      ChunksAhead.start(this.f_86859956.f_55499904, (int)player.f_78826675 >> 4, (int)player.f_97691941 >> 4, this.f_10031960);
   }

   @Inject(
      method = {"addPlayer"},
      at = {@At("RETURN")}
   )
   private void aetheris$stop(C_49202226 player, CallbackInfo ci) {
      ChunksAhead.stop();
   }
}
