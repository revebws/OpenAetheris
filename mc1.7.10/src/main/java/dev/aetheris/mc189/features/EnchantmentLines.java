package dev.aetheris.mc189.features;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.module.EnchantmentTexts;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class EnchantmentLines {
   private static final long KEPT_NANOS = 1000000000L;
   private static Map<C_24720596, String> texts;
   private C_88708284 stack;
   private C_79370641 list;
   private long made;
   private Map<String, List<String>> below = Map.of();

   static String text(C_24720596 enchantment) {
      if (texts == null) {
         Map<C_24720596, String> all = new IdentityHashMap<>();
         EnchantmentTexts.all().forEach((id, text) -> {
            C_24720596 e = Game.enchantment(id);
            if (e != null) {
               all.put(e, text);
            }
         });
         texts = all;
      }

      return texts.get(enchantment);
   }

   static boolean book(C_88708284 stack) {
      return stack.m_23235460() == C_97448347.f_26943714;
   }

   void add(C_88708284 stack, List<String> lines, ToIntFunction<String> measure, long now) {
      if (stack.m_85981349()) {
         C_79370641 list = book(stack) ? C_97448347.f_26943714.m_06834973(stack) : stack.m_89329324();
         if (list != null && list.m_89439680() != 0) {
            if (stack != this.stack || list != this.list || now - this.made > 1000000000L) {
               this.stack = stack;
               this.list = list;
               this.made = now;
               this.below = below(list, measure);
            }

            for (int i = 1; i < lines.size(); i++) {
               List<String> texts = this.below.get(lines.get(i));
               if (texts != null) {
                  lines.addAll(i + 1, texts);
                  i += texts.size();
               }
            }
         }
      }
   }

   private static Map<String, List<String>> below(C_79370641 list, ToIntFunction<String> measure) {
      Map<String, List<String>> below = new HashMap<>();

      for (int i = 0; i < list.m_89439680(); i++) {
         C_74087615 tag = list.m_41419071(i);
         C_24720596 e = Game.enchantment(tag.m_03599456("id"));
         String text = e == null ? null : text(e);
         if (text != null) {
            List<String> lines = new ArrayList<>();

            for (String part : EnchantmentTexts.wrap(text, 190, measure)) {
               lines.add(C_49122968.f_66329312 + " " + part);
            }

            below.put(e.m_81087779(tag.m_03599456("lvl")), lines);
         }
      }

      return below;
   }

   void forget() {
      this.stack = null;
      this.list = null;
      this.below = Map.of();
   }
}
