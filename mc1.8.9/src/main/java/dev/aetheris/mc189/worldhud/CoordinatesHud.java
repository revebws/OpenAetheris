package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.module.PortalSide;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_57778754;

final class CoordinatesHud extends WorldHud {
   private static final String[] AXES = new String[]{"X", "Y", "Z"};
   private final EnumSetting<CoordinatesHud.Precision> precision = this.add(new EnumSetting<>("precision", "Precision", CoordinatesHud.Precision.BLOCK))
      .describe("Block uses the containing block, including at negative coordinates.");
   private final BooleanSetting vertical = this.add(new BooleanSetting("vertical", "Stack coordinates", false));
   private final BooleanSetting labels = this.add(new BooleanSetting("labels", "Axis labels", true));
   private final BooleanSetting[] visible = new BooleanSetting[]{
      this.add(new BooleanSetting("showX", "Show X", true)),
      this.add(new BooleanSetting("showY", "Show Y", true)),
      this.add(new BooleanSetting("showZ", "Show Z", true))
   };
   private final BooleanSetting axisColors = this.add(new BooleanSetting("axisColors", "Individual axis colors", true));
   private final BooleanSetting tintValues = this.add(new BooleanSetting("tintValues", "Color values", false))
      .visibleWhen(() -> this.axisColors.get() && this.labels.get());
   private final ColorSetting[] colors = new ColorSetting[]{this.axisColor(0, -26986), this.axisColor(1, -6494547), this.axisColor(2, -7156993)};
   private final EnumSetting<CoordinatesHud.Facing> facing = this.add(new EnumSetting<>("facing", "Facing", CoordinatesHud.Facing.OFF));
   private final ColorSetting facingColor = this.add(new ColorSetting("facingColor", "Direction color", -10356, false))
      .visibleWhen(() -> this.facing.get() != CoordinatesHud.Facing.OFF);
   private final EnumSetting<CoordinatesHud.ChunkInfo> chunks = this.add(new EnumSetting<>("chunks", "Chunk details", CoordinatesHud.ChunkInfo.OFF));
   private final BooleanSetting otherWorld = this.add(new BooleanSetting("otherWorld", "Position in the other dimension", false))
      .describe("Where a portal leads: one block in the Nether is eight in the Overworld.");
   private final BooleanSetting showBiome = this.add(new BooleanSetting("showBiome", "Show biome", false));
   private final BooleanSetting climate = this.add(new BooleanSetting("climateColor", "Use climate colors", true)).visibleWhen(this.showBiome::get);
   private final ColorSetting biomeColor = this.add(new ColorSetting("biomeColor", "Biome color", -6562650, false))
      .visibleWhen(() -> this.showBiome.get() && !this.climate.get());
   private final long[] measured = new long[3];
   private final String[] values = new String[]{"", "", ""};
   private final int[] widths = new int[3];
   private C_57778754 player;
   private C_28105876 biome;
   private CoordinatesHud.Precision lastPrecision;
   private int lastX = Integer.MIN_VALUE;
   private int lastZ = Integer.MIN_VALUE;
   private String chunkText;
   private String localText;
   private String otherName;
   private String otherText = "";
   private long otherX = Long.MIN_VALUE;
   private long otherZ = Long.MIN_VALUE;
   private int labelWidth;
   private int rowHeight;
   private int axisRows;
   private int axisWidth;
   private String direction;
   private String signs;
   private String biomeName;

   CoordinatesHud() {
      super("coordinates", "Coordinates", "Show your position, facing, chunk and biome.", Anchor.MIDDLE_LEFT, 0.41F, -6235397);
      this.accentColor
         .visibleWhen(() -> !this.axisColors.get() && this.labels.get() || this.chunks.get() != CoordinatesHud.ChunkInfo.OFF || this.otherWorld.get());
   }

   private ColorSetting axisColor(int axis, int color) {
      return this.add(new ColorSetting(AXES[axis].toLowerCase(Locale.ROOT) + "Color", AXES[axis] + " color", color, false))
         .visibleWhen(() -> this.axisColors.get() && this.visible[axis].get());
   }

   @Override
   protected void sample(Minecraft mc) {
      this.player = Navigation.visible(mc) ? mc.f_28396371 : null;
      this.biome = this.player != null && this.showBiome.get() ? Navigation.biome(mc) : null;
      this.setAvailable(this.player != null);
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.player = null;
      this.biome = null;
   }

   @Override
   public void update(HudCanvas canvas) {
      if (this.shouldDraw()) {
         boolean preview = isEditorPreview();
         double x = preview ? -128.25 : this.player.f_78826675;
         double y = preview ? 64.0 : this.player.f_31030949 - Game.overFeet(this.player);
         double z = preview ? 241.5 : this.player.f_97691941;
         CoordinatesHud.Precision display = this.precision.get();
         this.setValue(0, display, x);
         this.setValue(1, display, y);
         this.setValue(2, display, z);
         this.lastPrecision = display;
         this.rowHeight = canvas.fontHeight() + 2;
         this.labelWidth = this.labels.get() ? Math.max(canvas.textWidth("X"), Math.max(canvas.textWidth("Y"), canvas.textWidth("Z"))) + 3 : 0;
         this.axisRows = 0;
         this.axisWidth = 0;

         for (int i = 0; i < AXES.length; i++) {
            if (this.visible[i].get()) {
               this.widths[i] = this.labelWidth + canvas.textWidth(this.values[i]);
               if (this.vertical.get()) {
                  this.axisWidth = Math.max(this.axisWidth, this.widths[i]);
                  this.axisRows++;
               } else {
                  this.axisWidth = this.axisWidth + (this.axisRows == 0 ? 0 : 6) + this.widths[i];
                  this.axisRows = 1;
               }
            }
         }

         int width = this.axisWidth;
         int rows = this.axisRows;
         if (this.facing.get() != CoordinatesHud.Facing.OFF) {
            int index = preview ? 1 : Navigation.direction(Navigation.bearing(this.player.f_80130373), true);
            this.direction = this.facing.get() == CoordinatesHud.Facing.AXES ? "" : Navigation.CARDINAL[index];
            this.signs = this.facing.get() == CoordinatesHud.Facing.CARDINAL ? "" : Navigation.AXES[index];
            width = Math.max(width, canvas.textWidth(this.direction) + (this.facing.get() == CoordinatesHud.Facing.BOTH ? 5 : 0) + canvas.textWidth(this.signs));
            rows++;
         }

         if (this.chunks.get() != CoordinatesHud.ChunkInfo.OFF) {
            int blockX = (int)Math.floor(x);
            int blockZ = (int)Math.floor(z);
            if (this.lastX != blockX || this.lastZ != blockZ) {
               this.lastX = blockX;
               this.lastZ = blockZ;
               this.chunkText = (blockX >> 4) + ", " + (blockZ >> 4);
               this.localText = (blockX & 15) + ", " + (blockZ & 15);
            }

            if (this.chunks.get() != CoordinatesHud.ChunkInfo.LOCAL) {
               width = Math.max(width, canvas.textWidth("Chunk") + 4 + canvas.textWidth(this.chunkText));
               rows++;
            }

            if (this.chunks.get() != CoordinatesHud.ChunkInfo.INDEX) {
               width = Math.max(width, canvas.textWidth("Local") + 4 + canvas.textWidth(this.localText));
               rows++;
            }
         }

         int here = preview ? 0 : this.player.f_11819711;
         this.otherName = this.otherWorld.get() ? PortalSide.name(here == 0, here == -1) : null;
         if (this.otherName != null) {
            long thereX = PortalSide.block(x, here == -1);
            long thereZ = PortalSide.block(z, here == -1);
            if (thereX != this.otherX || thereZ != this.otherZ) {
               this.otherX = thereX;
               this.otherZ = thereZ;
               this.otherText = thereX + ", " + thereZ;
            }

            width = Math.max(width, canvas.textWidth(this.otherName) + 4 + canvas.textWidth(this.otherText));
            rows++;
         }

         this.biomeName = !this.showBiome.get() ? null : (preview ? "Forest" : (this.biome == null ? null : this.biome.f_53376351));
         if (this.biomeName != null) {
            width = Math.max(width, canvas.textWidth(this.biomeName));
            rows++;
         }

         this.size(width, Math.max(1, rows * this.rowHeight - 2));
      }
   }

   private void setValue(int axis, CoordinatesHud.Precision display, double position) {
      long value = display.measure(position);
      if (display != this.lastPrecision || value != this.measured[axis]) {
         this.measured[axis] = value;
         this.values[axis] = decimal(value, display.places);
      }
   }

   @Override
   public void draw(HudCanvas canvas) {
      if (this.shouldDraw()
         && (
            this.axisRows != 0
               || this.facing.get() != CoordinatesHud.Facing.OFF
               || this.chunks.get() != CoordinatesHud.ChunkInfo.OFF
               || this.otherName != null
               || this.biomeName != null
         )) {
         this.drawBackground(canvas);
         int left = 0;
         int top = 0;

         for (int i = 0; i < AXES.length; i++) {
            if (this.visible[i].get()) {
               int color = this.axisColors.get() ? this.colors[i].get() : this.accentColor.get();
               if (this.labels.get()) {
                  this.drawText(canvas, AXES[i], left, top, color);
               }

               boolean tint = this.axisColors.get() && (this.tintValues.get() || !this.labels.get());
               int valueX = this.vertical.get() ? this.axisWidth - this.widths[i] + this.labelWidth : left + this.labelWidth;
               this.drawText(canvas, this.values[i], valueX, top, tint ? color : this.textColor.get());
               if (this.vertical.get()) {
                  top += this.rowHeight;
               } else {
                  left += this.widths[i] + 6;
               }
            }
         }

         top = this.axisRows * this.rowHeight;
         if (this.facing.get() != CoordinatesHud.Facing.OFF) {
            if (!this.direction.isEmpty()) {
               this.drawText(canvas, this.direction, 0.0F, top, this.facingColor.get());
            }

            if (!this.signs.isEmpty()) {
               int x = this.direction.isEmpty() ? 0 : canvas.textWidth(this.direction) + 5;
               this.drawText(canvas, this.signs, x, top, this.direction.isEmpty() ? this.facingColor.get() : this.textColor.get());
            }

            top += this.rowHeight;
         }

         if (this.chunks.get() == CoordinatesHud.ChunkInfo.INDEX || this.chunks.get() == CoordinatesHud.ChunkInfo.BOTH) {
            this.drawText(canvas, "Chunk", 0.0F, top, this.accentColor.get());
            this.drawText(canvas, this.chunkText, canvas.textWidth("Chunk") + 4, top, this.textColor.get());
            top += this.rowHeight;
         }

         if (this.chunks.get() == CoordinatesHud.ChunkInfo.LOCAL || this.chunks.get() == CoordinatesHud.ChunkInfo.BOTH) {
            this.drawText(canvas, "Local", 0.0F, top, this.accentColor.get());
            this.drawText(canvas, this.localText, canvas.textWidth("Local") + 4, top, this.textColor.get());
            top += this.rowHeight;
         }

         if (this.otherName != null) {
            this.drawText(canvas, this.otherName, 0.0F, top, this.accentColor.get());
            this.drawText(canvas, this.otherText, canvas.textWidth(this.otherName) + 4, top, this.textColor.get());
            top += this.rowHeight;
         }

         if (this.biomeName != null) {
            this.drawText(
               canvas, this.biomeName, 0.0F, top, this.climate.get() ? Navigation.climateColor(isEditorPreview() ? null : this.biome) : this.biomeColor.get()
            );
         }
      }
   }

   private static enum ChunkInfo {
      OFF("Off"),
      INDEX("Chunk X/Z"),
      LOCAL("Block in chunk"),
      BOTH("Both");

      final String label;

      private ChunkInfo(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Facing {
      OFF("Off"),
      CARDINAL("Compass"),
      AXES("Axis signs"),
      BOTH("Compass and signs");

      final String label;

      private Facing(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Precision {
      BLOCK("Block", 0, 1),
      TENTH("0.1 block", 1, 10),
      HUNDREDTH("0.01 block", 2, 100),
      THOUSANDTH("0.001 block", 3, 1000);

      final String label;
      final int places;
      final int multiplier;

      private Precision(String label, int places, int multiplier) {
         this.label = label;
         this.places = places;
         this.multiplier = multiplier;
      }

      long measure(double position) {
         return this.places == 0 ? (long)Math.floor(position) : Math.round(position * this.multiplier);
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
