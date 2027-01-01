package dev.aetheris.mc189;

import dev.aetheris.module.AnimationsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_24654288.C_25850426;

public final class VisualSwing {
   private static int age = 6;
   private static int playerId;

   private VisualSwing() {
   }

   public static void tick(Minecraft mc) {
      C_57778754 player = mc.f_28396371;
      AnimationsModule options = AnimationsModule.active();
      if (options != null && player != null && mc.f_70816363 == null && mc.f_92501186) {
         if (age < 6) {
            age++;
         }

         if (age >= 6 && options.punch.get() && player.m_14571956() && mc.f_58088711.f_16700522.m_70603120() && (options.punchAir.get() || atBlock(mc))) {
            playerId = player.m_27036738();
            age = 0;
         }
      } else {
         age = 6;
      }
   }

   private static boolean atBlock(Minecraft mc) {
      C_24654288 hit = mc.f_81460813;
      return hit != null && hit.f_92820457 == C_25850426.f_13890456 && !mc.f_26407825.m_64558657(hit.m_76126067());
   }

   public static float progress(C_23527099 player, float actual, float partial) {
      return age != 6 && !(actual > 0.0F) && player.m_27036738() == playerId && AnimationsModule.active() != null ? (age + partial) / 6.0F : actual;
   }
}
