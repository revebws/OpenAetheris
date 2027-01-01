package dev.aetheris.mc189.fixes;

import dev.aetheris.mc189.account.SkinTextures;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;

public final class SkinsInUse {
   private SkinsInUse() {
   }

   public static int onTickEnd(Minecraft mc) {
      return mc.m_65924382() == null ? 0 : OldSkins.GAME.tick(mc.m_65924382(), used -> all(mc, used));
   }

   private static void all(Minecraft mc, Consumer<C_22168528> used) {
      if (mc.f_26407825 != null) {
         for (Object player : mc.f_26407825.f_51003174) {
            if (player instanceof C_23527099 p) {
               used.accept(p.m_68930603());
               used.accept(p.m_73214921());
            }
         }
      }

      SkinTextures.inUse(used);
   }
}
