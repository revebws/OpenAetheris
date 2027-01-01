package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;

final class DirectionHud extends WorldHud {
   private final EnumSetting<DirectionHud.Format> format = this.add(new EnumSetting<>("format", "Style", DirectionHud.Format.TAPE));
   private final BooleanSetting diagonals = this.add(new BooleanSetting("diagonals", "Diagonal directions", true))
      .visibleWhen(() -> this.format.get() != DirectionHud.Format.BEARING);
   private final BooleanSetting fullNames = this.add(new BooleanSetting("fullNames", "Full direction names", false))
      .visibleWhen(() -> this.format.get() == DirectionHud.Format.CARDINAL || this.format.get() == DirectionHud.Format.COMBINED);
   private final SliderSetting tapeWidth = this.add(new SliderSetting("tapeWidth", "Compass width", 102.0, 56.0, 200.0, 2.0).suffix(" px"))
      .visibleWhen(this::tape);
   private final SliderSetting span = this.add(new SliderSetting("span", "Visible angle", 150.0, 90.0, 210.0, 15.0).suffix(" deg")).visibleWhen(this::tape);
   private final BooleanSetting showBearing = this.add(new BooleanSetting("showBearing", "Show bearing", true)).visibleWhen(this::tape);
   private final BooleanSetting showPitch = this.add(new BooleanSetting("showPitch", "Show pitch", false))
      .describe("How far you look up or down, as in F3: 90 is straight down.");
   private final BooleanSetting fineTicks = this.add(new BooleanSetting("fineTicks", "Five degree ticks", true)).visibleWhen(this::tape);
   private final BooleanSetting north = this.add(new BooleanSetting("north", "Highlight north", true))
      .visibleWhen(() -> this.format.get() != DirectionHud.Format.BEARING);
   private final ColorSetting northColor = this.add(new ColorSetting("northColor", "North color", -30841, false))
      .visibleWhen(() -> this.north.get() && this.format.get() != DirectionHud.Format.BEARING);
   private final ColorSetting tickColor = this.add(new ColorSetting("tickColor", "Tick color", -1840399, false)).visibleWhen(this::tape);
   private static final int PITCH_GAP = 5;
   private C_57778754 player;
   private float heading;
   private int lastBearing = -1;
   private String bearing;
   private String cardinal;
   private int cardinalWidth;
   private int bearingWidth;
   private int lastPitch = Integer.MIN_VALUE;
   private String pitch;
   private int pitchWidth;
   private int lineHeight;
   private float width;

   DirectionHud() {
      super("direction", "Direction HUD", "Use a scrolling compass or a compact bearing. North is 0 degrees.", Anchor.CENTER, 0.37F, -11382);
      this.accentColor.visibleWhen(() -> this.format.get() != DirectionHud.Format.BEARING);
   }

   private boolean tape() {
      return this.format.get() == DirectionHud.Format.TAPE;
   }

   @Override
   protected void sample(Minecraft mc) {
      this.player = Navigation.visible(mc) ? mc.f_28396371 : null;
      this.setAvailable(this.player != null);
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.player = null;
   }

   @Override
   public void update(HudCanvas canvas) {
      if (this.shouldDraw()) {
         this.heading = isEditorPreview() ? 33.0F : Navigation.bearing(this.player.f_80130373);
         int degrees = Math.round(this.heading) % 360;
         if (degrees != this.lastBearing) {
            this.lastBearing = degrees;
            this.bearing = (degrees < 10 ? "00" : (degrees < 100 ? "0" : "")) + degrees;
         }

         int index = Navigation.direction(this.heading, this.diagonals.get());
         this.cardinal = !this.tape() && this.fullNames.get() ? Navigation.NAMES[index] : Navigation.CARDINAL[index];
         this.cardinalWidth = canvas.textWidth(this.cardinal);
         this.bearingWidth = canvas.textWidth(this.bearing) + 4;
         int down = isEditorPreview() ? -12 : Math.round(this.player.f_03549461);
         if (down != this.lastPitch) {
            this.lastPitch = down;
            this.pitch = Integer.toString(down);
         }

         this.pitchWidth = this.showPitch.get() ? canvas.textWidth(this.pitch) + 4 + 5 : 0;
         this.lineHeight = canvas.fontHeight();

         this.width = switch ((DirectionHud.Format)this.format.get()) {
            case TAPE -> this.tapeWidth.getFloat();
            case CARDINAL -> this.cardinalWidth + this.pitchWidth;
            case COMBINED -> this.cardinalWidth + 5 + this.bearingWidth + this.pitchWidth;
            case BEARING -> this.bearingWidth + this.pitchWidth;
         };
         this.size(
            this.width, this.tape() ? this.lineHeight + 8 + (!this.showBearing.get() && !this.showPitch.get() ? 0 : this.lineHeight + 2) : this.lineHeight
         );
      }
   }

   @Override
   public void draw(HudCanvas canvas) {
      if (this.shouldDraw()) {
         this.drawBackground(canvas);
         if (this.tape()) {
            this.drawTape(canvas);
            float numbers = this.showBearing.get() ? this.bearingWidth + this.pitchWidth : this.pitchWidth - 5;
            float left = (int)((this.width - numbers) / 2.0F);
            if (this.showBearing.get()) {
               this.drawAngle(canvas, this.bearing, left, this.lineHeight + 10);
               left += this.bearingWidth + 5;
            }

            if (this.showPitch.get()) {
               this.drawAngle(canvas, this.pitch, left, this.lineHeight + 10);
            }
         } else {
            if (this.format.get() != DirectionHud.Format.BEARING) {
               boolean isNorth = Navigation.direction(this.heading, this.diagonals.get()) == 0;
               this.drawText(canvas, this.cardinal, 0.0F, 0.0F, isNorth && this.north.get() ? this.northColor.get() : this.accentColor.get());
            }

            if (this.format.get() != DirectionHud.Format.CARDINAL) {
               this.drawAngle(canvas, this.bearing, this.format.get() == DirectionHud.Format.COMBINED ? this.cardinalWidth + 5.0F : 0.0F, 0.0F);
            }

            if (this.showPitch.get()) {
               this.drawAngle(canvas, this.pitch, this.width - this.pitchWidth + 5.0F, 0.0F);
            }
         }
      }
   }

   private void drawAngle(HudCanvas canvas, String angle, float left, float top) {
      int color = this.textColor.get();
      this.drawText(canvas, angle, left, top, color);
      float x = this.padding + left + canvas.textWidth(angle) + 1.0F;
      float y = this.padding + top;
      canvas.fillRect(x, y, x + 3.0F, y + 1.0F, color);
      canvas.fillRect(x, y + 1.0F, x + 1.0F, y + 2.0F, color);
      canvas.fillRect(x + 2.0F, y + 1.0F, x + 3.0F, y + 2.0F, color);
      canvas.fillRect(x, y + 2.0F, x + 3.0F, y + 3.0F, color);
   }

   private void drawTape(HudCanvas canvas) {
      float center = this.width * 0.5F;
      float scale = this.width / this.span.getFloat();
      int step = this.fineTicks.get() && scale >= 0.4F ? 5 : 15;
      int major = this.diagonals.get() ? 45 : 90;
      float halfSpan = this.span.getFloat() * 0.5F;
      int first = (int)Math.ceil((this.heading - halfSpan) / step) * step;
      float base = this.padding + this.lineHeight + 5.0F;

      for (int angle = first; angle <= this.heading + halfSpan; angle += step) {
         float x = center + (angle - this.heading) * scale;
         if (!(x < 0.0F) && !(x > this.width - 1.0F)) {
            int compassAngle = Math.floorMod(angle, 360);
            boolean key = compassAngle % major == 0;
            boolean mid = compassAngle % 15 == 0;
            boolean highlight = this.north.get() && compassAngle == 0;
            int ticks = highlight ? this.northColor.get() : this.tickColor.get();
            int height = key ? 5 : (mid ? 3 : 2);
            int alpha = key ? 255 : (mid ? 174 : 96);
            canvas.fillRect(this.padding + x, base - height, this.padding + x + 1.0F, base, ticks & 16777215 | alpha << 24);
            if (key) {
               String label = Navigation.CARDINAL[compassAngle / 45];
               int labelWidth = canvas.textWidth(label);
               float left = x - labelWidth * 0.5F;
               float edge = Math.min(left, this.width - left - labelWidth);
               if (edge >= 0.0F) {
                  int color = highlight ? this.northColor.get() : this.textColor.get();
                  int opacity = (int)Math.min(255.0F, 60.0F + edge * 30.0F);
                  this.drawText(canvas, label, left, 0.0F, color & 16777215 | opacity << 24);
               }
            }
         }
      }

      float marker = this.padding + center;
      int accent = this.accentColor.get();
      canvas.fillRect(marker - 0.5F, base, marker + 0.5F, base + 1.0F, accent);
      canvas.fillRect(marker - 1.5F, base + 1.0F, marker + 1.5F, base + 2.0F, accent);
      canvas.fillRect(marker - 2.5F, base + 2.0F, marker + 2.5F, base + 3.0F, accent);
   }

   private static enum Format {
      TAPE("Compass"),
      CARDINAL("Direction"),
      COMBINED("Direction and angle"),
      BEARING("Angle");

      final String label;

      private Format(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
