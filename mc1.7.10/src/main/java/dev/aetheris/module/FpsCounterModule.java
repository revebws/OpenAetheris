package dev.aetheris.module;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.HudPanel;

public final class FpsCounterModule extends HudModule {
   private static final long WINDOW_NANOS = 1000000000L;
   public final BooleanSetting shadow = this.add(new BooleanSetting("shadow", "Text shadow", true)).describe("Draw a drop shadow behind the text.");
   public final BooleanSetting background = this.add(new BooleanSetting("background", "Background", true)).describe("Draw a translucent box behind the text.");
   public final ColorSetting textColor = this.add(new ColorSetting("textColor", "Text color", -1, false));
   public final ColorSetting backgroundColor = this.add(new ColorSetting("backgroundColor", "Background color", -1879048192, true))
      .visibleWhen(() -> this.background.get());
   public final SliderSetting padding = this.add(new SliderSetting("padding", "Padding", 3.0, 0.0, 10.0, 1.0).suffix(" px"))
      .visibleWhen(() -> this.background.get());
   public final EnumSetting<FpsCounterModule.Format> format = this.add(new EnumSetting<>("format", "Format", FpsCounterModule.Format.NUMBER_FPS));
   public final BooleanSetting border = this.add(new BooleanSetting("border", "Border", false)).visibleWhen(this.background::get);
   public final ColorSetting borderColor = this.add(new ColorSetting("borderColor", "Border color", -1711276033, true))
      .visibleWhen(() -> this.background.get() && this.border.get());
   public final SliderSetting radius = this.add(new SliderSetting("radius", "Corner radius", 0.0, 0.0, 6.0, 1.0).suffix(" px"))
      .visibleWhen(this.background::get);
   private boolean drewShadow;
   private boolean drewBackground;
   private long drawCount;
   private long windowStart;
   private int windowFrames;
   private int fps;
   private int shownFps = -1;
   public final BooleanSetting brackets = this.add(new BooleanSetting("brackets", "Show brackets", false));
   private boolean shownBrackets;
   private FpsCounterModule.Format shownFormat;
   private String text = "0 FPS";
   private int override = -1;

   public FpsCounterModule() {
      super("fps", "FPS", "Shows your current frames per second.", true, Anchor.TOP_LEFT, 0.006F, 0.011F);
   }

   public void onFrame(long nowNanos) {
      if (this.windowStart == 0L) {
         this.windowStart = nowNanos;
      } else {
         this.windowFrames++;
         long elapsed = nowNanos - this.windowStart;
         if (elapsed >= 1000000000L) {
            this.fps = (int)Math.round(this.windowFrames * 1.0E9 / elapsed);
            this.windowFrames = 0;
            this.windowStart = nowNanos;
         }
      }
   }

   public void setOverride(int fps) {
      this.override = fps;
   }

   public int getFps() {
      return this.fps;
   }

   public String getText() {
      return this.text;
   }

   @Override
   public void update(HudCanvas canvas) {
      FpsCounterModule.Format f = this.format.get();
      int value = this.override >= 0 ? this.override : this.fps;
      if (value != this.shownFps || f != this.shownFormat || this.brackets.get() != this.shownBrackets) {
         this.shownFps = value;
         this.shownFormat = f;
         switch (f) {
            case FPS_NUMBER:
               this.text = "FPS: " + value;
               break;
            case NUMBER:
               this.text = Integer.toString(value);
               break;
            default:
               this.text = value + " FPS";
         }

         this.shownBrackets = this.brackets.get();
         if (this.shownBrackets) {
            this.text = "[" + this.text + "]";
         }
      }

      float pad = this.background.get() ? this.padding.getFloat() : 0.0F;
      this.getElement().setSize(canvas.textWidth(this.text) + pad * 2.0F, canvas.fontHeight() + pad * 2.0F - 1.0F);
   }

   @Override
   public void draw(HudCanvas canvas) {
      this.drawPreview(canvas);
      this.drewShadow = this.shadow.get();
      this.drewBackground = this.background.get();
      this.drawCount++;
   }

   public void drawPreview(HudCanvas canvas) {
      boolean bg = this.background.get();
      float pad = bg ? this.padding.getFloat() : 0.0F;
      if (bg) {
         HudPanel.draw(
            canvas,
            0.0F,
            0.0F,
            this.getElement().getWidth(),
            this.getElement().getHeight(),
            this.backgroundColor.get(),
            this.border.get() ? this.borderColor.get() : 0,
            this.radius.getFloat()
         );
      }

      boolean sh = this.shadow.get();
      canvas.drawText(this.text, pad, pad, this.textColor.get(), sh);
   }

   public boolean lastDrawHadShadow() {
      return this.drewShadow;
   }

   public boolean lastDrawHadBackground() {
      return this.drewBackground;
   }

   public long getDrawCount() {
      return this.drawCount;
   }

   public static enum Format {
      NUMBER_FPS("123 FPS"),
      FPS_NUMBER("FPS: 123"),
      NUMBER("123");

      private final String example;

      private Format(String example) {
         this.example = example;
      }

      public String getExample() {
         return this.example;
      }

      @Override
      public String toString() {
         return this.example;
      }
   }
}
