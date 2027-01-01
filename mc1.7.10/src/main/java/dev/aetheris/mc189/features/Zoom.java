package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.input.ModuleKeys;
import net.minecraft.client.Minecraft;

public final class Zoom extends Module {
   private static final float MIN = 1.5F;
   private static final float MAX = 50.0F;
   public final KeySetting key = this.add(new KeySetting("key", "Zoom key", 46)).describe("Works while no menu is open.");
   public final BooleanSetting toggle = this.add(new BooleanSetting("toggle", "Press to toggle", false))
      .describe("One press zooms in, the next one zooms out. Off: hold the key.");
   public final SliderSetting factor = this.add(new SliderSetting("factor", "Zoom", 4.0, 2.0, 10.0, 0.5).suffix("x")).describe("How far the key zooms in.");
   public final BooleanSetting scroll = this.add(new BooleanSetting("scroll", "Scroll to adjust", true))
      .describe("While zoomed, the scroll wheel zooms further in or out instead of changing the hotbar slot.");
   public final BooleanSetting smooth = this.add(new BooleanSetting("smooth", "Smooth zoom", true)).describe("Eases into and out of the zoom.");
   public final SliderSetting speed = this.add(new SliderSetting("speed", "Zoom speed", 100.0, 25.0, 400.0, 5.0).suffix("%"))
      .describe("How fast the zoom eases in and out. 100% settles in about 0.15 s.")
      .visibleWhen(this.smooth::get);
   public final BooleanSetting hand = this.add(new BooleanSetting("hand", "Show hand", true))
      .describe("Draws your hand and the item you hold while zoomed. Off hides them until you zoom back out.");
   public final BooleanSetting slowMouse = this.add(new BooleanSetting("slowMouse", "Lower sensitivity", true))
      .describe("The mouse turns slower in proportion to the zoom, so aiming feels the same.");
   public final BooleanSetting steady = this.add(new BooleanSetting("steady", "Steady view", true))
      .describe("The view bobs less the further you zoom in, so that it does not shake more than without the zoom.");
   public final BooleanSetting cinematic = this.add(new BooleanSetting("cinematic", "Smooth camera", false))
      .describe("Vanilla's smooth camera (F8) while zoomed.");
   private boolean held;
   private boolean pressed;
   private float wanted = 1.0F;
   private float shown = 1.0F;
   private long lastNanos;
   private final BorrowedSwitch smoothCamera = new BorrowedSwitch();

   public Zoom() {
      super("zoom", "Zoom", "Zoom in with a key. Scroll to adjust.", Category.VISUAL, true);
   }

   public void frame(Minecraft mc) {
      boolean ready = this.isEnabled() && mc.f_70816363 == null && mc.f_26407825 != null;
      boolean pressedNow = ready && ModuleKeys.down(this.key.get());
      boolean down = ready && (!this.toggle.get() ? pressedNow : this.held != (pressedNow && !this.pressed));
      this.pressed = pressedNow;
      if (down && !this.held) {
         this.wanted = this.factor.getFloat();
      }

      this.held = down;
      float target = this.held ? this.wanted : 1.0F;
      long now = System.nanoTime();
      float dt = this.lastNanos == 0L ? 0.0F : Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
      this.lastNanos = now;
      if (!this.smooth.get()) {
         this.shown = target;
      } else {
         double rate = 14.0 * this.speed.get() / 100.0;
         this.shown = this.shown + (target - this.shown) * (float)(1.0 - Math.exp(-dt * rate));
         if (Math.abs(target - this.shown) < 0.002F) {
            this.shown = target;
         }
      }

      mc.f_58088711.f_49392766 = this.smoothCamera.next(this.held && this.cinematic.get(), mc.f_58088711.f_49392766);
   }

   public float level() {
      return this.shown;
   }

   public boolean hideHand() {
      return this.isEnabled() && !this.hand.get() && this.shown > 1.01F;
   }

   public float bobbing() {
      return this.steady.get() && this.shown > 1.0F ? 1.0F / this.shown : 1.0F;
   }

   public float mouseScale() {
      return this.slowMouse.get() && this.shown > 1.0F ? 1.0F / this.shown : 1.0F;
   }

   public boolean takesWheel() {
      return this.held && this.scroll.get();
   }

   public boolean scrolled(int direction) {
      if (this.takesWheel() && direction != 0) {
         this.wanted = Math.max(1.5F, Math.min(50.0F, direction > 0 ? this.wanted * 1.25F : this.wanted / 1.25F));
         return true;
      } else {
         return false;
      }
   }
}
