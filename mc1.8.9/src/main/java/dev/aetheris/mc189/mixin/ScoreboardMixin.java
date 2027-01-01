package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.hud.Overlay;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class ScoreboardMixin {
   @Unique
   private boolean aetheris$numbers;

   @Inject(
      method = {"renderScoreboard"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$hide(C_30593188 objective, C_43718703 resolution, CallbackInfo ci) {
      if (!Features.SCOREBOARD.shown()) {
         ci.cancel();
      } else {
         this.aetheris$numbers = Overlay.sidebarNumbers(objective);
      }
   }

   @ModifyArg(
      method = {"renderScoreboard"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I",
         ordinal = 1
      )}
   )
   private String aetheris$lineWidth(String line) {
      int cut = this.aetheris$numbers ? -1 : line.lastIndexOf(": ");
      return cut >= 0 ? line.substring(0, cut) : line;
   }

   @ModifyArg(
      method = {"renderScoreboard"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;drawRect(IIIII)V"
      )},
      index = 4
   )
   private int aetheris$background(int color) {
      return Features.SCOREBOARD.background(color);
   }

   @WrapWithCondition(
      method = {"renderScoreboard"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;drawRect(IIIII)V"
      )}
   )
   private boolean aetheris$backgroundShown(int left, int top, int right, int bottom, int color) {
      return color >>> 24 != 0;
   }

   @Unique
   private static boolean aetheris$plain(C_23014920 font, String text, int x, int y, int color) {
      if (Features.SCOREBOARD.shadow()) {
         font.m_11445413(text, x, y, color, true);
         return false;
      } else {
         return true;
      }
   }

   @WrapWithCondition(
      method = {"renderScoreboard"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I",
         ordinal = 0
      )}
   )
   private boolean aetheris$name(C_23014920 font, String text, int x, int y, int color) {
      return aetheris$plain(font, text, x, y, color);
   }

   @WrapWithCondition(
      method = {"renderScoreboard"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I",
         ordinal = 2
      )}
   )
   private boolean aetheris$title(C_23014920 font, String text, int x, int y, int color) {
      return aetheris$plain(font, text, x, y, color);
   }

   @WrapWithCondition(
      method = {"renderScoreboard"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I",
         ordinal = 1
      )}
   )
   private boolean aetheris$score(C_23014920 font, String text, int x, int y, int color) {
      return this.aetheris$numbers && aetheris$plain(font, text, x, y, color);
   }
}
