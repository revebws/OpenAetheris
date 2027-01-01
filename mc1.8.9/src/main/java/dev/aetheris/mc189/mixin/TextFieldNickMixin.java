package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.NickHider;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_23014920;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16178213.class})
public abstract class TextFieldNickMixin {
   @Shadow
   @Final
   private C_23014920 f_08457791;
   @Shadow
   public int f_62122459;
   @Shadow
   public int f_90267608;
   @Shadow
   @Final
   private int f_63065497;
   @Shadow
   @Final
   private int f_30184164;
   @Shadow
   private String f_07858179;
   @Shadow
   private boolean f_17060668;
   @Shadow
   private boolean f_03252369;
   @Shadow
   private int f_26530929;
   @Shadow
   private int f_60767391;
   @Shadow
   private int f_24567658;
   @Unique
   private int aetheris$shownFrom;

   @Shadow
   public abstract int m_91553814();

   @Shadow
   public abstract void m_52969659(int var1);

   @Shadow
   public abstract void m_58527884(int var1);

   @WrapMethod(
      method = {"drawTextBox"}
   )
   private void aetheris$drawShown(Operation<Void> original) {
      NickHider nick = Features.NICK_HIDER;
      if (nick.isEnabled() && !nick.isReal()) {
         NickHider.Shown shown = nick.shown(this.f_07858179);
         nick.real(() -> {
            if (shown == null) {
               this.aetheris$shownFrom = this.f_26530929;
               original.call();
            } else {
               this.aetheris$drawAs(shown, original);
            }

            return null;
         });
      } else {
         original.call();
      }
   }

   @Unique
   private void aetheris$drawAs(NickHider.Shown shown, Operation<Void> original) {
      String typed = this.f_07858179;
      int cursor = this.f_60767391;
      int selection = this.f_24567658;
      int from = this.f_26530929;

      try {
         this.f_07858179 = shown.text;
         this.f_60767391 = shown.shown(cursor);
         this.f_26530929 = this.aetheris$shownFrom;
         int n = 0;

         for (int before = -1; before != this.f_26530929 && n < 8; n++) {
            before = this.f_26530929;
            this.m_58527884(shown.shown(selection));
         }

         this.aetheris$shownFrom = this.f_26530929;
         original.call();
      } finally {
         this.f_07858179 = typed;
         this.f_60767391 = cursor;
         this.f_24567658 = selection;
         this.f_26530929 = from;
      }
   }

   @WrapOperation(
      method = {"setSelectionPos", "mouseClicked"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;trimStringToWidth(Ljava/lang/String;I)Ljava/lang/String;"
      )}
   )
   private String aetheris$fits(C_23014920 font, String text, int width, Operation<String> trim) {
      return Features.NICK_HIDER.real(() -> trim.call(font, text, width));
   }

   @WrapOperation(
      method = {"setSelectionPos"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;trimStringToWidth(Ljava/lang/String;IZ)Ljava/lang/String;"
      )}
   )
   private String aetheris$fitsBefore(C_23014920 font, String text, int width, boolean fromEnd, Operation<String> trim) {
      return Features.NICK_HIDER.real(() -> trim.call(font, text, width, fromEnd));
   }

   @Inject(
      method = {"mouseClicked"},
      at = {@At("TAIL")}
   )
   private void aetheris$clickShown(int x, int y, int button, CallbackInfo ci) {
      if (this.f_03252369
         && button == 0
         && x >= this.f_62122459
         && x < this.f_62122459 + this.f_63065497
         && y >= this.f_90267608
         && y < this.f_90267608 + this.f_30184164) {
         NickHider nick = Features.NICK_HIDER;
         NickHider.Shown shown = nick.shown(this.f_07858179);
         if (shown != null) {
            int from = Math.min(this.aetheris$shownFrom, shown.text.length());
            int at = x - this.f_62122459 - (this.f_17060668 ? 4 : 0);
            String before = nick.real(() -> this.f_08457791.m_62332220(this.f_08457791.m_62332220(shown.text.substring(from), this.m_91553814()), at));
            this.m_52969659(shown.real(from + before.length()));
         }
      }
   }
}
