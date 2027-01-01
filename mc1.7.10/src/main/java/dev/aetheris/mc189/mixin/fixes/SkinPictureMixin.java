package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.OldSkins;
import net.minecraft.unmapped.C_63022874;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_63022874.class})
public abstract class SkinPictureMixin implements OldSkins.Picture {
   @Shadow
   private Thread f_60122030;
   @Unique
   private long aetheris$drawn = OldSkins.now;

   @Inject(
      method = {"getGlTextureId"},
      at = {@At("HEAD")}
   )
   private void aetheris$drawnNow(CallbackInfoReturnable<Integer> cir) {
      this.aetheris$drawn = OldSkins.now;
   }

   @Override
   public long aetheris$drawn() {
      return this.aetheris$drawn;
   }

   @Override
   public boolean aetheris$loading() {
      return this.f_60122030 != null && this.f_60122030.isAlive();
   }
}
