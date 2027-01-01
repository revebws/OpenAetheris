package dev.aetheris.mc189.modules;

import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.Figure;
import dev.aetheris.module.PaperDoll;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;

final class PaperDollHud extends PvpHud {
   private final PaperDoll look = new PaperDoll("sneak or ride");
   private boolean shown;

   PaperDollHud() {
      super("paperdoll", "Paper Doll", "Show your own player with its armor and held items. Hidden in third person.", Anchor.MIDDLE_LEFT, 0.01F, 0.0F);
      this.add(this.look.turn);
      this.add(this.look.head);
      this.add(this.look.hideStanding);
      this.textColor.visibleWhen(() -> false);
      this.shadow.visibleWhen(() -> false);
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.shown = this.look
         .shown(
            mc.f_58088711.f_33865429 == 0, player.m_48190713() && !player.isSpectator() && !player.m_18110524(), !player.m_40164672() && !player.m_38054694()
         );
   }

   @Override
   boolean hasContent() {
      return this.shown;
   }

   @Override
   void clearSession() {
      super.clearSession();
      this.shown = false;
   }

   @Override
   public void update(HudCanvas canvas) {
      this.getElement().setSize(48.0F, 68.0F);
   }

   @Override
   void drawContent(HudCanvas canvas) {
      C_57778754 player = Minecraft.m_20213497().f_28396371;
      if (player == null) {
         PaperDoll.outline(canvas, -4931887);
      } else {
         Figure.draw(canvas, player, this.look, 24.0F, 61.0F, this.getElement().getScale());
      }
   }
}
