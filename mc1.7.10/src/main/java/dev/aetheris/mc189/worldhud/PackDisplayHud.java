package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.mc189.replay.ReplayPacks;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49122968;

final class PackDisplayHud extends ReadoutHud {
   private final EnumSetting<PackDisplayHud.Packs> packs = this.add(new EnumSetting<>("packs", "Show", PackDisplayHud.Packs.TOP))
      .describe("All packs lists them from the top of the pack screen down.");
   private final BooleanSetting showLabel = this.addLabel(true);
   private final BooleanSetting hideDefault = this.add(new BooleanSetting("hideDefault", "Hide without a pack", false));
   private String names = "";
   private String shownNames;
   private boolean shownLabel;

   PackDisplayHud() {
      super("packdisplay", "Pack Display", "Show the resource pack in use.", Anchor.BOTTOM_LEFT, 0.985F, -4741390);
   }

   @Override
   protected void sample(Minecraft mc) {
      List<String> entries = ReplayPacks.shown();
      if (entries == null) {
         entries = ReplayPacks.names();
      }

      StringBuilder text = new StringBuilder();

      for (int i = entries.size() - 1; i >= 0; i--) {
         if (text.length() > 0) {
            text.append(", ");
         }

         text.append(clean(entries.get(i)));
         if (this.packs.get() == PackDisplayHud.Packs.TOP) {
            break;
         }
      }

      this.names = text.length() == 0 ? "Default" : text.toString();
      this.setAvailable(!this.hideDefault.get() || !entries.isEmpty());
   }

   private static String clean(String file) {
      String name = C_49122968.m_43649046(file);
      if (name.toLowerCase(Locale.ROOT).endsWith(".zip")) {
         name = name.substring(0, name.length() - 4);
      }

      return name.length() > 48 ? name.substring(0, 47) + "..." : name;
   }

   @Override
   protected void refreshText() {
      String shown = !this.hasData() && isEditorPreview() ? "Faithful 32x" : this.names;
      boolean label = this.showLabel.get();
      if (!shown.equals(this.shownNames) || label != this.shownLabel) {
         this.shownNames = shown;
         this.shownLabel = label;
         this.setText(label ? "Pack" : "", shown, "");
      }
   }

   private static enum Packs {
      TOP("Top pack"),
      ALL("All packs");

      final String label;

      private Packs(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
