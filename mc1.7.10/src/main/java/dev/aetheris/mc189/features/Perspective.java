package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.mc189.input.ModuleKeys;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;

public final class Perspective extends Module {
   private static final int FIRST = 0;
   private static final int BEHIND = 1;
   private static final int FRONT = 2;
   public final BooleanSetting skipFront = this.add(new BooleanSetting("skipFront", "Skip the front view", true))
      .describe("The perspective key switches between first person and from behind only.");
   public final KeySetting key = this.add(new KeySetting("key", "Look from behind key", 0))
      .describe("Shows you from behind while you hold it, then returns to the view you had.");
   private boolean held;
   private int before;

   public Perspective() {
      super("perspective", "Perspective", "Skip the front view, or hold a key to look from behind.", Category.VISUAL, false);
   }

   public void tick(Minecraft mc) {
      if (this.isEnabled() || this.held) {
         if (mc.f_28396371 != null && !Replay.active()) {
            this.update(mc, this.isEnabled() && mc.f_70816363 == null && ModuleKeys.down(this.key.get()));
         } else {
            if (this.held && !Replay.active()) {
               mc.f_58088711.f_33865429 = this.before;
            }

            this.held = false;
         }
      }
   }

   public void update(Minecraft mc, boolean down) {
      int view = mc.f_58088711.f_33865429;
      if (down) {
         if (!this.held) {
            this.held = true;
            this.before = view;
         }

         if (view != 1) {
            show(mc, 1);
         }
      } else if (this.held) {
         this.held = false;
         show(mc, this.before == 2 && this.isEnabled() && this.skipFront.get() ? 0 : this.before);
      } else if (view == 2 && this.skipFront.get()) {
         show(mc, 0);
      }
   }

   static void show(Minecraft mc, int view) {
      if (view != mc.f_58088711.f_33865429) {
         mc.f_58088711.f_33865429 = view;
         if (view == 0) {
            mc.f_19113424.loadEntityShader(mc.getRenderViewEntity());
         } else if (view == 1) {
            mc.f_19113424.loadEntityShader(null);
         }

         mc.f_48619021.setDisplayListEntitiesDirty();
      }
   }
}
