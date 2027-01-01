package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.TextFields;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_63704535;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_63704535.class})
public abstract class ChatTextMixin {
   @Shadow
   protected C_16178213 f_48091600;
   @Shadow
   private int f_46505611;
   @Unique
   private C_16178213 aetheris$before;
   @Unique
   private int aetheris$historyAt;

   @Inject(
      method = {"initGui"},
      at = {@At("HEAD")}
   )
   private void aetheris$keep(CallbackInfo ci) {
      this.aetheris$before = this.f_48091600;
      this.aetheris$historyAt = this.f_46505611;
   }

   @Inject(
      method = {"initGui"},
      at = {@At("TAIL")}
   )
   private void aetheris$putBack(CallbackInfo ci) {
      if (this.aetheris$before != null) {
         TextFields.carryOver(this.aetheris$before, this.f_48091600);
         this.f_46505611 = Math.min(this.aetheris$historyAt, this.f_46505611);
         this.aetheris$before = null;
      }
   }
}
