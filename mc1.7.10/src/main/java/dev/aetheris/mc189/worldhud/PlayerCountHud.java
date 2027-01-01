package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_88014908;

final class PlayerCountHud extends ReadoutHud {
   private static final int TAB_LIMIT = 80;
   private final EnumSetting<PlayerCountHud.Format> format = this.add(new EnumSetting<>("format", "Format", PlayerCountHud.Format.SUFFIX));
   private final EnumSetting<PlayerCountHud.Visibility> visibility = this.add(
      new EnumSetting<>("visibility", "Player list key", PlayerCountHud.Visibility.ALWAYS)
   );
   private final BooleanSetting multiplayerOnly = this.add(new BooleanSetting("multiplayerOnly", "Multiplayer only", true));
   private final BooleanSetting hideSolo = this.add(new BooleanSetting("hideSolo", "Hide when alone", false));
   private final BooleanSetting showMeter = this.add(new BooleanSetting("meter", "Tab occupancy bar", false))
      .describe("Show how many of the 80 visible Tab slots are filled.");
   private int count;
   private int shownCount = -1;
   private PlayerCountHud.Format shownFormat;

   PlayerCountHud() {
      super("playercount", "Player Count", "Count visible Tab entries, up to Minecraft's 80-slot display limit.", Anchor.MIDDLE_LEFT, 0.675F, -3753732);
      this.accentColor.visibleWhen(() -> this.format.get() != PlayerCountHud.Format.NUMBER || this.showMeter.get());
   }

   @Override
   protected void sample(Minecraft mc) {
      boolean held = Replay.active() ? Replay.playerListDown() : mc.f_58088711.f_34423269.m_70603120();

      boolean visible = switch ((PlayerCountHud.Visibility)this.visibility.get()) {
         case ALWAYS -> true;
         case ON_TAB -> held;
         case OFF_TAB -> !held;
      };
      C_88014908 net = !visible || mc.f_26407825 == null || mc.f_28396371 == null || this.multiplayerOnly.get() && Replay.singleplayer(mc.m_10057689())
         ? null
         : mc.f_28396371.f_64157656;
      this.count = net == null ? 0 : Math.min(80, net.getPlayerInfoMap().size());
      this.setAvailable(this.count > 0 && (!this.hideSolo.get() || this.count > 1));
   }

   private int displayed() {
      return isEditorPreview() ? 24 : this.count;
   }

   @Override
   protected void refreshText() {
      PlayerCountHud.Format display = this.format.get();
      int number = this.displayed();
      if (display != this.shownFormat || number != this.shownCount) {
         this.shownFormat = display;
         this.shownCount = number;
         String text = display == PlayerCountHud.Format.SLOTS ? number + " / 80" : Integer.toString(number);
         String suffix = display == PlayerCountHud.Format.SUFFIX ? "on tab" : (display == PlayerCountHud.Format.SLOTS ? "slots" : "");
         this.setText(display == PlayerCountHud.Format.PREFIX ? "Tab:" : "", text, suffix);
      }
   }

   @Override
   protected float meter() {
      return this.showMeter.get() ? this.displayed() / 80.0F : -1.0F;
   }

   private static enum Format {
      PREFIX("Tab: 24"),
      SUFFIX("24 on tab"),
      NUMBER("24"),
      SLOTS("24 / 80 slots");

      final String label;

      private Format(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Visibility {
      ALWAYS("Always"),
      ON_TAB("Only on Tab"),
      OFF_TAB("Hide on Tab");

      final String label;

      private Visibility(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
