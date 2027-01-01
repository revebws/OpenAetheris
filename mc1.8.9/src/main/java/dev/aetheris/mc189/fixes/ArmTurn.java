package dev.aetheris.mc189.fixes;

import net.minecraft.unmapped.C_57778754;

public final class ArmTurn {
   private ArmTurn() {
   }

   public static void turned(C_57778754 player, float yawBefore, float pitchBefore) {
      float yaw = player.f_80130373 - yawBefore;
      float pitch = player.f_03549461 - pitchBefore;
      player.f_67908378 += yaw;
      player.f_11999391 += yaw;
      player.f_96860657 += pitch;
      player.f_67640190 += pitch;
   }

   public static void start(C_57778754 player) {
      player.f_67908378 = player.f_11999391 = player.f_80130373;
      player.f_96860657 = player.f_67640190 = player.f_03549461;
   }
}
