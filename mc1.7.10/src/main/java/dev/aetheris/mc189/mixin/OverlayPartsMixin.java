package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.screenshot.ShotChat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin({C_97866173.class})
public abstract class OverlayPartsMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;

   @WrapOperation(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      ), @At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      ), @At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      ), @At(
         value = "INVOKE",
         ordinal = 4,
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      ), @At(
         value = "INVOKE",
         ordinal = 5,
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      ), @At(
         value = "INVOKE",
         ordinal = 6,
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      )}
   )
   private void aetheris$bars(C_97866173 gui, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
      boolean placed = Overlay.HOTBAR.beginPart();
      original.call(gui, x, y, u, v, width, height);
      if (placed) {
         Overlay.HOTBAR.endPart();
      }
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderHotbarItem(IIIF)V"
      )}
   )
   private void aetheris$hotbarItem(C_97866173 gui, int slot, int x, int y, float partialTicks, Operation<Void> original) {
      boolean placed = Overlay.HOTBAR.beginPart();
      original.call(gui, slot, x, y, partialTicks);
      if (placed) {
         Overlay.HOTBAR.endPart();
      }
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderPlayerStats(II)V"
      )}
   )
   private void aetheris$stats(C_97866173 gui, int width, int height, Operation<Void> original) {
      boolean placed = Overlay.HOTBAR.beginPart();
      original.call(gui, width, height);
      if (AetherisClient.hud() != null) {
         Features.HUNGER_BAR.draw(this.f_18124716, AetherisClient.hud().resolution(this.f_18124716));
      }

      if (placed) {
         Overlay.HOTBAR.endPart();
      }
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=expLevel"}
         ),
         to = @At(
            value = "CONSTANT",
            args = {"stringValue=toolHighlight"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"
      )}
   )
   private int aetheris$level(C_23014920 font, String text, int x, int y, int color, Operation<Integer> original) {
      boolean placed = Overlay.HOTBAR.beginPart();
      int end = original.call(font, text, x, y, color);
      if (placed) {
         Overlay.HOTBAR.endPart();
      }

      return end;
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=toolHighlight"}
         ),
         to = @At(
            value = "CONSTANT",
            args = {"stringValue=demo"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I"
      )}
   )
   private int aetheris$itemName(C_23014920 font, String text, int x, int y, int color, Operation<Integer> original) {
      boolean placed = Overlay.HOTBAR.beginPart();
      int end = original.call(font, text, x, y, color);
      if (placed) {
         Overlay.HOTBAR.endPart();
      }

      return end;
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderScoreboard(Lnet/minecraft/scoreboard/ScoreObjective;IILnet/minecraft/client/gui/FontRenderer;)V"
      )}
   )
   private void aetheris$sidebar(C_97866173 gui, C_30593188 objective, int height, int width, C_23014920 font, Operation<Void> original) {
      if (!Overlay.SCOREBOARD.isMoved()) {
         original.call(gui, objective, height, width, font);
      } else {
         Overlay.SCOREBOARD.begin(0.0F, 0.0F);
         original.call(gui, objective, height, width, font);
         Overlay.SCOREBOARD.end();
      }
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=overlayMessage"}
         ),
         to = @At(
            value = "CONSTANT",
            args = {"stringValue=chat"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
         remap = false
      )}
   )
   private void aetheris$actionBar(float x, float y, float z, Operation<Void> original) {
      if (Overlay.ACTION_BAR.isMoved()) {
         Overlay.ACTION_BAR.place(x, y);
      } else {
         original.call(x, y - Overlay.actionBarLift(this.f_18124716), z);
      }
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;drawChat(I)V"
      )}
   )
   private void aetheris$chat(C_51094326 chat, int updateCounter, Operation<Void> original) {
      if (!ShotChat.leaveOut(chat)) {
         this.aetheris$placedChat(chat, updateCounter, Features.CHAT.slide(), original);
      } else {
         try {
            this.aetheris$placedChat(chat, updateCounter, 0.0F, original);
         } finally {
            ShotChat.putBack(chat);
         }
      }
   }

   @Unique
   private void aetheris$placedChat(C_51094326 chat, int updateCounter, float slide, Operation<Void> original) {
      boolean moved = Overlay.CHAT.isMoved();
      float lift = Overlay.chatLift(this.f_18124716);
      if (!moved && slide == 0.0F && lift == 0.0F) {
         original.call(chat, updateCounter);
      } else {
         float down = slide * 9.0F * chat.m_22474860() - lift;
         if (moved) {
            Overlay.CHAT.begin(0.0F, AetherisClient.hud().resolution(this.f_18124716).m_16103615() - 48.0F);
            down += Overlay.chatShift(this.f_18124716) / Overlay.CHAT.getElement().getScale();
         } else {
            GlStateManager.pushMatrix();
         }

         GlStateManager.translate(0.0F, down, 0.0F);
         original.call(chat, updateCounter);
         GlStateManager.popMatrix();
      }
   }
}
