package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.render.blur.BlurQuality;
import dev.aetheris.render.blur.BlurStyle;
import dev.aetheris.render.blur.MotionLook;

public final class MotionBlur extends Module {
   public final EnumSetting<BlurStyle> style = this.add(new EnumSetting<>("style", "Style", BlurStyle.CAMERA)).describe(this::styleText);
   public final SliderSetting length = this.add(new SliderSetting("length", "Length", 16.0, 2.0, 100.0, 1.0)).suffix(" ms").describe(this::lengthText);
   public final SliderSetting amount = this.add(new SliderSetting("amount", "Amount", 100.0, 10.0, 100.0, 5.0))
      .suffix("%")
      .describe("How much of the blur shows over the sharp picture.");
   public final SliderSetting turning = this.add(new SliderSetting("turning", "Turning", 100.0, 0.0, 200.0, 5.0))
      .suffix("%")
      .visibleWhen(this::camera)
      .describe("Blur while you turn the camera.");
   public final SliderSetting moving = this.add(new SliderSetting("moving", "Moving", 100.0, 0.0, 200.0, 5.0))
      .suffix("%")
      .visibleWhen(this::camera)
      .describe("Blur while you walk, fall or ride.");
   public final SliderSetting longest = this.add(new SliderSetting("longest", "Longest blur", 25.0, 5.0, 50.0, 1.0))
      .suffix("%")
      .visibleWhen(this::camera)
      .describe("The most a fast turn can smear, in parts of the screen height.");
   public final SliderSetting centre = this.add(new SliderSetting("centre", "Sharp centre", 0.0, 0.0, 50.0, 1.0))
      .suffix("%")
      .valueText(v -> v == 0.0 ? "Off" : (int)v + "%")
      .describe("Keeps the middle of the screen sharp. The radius in parts of the screen height.");
   public final SliderSetting centreEdge = this.add(new SliderSetting("centreEdge", "Centre softness", 10.0, 0.0, 50.0, 1.0))
      .suffix("%")
      .visibleWhen(() -> this.centre.get() > 0.0)
      .describe("How wide the change from sharp to blurred is.");
   public final EnumSetting<BlurQuality> quality = this.add(new EnumSetting<>("quality", "Quality", BlurQuality.AUTO))
      .describe("Higher quality makes long smears finer and takes more GPU time.");
   public final BooleanSetting sharpHand = this.add(new BooleanSetting("sharpHand", "Keep hand sharp", true))
      .visibleWhen(() -> !this.camera())
      .describe("Leaves your hand and what it holds out of the blur.");

   public MotionBlur() {
      super("motionblur", "Motion Blur", "Smears what moves on the screen. The HUD and menus stay sharp.", Category.VISUAL, false);
   }

   private boolean camera() {
      return this.style.get() == BlurStyle.CAMERA;
   }

   private String styleText() {
      if (Shaders.blursMotion() != null) {
         return "Paused: the shader pack blurs motion itself.";
      } else {
         switch ((BlurStyle)this.style.get()) {
            case FRAME_BLEND:
               return "The average of the last frames. Everything that moves blurs, other players too, which needs a high frame rate. The picture lies about half the length behind.";
            case TRAIL:
               return "Older frames fade out. Everything that moves leaves a trail, other players too, which needs a high frame rate. The picture lies about the length behind.";
            default:
               return "Blurs your own turning and moving, at any frame rate and without delay. Moving players stay sharp.";
         }
      }
   }

   private String lengthText() {
      return this.style.get() == BlurStyle.TRAIL ? "How long the trail takes to fade." : "How much time one picture shows. Longer smears more.";
   }

   public MotionLook look() {
      return new MotionLook(
         this.style.get(),
         this.length.getInt() * 1000000L,
         this.amount.getFloat() / 100.0F,
         this.turning.get() / 100.0,
         this.moving.get() / 100.0,
         this.longest.getFloat(),
         this.centre.getFloat(),
         this.centreEdge.getFloat(),
         this.quality.get(),
         this.sharpHand.get()
      );
   }
}
