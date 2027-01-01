package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.ui.LeaveQuestion;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15891356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_66796240;
import net.minecraft.unmapped.C_78163332;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_88528069;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_95462098;

public final class PauseScreen extends MenuScreen {
   private final List<MenuKit.Btn> buttons = new ArrayList<>();
   private MenuKit.Btn leave;
   private boolean leaving;
   private final LeaveQuestion question = new LeaveQuestion();
   public static final String ASKS = "Click again to disconnect";

   public PauseScreen() {
      super(null);
   }

   @Override
   protected String title() {
      return "Game menu";
   }

   @Override
   protected int maxWidth() {
      return 440;
   }

   @Override
   protected int maxHeight() {
      return 470;
   }

   @Override
   protected int contentHeight() {
      return 180 + (this.f_78495264.m_10057689() ? 48 : 0) + 8 + 40 + 6;
   }

   @Override
   protected void build() {
      this.buttons.clear();
      this.buttons.add(new MenuKit.Btn("Back to game", "play", 0, this::onBack));
      this.buttons.add(new MenuKit.Btn("Options", "settings-2", 1, () -> this.f_78495264.m_52715402(new C_88528069(this, this.f_78495264.f_58088711))));
      this.buttons.add(new MenuKit.Btn("Client", "sliders-horizontal", 1, () -> this.f_78495264.m_52715402(AetherisScreen.reopen(this))));
      MenuKit.Btn achievements = new MenuKit.Btn(
         "Achievements", "trophy", 1, () -> this.f_78495264.m_52715402(new C_15891356(this, this.f_78495264.f_28396371.m_84886328()))
      );
      MenuKit.Btn stats = new MenuKit.Btn(
         "Statistics", "list-ordered", 1, () -> this.f_78495264.m_52715402(new C_66796240(this, this.f_78495264.f_28396371.m_84886328()))
      );
      if (this.f_78495264.f_28396371 == null) {
         achievements.enabled = false;
         stats.enabled = false;
      }

      this.buttons.add(achievements);
      this.buttons.add(stats);
      if (this.f_78495264.m_10057689()) {
         MenuKit.Btn lan = new MenuKit.Btn("Open to LAN", "wifi", 1, () -> this.f_78495264.m_52715402(new C_78163332(this)));
         lan.enabled = this.f_78495264.m_37046522() != null && !this.f_78495264.m_37046522().m_15599393();
         this.buttons.add(lan);
      }

      this.leave = new MenuKit.Btn(this.leaveLabel(), "log-out", 3, this::pressLeave);
      this.buttons.add(this.leave);
   }

   @Override
   protected void layout() {
      float y = this.cy + 34;
      float half = (this.cw - 10) / 2.0F;
      int i = 0;
      this.buttons.get(i++).at(this.cx, y, this.cw, 40.0F);
      y += 50.0F;
      this.buttons.get(i++).at(this.cx, y, half, 38.0F);
      this.buttons.get(i++).at(this.cx + half + 10.0F, y, half, 38.0F);
      y += 48.0F;
      this.buttons.get(i++).at(this.cx, y, half, 38.0F);
      this.buttons.get(i++).at(this.cx + half + 10.0F, y, half, 38.0F);
      y += 48.0F;
      if (this.f_78495264.m_10057689()) {
         this.buttons.get(i++).at(this.cx, y, this.cw, 38.0F);
         y += 48.0F;
      }

      y += 8.0F;
      this.buttons.get(i).at(this.cx, y, this.cw, 40.0F);
   }

   private String leaveLabel() {
      return this.f_78495264.m_16222516()
         ? "Save and quit to title"
         : (this.question.isOpen(Minecraft.m_55160953()) ? "Click again to disconnect" : "Disconnect");
   }

   public static boolean asks(Minecraft mc) {
      AetherisCore core = AetherisCore.get();
      return core != null && core.modules.client.askToLeave.get() && !mc.m_16222516();
   }

   private void pressLeave() {
      if (!asks(this.f_78495264) || this.question.press(Minecraft.m_55160953())) {
         this.leave();
      }
   }

   private void leave() {
      if (!this.leaving) {
         this.leaving = true;
         this.leave.enabled = false;
         boolean integrated = this.f_78495264.m_16222516();
         boolean realms = this.f_78495264.isConnectedToRealms();
         this.f_78495264.f_26407825.m_99760164();
         this.f_78495264.m_85741928((C_34399650)null);
         if (integrated) {
            this.f_78495264.m_52715402(new C_95462098());
         } else if (realms) {
            Game.toRealms();
         } else {
            this.f_78495264.m_52715402(new C_84978437(new C_95462098()));
         }
      }
   }

   @Override
   protected void onBack() {
      this.f_78495264.m_52715402(null);
      this.f_78495264.m_57091929();
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      Paint p = c.p;
      C_91543234 server = this.f_78495264.m_73689431();
      String where;
      if (this.f_78495264.m_16222516()) {
         where = this.f_78495264.m_37046522() != null && this.f_78495264.m_37046522().m_15599393() ? "Singleplayer, open to LAN" : "Singleplayer";
      } else if (server != null) {
         String name = C_49122968.m_43649046(server.f_20279990);
         where = Servers.title(name, server.f_01631523, this.f_78495264.f_58088711.f_39380965);
      } else {
         where = "Multiplayer";
      }

      p.icon(this.f_78495264.m_16222516() ? "user" : "server", this.cx + 8, this.cy + 10, 14.0F, -9209206);
      p.text(p.fit(where, this.cw - 24, 12.5F, 0), this.cx + 22, this.cy + 10, 12.5F, 0, -6511694);
      this.leave.label = this.leaveLabel();

      for (MenuKit.Btn b : this.buttons) {
         b.draw(c);
      }
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      for (MenuKit.Btn b : this.buttons) {
         if (b.click(mx, my, button)) {
            return true;
         }
      }

      return false;
   }

   public int[] buttonPoint(String label) {
      for (MenuKit.Btn b : this.buttons) {
         if (b.label.equals(label)) {
            return new int[]{Math.round(b.x + b.w / 2.0F), Math.round(b.y + b.h / 2.0F)};
         }
      }

      return null;
   }
}
