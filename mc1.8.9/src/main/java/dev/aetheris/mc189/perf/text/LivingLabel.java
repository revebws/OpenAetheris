package dev.aetheris.mc189.perf.text;

import dev.aetheris.mc189.perf.Opt;
import java.util.Objects;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_72624737;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97595263;

public final class LivingLabel extends C_69136080 {
   private static final boolean ON = Opt.enabled("livinglabel");
   private static final boolean AB = Boolean.getBoolean("aetheris.labelAB");
   private static final boolean VERIFY = Boolean.getBoolean("aetheris.verifyLabels");
   private static int row;
   private static long hits;
   private static long misses;
   private static long mismatches;
   private final String name;
   private final String prefix;
   private final String suffix;
   private final String formatted;

   private LivingLabel(String name, String prefix, String suffix, C_95231345 original) {
      super(original.m_88189027());
      this.name = name;
      this.prefix = prefix;
      this.suffix = suffix;
      this.formatted = original.m_42269114();
   }

   public static boolean enabled() {
      return ON && (!AB || row >= 5 && row < 15);
   }

   public static long hits() {
      return hits;
   }

   public static long misses() {
      return misses;
   }

   public static long mismatches() {
      return mismatches;
   }

   public static void nextRow() {
      row = (row + 1) % 20;
   }

   public static C_95231345 resolve(C_74425583 entity) {
      if (enabled()) {
         if (entity.getClass() == C_54810664.class) {
            return player((C_54810664)entity);
         }

         if (entity.getClass() == C_32974152.class && entity.m_48744697()) {
            return stand((C_32974152)entity);
         }
      }

      return entity.m_33641726();
   }

   private static C_95231345 player(C_54810664 player) {
      String prefix = null;
      String suffix = null;
      C_72624737 team = player.m_00786958();
      if (team != null) {
         if (team.getClass() != C_97595263.class) {
            return player.m_33641726();
         }

         C_97595263 score = (C_97595263)team;
         prefix = score.m_92719207();
         suffix = score.m_59892403();
      }

      String name = player.m_98997855();
      LivingLabel cached = ((LivingLabel.Owner)player).aetheris$label();
      return cached == null || !cached.is(name, prefix, suffix) || VERIFY && !cached.current(player) ? make(player, name, prefix, suffix) : cached;
   }

   private static C_95231345 stand(C_32974152 stand) {
      String name = stand.m_98997855();
      LivingLabel cached = ((LivingLabel.Owner)stand).aetheris$label();
      return cached == null || !cached.is(name, null, null) || VERIFY && !cached.current(stand) ? make(stand, name, null, null) : cached;
   }

   private boolean is(String name, String prefix, String suffix) {
      if (Objects.equals(this.name, name) && Objects.equals(this.prefix, prefix) && Objects.equals(this.suffix, suffix)) {
         hits++;
         return true;
      } else {
         return false;
      }
   }

   private boolean current(C_74425583 entity) {
      if (this.formatted.equals(entity.m_33641726().m_42269114())) {
         return true;
      } else {
         mismatches++;
         return false;
      }
   }

   private static LivingLabel make(C_74425583 entity, String name, String prefix, String suffix) {
      misses++;
      LivingLabel label = new LivingLabel(name, prefix, suffix, entity.m_33641726());
      ((LivingLabel.Owner)entity).aetheris$label(label);
      return label;
   }

   public static String text(C_95231345 component) {
      return component instanceof LivingLabel label ? label.formatted : component.m_42269114();
   }

   public interface Owner {
      LivingLabel aetheris$label();

      void aetheris$label(LivingLabel var1);
   }
}
