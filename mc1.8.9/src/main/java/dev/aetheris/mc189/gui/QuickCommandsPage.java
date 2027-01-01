package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.features.QuickCommands;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.List;
import java.util.function.Consumer;

final class QuickCommandsPage {
   private final QuickCommands module;
   private final Runnable rebuild;
   private final Consumer<Widgets.Widget> reveal;
   private QuickCommands.Command added;

   QuickCommandsPage(QuickCommands module, Runnable rebuild, Consumer<Widgets.Widget> reveal) {
      this.module = module;
      this.rebuild = rebuild;
      this.reveal = reveal;
   }

   void build(List<Widgets.Widget> rows) {
      rows.add(new Widgets.Header("Commands"));
      QuickCommandsPage.CommandRow open = null;

      for (QuickCommands.Command c : this.module.commands()) {
         QuickCommandsPage.CommandRow row = new QuickCommandsPage.CommandRow(c);
         rows.add(row);
         if (c == this.added) {
            open = row;
         }
      }

      rows.add(new Widgets.Button("New command", "A chat message, or a command starting with /.", "Add", "plus", true, () -> this.add("")));
      rows.add(new Widgets.Header("Hypixel"));

      for (QuickCommands.Preset p : QuickCommands.HYPIXEL) {
         rows.add(new Widgets.Button(p.name, p.text, "Add", "plus", false, () -> this.add(p.text)));
      }

      if (open != null) {
         if (this.added.text.get().isEmpty()) {
            open.input.start("");
         } else {
            open.chip.listening = true;
         }
      }
   }

   private void add(String text) {
      this.added = this.module.add(text, 0);
      this.rebuild.run();
   }

   void afterBuild(List<Widgets.Widget> rows) {
      if (this.added != null) {
         for (Widgets.Widget r : rows) {
            if (r instanceof QuickCommandsPage.CommandRow row && row.command == this.added) {
               this.reveal.accept(r);
            }
         }

         this.added = null;
      }
   }

   final class CommandRow extends Widgets.Widget {
      final QuickCommands.Command command;
      final Widgets.Input input;
      final Widgets.KeyChip chip;
      private float binHover;
      private float chipW = 64.0F;

      CommandRow(QuickCommands.Command command) {
         this.command = command;
         this.input = new Widgets.Input(command.text.getMaxLength());
         this.chip = new Widgets.KeyChip(command.key);
      }

      private String clash() {
         return this.chip.listening ? null : Widgets.Key.conflicts.apply(this.command.key);
      }

      @Override
      public String label() {
         return this.command.text.get();
      }

      @Override
      public int height() {
         return this.clash() == null ? 48 : 64;
      }

      private float binX() {
         return this.x + this.w - 12 - 30;
      }

      private float chipX() {
         return this.binX() - 6.0F - this.chipW;
      }

      int[] keyPoint() {
         return new int[]{Math.round(this.chipX() + this.chipW / 2.0F), this.y + 24};
      }

      @Override
      public boolean isCapturingKeys() {
         return this.input.editing || this.chip.listening;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered || this.isCapturingKeys());
         float cy = this.y + 24;
         this.chipW = this.chip.width(p);
         this.input.draw(c, this.x + 12, cy, this.chipX() - 8.0F - (this.x + 12), this.command.text.get(), "Message or /command", 11.0F);
         this.chip.draw(c, this.chipX(), cy, this.chipW);
         boolean over = hovered && c.mouseX >= this.binX();
         this.binHover = Widgets.approach(this.binHover, over ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(this.binX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, Colors.alpha(-1, 0.06F * this.binHover));
         p.icon("trash", this.binX() + 15.0F, cy, 14.0F, Colors.mix(-9209206, -1512463, this.binHover));
         String clash = this.clash();
         if (clash != null) {
            p.textRight(p.fit(clash, this.w - 40, 11.5F, 0), this.chipX() + this.chipW, this.y + 51, 11.5F, 0, -1019528);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 1 && mx >= this.chipX() && mx < this.binX()) {
            this.command.key.set(0);
            this.chip.listening = false;
            return true;
         } else if (button != 0) {
            return false;
         } else {
            if (mx >= this.binX()) {
               QuickCommandsPage.this.module.remove(this.command);
               QuickCommandsPage.this.rebuild.run();
            } else if (mx >= this.chipX() - 4.0F) {
               this.commit();
               this.chip.listening = true;
            } else {
               this.chip.listening = false;
               this.input.press(mx, this.command.text.get());
            }

            return true;
         }
      }

      private void commit() {
         if (this.input.editing) {
            this.input.editing = false;
            this.command.text.set(this.input.draft());
         }
      }

      @Override
      public boolean captureMouse(int button) {
         return this.chip.mouse(button);
      }

      @Override
      public void blur() {
         this.commit();
         this.chip.listening = false;
      }

      @Override
      void activate() {
         this.input.start(this.command.text.get());
      }

      @Override
      public boolean keyTyped(char ch, int key) {
         if (this.chip.listening) {
            this.chip.key(key);
         } else if (key == 1) {
            this.input.editing = false;
         } else if (key != 28 && key != 156 && key != 15) {
            this.input.type(ch, key);
         } else {
            this.commit();
            if (this.command.key.get() == 0 && !this.command.text.get().isEmpty()) {
               this.chip.listening = true;
            }
         }

         return true;
      }
   }
}
