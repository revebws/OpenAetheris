package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.screenshot.Screenshots;
import dev.aetheris.mc189.screenshot.Thumbnails;
import dev.aetheris.screenshot.Shots;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_76792751;

final class ScreenshotsPage {
   private static final int COLUMNS = 3;
   private static final int GAP = 12;
   private static final int CAPTION = 24;
   private static final Screenshots.Kind[] KINDS = Screenshots.Kind.values();
   private static final String[] ICONS = new String[]{"copy", "external-link", "folder", "trash"};
   private final AetherisCore core;
   private final Runnable rebuild;
   private final IntSupplier width;
   private final File folder = new File(Minecraft.m_20213497().f_25803373, "screenshots");
   private Thumbnails thumbnails;
   private String status = "";

   ScreenshotsPage(AetherisCore core, Runnable rebuild, IntSupplier width) {
      this.core = core;
      this.rebuild = rebuild;
      this.width = width;
   }

   void build(List<Widgets.Widget> rows) {
      if (this.thumbnails == null) {
         this.thumbnails = new Thumbnails();
      }

      rows.add(Widgets.forSetting(this.core.modules.client.screenshotActions));
      rows.add(Widgets.forSetting(this.core.modules.client.screenshotCopy));
      rows.add(Widgets.forSetting(this.core.modules.client.screenshotPreview));
      rows.add(new Widgets.Button("Screenshots folder", "", "Open folder", "folder", false, this::openFolder));

      List<Shots.Shot> shots;
      try {
         shots = Shots.list(this.folder.toPath());
      } catch (IOException var4) {
         shots = List.of();
         this.status = "Could not read the folder.";
      }

      rows.add(new Widgets.Header(shots.isEmpty() ? "Pictures" : (shots.size() == 1 ? "1 picture" : shots.size() + " pictures")));
      if (!this.status.isEmpty()) {
         rows.add(new Widgets.Note(() -> this.status));
      } else if (shots.isEmpty()) {
         rows.add(
            new Widgets.Note(
               () -> "No screenshots yet. The game takes one with " + C_76792751.m_24794391(Minecraft.m_20213497().f_58088711.f_17783657.m_31350030()) + "."
            )
         );
      }

      for (int i = 0; i < shots.size(); i += 3) {
         rows.add(new ScreenshotsPage.Row(shots.subList(i, Math.min(shots.size(), i + 3))));
      }
   }

   int shown() {
      return this.thumbnails == null ? 0 : this.thumbnails.ready();
   }

   static int[] point(Widgets.Widget row, String file, int button) {
      return row instanceof ScreenshotsPage.Row r ? r.point(file, button) : null;
   }

   void closed() {
      if (this.thumbnails != null) {
         this.thumbnails.close();
         this.thumbnails = null;
      }

      this.status = "";
   }

   boolean outdated() {
      return this.thumbnails == null;
   }

   private void openFolder() {
      MenuKit.openFolder(this.folder, () -> this.say("Could not open the folder."));
   }

   private void say(String text) {
      this.status = text;
      if (this.thumbnails != null) {
         this.rebuild.run();
      }
   }

   private void act(Screenshots.Kind kind, Shots.Shot shot) {
      Screenshots.act(kind, shot.file(), (colour, text) -> {
         if (kind == Screenshots.Kind.DELETE && this.thumbnails != null) {
            this.thumbnails.forget(shot.file());
         }

         this.say(text);
      });
   }

   final class Row extends Widgets.Widget {
      private final List<Shots.Shot> shots;
      private final Thumbnails source = ScreenshotsPage.this.thumbnails;
      private final float[] over = new float[3];
      private int asked = -1;

      Row(List<Shots.Shot> shots) {
         this.shots = shots;
         this.grouped = false;
      }

      private float cell() {
         return (ScreenshotsPage.this.width.getAsInt() - 24) / 3.0F;
      }

      private float picture() {
         return this.cell() * 9.0F / 16.0F;
      }

      @Override
      public int height() {
         return Math.round(this.picture()) + 24;
      }

      private float left(int column) {
         return this.x + column * (this.cell() + 12.0F);
      }

      private int columnAt(int mx, int my) {
         for (int i = 0; i < this.shots.size(); i++) {
            if (mx >= this.left(i) && mx < this.left(i) + this.cell() && my >= this.y && my < this.y + this.picture()) {
               return i;
            }
         }

         return -1;
      }

      private int buttonAt(int column, int mx, int my) {
         for (int i = 0; i < ScreenshotsPage.KINDS.length; i++) {
            float bx = this.buttonX(column, i);
            if (mx >= bx && mx < bx + 28.0F && my >= this.buttonY() && my < this.buttonY() + 28.0F) {
               return i;
            }
         }

         return -1;
      }

      private float buttonX(int column, int button) {
         return this.left(column) + this.cell() / 2.0F - ScreenshotsPage.KINDS.length * 32 / 2.0F + 2.0F + button * 32;
      }

      private float answerX(int column, int answer) {
         return this.left(column) + this.cell() / 2.0F + (answer == 0 ? -58 : 4);
      }

      private int answerAt(int column, int mx, int my) {
         for (int i = 0; i < 2; i++) {
            if (mx >= this.answerX(column, i) && mx < this.answerX(column, i) + 54.0F && my >= this.buttonY() && my < this.buttonY() + 28.0F) {
               return i;
            }
         }

         return -1;
      }

      private void drawQuestion(Widgets.Ctx c, int column) {
         Paint p = c.p;
         float middle = this.left(column) + this.cell() / 2.0F;
         p.rect(this.left(column), this.y, this.cell(), this.picture(), Colors.alpha(-16777216, 0.75F));
         p.textCentre(p.fit("Delete this picture?", this.cell() - 8.0F, 12.5F, 1), middle, this.buttonY() - 14.0F, 12.5F, 1, -1512463);
         int answer = this.answerAt(column, c.mouseX, c.mouseY);
         p.round(this.answerX(column, 0), this.buttonY(), 54.0F, 28.0F, 8.0F, Colors.alpha(-1019528, answer == 0 ? 0.55F : 0.35F));
         p.textCentre("Delete", this.answerX(column, 0) + 27.0F, this.buttonY() + 14.0F, 12.0F, 1, -1512463);
         p.round(this.answerX(column, 1), this.buttonY(), 54.0F, 28.0F, 8.0F, answer == 1 ? -14209994 : -14670803);
         p.textCentre("Keep", this.answerX(column, 1) + 27.0F, this.buttonY() + 14.0F, 12.0F, 1, -1512463);
      }

      int[] point(String file, int button) {
         for (int i = 0; i < this.shots.size(); i++) {
            if (this.shots.get(i).file().getName().equals(file)) {
               float px = button < ScreenshotsPage.KINDS.length
                  ? this.buttonX(i, button) + 14.0F
                  : this.answerX(i, button - ScreenshotsPage.KINDS.length) + 27.0F;
               return new int[]{Math.round(px), Math.round(this.buttonY() + 14.0F)};
            }
         }

         return null;
      }

      private float buttonY() {
         return this.y + this.picture() - 28.0F - 8.0F;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         int at = hovered ? this.columnAt(c.mouseX, c.mouseY) : -1;
         if (at != this.asked) {
            this.asked = -1;
         }

         this.source.size(Math.round(this.cell() * p.scale()), Math.round(this.picture() * p.scale()));

         for (int i = 0; i < this.shots.size(); i++) {
            Shots.Shot shot = this.shots.get(i);
            float left = this.left(i);
            p.rect(left, this.y, this.cell(), this.picture(), -15789802);
            Thumbnails.Picture picture = this.source.get(shot.file());
            if (picture != null && picture.texture() != 0) {
               float w = picture.width() / p.scale();
               float h = picture.height() / p.scale();
               p.image(picture.texture(), left + (this.cell() - w) / 2.0F, this.y + (this.picture() - h) / 2.0F, w, h, 0.0F, 0.0F, 1.0F, 1.0F, -1);
            } else if (picture != null && !picture.loading()) {
               p.textCentre("Not readable", left + this.cell() / 2.0F, this.y + this.picture() / 2.0F, 12.0F, 0, -9209206);
            }

            this.over[i] = Widgets.approach(this.over[i], at == i ? 1.0F : 0.0F, c.dt, 18.0F);
            if (this.asked == i) {
               this.drawQuestion(c, i);
            } else if (this.over[i] > 0.01F) {
               p.gradient(
                  left,
                  this.y + this.picture() - 56.0F,
                  this.cell(),
                  56.0F,
                  0,
                  0,
                  Colors.alpha(-16777216, 0.75F * this.over[i]),
                  Colors.alpha(-16777216, 0.75F * this.over[i])
               );
               int button = at == i ? this.buttonAt(i, c.mouseX, c.mouseY) : -1;

               for (int b = 0; b < ScreenshotsPage.KINDS.length; b++) {
                  p.round(this.buttonX(i, b), this.buttonY(), 28.0F, 28.0F, 8.0F, Colors.alpha(button == b ? -14209994 : -14670803, this.over[i]));
                  p.icon(ScreenshotsPage.ICONS[b], this.buttonX(i, b) + 14.0F, this.buttonY() + 14.0F, 13.0F, Colors.alpha(-1512463, this.over[i]));
               }

               p.stroke(left, this.y, this.cell(), this.picture(), 0.0F, 1.0F, Colors.alpha(-9667073, this.over[i]));
            }

            p.text(
               p.fit(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(shot.modified())), this.cell(), 11.5F, 0),
               left,
               this.y + this.picture() + 11.0F,
               11.5F,
               0,
               -6511694
            );
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         int column = this.columnAt(mx, my);
         if (button != 0 || column < 0) {
            return false;
         } else if (this.asked == column) {
            int answer = this.answerAt(column, mx, my);
            if (answer >= 0) {
               this.asked = -1;
            }

            if (answer == 0) {
               ScreenshotsPage.this.act(Screenshots.Kind.DELETE, this.shots.get(column));
            }

            return true;
         } else {
            int pressed = this.buttonAt(column, mx, my);
            if (pressed >= 0 && ScreenshotsPage.KINDS[pressed] == Screenshots.Kind.DELETE) {
               this.asked = column;
               return true;
            } else {
               ScreenshotsPage.this.act(pressed < 0 ? Screenshots.Kind.OPEN : ScreenshotsPage.KINDS[pressed], this.shots.get(column));
               return true;
            }
         }
      }
   }
}
