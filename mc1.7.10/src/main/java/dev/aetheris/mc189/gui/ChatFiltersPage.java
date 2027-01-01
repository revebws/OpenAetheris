package dev.aetheris.mc189.gui;

import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.mc189.features.Chat;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.List;
import java.util.function.Consumer;

final class ChatFiltersPage {
   private final Chat chat;
   private final Runnable rebuild;
   private final Consumer<Widgets.Widget> reveal;
   private TextSetting added;

   ChatFiltersPage(Chat chat, Runnable rebuild, Consumer<Widgets.Widget> reveal) {
      this.chat = chat;
      this.rebuild = rebuild;
      this.reveal = reveal;
   }

   void build(List<Widgets.Widget> rows) {
      rows.add(new Widgets.Header("Your own filters"));

      for (TextSetting f : this.chat.filters()) {
         ChatFiltersPage.FilterRow row = new ChatFiltersPage.FilterRow(f);
         rows.add(row);
         if (f == this.added) {
            row.input.start("");
         }
      }

      rows.add(new Widgets.Button("New filter", "Hides messages that contain these words, on every server.", "Add", "plus", true, () -> {
         this.added = this.chat.addFilter("");
         this.rebuild.run();
      }));
      rows.add(
         new Widgets.Note(
            () -> "Hidden messages stay in the log, in the Hidden tab and in Ctrl+F. Private messages and messages with your name are never hidden."
         )
      );
   }

   void afterBuild(List<Widgets.Widget> rows) {
      if (this.added != null) {
         for (Widgets.Widget r : rows) {
            if (r instanceof ChatFiltersPage.FilterRow row && row.filter == this.added) {
               this.reveal.accept(r);
            }
         }

         this.added = null;
      }
   }

   final class FilterRow extends Widgets.Widget {
      final TextSetting filter;
      final Widgets.Input input;
      private float binHover;

      FilterRow(TextSetting filter) {
         this.filter = filter;
         this.input = new Widgets.Input(filter.getMaxLength());
      }

      @Override
      public String label() {
         return this.filter.get();
      }

      @Override
      public int height() {
         return 48;
      }

      private float binX() {
         return this.x + this.w - 12 - 30;
      }

      @Override
      public boolean isCapturingKeys() {
         return this.input.editing;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered || this.input.editing);
         float cy = this.y + 24;
         this.input.draw(c, this.x + 12, cy, this.binX() - 8.0F - (this.x + 12), this.filter.get(), "Words to hide", 11.0F);
         boolean over = hovered && c.mouseX >= this.binX();
         this.binHover = Widgets.approach(this.binHover, over ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(this.binX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, Colors.alpha(-1, 0.06F * this.binHover));
         p.icon("trash", this.binX() + 15.0F, cy, 14.0F, Colors.mix(-9209206, -1512463, this.binHover));
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button != 0) {
            return false;
         } else {
            if (mx >= this.binX()) {
               ChatFiltersPage.this.chat.removeFilter(this.filter);
               ChatFiltersPage.this.rebuild.run();
            } else {
               this.input.press(mx, this.filter.get());
            }

            return true;
         }
      }

      private void commit() {
         if (this.input.editing) {
            this.input.editing = false;
            this.filter.set(this.input.draft());
         }
      }

      @Override
      public void blur() {
         this.commit();
      }

      @Override
      void activate() {
         this.input.start(this.filter.get());
      }

      @Override
      public boolean keyTyped(char ch, int key) {
         if (key == 1) {
            this.input.editing = false;
         } else if (key != 28 && key != 156 && key != 15) {
            this.input.type(ch, key);
         } else {
            this.commit();
         }

         return true;
      }
   }
}
