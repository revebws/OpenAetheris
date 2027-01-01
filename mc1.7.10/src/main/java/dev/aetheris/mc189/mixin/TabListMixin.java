package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.TabList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97866173;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class TabListMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;
   private static final int AETHERIS$ROW = 553648127;

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE_STRING",
         args = {"ldc=playerList"},
         target = "Lnet/minecraft/profiler/Profiler;startSection(Ljava/lang/String;)V"
      )}
   )
   private void aetheris$listBegins(float partialTicks, boolean screenOpen, int mouseX, int mouseY, CallbackInfo ci) {
      AetherisClient.beforeTabList(this.f_18124716);
      Features.TAB_LIST.begin(this.f_18124716);
   }

   @Inject(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=playerList"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/opengl/GL11;glDisable(I)V",
         remap = false
      )}
   )
   private void aetheris$listEnds(float partialTicks, boolean screenOpen, int mouseX, int mouseY, CallbackInfo ci) {
      Features.TAB_LIST.end();
   }

   @ModifyExpressionValue(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=playerList"}
         )
      )},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/network/NetHandlerPlayClient;onlinePlayers:Ljava/util/List;"
      )}
   )
   private List<C_97147141> aetheris$arrange(List<C_97147141> list) {
      return Features.TAB_LIST.arrange(list);
   }

   @ModifyExpressionValue(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=playerList"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/scoreboard/ScorePlayerTeam;formatPlayerName(Lnet/minecraft/scoreboard/Team;Ljava/lang/String;)Ljava/lang/String;"
      )}
   )
   private String aetheris$logo(String row, @Local C_97147141 info) {
      return Features.USER_LOGO.row(info, row);
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=playerList"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;drawRect(IIIII)V"
      )}
   )
   private void aetheris$background(int left, int top, int right, int bottom, int color, Operation<Void> original) {
      int shown = color == 553648127 ? Features.TAB_LIST.rowBackground(color) : Features.TAB_LIST.background(color);
      if (color != 553648127) {
         Features.TAB_LIST.drew(right, bottom);
      }

      if (shown >>> 24 != 0) {
         GL11.glDisable(3008);
         original.call(left, top, right, bottom, shown);
      }
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=playerList"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      )}
   )
   private void aetheris$ping(C_97866173 gui, int x, int y, int u, int v, int width, int height, Operation<Void> original, @Local C_97147141 info) {
      if (!Features.TAB_LIST.numbers()) {
         original.call(gui, x, y, u, v, width, height);
      } else {
         int ping = info.getResponseTime();
         String text = Integer.toString(Math.max(0, ping));
         this.f_18124716.f_21497584.m_27673420(text, x + width - this.f_18124716.f_21497584.m_09235706(text), y, TabList.pingColor(ping));
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
