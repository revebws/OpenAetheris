package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.hud.EditorToolbar;
import dev.aetheris.hud.ElementList;
import dev.aetheris.hud.HudEditor;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudItem;
import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.Snapping;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.hud.HudPlacement;
import dev.aetheris.mc189.hud.HudRenderer;
import dev.aetheris.mc189.hud.McHudCanvas;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.input.MenuKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_85740840;

public final class HudEditorScreen extends ScaledScreen {
   static final int HOVERED = -3945473;
   private static final float GAP_BAR = 5.0F;
   private final C_85740840 parent;
   private final AetherisCore core = AetherisClient.core();
   private final Paint paint = Paint.get();
   private float r = 1.0F;
   private final List<HudItem> items = new ArrayList<>();
   private final HudEditor editor = new HudEditor(this.items, this.core.modules.client.hudLocked::get);
   private final ElementList list = new ElementList();
   private final KeyRepeat repeat = new KeyRepeat();
   private int awaySince = -1;
   private final long opened = System.nanoTime();
   private final EditorToolbar toolbar = new EditorToolbar(this.opened);
   private final float[] buttonHover = new float[EditorToolbar.count()];
   private float hintShown = 1.0F;
   private long listOpened;
   private long lastNanos = System.nanoTime();
   private float dt;

   public HudEditorScreen(C_85740840 parent) {
      this.parent = parent;

      for (Overlay.Part p : Overlay.PARTS) {
         p.forget();
         this.items.add(p);
      }

      this.items.addAll(this.core.modules.getHudModules());
   }

   private void close() {
      this.f_78495264.m_52715402(this.parent);
   }

   private void openMenu() {
      this.f_78495264.m_52715402((C_85740840)(this.parent instanceof AetherisScreen ? this.parent : new AetherisScreen(this.parent)));
   }

   public void openSettings(HudItem item) {
      this.editor.leave();
      this.awaySince = Overlay.LAYOUT.revision();
      AetherisScreen settings = new AetherisScreen(this);
      this.f_78495264.m_52715402(settings);
      settings.openModule(item.settings());
   }

   @Override
   public boolean m_94022149() {
      return false;
   }

   @Override
   public void m_55923303(Minecraft mc, int scaledW, int scaledH) {
      super.m_55923303(mc, scaledW, scaledH);
      this.r = this.hudFactor / this.uiScale;
      this.editor.layout(this.hudW, this.hudH, this.r);
      this.toolbar.layout(this.f_05230747);
      this.list.place(Math.min(this.toolbar.buttonX(1), this.f_05230747 - 230 - 8), 70, this.f_07021018 - 16);
      if (this.awaySince >= 0) {
         this.editor.comeBack(this.awaySince == Overlay.LAYOUT.revision());
         this.awaySince = -1;
      }
   }

   @Override
   protected void render(int mouseX, int mouseY, float partialTicks) {
      long now = System.nanoTime();
      this.dt = Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
      this.lastNanos = now;
      if (this.f_78495264.f_26407825 == null) {
         Panorama.draw(this.f_78495264, mouseX, mouseY, partialTicks, this.f_05230747, this.f_07021018, 0);
      }

      Draw.rect(0.0F, 0.0F, this.f_05230747, this.f_07021018, 1711276032);
      Draw.rect(this.f_05230747 / 2.0F, 0.0F, this.f_05230747 / 2.0F + 1.0F, this.f_07021018, 419430399);
      Draw.rect(0.0F, this.f_07021018 / 2.0F, this.f_05230747, this.f_07021018 / 2.0F + 1.0F, 419430399);
      McHudCanvas canvas = AetherisClient.hud().canvas(this.f_78495264);
      ElementList.Row row = this.list.at(mouseX, mouseY);
      HudItem hovered = (HudItem)(row != null ? row.module : (this.list.contains(mouseX, mouseY) ? null : this.editor.hit(mouseX / this.r, mouseY / this.r)));
      GlStateManager.pushMatrix();
      GlStateManager.scale(this.r, this.r, 1.0F);
      HudModule.setEditorPreview(true);

      try {
         for (int i = 0; i < this.items.size(); i++) {
            HudItem m = this.items.get(i);
            if (m.isHudEnabled()) {
               HudRenderer.drawElement(m, canvas, this.hudW, this.hudH);
            }
         }
      } finally {
         HudModule.setEditorPreview(false);
      }

      GlStateManager.popMatrix();
      List var14 = this.editor.chosen();

      for (int var15 = 0; var15 < this.items.size(); var15++) {
         HudItem m = this.items.get(var15);
         if (m.isHudEnabled()) {
            this.drawOutline(m, var14.contains(m), m == hovered && this.editor.mode() == HudEditor.Mode.NONE);
         }
      }

      Snapping.Result guides = this.editor.guides();
      if (guides != null) {
         int color = Draw.withAlpha(-9667073, 170);
         this.drawGaps(guides.x, true, color);
         this.drawGaps(guides.y, false, color);
         if (guides.x.snapped) {
            Draw.rect(guides.x.guide * this.r, 0.0F, guides.x.guide * this.r + 1.0F, this.f_07021018, color);
         }

         if (guides.y.snapped) {
            Draw.rect(0.0F, guides.y.guide * this.r, this.f_05230747, guides.y.guide * this.r + 1.0F, color);
         }
      }

      float[] frame = this.editor.frame();
      if (frame != null) {
         Draw.rect(frame[0] * this.r, frame[1] * this.r, frame[2] * this.r, frame[3] * this.r, Draw.withAlpha(-9667073, 24));
         Draw.outline(frame[0] * this.r, frame[1] * this.r, frame[2] * this.r, frame[3] * this.r, 1.0F, Draw.withAlpha(-9667073, 170));
      }

      this.paint.begin(this.uiScale);
      this.drawToolbar(mouseX, mouseY, now);
      if (this.list.isOpen()) {
         this.drawList(row, now);
      }

      this.paint.flush();
      Draw.endOverlay();
   }

   private void drawGaps(Snapping.Axis axis, boolean horizontal, int color) {
      for (int i = 0; i < axis.gaps; i++) {
         float from = axis.gap[i * 3] * this.r;
         float to = axis.gap[i * 3 + 1] * this.r;
         float across = axis.gap[i * 3 + 2] * this.r;
         if (horizontal) {
            Draw.rect(from, across - 2.5F, to, across + 2.5F, color);
         } else {
            Draw.rect(across - 2.5F, from, across + 2.5F, to, color);
         }
      }
   }

   private void drawOutline(HudItem m, boolean isSelected, boolean isHovered) {
      HudElement e = m.getElement();
      float l = e.left(this.hudW) * this.r;
      float t = e.top(this.hudH) * this.r;
      float rr = l + e.scaledWidth() * this.r;
      float b = t + e.scaledHeight() * this.r;
      int color = !isSelected && !this.editor.isAlike(m) ? (isHovered ? -3945473 : -1430732584) : -9667073;
      Draw.rect(l, t, rr, b, isSelected ? 577535487 : 285212671);
      Draw.outline(l - 1.0F, t - 1.0F, rr + 1.0F, b + 1.0F, 1.0F, color);
      if (isSelected ? this.editor.single() != null : isHovered) {
         if (!this.editor.isLocked()) {
            drawHandle(l, t, color);
            drawHandle(rr, t, color);
            drawHandle(l, b, color);
            drawHandle(rr, b, color);
         }

         if (isSelected || this.editor.chosen().isEmpty()) {
            this.paint.begin(this.uiScale);
            drawName(this.paint, this.editor.label(m), l, t, b, this.f_05230747);
            this.paint.flush();
         }
      }
   }

   static void drawName(Paint p, String label, float left, float top, float bottom, float screenWidth) {
      float y = top >= 27.0F ? top - 27.0F : bottom + 4.0F;
      float w = p.width(label, 12.0F, 1) + 18.0F;
      float x = Math.max(2.0F, Math.min(screenWidth - w - 2.0F, left));
      p.shadow(x, y, w, 24.0F, 7.0F, 8.0F, 1342177280);
      p.round(x, y, w, 24.0F, 7.0F, -233695975);
      p.stroke(x, y, w, 24.0F, 7.0F, 1.0F, 620756991);
      p.text(label, x + 9.0F, y + 12.0F, 12.0F, 1, -1512463);
   }

   private static void drawHandle(float x, float y, int color) {
      float half = 3.0F;
      Draw.rect(x - half, y - half, x + half, y + half, color);
   }

   private float faded(float alpha) {
      return this.editor.mode() == HudEditor.Mode.NONE ? alpha : 0.2F;
   }

   private void drawToolbar(int mx, int my, long now) {
      Paint p = this.paint;
      int x = this.toolbar.x();
      int y = 16;
      int total = this.toolbar.width();
      boolean locked = this.editor.isLocked();
      float t = Widgets.ease(Math.min(1.0F, (float)(now - this.opened) / 2.0E8F));
      p.setAlpha(this.faded(t));
      p.setOffset(0.0F, -8.0F * (1.0F - t));
      p.shadow(x, y, total, 46.0F, 14.0F, 18.0F, 1879048192);
      p.round(x, y, total, 46.0F, 14.0F, -183430119);
      p.stroke(x, y, total, 46.0F, 14.0F, 1.0F, 620756991);

      for (int i = 0; i < this.buttonHover.length; i++) {
         int bx = this.toolbar.buttonX(i);
         int bw = this.toolbar.buttonWidth(i);
         boolean over = this.toolbar.at(mx, my) == i || i == 1 && this.list.isOpen();
         this.buttonHover[i] = Anim.approach(this.buttonHover[i], !over || i == 3 && locked ? 0.0F : 1.0F, this.dt, 18.0F);
         boolean primary = i == 4;
         boolean off = i == 3 && locked;
         int base = primary ? -9667073 : 0;
         int hot = primary ? -8285953 : -14209994;
         p.round(bx, y + 6, bw, 34.0F, 10.0F, Colors.mix(base, hot, this.buttonHover[i]));
         String label = this.toolbar.label(i, now);
         int fg = this.toolbar.isArmed(i, now) ? -1019528 : (primary ? -1 : (off ? -9209206 : -1512463));
         if (i == 2) {
            p.icon(this.toolbar.icon(i, locked), bx + bw / 2.0F, y + 23.0F, 16.0F, locked ? -8285953 : fg);
         } else {
            float tw = p.width(label, 12.5F, 1) + 20.0F;
            float sx = bx + (bw - tw) / 2.0F;
            float cy = y + 23.0F;
            p.icon(this.toolbar.icon(i, locked), sx + 7.0F, cy, 14.0F, fg);
            p.text(label, sx + 20.0F, cy, 12.5F, 1, fg);
         }
      }

      boolean hint = this.editor.mode() == HudEditor.Mode.NONE && !this.list.isOpen() && this.toolbar.showsHint(mx, my, now);
      this.hintShown = Anim.approach(this.hintShown, hint ? 1.0F : 0.0F, this.dt, 8.0F);
      if (this.hintShown > 0.02F) {
         p.setAlpha(t * this.hintShown);
         String[] lines = Widgets.wrap(p, this.toolbar.hint(mx, my, locked), this.f_05230747 - 40, 11.5F);
         float hw = 0.0F;

         for (String line : lines) {
            hw = Math.max(hw, p.width(line, 11.5F, 0) + 24.0F);
         }

         p.round(this.f_05230747 / 2.0F - hw / 2.0F, 70.0F, hw, 9 + 15 * lines.length, 8.0F, -1072622567);

         for (int ix = 0; ix < lines.length; ix++) {
            p.textCentre(lines[ix], this.f_05230747 / 2.0F, 82 + ix * 15, 11.5F, 0, -6511694);
         }
      }

      p.setOffset(0.0F, 0.0F);
      p.setAlpha(1.0F);
   }

   private void drawList(ElementList.Row over, long now) {
      Paint p = this.paint;
      int x = this.list.x();
      int y = this.list.y();
      int w = 230;
      int h = this.list.height();
      p.setAlpha(this.faded(Widgets.ease(Math.min(1.0F, (float)(now - this.listOpened) / 1.4E8F))));
      p.shadow(x, y, w, h, 10.0F, 16.0F, Integer.MIN_VALUE);
      p.round(x, y, w, h, 10.0F, -183430119);
      p.stroke(x, y, w, h, 10.0F, 1.0F, 620756991);
      float[] bar = this.list.bar();
      float right = x + w - (bar == null ? 12 : 18);
      List<ElementList.Row> rows = this.list.shown();

      for (int i = 0; i < rows.size(); i++) {
         ElementList.Row row = rows.get(i);
         float cy = this.list.rowY(i);
         boolean on = row.module.isHudEnabled();
         row.on = Anim.approach(row.on, on ? 1.0F : 0.0F, this.dt, 16.0F);
         row.hover = Anim.approach(row.hover, row == over ? 1.0F : 0.0F, this.dt, 18.0F);
         p.round(x + 4, cy - 15.0F, w - 8, 30.0F, 7.0F, Colors.alpha(-14209994, row.hover));
         p.text(p.fit(row.module.getName(), right - 46.0F - (x + 14), 12.5F, 0), x + 14, cy, 12.5F, 0, on ? -1512463 : -6511694);
         Widgets.drawSwitch(p, right - 34.0F, cy - 10.0F, row.on, row.hover);
      }

      if (bar != null) {
         p.round(x + w - 8, y + bar[0], 3.0F, bar[1], 1.5F, 1627389951);
      }

      p.setAlpha(1.0F);
   }

   public int[] toolbarPoint(int index) {
      return this.toolbar.point(new int[]{0, 3, 4, 1, 2}[index]);
   }

   public int[] listPoint(HudModule m) {
      return this.list.point(m);
   }

   public HudItem getSelected() {
      return this.editor.single();
   }

   public List<HudItem> getChosen() {
      return List.copyOf(this.editor.chosen());
   }

   @Override
   protected void m_23755539(int mx, int my, int button) {
      this.repeat.clicked();
      if (MenuKey.matchesMouse(button)) {
         this.close();
      } else if (this.list.contains(mx, my)) {
         ElementList.Row row = this.list.at(mx, my);
         if (button == 0 && row != null) {
            this.toolbar.edited();
            this.editor.show(row.module, !row.module.isHudEnabled(), m -> HudPlacement.placeInEditor(this.f_78495264, m, this.core.modules.getHudModules()));
         }
      } else {
         boolean listed = this.list.isOpen();
         this.list.close();
         long now = System.nanoTime();
         if (button == 0 && this.toolbar.contains(mx, my)) {
            switch (this.toolbar.at(mx, my)) {
               case 0:
                  this.openMenu();
                  break;
               case 1:
                  if (!listed) {
                     this.list.open(this.core.modules.getHudModules());
                     this.listOpened = now;
                  }
                  break;
               case 2:
                  this.core.modules.client.hudLocked.set(!this.editor.isLocked());
                  break;
               case 3:
                  if (!this.editor.isLocked() && this.toolbar.confirms(now)) {
                     this.editor.resetAll();
                  }
                  break;
               case 4:
                  this.close();
            }
         } else {
            if (this.editor.hit(mx / this.r, my / this.r) != null) {
               this.toolbar.edited();
            }

            HudItem opens = this.editor.press(mx / this.r, my / this.r, button, m_31868779(), now);
            if (opens != null) {
               this.openSettings(opens);
            }
         }
      }
   }

   @Override
   protected void m_52921597(int mx, int my, int button, long time) {
      this.editor.drag(mx / this.r, my / this.r, this.core.modules.client.hudSnapping.get() != m_74343108());
   }

   @Override
   protected void m_47537840(int mx, int my, int state) {
      this.editor.release();
   }

   @Override
   protected void onWheel(int mx, int my, int delta) {
      if (this.list.contains(mx, my)) {
         this.list.wheel(delta);
      } else {
         this.editor.wheel(mx / this.r, my / this.r, Integer.signum(delta), m_31868779(), System.nanoTime());
      }
   }

   @Override
   protected void m_29116903(char c, int key) {
      if (!this.repeat.ignores(c, key, false)) {
         if (key == 1 && this.list.isOpen()) {
            this.list.close();
         } else if (key != 1 && !MenuKey.matchesKey(key)) {
            if (m_74343108() && (key == 44 || key == 21)) {
               this.editor.undo(key == 21 || m_31868779());
            } else {
               this.editor.key(key, m_31868779(), System.nanoTime());
            }
         } else {
            this.close();
         }
      }
   }

   @Override
   public void m_41805697() {
      this.repeat.start();
   }

   @Override
   public void m_53520780() {
      if (this.f_78495264.f_26407825 == null) {
         Panorama.tick();
         HudPlacement.place(this.f_78495264, this.core);
      }
   }

   @Override
   public void m_47002234() {
      this.repeat.stop();
      this.core.config.markDirty();
   }

   @Override
   protected boolean showsMark() {
      return false;
   }
}
