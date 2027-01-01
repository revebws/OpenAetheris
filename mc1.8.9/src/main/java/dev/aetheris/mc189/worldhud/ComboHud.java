package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplayClock;
import net.minecraft.client.Minecraft;

public final class ComboHud extends ReadoutHud {
   private static ComboHud instance;
   private final SliderSetting timeout = this.add(new SliderSetting("timeout", "Reset after", 2.0, 1.0, 5.0, 0.5).suffix(" s"))
      .describe("The combo ends when no hit lands for this long.");
   private final BooleanSetting showLabel = this.addLabel(true);
   private final BooleanSetting hideZero = this.add(new BooleanSetting("hideZero", "Hide without a combo", false));
   private long hitMs;
   private int combo;
   private int shownCombo = -1;
   private boolean shownLabel;

   ComboHud() {
      super("combo", "Combo Counter", "Count the hits you land in a row.", Anchor.TOP_LEFT, 0.13F, -874918);
      instance = this;
   }

   public static boolean wanted() {
      ComboHud c = instance;
      return c != null && c.isEnabled();
   }

   public static void landed(long now) {
      ComboHud c = instance;
      if (c != null && c.isEnabled()) {
         c.combo = c.over(now) ? 1 : c.combo + 1;
         c.hitMs = now;
      }
   }

   private boolean over(long now) {
      return now < this.hitMs || now - this.hitMs > (long)(this.timeout.getFloat() * 1000.0F);
   }

   public static void taken() {
      ComboHud c = instance;
      if (c != null) {
         c.combo = 0;
      }
   }

   @Override
   protected void sample(Minecraft mc) {
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         if (this.over(ReplayClock.millis())) {
            this.combo = 0;
         }

         this.setAvailable((!this.hideZero.get() || this.combo > 0) && !Replay.attacksUnknown());
      } else {
         this.combo = 0;
         this.setAvailable(false);
      }
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.combo = 0;
   }

   @Override
   protected void refreshText() {
      int value = !this.hasData() && isEditorPreview() ? 4 : this.combo;
      boolean label = this.showLabel.get();
      if (value != this.shownCombo || label != this.shownLabel) {
         this.shownCombo = value;
         this.shownLabel = label;
         this.setText(label ? "Combo" : "", Integer.toString(value), "");
      }
   }
}
