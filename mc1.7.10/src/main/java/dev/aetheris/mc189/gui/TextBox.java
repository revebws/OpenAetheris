package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.NickHider;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.ui.TextEdit;
import java.util.function.IntPredicate;
import net.minecraft.unmapped.C_77279411;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

final class TextBox {
   static final int NOTHING = 0;
   static final int MOVED = 1;
   static final int CHANGED = 2;
   private static final long AGAIN_NANOS = 400000000L;
   final TextEdit edit;
   boolean secret;
   private Paint paint;
   private float left;
   private float size;
   private int start;
   private String shown = "";
   private NickHider.Shown nick;
   private boolean pressed;
   private long pressedAt;
   private int pressedX;
   private int clicks;

   TextBox(int max) {
      this(max, c -> C_77279411.m_55381474((char)c));
   }

   TextBox(int max, IntPredicate allowed) {
      this.edit = new TextEdit(max, allowed);
   }

   void draw(Widgets.Ctx c, float x, float cy, float room, float size, int color, boolean active) {
      this.show(c.p, x, size);
      if (!active) {
         this.start = 0;
         this.pressed = false;
         c.p.text(c.p.fit(this.shown, room, size, 0), x, cy, size, 0, color);
      } else {
         if (this.pressed) {
            this.pressed = Mouse.isButtonDown(0);
            if (this.pressed && this.clicks == 1 && c.mouseX != this.pressedX) {
               this.dragTo(c.mouseX);
            }
         }

         this.draw(room, cy, color, 1.0F, c.now);
      }
   }

   void draw(Paint p, float x, float cy, float room, float size, int color, float line, long now) {
      this.show(p, x, size);
      this.draw(room, cy, color, line, now);
   }

   private void show(Paint p, float x, float size) {
      this.paint = p;
      this.left = x;
      this.size = size;
      this.nick = this.secret ? null : Features.NICK_HIDER.shown(this.edit.text());
      this.shown = this.secret ? "•".repeat(this.edit.text().length()) : (this.nick == null ? this.edit.text() : this.nick.text);
   }

   private void draw(float room, float cy, int color, float line, long now) {
      int caret = this.shownAt(this.edit.caret());
      this.start = Math.min(this.start, caret);

      while (this.start < caret && this.width(this.start, caret) > room) {
         this.start++;
      }

      while (this.start > 0 && this.width(this.start - 1, this.shown.length()) <= room) {
         this.start--;
      }

      int end = this.shown.length();

      while (end > this.start && this.width(this.start, end) > room) {
         end--;
      }

      float tall = this.size * 0.64F;
      if (this.edit.selecting()) {
         float a = this.left + this.width(this.start, Math.max(this.start, Math.min(end, this.shownAt(this.edit.from()))));
         float b = this.left + this.width(this.start, Math.max(this.start, Math.min(end, this.shownAt(this.edit.to()))));
         if (b > a) {
            this.paint.round(a - 1.0F, cy - tall - 1.0F, b - a + 2.0F, tall * 2.0F + 2.0F, 3.0F, 1080851967);
         }
      }

      if (end > this.start) {
         this.paint.text(this.shown.substring(this.start, end), this.left, cy, this.size, 0, color);
      }

      if ((now / 500000000L & 1L) == 0L) {
         this.paint.rect(this.left + this.width(this.start, caret) + (caret == this.start ? 0.0F : line), cy - tall, line, tall * 2.0F, -9667073);
      }
   }

   private float width(int from, int to) {
      return from >= to ? 0.0F : this.paint.width(this.shown.substring(from, to), this.size, 0);
   }

   private int shownAt(int real) {
      return Math.min(this.shown.length(), this.nick == null ? real : this.nick.shown(real));
   }

   private int at(int mx) {
      int i = Math.min(this.start, this.shown.length());

      while (i < this.shown.length() && this.left + (this.width(this.start, i) + this.width(this.start, i + 1)) / 2.0F <= mx) {
         i++;
      }

      return this.nick == null ? i : this.nick.real(i);
   }

   void press(int mx) {
      if (this.paint != null) {
         long now = System.nanoTime();
         this.clicks = now - this.pressedAt < 400000000L && Math.abs(mx - this.pressedX) < 4 ? this.clicks % 3 + 1 : 1;
         this.pressedAt = now;
         this.pressedX = mx;
         this.pressed = true;
         if (this.clicks == 1) {
            this.edit.place(this.at(mx), C_85740840.m_31868779());
         } else if (this.clicks == 2 && !this.secret) {
            this.edit.selectWord(this.at(mx));
         } else {
            this.edit.selectAll();
         }
      }
   }

   void dragTo(int mx) {
      if (mx < this.left && this.start > 0) {
         this.start--;
      }

      this.edit.place(this.at(mx), true);
   }

   void set(String text) {
      this.edit.set(text);
      this.start = 0;
      this.pressed = false;
      this.clicks = 0;
   }

   int key(char typed, int key) {
      boolean held = Keyboard.isCreated();
      boolean word = held && C_85740840.m_74343108();
      boolean extend = held && C_85740840.m_31868779();
      boolean combo = word && !extend && !Game.altDown();
      if (combo && key == 30) {
         this.edit.selectAll();
         return 1;
      } else if (!combo || key != 46 && key != 45) {
         if (combo && key == 47) {
            String clip = C_85740840.m_38845775();
            return clip != null && this.edit.type(clip) ? 2 : 1;
         } else {
            switch (key) {
               case 14:
               case 211:
                  return this.edit.erase(key == 211, word) ? 2 : 1;
               case 199:
               case 207:
                  this.edit.place(key == 199 ? 0 : this.edit.text().length(), extend);
                  return 1;
               case 203:
               case 205:
                  this.edit.move(key == 205, word, extend);
                  return 1;
               default:
                  return typed != 0 && this.edit.type(String.valueOf(typed)) ? 2 : 0;
            }
         }
      } else if (!this.secret && !this.edit.text().isEmpty()) {
         if (!this.edit.selecting()) {
            this.edit.selectAll();
         }

         C_85740840.m_80874759(this.edit.selection());
         return key == 45 && this.edit.erase(true, false) ? 2 : 1;
      } else {
         return 1;
      }
   }
}
