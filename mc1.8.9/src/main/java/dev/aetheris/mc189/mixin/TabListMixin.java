package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.TabList;
import dev.aetheris.mc189.replay.Replay;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16311865;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16311865.class})
public abstract class TabListMixin {
   @Shadow
   @Final
   private Minecraft f_54004679;
   @Shadow
   private C_95231345 f_96045337;
   @Shadow
   private C_95231345 f_44018624;
   @Unique
   private static final int ROW = 553648127;
   @Unique
   private boolean aetheris$scaled;
   @Unique
   private int aetheris$width;

   @WrapOperation(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Math;min(II)I",
         ordinal = 1
      )}
   )
   private int aetheris$scaleList(int names, int room, Operation<Integer> original, int width, C_73166169 board, C_30593188 objective) {
      boolean texts = Features.TAB_LIST.header();
      float scale = Features.TAB_LIST.scale(this.f_54004679, names, width, texts ? this.f_96045337 : null, texts ? this.f_44018624 : null);
      this.aetheris$scaled = scale != 1.0F;
      this.aetheris$width = width;
      if (this.aetheris$scaled) {
         this.aetheris$width = Math.round(width / scale);
         C_37925375.m_55305366();
         C_37925375.m_77345436(scale, scale, 1.0F);
      }

      return original.call(Features.TAB_LIST.names(), this.aetheris$width - 50);
   }

   @ModifyVariable(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Math;min(II)I",
         ordinal = 1,
         shift = Shift.AFTER
      )},
      argsOnly = true,
      ordinal = 0
   )
   private int aetheris$screenWidth(int width) {
      return this.aetheris$width;
   }

   @Inject(
      method = {"renderPlayerlist"},
      at = {@At("RETURN")}
   )
   private void aetheris$scaledList(CallbackInfo ci) {
      if (this.aetheris$scaled) {
         C_37925375.m_23590488();
      }
   }

   @ModifyVariable(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "STORE",
         ordinal = 0
      )},
      ordinal = 0
   )
   private List<C_97147141> aetheris$arrange(List<C_97147141> list) {
      Features.TAB_LIST.arrange(list);
      return list;
   }

   @ModifyExpressionValue(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;isIntegratedServerRunning()Z"
      )}
   )
   private boolean aetheris$headsInOwnWorld(boolean own) {
      return Features.TAB_LIST.heads() && Replay.singleplayer(own);
   }

   @ModifyExpressionValue(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/NetworkManager;getIsencrypted()Z"
      )}
   )
   private boolean aetheris$headsOnServer(boolean encrypted) {
      return Features.TAB_LIST.heads() && encrypted;
   }

   @ModifyExpressionValue(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=13"}
      )}
   )
   private int aetheris$pingColumn(int vanilla) {
      return Features.TAB_LIST.pingColumn(this.f_54004679, vanilla);
   }

   @Inject(
      method = {"drawPing"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$pingNumber(int width, int x, int y, C_97147141 info, CallbackInfo ci) {
      if (Features.TAB_LIST.numbers()) {
         int ping = info.m_77971615();
         String text = Integer.toString(Math.max(0, ping));
         int textWidth = this.f_54004679.f_21497584.m_09235706(text);
         this.f_54004679.f_21497584.m_27673420(text, x + width - 1 - textWidth, y, TabList.pingColor(ping));
         ci.cancel();
      }
   }

   @ModifyArg(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiPlayerTabOverlay;drawRect(IIIII)V"
      )},
      index = 4
   )
   private int aetheris$background(int left, int top, int right, int bottom, int color) {
      int shown = color == 553648127 ? Features.TAB_LIST.rowBackground(color) : Features.TAB_LIST.background(color);
      if (color != 553648127) {
         Features.TAB_LIST.drew(right, bottom);
      }

      return shown;
   }

   @WrapWithCondition(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiPlayerTabOverlay;drawRect(IIIII)V"
      )}
   )
   private boolean aetheris$backgroundShown(int left, int top, int right, int bottom, int color) {
      return color >>> 24 != 0;
   }

   @ModifyExpressionValue(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "FIELD",
         ordinal = 0,
         target = "Lnet/minecraft/client/gui/GuiPlayerTabOverlay;header:Lnet/minecraft/util/IChatComponent;"
      )}
   )
   private C_95231345 aetheris$header(C_95231345 text) {
      return Features.TAB_LIST.header() ? text : null;
   }

   @ModifyExpressionValue(
      method = {"renderPlayerlist"},
      at = {@At(
         value = "FIELD",
         ordinal = 0,
         target = "Lnet/minecraft/client/gui/GuiPlayerTabOverlay;footer:Lnet/minecraft/util/IChatComponent;"
      )}
   )
   private C_95231345 aetheris$footer(C_95231345 text) {
      return Features.TAB_LIST.header() ? text : null;
   }
}
