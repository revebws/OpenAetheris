package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.replay.ReplayClock;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;

final class ClicksHud extends PvpHud {
   private final EnumSetting<ClicksHud.Buttons> buttons = this.add(new EnumSetting<>("buttons", "Mouse buttons", ClicksHud.Buttons.BOTH));
   private final EnumSetting<ClicksHud.Split> split = this.add(new EnumSetting<>("split", "Button separator", ClicksHud.Split.PIPE))
      .visibleWhen(() -> this.buttons.get() == ClicksHud.Buttons.BOTH);
   private final EnumSetting<ClicksHud.Format> format = this.add(new EnumSetting<>("format", "Format", ClicksHud.Format.SUFFIX));
   private final BooleanSetting brackets = this.add(new BooleanSetting("brackets", "Show brackets", false));
   private final BooleanSetting fixed = this.add(new BooleanSetting("fixed", "Reserve two digits", true));
   private final BooleanSetting hideIdle = this.add(new BooleanSetting("hideIdle", "Hide at zero", false));
   private final SliderSetting padding = this.add(new SliderSetting("padding", "Padding", 3.0, 0.0, 10.0, 1.0).suffix(" px")).visibleWhen(this.background::get);
   private final ClicksHud.ClickWindow[] clicks = new ClicksHud.ClickWindow[]{new ClicksHud.ClickWindow(), new ClicksHud.ClickWindow()};
   private int left;
   private int right;
   private int shownLeft = -1;
   private int shownRight = -1;
   private ClicksHud.Buttons shownButtons;
   private ClicksHud.Format shownFormat;
   private ClicksHud.Split shownSplit;
   private boolean shownBrackets;
   private String line;
   private int spareDigits;
   private float textX;
   private float textY;

   ClicksHud() {
      super("cps", "CPS", "Counts mouse clicks in the last second during gameplay.", Anchor.TOP_LEFT, 0.01F, 0.218F);
   }

   void record(int button) {
      if (button == 0 || button == 1) {
         this.clicks[button].add(ReplayClock.nanos());
      }
   }

   @Override
   void clearSession() {
      super.clearSession();
      this.clicks[0].clear();
      this.clicks[1].clear();
      this.left = this.right = 0;
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.refresh();
   }

   private void refresh() {
      long now = ReplayClock.nanos();
      this.left = this.clicks[0].count(now);
      this.right = this.clicks[1].count(now);
   }

   @Override
   boolean hasContent() {
      if (this.hideIdle.get()) {
         switch ((ClicksHud.Buttons)this.buttons.get()) {
            case LEFT:
               if (this.left > 0) {
                  return true;
               }
               break;
            case RIGHT:
               if (this.right > 0) {
                  return true;
               }
               break;
            default:
               if (this.left > 0 || this.right > 0) {
                  return true;
               }
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public void update(HudCanvas canvas) {
      if (this.left != 0 || this.right != 0) {
         this.refresh();
      }

      boolean preview = !this.ready || isEditorPreview();
      int l = preview ? 8 : this.left;
      int r = preview ? 3 : this.right;
      if (l != this.shownLeft
         || r != this.shownRight
         || this.buttons.get() != this.shownButtons
         || this.format.get() != this.shownFormat
         || this.split.get() != this.shownSplit
         || this.brackets.get() != this.shownBrackets) {
         this.formatLine(l, r);
      }

      int width = canvas.textWidth(this.line);
      int reserve = this.fixed.get() && this.spareDigits > 0 ? this.spareDigits * canvas.textWidth("0") : 0;
      this.textY = this.background.get() ? this.padding.getFloat() : 0.0F;
      this.textX = this.textY + reserve * 0.5F;
      this.getElement().setSize(width + reserve + 2.0F * this.textY, canvas.fontHeight() - 1 + 2.0F * this.textY);
   }

   private void formatLine(int l, int r) {
      this.shownLeft = l;
      this.shownRight = r;
      this.shownButtons = this.buttons.get();
      this.shownSplit = this.split.get();
      this.shownFormat = this.format.get();
      this.shownBrackets = this.brackets.get();
      String numbers;
      if (this.shownButtons == ClicksHud.Buttons.BOTH) {
         numbers = switch (this.shownSplit) {
            case PIPE -> l + " | " + r;
            case SLASH -> l + " / " + r;
            case LABELED -> "L " + l + "  R " + r;
         };
         this.spareDigits = (l < 10 ? 1 : 0) + (r < 10 ? 1 : 0);
      } else {
         int count = this.shownButtons == ClicksHud.Buttons.LEFT ? l : (this.shownButtons == ClicksHud.Buttons.RIGHT ? r : l + r);
         numbers = Integer.toString(count);
         this.spareDigits = count < 10 ? 1 : 0;
      }
      this.line = switch (this.shownFormat) {
         case SUFFIX -> numbers + " CPS";
         case PREFIX -> "CPS: " + numbers;
         case NUMBER -> numbers;
      };
      if (this.shownBrackets) {
         this.line = "[" + this.line + "]";
      }
   }

   @Override
   void drawContent(HudCanvas canvas) {
      this.text(canvas, this.line, this.textX, this.textY, this.textColor.get());
   }

   private static enum Buttons {
      BOTH("Left and right"),
      LEFT("Left only"),
      RIGHT("Right only"),
      TOTAL("Combined");

      private final String label;

      private Buttons(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   static final class ClickWindow {
      private static final long SECOND_NANOS = 1000000000L;
      private long[] times = new long[32];
      private int start;
      private int size;

      void add(long now) {
         this.count(now);
         if (this.size == this.times.length) {
            long[] larger = new long[this.times.length * 2];
            int tail = this.times.length - this.start;
            System.arraycopy(this.times, this.start, larger, 0, tail);
            System.arraycopy(this.times, 0, larger, tail, this.start);
            this.times = larger;
            this.start = 0;
         }

         this.times[this.start + this.size & this.times.length - 1] = now;
         this.size++;
      }

      int count(long now) {
         while (this.size > 0 && now - this.times[this.start] >= 1000000000L) {
            this.start = this.start + 1 & this.times.length - 1;
            this.size--;
         }

         return this.size;
      }

      void clear() {
         this.start = 0;
         this.size = 0;
      }
   }

   private static enum Format {
      SUFFIX("8 CPS"),
      PREFIX("CPS: 8"),
      NUMBER("8");

      private final String label;

      private Format(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Split {
      PIPE("8 | 3"),
      SLASH("8 / 3"),
      LABELED("L 8  R 3");

      private final String label;

      private Split(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
