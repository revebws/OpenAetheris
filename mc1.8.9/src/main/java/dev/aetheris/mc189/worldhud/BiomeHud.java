package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_28105876;

final class BiomeHud extends ReadoutHud {
   private final EnumSetting<BiomeHud.Format> format = this.add(new EnumSetting<>("format", "Extra detail", BiomeHud.Format.NAME))
      .describe("Precipitation shows the biome's typical weather.");
   private final BooleanSetting showLabel = this.addLabel(true);
   private final BooleanSetting climateColor = this.add(new BooleanSetting("climateColor", "Use climate colors", true));
   private final BooleanSetting tintName = this.add(new BooleanSetting("tintName", "Color biome name", false))
      .visibleWhen(() -> this.showLabel.get() || this.format.get() != BiomeHud.Format.NAME);
   private C_28105876 biome;
   private String dimension;
   private BiomeHud.Format shownFormat;
   private C_28105876 shownBiome;
   private String shownDimension;
   private boolean shownLabel;

   BiomeHud() {
      super("biome", "Biome", "Show the loaded biome and optional climate or dimension.", Anchor.MIDDLE_LEFT, 0.595F, -6562650);
      this.accentColor.visibleWhen(() -> !this.climateColor.get());
      this.textColor.visibleWhen(() -> this.showLabel.get() || this.format.get() != BiomeHud.Format.NAME);
   }

   @Override
   protected void sample(Minecraft mc) {
      this.biome = Navigation.visible(mc) ? Navigation.biome(mc) : null;
      this.dimension = this.biome == null ? null : mc.f_26407825.f_00524883.m_72284464();
      this.setAvailable(this.biome != null);
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.biome = null;
      this.dimension = null;
   }

   @Override
   protected void refreshText() {
      BiomeHud.Format display = this.format.get();
      C_28105876 current = isEditorPreview() ? null : this.biome;
      String realm = current == null ? "Overworld" : this.dimension;
      boolean label = this.showLabel.get();
      if (display != this.shownFormat || current != this.shownBiome || !realm.equals(this.shownDimension) || label != this.shownLabel) {
         this.shownFormat = display;
         this.shownBiome = current;
         this.shownDimension = realm;
         this.shownLabel = label;

         String detail = switch (display) {
            case NAME -> "";
            case CLIMATE -> {
               if (current == null) {
                  yield "Temperate";
               } else {
                  switch (current.m_99991915()) {
                     case f_46991995:
                        yield "Cold";
                     case f_05913411:
                        yield "Warm";
                     case f_20219071:
                        yield "Ocean";
                     case f_58529972:
                        yield "Temperate";
                     default:
                        throw new MatchException(null, null);
                  }
               }
            }
            case DIMENSION -> realm;
            case RAIN -> current == null ? "Rain" : (current.m_38014392() ? "Snow" : (current.m_07177229() ? "Rain" : "Dry"));
            case ID -> "#" + (current == null ? 4 : current.f_37435859);
         };
         this.setText(label ? "Biome" : "", current == null ? "Forest" : current.f_53376351, detail);
      }
   }

   private int biomeColor() {
      return this.climateColor.get() ? Navigation.climateColor(this.shownBiome) : this.accentColor.get();
   }

   @Override
   protected int valueColor() {
      return !this.tintName.get() && (this.showLabel.get() || this.format.get() != BiomeHud.Format.NAME) ? this.textColor.get() : this.biomeColor();
   }

   @Override
   protected int labelColor() {
      return this.tintName.get() ? this.textColor.get() : this.biomeColor();
   }

   private static enum Format {
      NAME("Name only"),
      CLIMATE("Climate"),
      DIMENSION("Dimension"),
      RAIN("Precipitation"),
      ID("Biome ID");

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
