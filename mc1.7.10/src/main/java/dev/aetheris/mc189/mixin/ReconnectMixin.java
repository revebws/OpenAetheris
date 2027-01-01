package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Reconnect;
import dev.aetheris.mc189.gui.CornerMark;
import java.util.List;
import net.minecraft.unmapped.C_19869088;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_19869088.class})
public abstract class ReconnectMixin extends C_85740840 {
   @Shadow
   @Final
   private C_85740840 f_75110938;
   @Shadow
   private List<String> f_18928216;
   @Unique
   private int aetheris$textWidth;
   @Unique
   private int aetheris$textHeight;

   @Inject(
      method = {"initGui"},
      at = {@At("TAIL")}
   )
   private void aetheris$add(CallbackInfo ci) {
      int y = this.f_78519977.isEmpty() ? this.f_07021018 : ((C_85125467)this.f_78519977.get(0)).f_24716782 + 24;
      if (Reconnect.possible() && y + 20 <= this.f_07021018) {
         this.f_78519977.add(new C_85125467(7302, this.f_05230747 / 2 - 100, y, "Reconnect"));
      }

      this.aetheris$textWidth = 0;

      for (String line : this.f_18928216) {
         this.aetheris$textWidth = Math.max(this.aetheris$textWidth, this.f_11884601.m_09235706(line));
      }

      this.aetheris$textHeight = this.f_18928216.size() * this.f_11884601.f_30706543;
   }

   @Inject(
      method = {"drawScreen"},
      at = {@At("TAIL")}
   )
   private void aetheris$taken(CallbackInfo ci) {
      CornerMark.taken(
         (this.f_05230747 - this.aetheris$textWidth) / 2.0F,
         (this.f_07021018 - this.aetheris$textHeight) / 2.0F,
         this.aetheris$textWidth,
         this.aetheris$textHeight
      );
   }

   @Inject(
      method = {"actionPerformed"},
      at = {@At("HEAD")}
   )
   private void aetheris$press(C_85125467 button, CallbackInfo ci) {
      if (button.f_92999450 == 7302) {
         Reconnect.connect(this.f_78495264, this.f_75110938);
      }
   }
}
