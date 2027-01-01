package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.mc189.input.ModuleKeys;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;

public final class FreeLook extends Module {
   private static final int BEHIND = 1;
   private static final int FRONT = 2;
   public final KeySetting key = this.add(new KeySetting("key", "Free look key", 56))
      .describe("Hold it and move the mouse to look around yourself. You keep facing the way you did.");
   public final BooleanSetting toggle = this.add(new BooleanSetting("toggle", "Press to toggle", false))
      .describe("One press starts it, the next one ends it. Off: hold the key.");
   public final BooleanSetting invert = this.add(new BooleanSetting("invert", "Invert up and down", false))
      .describe("Turns the up and down direction of the mouse around while you look.");
   private boolean active;
   private boolean pressed;
   private int before;
   private float yaw;
   private float pitch;
   private C_42232651 turned;
   private float bodyYaw;
   private float bodyPitch;
   private float bodyPrevYaw;
   private float bodyPrevPitch;

   public FreeLook() {
      super(
         "freelook",
         "Free Look",
         "Hold a key to look around without turning. Does nothing on Hypixel, which does not allow it. Ask first on other servers.",
         Category.VISUAL,
         false
      );
   }

   public void frame(Minecraft mc) {
      this.end();
      if (this.isEnabled() || this.active) {
         boolean down = this.isEnabled() && mc.f_70816363 == null && ModuleKeys.down(this.key.get());
         boolean press = down && !this.pressed;
         this.pressed = down;
         this.update(mc, this.toggle.get() ? this.active != press && this.isEnabled() : down && (this.active || press));
      }
   }

   public void update(Minecraft mc, boolean wanted) {
      if (this.active) {
         if (!usable(mc)) {
            this.active = false;
            if (mc.f_28396371 != null && !Replay.active()) {
               Perspective.show(mc, this.before);
            }
         } else if (mc.f_58088711.f_33865429 != 1) {
            this.active = false;
         } else if (!wanted) {
            this.active = false;
            Perspective.show(mc, this.before);
         }
      } else if (wanted && usable(mc)) {
         if (Servers.onHypixel(mc)) {
            mc.f_28235293.m_62518566("Free Look is not allowed on Hypixel", false);
         } else {
            C_42232651 camera = mc.getRenderViewEntity();
            this.before = mc.f_58088711.f_33865429;
            this.yaw = this.before == 2 ? camera.f_80130373 + 180.0F : camera.f_80130373;
            this.pitch = this.before == 2 ? -camera.f_03549461 : camera.f_03549461;
            this.active = true;
            Perspective.show(mc, 1);
         }
      }
   }

   private static boolean usable(Minecraft mc) {
      return mc.f_28396371 != null && mc.getRenderViewEntity() == mc.f_28396371 && !mc.f_28396371.m_18110524() && !Replay.active();
   }

   public boolean turn(float byYaw, float byPitch) {
      if (!this.active) {
         return false;
      } else {
         this.yaw += byYaw * 0.15F;
         this.pitch = Math.max(-90.0F, Math.min(90.0F, this.pitch + (this.invert.get() ? byPitch : -byPitch) * 0.15F));
         return true;
      }
   }

   public boolean active() {
      return this.active;
   }

   public float yaw() {
      return this.yaw;
   }

   public float pitch() {
      return this.pitch;
   }

   public void begin() {
      this.end();
      if (this.active) {
         C_42232651 e = Minecraft.m_20213497().getRenderViewEntity();
         if (e != null) {
            this.turned = e;
            this.bodyYaw = e.f_80130373;
            this.bodyPitch = e.f_03549461;
            this.bodyPrevYaw = e.f_74900774;
            this.bodyPrevPitch = e.f_45219594;
            e.f_80130373 = e.f_74900774 = this.yaw;
            e.f_03549461 = e.f_45219594 = this.pitch;
         }
      }
   }

   public void end() {
      C_42232651 e = this.turned;
      if (e != null) {
         this.turned = null;
         e.f_80130373 = this.bodyYaw;
         e.f_03549461 = this.bodyPitch;
         e.f_74900774 = this.bodyPrevYaw;
         e.f_45219594 = this.bodyPrevPitch;
      }
   }
}
