package dev.aetheris.mc189.input;

import dev.aetheris.mc189.mixin.KeyBindingAccessor;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.module.ToggleSneakModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_57778754;

public final class SneakToggle {
   private static boolean active;
   private static boolean holding;
   private static C_57778754 player;

   private SneakToggle() {
   }

   public static void update(Minecraft mc, ToggleSneakModule module) {
      C_23708450 sneak = mc.f_58088711.f_89071996;
      module.setRecorded(Replay.active() ? Replay.keyDown(2048) : null);
      if (!module.isEnabled()) {
         if (active) {
            active = false;
            player = null;
            release(sneak, mc.f_70816363 == null && ModuleKeys.down(sneak.m_31350030()));
         }
      } else {
         while (sneak.m_37810647()) {
            if (active) {
               module.flip();
            }
         }

         active = true;
         C_57778754 now = mc.f_28396371;
         if (mc.f_70816363 != null || now == null || now != player || now.m_09697920() <= 0.0F) {
            module.setToggled(false);
         }

         player = now;
         if (module.isHeld()) {
            holding = true;
            ((KeyBindingAccessor)sneak).aetheris$setPressed(true);
         } else {
            release(sneak, false);
         }
      }
   }

   private static void release(C_23708450 sneak, boolean pressed) {
      if (holding) {
         holding = false;
         ((KeyBindingAccessor)sneak).aetheris$setPressed(pressed);
      }
   }

   public static boolean isHolding() {
      return holding;
   }
}
