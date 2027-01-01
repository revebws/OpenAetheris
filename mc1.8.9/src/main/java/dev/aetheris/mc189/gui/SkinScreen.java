package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_85740840;

public final class SkinScreen extends ScaledScreen {
   private static final int HEADER = 64;
   private static final long OPEN_NS = 200000000L;
   private final C_85740840 parent;
   private final AccountPages pages;
   private final RowList list = new RowList();
   private final Widgets.Ctx ctx = new Widgets.Ctx();
   private int built = Integer.MIN_VALUE;
   private long lastNanos = System.nanoTime();
   private final long opened = System.nanoTime();
   private float backHover;
   private float closeHover;
   private int px;
   private int py;
   private int pw;
   private int ph;

   SkinScreen(C_85740840 parent, AccountPages pages) {
      this.parent = parent;
      this.pages = pages;
      pages.openSkin();
   }

   @Override
   public void m_41805697() {
      this.pw = Math.min(this.f_05230747 - 24, 700);
      this.ph = Math.min(this.f_07021018 - 24, 620);
      this.px = (this.f_05230747 - this.pw) / 2;
      this.py = (this.f_07021018 - this.ph) / 2;
      this.list.bounds(this.px + 24, this.py + 64 + 8, this.pw - 48, this.ph - 64 - 24);
   }

   private void rebuild() {
      if (this.pages.version() != this.built) {
         List<Widgets.Widget> rows = new ArrayList<>();
         this.pages.buildSkin(rows);
         this.list.set(rows, this.built != Integer.MIN_VALUE);
         this.built = this.pages.version();
      }
   }

   @Override
   public boolean m_94022149() {
      return false;
   }

   @Override
   protected void render(int mouseX, int mouseY, float partialTicks) {
      this.rebuild();
      long now = System.nanoTime();
      float dt = Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
      this.lastNanos = now;
      Paint p = Paint.get();
      p.begin(this.uiScale);
      this.ctx.p = p;
      this.ctx.dt = dt;
      this.ctx.mouseX = mouseX;
      this.ctx.mouseY = mouseY;
      this.ctx.now = now;
      float openT = Widgets.ease(Math.min(1.0F, (float)(now - this.opened) / 2.0E8F));
      p.rect(0.0F, 0.0F, this.f_05230747, this.f_07021018, this.f_78495264.f_26407825 == null ? -16250612 : Backdrop.colour(-1610349305));
      p.setAlpha(openT);
      p.setOffset(0.0F, (1.0F - openT) * 10.0F);
      p.shadow(this.px, this.py, this.pw, this.ph, 16.0F, 36.0F, -1711276032);
      p.round(this.px, this.py, this.pw, this.ph, 16.0F, -99873261);
      p.stroke(this.px, this.py, this.pw, this.ph, 16.0F, 1.0F, 620756991);
      int my = mouseY - Math.round((1.0F - openT) * 10.0F);
      this.ctx.mouseY = my;
      float hy = this.py + 32.0F;
      boolean overBack = this.inBack(mouseX, my);
      this.backHover = Anim.approach(this.backHover, overBack ? 1.0F : 0.0F, dt, 18.0F);
      p.round(this.px + 20, hy - 17.0F, 34.0F, 34.0F, 10.0F, Colors.mix(-15394785, -14209994, this.backHover));
      p.stroke(this.px + 20, hy - 17.0F, 34.0F, 34.0F, 10.0F, 1.0F, 352321535);
      p.icon("chevron-left", this.px + 37, hy, 17.0F, -1512463);
      p.text("Skin", this.px + 68, hy - 9.0F, 18.0F, 1, -1512463);
      p.text(
         p.fit("Skin and cape of " + this.f_78495264.m_69521290().m_46001946() + ".", this.pw - 160, 12.5F, 0), this.px + 68, hy + 12.0F, 12.5F, 0, -9209206
      );
      boolean overClose = this.inClose(mouseX, my);
      this.closeHover = Anim.approach(this.closeHover, overClose ? 1.0F : 0.0F, dt, 18.0F);
      p.round(this.px + this.pw - 52, hy - 16.0F, 32.0F, 32.0F, 9.0F, Colors.alpha(-14209994, this.closeHover));
      p.icon("x", this.px + this.pw - 36, hy, 16.0F, Colors.mix(-6511694, -1512463, this.closeHover));
      p.hline(this.px, this.py + 64, this.pw, 352321535);
      this.list.draw(this.ctx, true, -99873261);
      p.setOffset(0.0F, 0.0F);
      p.setAlpha(1.0F);
      p.flush();
      Draw.endOverlay();
   }

   private boolean inBack(int x, int y) {
      float hy = this.py + 32.0F;
      return x >= this.px + 20 && x < this.px + 54 && y >= hy - 17.0F && y < hy + 17.0F;
   }

   private boolean inClose(int x, int y) {
      float hy = this.py + 32.0F;
      return x >= this.px + this.pw - 52 && x < this.px + this.pw - 20 && y >= hy - 16.0F && y < hy + 16.0F;
   }

   private void back() {
      this.f_78495264.m_52715402(this.parent);
   }

   @Override
   protected void m_23755539(int x, int y, int button) {
      if (button != 0 || !this.inBack(x, y) && !this.inClose(x, y)) {
         this.list.mouseDown(x, y, button);
      } else {
         this.back();
      }
   }

   @Override
   protected void m_52921597(int mouseX, int mouseY, int button, long timeSinceLastClick) {
      this.list.mouseDrag(mouseX, mouseY);
   }

   @Override
   protected void m_47537840(int mouseX, int mouseY, int state) {
      this.list.mouseUp();
   }

   @Override
   protected void onWheel(int mouseX, int mouseY, int delta) {
      this.list.wheel(delta);
   }

   @Override
   protected void m_29116903(char typedChar, int keyCode) {
      if (!this.list.keyTyped(typedChar, keyCode)) {
         if (keyCode == 1) {
            this.back();
         }
      }
   }

   @Override
   public void m_47002234() {
      this.list.blurAll();
      this.pages.closeSkin();
   }

   public Widgets.Widget findRow(String label) {
      return this.list.find(label);
   }

   @Override
   protected void markObstacles(List<float[]> out) {
      out.add(new float[]{this.px, this.py, this.pw, this.ph});
   }
}
