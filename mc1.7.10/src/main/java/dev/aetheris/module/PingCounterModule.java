package dev.aetheris.module;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.HudPanel;

public final class PingCounterModule extends HudModule {
   public static final int UNKNOWN = -1;
   public final BooleanSetting shadow = this.add(new BooleanSetting("shadow", "Text shadow", true)).describe("Draw a drop shadow behind the text.");
   public final BooleanSetting background = this.add(new BooleanSetting("background", "Background", true)).describe("Draw a translucent box behind the text.");
   public final ColorSetting textColor = this.add(new ColorSetting("textColor", "Text color", -1, false));
   public final ColorSetting backgroundColor = this.add(new ColorSetting("backgroundColor", "Background color", -1879048192, true))
      .visibleWhen(() -> this.background.get());
   public final SliderSetting padding = this.add(new SliderSetting("padding", "Padding", 3.0, 0.0, 10.0, 1.0).suffix(" px"))
      .visibleWhen(() -> this.background.get());
   public final EnumSetting<PingCounterModule.Format> format = this.add(new EnumSetting<>("format", "Format", PingCounterModule.Format.NUMBER_MS));
   private boolean drewText;
   public final BooleanSetting border = this.add(new BooleanSetting("border", "Border", false)).visibleWhen(this.background::get);
   public final ColorSetting borderColor = this.add(new ColorSetting("borderColor", "Border color", -1711276033, true))
      .visibleWhen(() -> this.background.get() && this.border.get());
   public final SliderSetting radius = this.add(new SliderSetting("radius", "Corner radius", 0.0, 0.0, 6.0, 1.0).suffix(" px"))
      .visibleWhen(this.background::get);
   private boolean drewShadow;
   private boolean drewBackground;
   private long drawCount;
   public final BooleanSetting thresholds = this.add(new BooleanSetting("thresholds", "Color by latency", false));
   public final SliderSetting goodLimit = this.add(new SliderSetting("goodLimit", "Good up to", 80.0, 0.0, 300.0, 5.0).suffix(" ms"))
      .visibleWhen(this.thresholds::get);
   public final SliderSetting poorLimit = this.add(new SliderSetting("poorLimit", "Poor above", 180.0, 50.0, 600.0, 5.0).suffix(" ms"))
      .visibleWhen(this.thresholds::get);
   public final ColorSetting goodColor = this.add(new ColorSetting("goodColor", "Good color", -8329048, false)).visibleWhen(this.thresholds::get);
   public final ColorSetting fairColor = this.add(new ColorSetting("fairColor", "Fair color", -9609, false)).visibleWhen(this.thresholds::get);
   public final ColorSetting poorColor = this.add(new ColorSetting("poorColor", "Poor color", -36752, false)).visibleWhen(this.thresholds::get);
   private int ping = -1;
   private int shownPing = Integer.MIN_VALUE;
   public final BooleanSetting brackets = this.add(new BooleanSetting("brackets", "Show brackets", false));
   private boolean shownBrackets;
   private PingCounterModule.Format shownFormat;
   private String text = "-- ms";

   public PingCounterModule() {
      super("ping", "Ping", "Shows your ping to the server (multiplayer).", true, Anchor.TOP_LEFT, 0.006F, 0.14F);
   }

   public void setPing(int ms) {
      this.ping = ms < 0 ? -1 : ms;
   }

   public int getPing() {
      return this.ping;
   }

   public String getText() {
      return this.text;
   }

   @Override
   protected void onDisable() {
      this.ping = -1;
   }

   @Override
   public void update(HudCanvas canvas) {
      PingCounterModule.Format f = this.format.get();
      int p = this.ping;
      if (p != this.shownPing || f != this.shownFormat || this.brackets.get() != this.shownBrackets) {
         this.shownPing = p;
         this.shownFormat = f;
         this.text = f.text(p < 0 ? "--" : Integer.toString(p));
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
      this.drawCount++;
      if (this.ping < 0 && !isEditorPreview()) {
         this.drewText = false;
      } else {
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
         int color = this.textColor.get();
         if (this.thresholds.get() && this.ping >= 0) {
            int good = Math.min(this.goodLimit.getInt(), this.poorLimit.getInt());
            int poor = Math.max(this.goodLimit.getInt(), this.poorLimit.getInt());
            color = this.ping <= good ? this.goodColor.get() : (this.ping > poor ? this.poorColor.get() : this.fairColor.get());
         }

         canvas.drawText(this.text, pad, pad, color, sh);
         this.drewText = true;
         this.drewShadow = sh;
         this.drewBackground = bg;
      }
   }

   public boolean lastDrawShowedText() {
      return this.drewText;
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
      NUMBER_MS("42 ms"),
      PING_NUMBER_MS("Ping: 42 ms"),
      NUMBER("42");

      private final String example;

      private Format(String example) {
         this.example = example;
      }

      public String getExample() {
         return this.example;
      }

      String text(String value) {
         switch (this) {
            case PING_NUMBER_MS:
               return "Ping: " + value + " ms";
            case NUMBER:
               return value;
            default:
               return value + " ms";
         }
      }

      @Override
      public String toString() {
         return this.example;
      }
   }
}
