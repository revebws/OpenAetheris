package dev.aetheris.mc189.features;

import dev.aetheris.core.VideoSettings;
import java.util.UUID;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_82850287;
import net.minecraft.unmapped.C_85460302;
import net.minecraft.unmapped.C_87137557;
import net.minecraft.unmapped.C_97448347;

public final class FovEffects {
   private static final UUID SPRINTING = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");

   private FovEffects() {
   }

   public static boolean changed(VideoSettings v) {
      return v.fovSprint.getInt() != 100 || v.fovSpeed.getInt() != 100 || v.fovBow.getInt() != 100 || v.fovFlying.getInt() != 100;
   }

   public static float modifier(C_23527099 player, VideoSettings v) {
      C_87137557 speed = player.m_62786131(C_82850287.f_78205111);
      C_85460302 sprint = speed.m_26590826(SPRINTING);
      float drawn = 0.0F;
      if (player.m_14571956() && player.m_60923905().m_23235460() == C_97448347.f_09748618) {
         drawn = Math.min(1.0F, player.m_42839784() / 20.0F);
      }

      return modifier(
         player.f_77844715.f_86452611,
         sprint == null ? 1.0 : 1.0 + sprint.m_08005645(),
         speed.m_00130811(),
         player.f_77844715.m_91400950(),
         drawn,
         v.fovFlying.getFloat() / 100.0F,
         v.fovSprint.getFloat() / 100.0F,
         v.fovSpeed.getFloat() / 100.0F,
         v.fovBow.getFloat() / 100.0F
      );
   }

   static float modifier(
      boolean flying, double sprint, double speed, float walkSpeed, float drawn, float flyingShare, float sprintShare, float speedShare, float bowShare
   ) {
      double effects = speed / walkSpeed / sprint;
      double f = (flying ? 1.0 + 0.1 * flyingShare : 1.0) * ((1.0 + (sprint - 1.0) * sprintShare) * (1.0 + (effects - 1.0) * speedShare) + 1.0) / 2.0;
      if (walkSpeed == 0.0F || Double.isNaN(f) || Double.isInfinite(f)) {
         f = 1.0;
      }

      return (float)(f * (1.0 - drawn * drawn * 0.15 * bowShare));
   }
}
