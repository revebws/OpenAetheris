package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.CornerMark;
import net.minecraft.unmapped.C_76575783;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_76575783.class})
public abstract class CornerMarkListMixin {
   @Shadow
   protected int f_32805192;
   @Shadow
   protected int f_44335015;
   @Shadow
   protected int f_46226834;
   @Shadow
   protected int f_75523779;
   @Shadow
   protected float f_41255119;

   @Shadow
   protected abstract int m_40144889();

   @Shadow
   public abstract int m_77111189();

   @Shadow
   protected abstract int m_11670522();

   @Inject(
      method = {"drawScreen"},
      at = {@At("TAIL")}
   )
   private void aetheris$taken(CallbackInfo ci) {
      int content = this.m_40144889() + 4;
      int from = this.f_75523779 + this.f_32805192 / 2 - this.m_77111189() / 2;
      int to = from + this.m_77111189();
      if (content > this.f_46226834 - this.f_44335015) {
         to = Math.max(to, this.m_11670522() + 6);
      }

      int end = Math.min(this.f_46226834, this.f_44335015 + content - (int)this.f_41255119);
      if (end > this.f_44335015) {
         CornerMark.taken(from, this.f_44335015, to - from, end - this.f_44335015);
      }
   }
}
