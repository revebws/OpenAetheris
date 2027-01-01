package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.hud.GuiScales;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.modules.PvpModules;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GuiIngameMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;

   @WrapOperation(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      )}
   )
   private void aetheris$crosshair(C_97866173 gui, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
      if (PvpModules.CROSSHAIR.isEnabled() && u == 0 && v == 0 && width == 16 && height == 16) {
         PvpModules.CROSSHAIR.draw(x + 7, y + 7);
      } else if (Features.GUI_SCALE.isEnabled() && width == 16 && height == 16) {
         this.aetheris$scaledCrosshair(gui, x, y, u, v, original);
      } else {
         original.call(gui, x, y, u, v, width, height);
      }
   }

   @Unique
   private void aetheris$scaledCrosshair(C_97866173 gui, int x, int y, int u, int v, Operation<Void> original) {
      double scale = Features.GUI_SCALE.crosshair.scale();
      int game = Features.GUI_SCALE.gameScale();
      if (scale == game) {
         original.call(gui, x, y, u, v, 16, 16);
      } else {
         C_37925375.m_55305366();
         C_37925375.m_36201038(
            (float)(GuiScales.crosshair(this.f_18124716.f_31800787, scale) / game),
            (float)(GuiScales.crosshair(this.f_18124716.f_74192110, scale) / game),
            0.0F
         );
         C_37925375.m_77345436((float)(scale / game), (float)(scale / game), 1.0F);
         original.call(gui, 0, 0, u, v, 16, 16);
         C_37925375.m_23590488();
      }
   }

   @Inject(
      method = {"renderVignette"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$skipVignette(float lightLevel, C_43718703 scaledRes, CallbackInfo ci) {
      AetherisCore core = AetherisCore.get();
      if (core != null && !core.modules.video.vignette.get() || !Shaders.vignette()) {
         ci.cancel();
         C_37925375.m_55656894(770, 771, 1, 0);
      }
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/entity/player/InventoryPlayer;armorItemInSlot(I)Lnet/minecraft/item/ItemStack;"
      )}
   )
   private void aetheris$lowHealth(float partialTicks, CallbackInfo ci) {
      Features.LOW_HEALTH.draw(this.f_18124716);
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiPlayerTabOverlay;renderPlayerlist(ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreObjective;)V"
      )}
   )
   private void aetheris$beforeTabList(float partialTicks, CallbackInfo ci) {
      AetherisClient.beforeTabList(this.f_18124716);
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("TAIL")}
   )
   private void aetheris$renderHud(float partialTicks, CallbackInfo ci) {
      AetherisClient.renderHud(this.f_18124716);
   }
}
