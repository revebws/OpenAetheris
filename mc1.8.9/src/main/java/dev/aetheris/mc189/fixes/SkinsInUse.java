package dev.aetheris.mc189.fixes;

import dev.aetheris.mc189.account.SkinTextures;
import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.mixin.fixes.PlayerEntryAccessor;
import dev.aetheris.mc189.mixin.fixes.PlayerSkinsAccessor;
import dev.aetheris.mc189.perf.skin.SkullSkins;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;

public final class SkinsInUse {
   private SkinsInUse() {
   }

   public static int onTickEnd(Minecraft mc) {
      if (mc.m_65924382() == null) {
         return 0;
      } else {
         int freed = OldSkins.GAME.tick(mc.m_65924382(), used -> all(mc, used));
         if (freed > 0 && CaptureFast.ON) {
            CaptureFast.forgetTextures();
         }

         return freed;
      }
   }

   private static void all(Minecraft mc, Consumer<C_22168528> used) {
      C_88014908 net = mc.m_55181026();
      if (net != null) {
         for (C_97147141 entry : net.m_14477822()) {
            of(entry, used);
         }
      }

      if (mc.f_26407825 != null) {
         for (C_40996800 player : mc.f_26407825.f_51003174) {
            if (player instanceof C_23527099) {
               of(((PlayerEntryAccessor)player).aetheris$entry(), used);
            }
         }
      }

      SkullSkins.inUse(used);
      SkinTextures.inUse(used);
   }

   private static void of(C_97147141 entry, Consumer<C_22168528> used) {
      if (entry != null) {
         used.accept(((PlayerSkinsAccessor)entry).aetheris$skin());
         used.accept(((PlayerSkinsAccessor)entry).aetheris$cape());
      }
   }
}
