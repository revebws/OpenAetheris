package dev.aetheris.mc189.input;

import dev.aetheris.mc189.mixin.KeyBindingAccessor;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.module.ToggleSprintModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class SprintToggle {
   private static C_23708450 holding;

   private SprintToggle() {
   }

   public static void onTickEnd(Minecraft mc, ToggleSprintModule module) {
      C_23708450 sprint = mc.f_58088711.f_50204069;
      boolean enabled = module.isEnabled();
      module.setRecorded(Replay.active() ? Replay.keyDown(1024) : null);
      module.setSneaking(
         Replay.active() ? Replay.keyDown(256) && !Replay.keyDown(2048) : mc.f_28396371 != null && mc.f_28396371.m_40164672() && !SneakToggle.isHolding()
      );
      module.setFlying(Replay.active() ? Replay.keyDown(4096) : mc.f_28396371 != null && mc.f_28396371.f_77844715.f_86452611);

      while (sprint.m_37810647()) {
         if (enabled) {
            module.toggleSprint();
         }
      }

      C_23708450 want = module.isSprintHeld() ? sprint : null;
      if (holding != null && holding != want) {
         ((KeyBindingAccessor)holding).aetheris$setPressed(physicallyDown(holding.m_31350030()));
      }

      holding = want;
   }

   public static void beforeLocalPlayerUpdate() {
      C_23708450 k = holding;
      if (k != null) {
         ((KeyBindingAccessor)k).aetheris$setPressed(true);
      }
   }

   public static boolean isHolding() {
      return holding != null;
   }

   private static boolean physicallyDown(int code) {
      if (code < 0) {
         int button = code + 100;
         return Mouse.isCreated() && button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
      } else {
         return code > 0 && code < 256 && Keyboard.isCreated() && Keyboard.isKeyDown(code);
      }
   }
}
