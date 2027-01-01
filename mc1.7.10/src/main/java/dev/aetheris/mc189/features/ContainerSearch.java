package dev.aetheris.mc189.features;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.module.ContainerSearchModule;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_76536438;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_97448347;

public final class ContainerSearch extends ContainerSearchModule {
   private static final int HIDE_ENCHANTMENTS = 1;
   private static final int HIDE_OTHERS = 32;

   public ContainerSearch() {
      super("chests");
   }

   public boolean searches(C_85740840 screen) {
      return this.isEnabled() && !Replay.active() && (screen instanceof C_80147496 || screen instanceof C_85589673);
   }

   public static String text(C_88708284 stack) {
      if (stack.m_23235460() == null) {
         return "";
      } else {
         StringBuilder text = new StringBuilder();
         line(text, stack.m_33380262());
         line(text, stack.m_23235460().m_73730785(stack));
         C_74087615 tag = stack.m_26390291();
         int hidden = tag == null ? 0 : tag.m_35587574("HideFlags");
         if ((hidden & (stack.m_23235460() == C_97448347.f_26943714 ? 32 : 1)) == 0) {
            for (Entry<Integer, Integer> e : (Iterable<Entry<Integer, Integer>>)C_47465897.m_52619287(stack).entrySet()) {
               C_24720596 enchantment = Game.enchantment(e.getKey());
               if (enchantment != null) {
                  line(text, enchantment.m_81087779(e.getValue()));
                  line(text, Integer.toString(e.getValue()));
               }
            }
         }

         if (stack.m_23235460() instanceof C_92086655 potion && (hidden & 32) == 0) {
            List<C_30281404> effects = potion.m_91904504(stack);
            if (effects != null) {
               for (C_30281404 effect : effects) {
                  line(text, C_76536438.m_79832914(effect.m_09573093()));
               }
            }
         }

         if (tag != null) {
            C_79370641 lore = tag.m_81819352("display").m_95654166("Lore", 8);

            for (int i = 0; i < lore.m_89439680(); i++) {
               line(text, lore.m_13831592(i));
            }
         }

         return text.toString();
      }
   }

   private static void line(StringBuilder text, String part) {
      text.append(part).append('\n');
   }
}
