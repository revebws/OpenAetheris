package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.SliderSetting;

public final class ViewBobbingModule extends Module {
   public final SliderSetting camera = this.add(new SliderSetting("camera", "Camera", 0.0, 0.0, 100.0, 5.0).suffix("%"))
      .describe("How far the view moves while you walk. 0% keeps the world still, 100% is vanilla's.");
   public final SliderSetting hand = this.add(new SliderSetting("hand", "Hand", 100.0, 0.0, 100.0, 5.0).suffix("%"))
      .describe("How far your hand and the item in it move while you walk.");
   public final SliderSetting sideways = this.add(new SliderSetting("sideways", "Sideways", 100.0, 0.0, 100.0, 5.0).suffix("%"))
      .describe("The part of both that goes left and right.");
   public final SliderSetting sway = this.add(new SliderSetting("sway", "Hand sway", 100.0, 0.0, 100.0, 5.0).suffix("%"))
      .describe("How far the hand lags behind when you turn. 0% keeps it in its place.");

   public ViewBobbingModule() {
      super(
         "viewbobbing",
         "View Bobbing",
         "Keep the view still while the hand still moves, or the other way round. Needs View Bobbing in the video settings.",
         Category.VISUAL,
         false
      );
   }

   public float camera() {
      return this.part(this.camera);
   }

   public float hand() {
      return this.part(this.hand);
   }

   public float sideways() {
      return this.part(this.sideways);
   }

   public float sway() {
      return this.part(this.sway);
   }

   private float part(SliderSetting setting) {
      return this.isEnabled() ? setting.getFloat() / 100.0F : 1.0F;
   }
}
