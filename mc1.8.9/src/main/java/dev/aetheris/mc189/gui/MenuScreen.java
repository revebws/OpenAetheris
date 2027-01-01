package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Keyboard;

public abstract class MenuScreen extends ScaledScreen {
   protected static final int HEADER = 64;
   protected static final int FOOTER = 68;
   private static final long OPEN_NS = 200000000L;
   protected final C_85740840 parent;
   protected final Widgets.Ctx ctx = new Widgets.Ctx();
   protected final List<MenuKit.Btn> headerButtons = new ArrayList<>();
   protected final List<MenuKit.Btn> footerLeft = new ArrayList<>();
   protected final List<MenuKit.Btn> footerRight = new ArrayList<>();
   protected final List<MenuKit.Field> fields = new ArrayList<>();
   protected MenuKit.Modal modal;
   protected MenuKit.Field headerField;
   protected int px;
   protected int py;
   protected int pw;
   protected int ph;
   protected int cx;
   protected int cy;
   protected int cw;
   protected int ch;
   private long lastNanos = System.nanoTime();
   private final long opened = System.nanoTime();
   private final MenuKit.Btn back = new MenuKit.Btn("", "chevron-left", 1, this::onBack);

   protected MenuScreen(C_85740840 parent) {
      this.parent = parent;
   }

   protected abstract String title();

   protected int maxWidth() {
      return 980;
   }

   protected int maxHeight() {
      return 680;
   }

   protected int contentHeight() {
      return 0;
   }

   protected boolean hasFooter() {
      return !this.footerLeft.isEmpty() || !this.footerRight.isEmpty();
   }

   @Override
   public void m_41805697() {
      Keyboard.enableRepeatEvents(true);
      this.pw = Math.min(this.f_05230747 - 32, this.maxWidth());
      this.build();
      int need = this.contentHeight();
      this.ph = Math.min(this.f_07021018 - 32, need > 0 ? Math.min(this.maxHeight(), 76 + need + (this.hasFooter() ? 68 : 20)) : this.maxHeight());
      this.px = (this.f_05230747 - this.pw) / 2;
      this.py = (this.f_07021018 - this.ph) / 2;
      this.relayout();
   }

   protected void build() {
   }

   protected final void relayout() {
      Paint p = Paint.get();
      float hy = this.py + 32.0F;
      this.back.at(this.px + 20, hy - 17.0F, 34.0F, 34.0F);
      float rx = this.px + this.pw - 20;

      for (int i = this.headerButtons.size() - 1; i >= 0; i--) {
         MenuKit.Btn b = this.headerButtons.get(i);
         if (b.visible) {
            float bw = b.label != null && !b.label.isEmpty() ? Math.max(34.0F, b.natural(p)) : 34.0F;
            rx -= bw;
            b.at(rx, hy - 17.0F, bw, 34.0F);
            rx -= 8.0F;
         }
      }

      if (this.headerField != null) {
         float fw = Math.min(260.0F, Math.max(140.0F, rx - (this.px + 260)));
         this.headerField.at(rx - fw, hy - 17.0F, fw, 34.0F);
      }

      float fy = this.py + this.ph - 34.0F - 18.0F;
      float lx = this.px + 24;

      for (MenuKit.Btn b : this.footerLeft) {
         float bw = Math.max(b.label != null && !b.label.isEmpty() ? 100.0F : 36.0F, b.natural(p));
         b.at(lx, fy, bw, 36.0F);
         lx += bw + 8.0F;
      }

      float fx = this.px + this.pw - 24;

      for (int ix = this.footerRight.size() - 1; ix >= 0; ix--) {
         MenuKit.Btn b = this.footerRight.get(ix);
         float bw = Math.max(110.0F, b.natural(p));
         fx -= bw;
         b.at(fx, fy, bw, 36.0F);
         fx -= 8.0F;
      }

      this.cx = this.px + 24;
      this.cy = this.py + 64 + 12;
      this.cw = this.pw - 48;
      this.ch = this.ph - 64 - 12 - (this.hasFooter() ? 68 : 20);
      this.layout();
   }

   protected void layout() {
   }

   protected abstract void drawContent(Widgets.Ctx var1);

   protected boolean contentClick(int mx, int my, int button) {
      return false;
   }

   protected void contentDrag(int mx, int my, int button) {
   }

   protected void contentRelease(int mx, int my, int button) {
   }

   protected void contentWheel(int mx, int my, int delta) {
   }

   protected boolean contentKey(char ch, int key) {
      return false;
   }

   protected void onBack() {
      this.f_78495264.m_52715402(this.parent);
   }

   protected final void showModal(MenuKit.Modal m) {
      this.modal = m;

      for (MenuKit.Field f : this.fields) {
         f.focused = false;
      }

      if (this.headerField != null) {
         this.headerField.focused = false;
      }
   }

   protected final void closeModal() {
      this.modal = null;
   }

   @Override
   public void m_53520780() {
      if (this.f_78495264.f_26407825 == null) {
         Panorama.tick();
      }
   }

   @Override
   public void m_47002234() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   protected final void render(int mouseX, int mouseY, float partialTicks) {
      long now = System.nanoTime();
      float dt = Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
      this.lastNanos = now;
      if (this.f_78495264.f_26407825 == null) {
         Panorama.draw(this.f_78495264, mouseX, mouseY, partialTicks, this.f_05230747, this.f_07021018, -1207367154);
      }

      Paint p = Paint.get();
      p.begin(this.uiScale);
      this.ctx.p = p;
      this.ctx.dt = dt;
      this.ctx.now = now;
      this.ctx.mouseX = this.modal != null ? -10000 : mouseX;
      this.ctx.mouseY = this.modal != null ? -10000 : mouseY;
      if (this.f_78495264.f_26407825 != null) {
         p.rect(0.0F, 0.0F, this.f_05230747, this.f_07021018, Backdrop.colour(-1610349305));
      }

      float openT = Widgets.ease(Math.min(1.0F, (float)(now - this.opened) / 2.0E8F));
      p.setAlpha(openT);
      p.setOffset(0.0F, (1.0F - openT) * 10.0F);
      p.shadow(this.px, this.py, this.pw, this.ph, 16.0F, 36.0F, -1711276032);
      p.round(this.px, this.py, this.pw, this.ph, 16.0F, -99873261);
      p.stroke(this.px, this.py, this.pw, this.ph, 16.0F, 1.0F, 620756991);
      float hy = this.py + 32.0F;
      this.back.draw(this.ctx);
      p.text(p.fit(this.title(), this.pw / 2.0F, 18.0F, 1), this.px + 68, hy, 18.0F, 1, -1512463);

      for (MenuKit.Btn b : this.headerButtons) {
         b.draw(this.ctx);
      }

      if (this.headerField != null) {
         this.headerField.draw(this.ctx);
      }

      p.hline(this.px, this.py + 64, this.pw, 352321535);
      if (this.hasFooter()) {
         p.hline(this.px, this.py + this.ph - 68, this.pw, 352321535);
      }

      this.drawContent(this.ctx);

      for (MenuKit.Btn b : this.footerLeft) {
         b.draw(this.ctx);
      }

      for (MenuKit.Btn b : this.footerRight) {
         b.draw(this.ctx);
      }

      this.drawOverlay(this.ctx);
      p.setOffset(0.0F, 0.0F);
      p.setAlpha(1.0F);
      if (this.modal != null) {
         this.ctx.mouseX = mouseX;
         this.ctx.mouseY = mouseY;
         this.modal.draw(this.ctx, this.f_05230747, this.f_07021018);
      }

      p.flush();
      Draw.endOverlay();
   }

   @Override
   protected boolean showsMark() {
      return this.modal == null;
   }

   @Override
   protected void markObstacles(List<float[]> out) {
      out.add(new float[]{this.px, this.py, this.pw, this.ph});
   }

   protected void drawOverlay(Widgets.Ctx c) {
   }

   @Override
   protected void m_23755539(int mx, int my, int button) {
      if (this.modal != null) {
         this.modal.mouseDown(Paint.get(), mx, my, button);
      } else {
         Paint p = Paint.get();
         if (this.headerField != null) {
            this.headerField.mouseDown(p, mx, my);
         }

         for (MenuKit.Field f : this.fields) {
            f.mouseDown(p, mx, my);
         }

         if (!this.back.click(mx, my, button)) {
            for (MenuKit.Btn b : this.headerButtons) {
               if (b.click(mx, my, button)) {
                  return;
               }
            }

            for (MenuKit.Btn bx : this.footerLeft) {
               if (bx.click(mx, my, button)) {
                  return;
               }
            }

            for (MenuKit.Btn bxx : this.footerRight) {
               if (bxx.click(mx, my, button)) {
                  return;
               }
            }

            this.contentClick(mx, my, button);
         }
      }
   }

   @Override
   protected void m_52921597(int mx, int my, int button, long held) {
      if (this.modal == null) {
         this.contentDrag(mx, my, button);
      }
   }

   @Override
   protected void m_47537840(int mx, int my, int button) {
      if (this.modal == null) {
         this.contentRelease(mx, my, button);
      }
   }

   @Override
   protected void onWheel(int mx, int my, int delta) {
      if (this.modal == null) {
         this.contentWheel(mx, my, delta);
      }
   }

   @Override
   protected void m_29116903(char ch, int key) {
      if (this.modal != null) {
         this.modal.keyTyped(ch, key);
      } else if (this.headerField == null || !this.headerField.focused || !this.headerField.keyTyped(ch, key)) {
         for (MenuKit.Field f : this.fields) {
            if (f.focused && f.keyTyped(ch, key)) {
               return;
            }
         }

         if (!this.contentKey(ch, key)) {
            if (key == 1) {
               this.onBack();
            } else {
               if (this.headerField != null && !this.headerField.focused && ch >= ' ' && ch != 127 && key != 57) {
                  this.headerField.focused = true;
                  this.headerField.keyTyped(ch, key);
               }
            }
         }
      }
   }

   public String testDialog() {
      return this.modal == null ? null : this.modal.title;
   }

   public int[] testFind(String name) {
      List<MenuKit.Btn> buttons = new ArrayList<>(this.modal != null ? this.modal.buttons : this.headerButtons);
      if (this.modal == null) {
         buttons.addAll(this.footerLeft);
         buttons.addAll(this.footerRight);
      }

      for (MenuKit.Btn b : buttons) {
         if (b.visible && b.enabled && (name.equals(b.label) || name.equals(b.tip))) {
            return new int[]{(int)(b.x + b.w / 2.0F), (int)(b.y + b.h / 2.0F)};
         }
      }

      return null;
   }

   protected static void card(Widgets.Ctx c, float x, float y, float w, float h, float hover, boolean selected) {
      Paint p = c.p;
      int fill = selected ? Colors.mix(-15394785, -9667073, 0.12F) : Colors.mix(-15394785, -15065819, hover);
      p.round(x, y, w, h, 12.0F, fill);
      p.stroke(x, y, w, h, 12.0F, 1.0F, selected ? Colors.alpha(-9667073, 0.7F) : 352321535);
   }
}
