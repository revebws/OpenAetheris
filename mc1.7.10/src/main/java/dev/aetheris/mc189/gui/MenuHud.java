package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Module;
import dev.aetheris.hud.HudEditor;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudItem;
import dev.aetheris.hud.Snapping;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

final class MenuHud {
   private final Minecraft mc = Minecraft.m_20213497();
   private final AetherisCore core;
   private final HudEditor editor;
   private final Consumer<Module> settings;
   private float r = 1.0F;
   private float width;
   private float height;
   private float away;
   private boolean edited;

   MenuHud(AetherisCore core, Consumer<Module> settings) {
      this.core = core;
      this.editor = new HudEditor(new ArrayList<>(core.modules.getHudModules()), core.modules.client.hudLocked::get);
      this.settings = settings;
   }

   void layout(int hudWidth, int hudHeight, float units) {
      this.r = units;
      this.width = hudWidth;
      this.height = hudHeight;
      this.editor.layout(hudWidth, hudHeight, units);
   }

   private boolean shows() {
      return this.core.modules.client.hudInMenu.get() && this.mc.f_26407825 != null && !this.mc.f_58088711.f_63869242 && !this.mc.f_58088711.f_06955029;
   }

   boolean isDragging() {
      return this.editor.mode() != HudEditor.Mode.NONE;
   }

   float menu() {
      return 1.0F - 0.88F * this.away;
   }

   boolean press(int x, int y) {
      if (this.shows() && this.editor.hit(x / this.r, y / this.r) != null) {
         HudItem opens = this.editor.press(x / this.r, y / this.r, 0, false, System.nanoTime());
         if (opens != null) {
            this.settings.accept(opens.settings());
         }

         return true;
      } else {
         return false;
      }
   }

   void drag(int x, int y, boolean snaps) {
      this.edited = this.edited | this.isDragging();
      this.editor.drag(x / this.r, y / this.r, snaps);
   }

   void release() {
      this.editor.release();
   }

   boolean undo(boolean again) {
      if (this.edited) {
         this.editor.undo(again);
      }

      return this.edited;
   }

   void draw(Paint p, int x, int y, boolean beside, float dt) {
      boolean dragging = this.isDragging();
      this.away = Anim.approach(this.away, dragging ? 1.0F : 0.0F, dt, 16.0F);
      HudItem m = !this.shows() ? null : (dragging ? this.editor.single() : (beside ? this.editor.hit(x / this.r, y / this.r) : null));
      if (m != null) {
         float alpha = p.getAlpha();
         p.setAlpha(1.0F);
         Snapping.Result guides = this.editor.guides();
         if (guides != null && guides.x.snapped) {
            p.vline(guides.x.guide * this.r, 0.0F, this.height * this.r, Draw.withAlpha(-9667073, 170));
         }

         if (guides != null && guides.y.snapped) {
            p.hline(0.0F, guides.y.guide * this.r, this.width * this.r, Draw.withAlpha(-9667073, 170));
         }

         HudElement e = m.getElement();
         float left = e.left(this.width) * this.r;
         float top = e.top(this.height) * this.r;
         float w = e.scaledWidth() * this.r;
         float h = e.scaledHeight() * this.r;
         int color = dragging ? -9667073 : -3945473;
         p.rect(left, top, w, h, dragging ? 577535487 : 285212671);
         p.stroke(left - 1.0F, top - 1.0F, w + 2.0F, h + 2.0F, 0.0F, 1.0F, color);
         float half = 3.0F;

         for (int i = 0; i < 4 && !this.editor.isLocked(); i++) {
            p.rect(left + (i % 2 == 0 ? 0.0F : w) - half, top + (i < 2 ? 0.0F : h) - half, 6.0F, 6.0F, color);
         }

         HudEditorScreen.drawName(p, this.editor.label(m), left, top, top + h, this.width * this.r);
         p.setAlpha(alpha);
      }
   }
}
