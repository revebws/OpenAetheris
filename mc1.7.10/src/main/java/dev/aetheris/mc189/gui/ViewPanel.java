package dev.aetheris.mc189.gui;

import dev.aetheris.core.setting.Setting;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.replay.ReplayCamera;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.replay.ViewChoice;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_40996800;

final class ViewPanel {
   private static final int W = 316;
   private static final int HEAD = 46;
   private static final int EDGE = 16;
   private static final int LINE = 32;
   private static final long LOOK_NANOS = 500000000L;
   private final ReplaySession session;
   private final RowList list = new RowList();
   private final List<Widgets.Widget> settings = new ArrayList<>();
   private final MenuKit.Btn reset;
   private final MenuKit.Btn close;
   private List<ReplayCamera.Choice> others = List.of();
   private long looked;
   private float x;
   private float y;
   private float h;

   ViewPanel(ReplaySession session, Runnable closed) {
      this.session = session;
      ViewChoice view = session.view();

      for (Setting<?> s : view.getSettings()) {
         Widgets.Widget row = Widgets.forSetting(s);
         row.brief = true;
         if (s == view.hud || s == view.menus || s == view.pointer) {
            row.visible = () -> session.camera.wanted() == null && s.isVisible();
         }

         this.settings.add(row);
      }

      this.reset = new MenuKit.Btn("Reset", null, 2, () -> {
         view.resetValues();
         session.post(() -> session.camera.watch(null));
      });
      this.close = new MenuKit.Btn("", "x", 2, closed);
      this.close.tip = "Close (V)";
      this.fill();
   }

   private void fill() {
      List<Widgets.Widget> rows = new ArrayList<>(this.settings);
      rows.add(new Widgets.Header("Seen by"));
      String own = this.session.rec.player.isEmpty() ? "The recorded player" : this.session.rec.player;
      rows.add(new ViewPanel.Person(null, own));
      UUID wanted = this.session.camera.wanted();
      if (wanted != null && this.others.stream().noneMatch(ox -> ox.id().equals(wanted))) {
         rows.add(new ViewPanel.Person(new ReplayCamera.Choice(wanted, this.session.camera.name()), this.session.camera.name()));
      }

      for (ReplayCamera.Choice o : this.others) {
         rows.add(new ViewPanel.Person(o, o.name()));
      }

      this.list.set(rows, true);
   }

   void draw(Widgets.Ctx c, int width, float bottom) {
      if (c.now - this.looked > 500000000L) {
         this.looked = c.now;
         List<ReplayCamera.Choice> there = this.session.camera.others();
         if (!there.equals(this.others)) {
            this.others = there;
            this.fill();
         }
      }

      Paint p = c.p;
      this.x = width - 316 - 16;
      this.h = Math.min(bottom - 16.0F - 8.0F, (float)(46 + this.list.contentHeight() + 14));
      this.y = bottom - 8.0F - this.h;
      p.shadow(this.x, this.y, 316.0F, this.h, 14.0F, 32.0F, -1711276032);
      p.round(this.x, this.y, 316.0F, this.h, 14.0F, -99873261);
      p.stroke(this.x, this.y, 316.0F, this.h, 14.0F, 1.0F, 620756991);
      p.text("View", this.x + 18.0F, this.y + 23.0F + 1.0F, 15.0F, 1, -1512463);
      this.close.at(this.x + 316.0F - 40.0F, this.y + 8.0F, 30.0F, 30.0F).draw(c);
      this.reset.enabled = !this.session.view().asRecorded() || this.session.camera.wanted() != null;
      float w = this.reset.natural(p);
      this.reset.at(this.x + 316.0F - 44.0F - w, this.y + 8.0F, w, 30.0F).draw(c);
      this.list.bounds(Math.round(this.x + 12.0F), Math.round(this.y + 46.0F), 292, Math.round(this.h - 46.0F - 12.0F));
      this.list.draw(c, true, -99873261);
   }

   boolean contains(int mx, int my) {
      return mx >= this.x && my >= this.y && mx < this.x + 316.0F && my < this.y + this.h;
   }

   void mouseDown(int mx, int my, int button) {
      if (!this.close.click(mx, my, button) && !this.reset.click(mx, my, button)) {
         this.list.mouseDown(mx, my, button);

         for (Widgets.Widget row : this.settings) {
            if (row instanceof Widgets.Dropdown choice && choice.open) {
               choice.open = false;
               choice.adjust(1);
            }
         }
      }
   }

   void mouseDrag(int mx, int my) {
      this.list.mouseDrag(mx, my);
   }

   void mouseUp() {
      this.list.mouseUp();
   }

   boolean wheel(int mx, int my, int delta) {
      if (!this.contains(mx, my)) {
         return false;
      } else {
         this.list.wheel(delta);
         return true;
      }
   }

   boolean keyTyped(char ch, int key) {
      return this.list.keyTyped(ch, key);
   }

   void release() {
      this.list.blurAll();
   }

   boolean testRow(String label) {
      if (this.list.find(label) instanceof ViewPanel.Person person) {
         this.session.post(() -> this.session.camera.watch(person.who));
         return true;
      } else {
         return false;
      }
   }

   private final class Person extends Widgets.Widget {
      private final ReplayCamera.Choice who;
      private final String name;

      Person(ReplayCamera.Choice who, String name) {
         this.who = who;
         this.name = name;
      }

      private boolean chosen() {
         UUID wanted = ViewPanel.this.session.camera.wanted();
         return this.who == null ? wanted == null : this.who.id().equals(wanted);
      }

      private C_23527099 player() {
         Minecraft mc = Minecraft.m_20213497();
         C_40996800 p = (C_40996800)(mc.f_26407825 == null ? null : (this.who == null ? mc.f_28396371 : mc.f_26407825.getPlayerEntityByUUID(this.who.id())));
         return p instanceof C_23527099 ? (C_23527099)p : null;
      }

      @Override
      public int height() {
         return 32;
      }

      @Override
      public String label() {
         return this.name;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         float cy = this.y + 16.0F;
         if (hovered) {
            p.round(this.x + 4, this.y + 2, this.w - 8, 28.0F, 8.0F, Colors.alpha(-1, 0.05F));
         }

         C_23527099 there = this.player();
         if (there != null) {
            int skin = MenuTextures.glTex(there.m_68930603());
            p.image(skin, this.x + 14, cy - 9.0F, 18.0F, 18.0F, 0.125F, 0.125F, 0.25F, 0.25F, -1);
            p.image(skin, this.x + 14, cy - 9.0F, 18.0F, 18.0F, 0.625F, 0.125F, 0.75F, 0.25F, -1);
         } else {
            p.icon("user", this.x + 23, cy, 16.0F, -9209206);
         }

         boolean on = this.chosen();
         String state = there == null ? "not here now" : "";
         float right = this.x + this.w - 16 - (on ? 22 : 0);
         if (!state.isEmpty()) {
            p.textRight(state, right, cy, 11.5F, 0, -9209206);
            right -= p.width(state, 11.5F, 0) + 8.0F;
         }

         p.text(p.fit(this.name, right - this.x - 42.0F, 12.5F, on ? 1 : 0), this.x + 42, cy, 12.5F, on ? 1 : 0, on ? -1512463 : -6511694);
         if (on) {
            p.icon("check", this.x + this.w - 23, cy, 14.0F, -8285953);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0) {
            ViewPanel.this.session.post(() -> ViewPanel.this.session.camera.watch(this.who));
         }

         return false;
      }
   }
}
