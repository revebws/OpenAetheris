package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_42672517;
import net.minecraft.unmapped.C_43314399;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_59172299;
import net.minecraft.unmapped.C_66909242;
import net.minecraft.unmapped.C_67645866;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_79360482;
import net.minecraft.unmapped.C_80955943;
import net.minecraft.unmapped.C_85740840;

public final class OptionsScreen extends MenuScreen {
   private static final int CARD_H = 64;
   private static final int GAP = 10;
   private final List<OptionsScreen.Group> groups = new ArrayList<>();
   private MenuKit.Btn difficulty;
   private MenuKit.Btn lock;
   private boolean draggingFov;
   private float fovX;
   private float fovY;
   private float fovW;

   public OptionsScreen(C_85740840 parent) {
      super(parent);
   }

   @Override
   protected String title() {
      return "Options";
   }

   @Override
   protected int maxWidth() {
      return 860;
   }

   @Override
   protected int maxHeight() {
      return 600;
   }

   @Override
   protected int contentHeight() {
      int cols = Math.min(this.f_05230747 - 32, this.maxWidth()) - 48 >= 640 ? 3 : 2;
      int rows = (this.groups.size() + cols - 1) / cols;
      return 106 + rows * 74 + 4;
   }

   @Override
   protected void build() {
      this.headerButtons.clear();
      this.groups.clear();
      this.groups.add(new OptionsScreen.Group("Video", "Graphics and render distance", "monitor", () -> new C_42672517(this, this.f_78495264.f_58088711)));
      this.groups.add(new OptionsScreen.Group("Controls", "Key bindings and mouse", "keyboard", () -> new C_67645866(this, this.f_78495264.f_58088711)));
      this.groups
         .add(new OptionsScreen.Group("Music & Sounds", "Volume of each sound category", "volume-2", () -> new C_66909242(this, this.f_78495264.f_58088711)));
      if (Game.skinScreen(this) != null) {
         this.groups.add(new OptionsScreen.Group("Skin", "Which skin layers are shown", "shirt", () -> Game.skinScreen(this)));
      }

      this.groups
         .add(
            new OptionsScreen.Group("Chat", "Chat visibility, colors, size and links", "message-square", () -> new C_43314399(this, this.f_78495264.f_58088711))
         );
      this.groups
         .add(
            new OptionsScreen.Group(
               "Language", "The game's language", "languages", () -> new C_79360482(this, this.f_78495264.f_58088711, this.f_78495264.m_38958848())
            )
         );
      this.groups.add(new OptionsScreen.Group("Resource packs", "Textures, sounds and fonts", "layers", () -> new C_80955943(this)));
      this.groups.add(new OptionsScreen.Group("Client", "Aetheris modules and settings", "sliders-horizontal", () -> AetherisScreen.reopen(this)));
      this.groups.add(new OptionsScreen.Group("Snooper", "Usage data sent to Mojang", "activity", () -> new C_59172299(this, this.f_78495264.f_58088711)));
      this.difficulty = null;
      this.lock = null;
      if (this.f_78495264.f_26407825 != null) {
         this.difficulty = new MenuKit.Btn(this.difficultyName(), "chevrons-up-down", 1, this::cycleDifficulty);
         boolean canLock = Game.canLockDifficulty() && this.f_78495264.m_10057689() && !this.f_78495264.f_26407825.m_67440400().m_54777902();
         if (canLock) {
            this.lock = new MenuKit.Btn("", "lock", 1, this::confirmLock);
            this.lock.tip = "Lock difficulty";
         }

         this.updateDifficulty();
      }
   }

   private String difficultyName() {
      C_57526564 d = this.f_78495264.f_26407825.getDifficulty();
      String n = d.name().toLowerCase(Locale.ROOT);
      String label = Character.toUpperCase(n.charAt(0)) + n.substring(1);
      return this.f_78495264.f_26407825.m_67440400().m_54777902() ? "Hardcore" : label;
   }

   private void updateDifficulty() {
      if (this.difficulty != null) {
         boolean locked = this.f_78495264.f_26407825.m_67440400().isDifficultyLocked();
         boolean hardcore = this.f_78495264.f_26407825.m_67440400().m_54777902();
         this.difficulty.label = this.difficultyName();
         this.difficulty.enabled = this.f_78495264.m_10057689() && !locked && !hardcore;
         if (this.lock != null) {
            this.lock.enabled = !locked;
            this.lock.tip = locked ? "Difficulty is locked" : "Lock difficulty";
         }
      }
   }

   private void cycleDifficulty() {
      C_57526564 d = this.f_78495264.f_26407825.getDifficulty();
      Game.setDifficulty(this.f_78495264, C_57526564.m_64698342((d.m_51872024() + 1) % 4));
      this.updateDifficulty();
   }

   private void confirmLock() {
      MenuKit.Modal m = new MenuKit.Modal("Lock world difficulty");
      m.message = "The difficulty of this world will be set to " + this.difficultyName() + " for good. You won't be able to change it.";
      m.onCancel = this::closeModal;
      m.button("Cancel", 2, this::closeModal);
      m.button("Lock difficulty", 0, () -> {
         this.f_78495264.f_26407825.m_67440400().setDifficultyLocked(true);
         this.closeModal();
         this.updateDifficulty();
      });
      this.showModal(m);
   }

   @Override
   protected void layout() {
      float y = this.cy + 30;
      this.fovX = this.cx;
      this.fovY = y;
      this.fovW = this.difficulty == null ? this.cw : (this.cw - 24) / 2.0F;
      if (this.difficulty != null) {
         float dx = this.cx + this.fovW + 24.0F;
         float dw = this.cw - this.fovW - 24.0F;
         float bw = this.lock == null ? dw : dw - 44.0F;
         this.difficulty.at(dx, y + 6.0F, bw, 34.0F);
         if (this.lock != null) {
            this.lock.at(dx + bw + 10.0F, y + 6.0F, 34.0F, 34.0F);
         }
      }

      int cols = this.cw >= 640 ? 3 : 2;
      float gw = (this.cw - (cols - 1) * 10) / cols;
      float gy = y + 76.0F;

      for (int i = 0; i < this.groups.size(); i++) {
         OptionsScreen.Group g = this.groups.get(i);
         g.x = this.cx + i % cols * (gw + 10.0F);
         g.y = gy + i / cols * 74;
         g.w = gw;
      }
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      Paint p = c.p;
      p.text("GAME", this.cx + 2, this.cy + 12, 10.5F, 1, -9209206);
      this.drawFov(c);
      if (this.difficulty != null) {
         p.text("Difficulty", this.difficulty.x, this.fovY - 2.0F, 12.5F, 1, -6511694);
         this.difficulty.draw(c);
         if (this.lock != null) {
            this.lock.draw(c);
         }
      }

      p.text("SETTINGS", this.cx + 2, this.groups.get(0).y - 18.0F, 10.5F, 1, -9209206);

      for (OptionsScreen.Group g : this.groups) {
         boolean over = c.mouseX >= g.x && c.mouseX < g.x + g.w && c.mouseY >= g.y && c.mouseY < g.y + 64.0F;
         g.hover = Anim.approach(g.hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
         card(c, g.x, g.y, g.w, 64.0F, g.hover, false);
         p.round(g.x + 12.0F, g.y + 14.0F, 36.0F, 36.0F, 9.0F, Colors.mix(-14670803, 644644351, g.hover));
         p.icon(g.icon, g.x + 30.0F, g.y + 32.0F, 17.0F, Colors.mix(-6511694, -8285953, g.hover));
         p.text(p.fit(g.title, g.w - 90.0F, 13.5F, 1), g.x + 60.0F, g.y + 24.0F, 13.5F, 1, -1512463);
         p.text(p.fit(g.desc, g.w - 90.0F, 11.5F, 0), g.x + 60.0F, g.y + 43.0F, 11.5F, 0, -9209206);
         p.icon("chevron-right", g.x + g.w - 18.0F, g.y + 32.0F, 14.0F, Colors.mix(-9209206, -1512463, g.hover));
      }
   }

   private void drawFov(Widgets.Ctx c) {
      Paint p = c.p;
      float fov = this.f_78495264.f_58088711.f_24379561;
      String value = Math.round(fov) == 70 ? "Normal" : (Math.round(fov) >= 110 ? "Quake Pro" : String.valueOf(Math.round(fov)));
      p.text("Field of view", this.fovX, this.fovY - 2.0F, 12.5F, 1, -6511694);
      p.textRight(value, this.fovX + this.fovW, this.fovY - 2.0F, 12.5F, 1, -1512463);
      float ty = this.fovY + 23.0F;
      float t = (fov - 30.0F) / 80.0F;
      boolean over = c.mouseX >= this.fovX - 6.0F && c.mouseX < this.fovX + this.fovW + 6.0F && Math.abs(c.mouseY - ty) < 14.0F;
      p.round(this.fovX, ty - 3.0F, this.fovW, 6.0F, 3.0F, -13881030);
      p.round(this.fovX, ty - 3.0F, this.fovW * t, 6.0F, 3.0F, -9667073);
      float kx = this.fovX + this.fovW * t;
      p.circle(kx, ty, !this.draggingFov && !over ? 8.0F : 9.0F, -657414);
   }

   private void setFov(int mx) {
      float t = Math.max(0.0F, Math.min(1.0F, (mx - this.fovX) / this.fovW));
      this.f_78495264.f_58088711.f_24379561 = Math.round(30.0F + t * 80.0F);
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      if (button != 0) {
         return false;
      } else if (this.difficulty != null && this.difficulty.click(mx, my, button)) {
         return true;
      } else if (this.lock != null && this.lock.click(mx, my, button)) {
         return true;
      } else if (mx >= this.fovX - 6.0F && mx < this.fovX + this.fovW + 6.0F && Math.abs(my - (this.fovY + 23.0F)) < 14.0F) {
         this.draggingFov = true;
         this.setFov(mx);
         return true;
      } else {
         for (OptionsScreen.Group g : this.groups) {
            if (mx >= g.x && mx < g.x + g.w && my >= g.y && my < g.y + 64.0F) {
               this.f_78495264.m_08508000().m_76360080(C_70106630.m_45291123(new C_22168528("gui.button.press"), 1.0F));
               this.f_78495264.m_52715402(g.open.get());
               return true;
            }
         }

         return false;
      }
   }

   @Override
   protected void contentDrag(int mx, int my, int button) {
      if (this.draggingFov) {
         this.setFov(mx);
      }
   }

   @Override
   protected void contentRelease(int mx, int my, int button) {
      if (this.draggingFov) {
         this.draggingFov = false;
         this.f_78495264.f_58088711.m_18664673();
      }
   }

   @Override
   protected boolean contentKey(char ch, int key) {
      return false;
   }

   @Override
   protected void onBack() {
      this.f_78495264.f_58088711.m_18664673();
      super.onBack();
   }

   public int[] groupPoint(String title) {
      for (OptionsScreen.Group g : this.groups) {
         if (g.title.equals(title)) {
            return new int[]{Math.round(g.x + g.w / 2.0F), Math.round(g.y + 32.0F)};
         }
      }

      return null;
   }

   private static final class Group {
      final String title;
      final String desc;
      final String icon;
      final Supplier<C_85740840> open;
      float x;
      float y;
      float w;
      float hover;

      Group(String title, String desc, String icon, Supplier<C_85740840> open) {
         this.title = title;
         this.desc = desc;
         this.icon = icon;
         this.open = open;
      }
   }
}
