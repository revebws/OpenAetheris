package dev.aetheris.mc189.perf.mixin.shadowfast;

import dev.aetheris.mc189.perf.shadow.ShadowFast;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_42232651.class})
public abstract class EntityShadowFastMixin implements ShadowFast.Holder {
   @Unique
   private ShadowFast.Memo aetheris$shadow;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void aetheris$shadowMemoAtStart(C_64041439 world, CallbackInfo ci) {
      if (world != null && world.f_50876584) {
         this.aetheris$shadow = new ShadowFast.Memo();
      }
   }

   @Override
   public ShadowFast.Memo aetheris$shadowMemo() {
      return this.aetheris$shadow;
   }

   @Override
   public void aetheris$setShadowMemo(ShadowFast.Memo memo) {
      this.aetheris$shadow = memo;
   }
}
