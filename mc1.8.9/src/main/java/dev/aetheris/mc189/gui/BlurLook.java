package dev.aetheris.mc189.gui;

import dev.aetheris.core.RecordingSettings;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.compat.OverlayState;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.replay.BlurPreview;
import dev.aetheris.mc189.replay.ReplaySession;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_66554568;

final class BlurLook {
   private static final int W = 392;
   private static final int HEAD = 48;
   private static final int NOTE = 72;
   private static final int FOOT = 54;
   private static final int EDGE = 16;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings settings;
   private final BlurPreview preview;
   private final Runnable then;
   private final Widgets.Ctx ctx = new Widgets.Ctx();
   private final RowList list = new RowList();
   private final List<Setting<?>> shown = new ArrayList<>();
   private final MenuKit.Btn compare = new MenuKit.Btn("Hold for no blur", "eye", 1, () -> {});
   private final MenuKit.Btn done = new MenuKit.Btn("Done", "check", 0, this::close);
   private long lastNanos = System.nanoTime();
   private C_66554568 texture;
   private int textureWidth;
   private int textureHeight;
   private byte[] uploaded;
   private boolean onButton;
   private boolean onPicture;
   private float scale = 1.0F;
   private float x;
   private float y;
   private float h;

   BlurLook(ReplaySession session, RecordingSettings settings, Runnable then) {
      this.settings = settings;
      this.then = then;
      List<Widgets.Widget> rows = new ArrayList<>();

      for (Setting<?> s : settings.blurSettings()) {
         Widgets.Widget row = Widgets.forSetting(s);
         row.brief = true;
         rows.add(row);
         this.shown.add(s);
      }

      this.list.set(rows, false);
      this.preview = session.previewBlur(settings, this::over);
   }

   void close() {
      this.release();
      this.then.run();
   }

   void release() {
      this.list.blurAll();
      this.preview.close();
      if (this.texture != null) {
         this.texture.m_39685013();
         this.texture = null;
         this.uploaded = null;
      }
   }

   void frame(int mouseX, int mouseY, float scale) {
      long now = System.nanoTime();
      this.ctx.dt = Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
      this.ctx.now = now;
      this.ctx.mouseX = mouseX;
      this.ctx.mouseY = mouseY;
      this.lastNanos = now;
      this.scale = scale;
      if (!this.preview.capturing()) {
         Paint p = Paint.get();
         p.begin(scale);
         this.draw(p);
         p.flush();
         Draw.endOverlay();
      }
   }

   private void over() {
      if (!ArcFrame.full() && C_16155876.m_16091954()) {
         C_16155876.m_06725793(C_16155876.f_84571442, 0);
      }

      OverlayState.begin(this.mc.f_31800787, this.mc.f_74192110, this.scale);
      Paint p = Paint.get();
      p.begin(this.scale);
      this.draw(p);
      p.flush();
      OverlayState.end();
   }

   private void draw(Paint p) {
      this.ctx.p = p;
      float width = this.mc.f_31800787 / this.scale;
      float height = this.mc.f_74192110 / this.scale;
      BlurPreview.Picture picture = this.preview.picture();
      if (picture != null) {
         this.upload(picture, !this.onButton && !this.onPicture ? picture.blurred() : picture.sharp());
         p.image(MenuTextures.glTex(this.texture), 0.0F, 0.0F, width, height, 0.0F, 0.0F, 1.0F, 1.0F, -1);
      }

      if (!this.onPicture) {
         this.x = width - 392.0F - 16.0F;
         this.h = Math.min(height - 32.0F, (float)(48 + this.list.contentHeight() + 72 + 54));
         this.y = height - this.h - 16.0F;
         p.shadow(this.x, this.y, 392.0F, this.h, 14.0F, 32.0F, -1711276032);
         p.round(this.x, this.y, 392.0F, this.h, 14.0F, -99873261);
         p.stroke(this.x, this.y, 392.0F, this.h, 14.0F, 1.0F, 620756991);
         p.text("Blur look", this.x + 20.0F, this.y + 24.0F + 1.0F, 15.0F, 1, -1512463);
         String state = picture != null && !this.preview.working() ? (this.preview.cut() ? "The recording ends here" : "") : "Rendering";
         p.textRight(state, this.x + 392.0F - 20.0F, this.y + 24.0F + 1.0F, 11.5F, 0, -9209206);
         this.list.bounds(Math.round(this.x + 12.0F), Math.round(this.y + 48.0F), 368, Math.round(this.h - 48.0F - 72.0F - 54.0F));
         this.list.draw(this.ctx, true, -99873261);
         float ny = this.y + this.h - 54.0F - 72.0F + 14.0F;
         List<String> lines = MenuKit.lines(p, this.note(), 352.0F);

         for (int i = 0; i < Math.min(4, lines.size()); i++) {
            p.text(lines.get(i), this.x + 20.0F, ny + i * 15, 11.5F, 0, -6511694);
         }

         float by = this.y + this.h - 54.0F + 6.0F;
         this.compare.at(this.x + 20.0F, by, this.compare.natural(p), 34.0F).draw(this.ctx);
         float w = Math.max(96.0F, this.done.natural(p));
         this.done.at(this.x + 392.0F - 20.0F - w, by, w, 34.0F).draw(this.ctx);
      }
   }

   private String note() {
      for (int i = 0; i < this.shown.size(); i++) {
         Widgets.Widget row = this.list.rows().get(i);
         if (row.isVisible()
            && this.list.contains(this.ctx.mouseX, this.ctx.mouseY)
            && row.contains(this.ctx.mouseX, this.ctx.mouseY)
            && !this.shown.get(i).getDescription().isEmpty()) {
            return this.shown.get(i).getDescription();
         }
      }

      return this.settings.blurCost();
   }

   private void upload(BlurPreview.Picture picture, byte[] rgba) {
      if (rgba != this.uploaded) {
         if (this.texture != null && (this.textureWidth != picture.width() || this.textureHeight != picture.height())) {
            this.texture.m_39685013();
            this.texture = null;
         }

         if (this.texture == null) {
            this.texture = new C_66554568(picture.width(), picture.height());
            this.textureWidth = picture.width();
            this.textureHeight = picture.height();
         }

         int[] argb = this.texture.m_64648215();
         int i = 0;

         for (int at = 0; i < argb.length; at += 4) {
            argb[i] = 0xFF000000 | (rgba[at] & 255) << 16 | (rgba[at + 1] & 255) << 8 | rgba[at + 2] & 255;
            i++;
         }

         this.texture.m_43836065();
         this.uploaded = rgba;
      }
   }

   void mouseDown(int mx, int my, int button) {
      if (!this.done.click(mx, my, button)) {
         if (this.compare.contains(mx, my)) {
            this.onButton = button == 0;
         } else if (this.list.contains(mx, my)) {
            this.list.mouseDown(mx, my, button);

            for (Widgets.Widget row : this.list.rows()) {
               if (row instanceof Widgets.Dropdown choice && choice.open) {
                  choice.open = false;
                  choice.adjust(1);
               }
            }
         } else if (mx < this.x || my < this.y || mx >= this.x + 392.0F || my >= this.y + this.h) {
            this.onPicture = button == 0;
         }
      }
   }

   void mouseDrag(int mx, int my) {
      this.list.mouseDrag(mx, my);
   }

   void mouseUp() {
      this.list.mouseUp();
      this.onButton = false;
      this.onPicture = false;
   }

   void wheel(int mx, int my, int delta) {
      if (this.list.contains(mx, my)) {
         this.list.wheel(delta);
      }
   }

   void key(int key) {
      if (key == 1 || key == 28) {
         this.close();
      }
   }

   BlurPreview preview() {
      return this.preview;
   }
}
