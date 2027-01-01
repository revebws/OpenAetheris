package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.AetherisClient;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_62693445;
import net.minecraft.unmapped.C_62864401;

final class ExitSaveChecks {
   private static final int BLOCKS = Integer.getInteger("aetheris.uitest.exitsave.blocks", 20);
   private static final boolean CLOSE = Boolean.getBoolean("aetheris.uitest.exitsave.close");
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private int placed;

   ExitSaveChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(this::place);
   }

   private void place() {
      if (this.placed == BLOCKS) {
         if (!CLOSE) {
            this.t.tickAction = () -> {
               throw new AssertionError("exitsave: a crash on purpose");
            };
            this.t.steps.add(() -> this.t.waitTicks(40));
            this.t.steps.add(() -> this.t.check("the game ended in a crash", false, "it goes on"));
            return;
         }

         AetherisClient.LOGGER.info("[uitest] exitsave: close process {}", ProcessHandle.current().pid());
      } else if (this.placed > BLOCKS + 40) {
         this.t.check("the window was closed", false, "the game goes on");
         return;
      }

      int n = this.placed++;
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(
         () -> {
            C_49202226 player = server.m_49852985().m_90939046().get(0);
            int spot = n * 37 % 256;
            C_32594356 at = new C_32594356(player.f_78826675, Math.min(player.f_31030949 + 4.0, 250.0), player.f_97691941)
               .m_78204897(spot % 16 * 8 - 60, n / 256, spot / 16 * 8 - 60);
            player.f_94306729.m_19433688(at, C_53524147.f_06064716.m_52891069().m_58033855(C_62693445.f_00409206, C_62864401.m_90899679(n % 16)));
            AetherisClient.LOGGER.info("[uitest] exitsave: wool {} at {} {} {}", n % 16, at.m_32364273(), at.m_62825721(), at.m_23514936());
         }
      );
      this.t.waitTicks(10);
      this.t.steps.add(this::place);
   }
}
