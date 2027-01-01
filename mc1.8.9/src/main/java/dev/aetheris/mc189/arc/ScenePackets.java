package dev.aetheris.mc189.arc;

import java.util.Set;
import net.minecraft.unmapped.C_01281220;
import net.minecraft.unmapped.C_01827895;
import net.minecraft.unmapped.C_03408293;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_10931475;
import net.minecraft.unmapped.C_11134548;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_17555991;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_20396934;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_23223837;
import net.minecraft.unmapped.C_23459903;
import net.minecraft.unmapped.C_24802826;
import net.minecraft.unmapped.C_26036426;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_28545193;
import net.minecraft.unmapped.C_31847740;
import net.minecraft.unmapped.C_34303511;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_36877109;
import net.minecraft.unmapped.C_37218927;
import net.minecraft.unmapped.C_37565076;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_43177000;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_48105049;
import net.minecraft.unmapped.C_48216712;
import net.minecraft.unmapped.C_49472060;
import net.minecraft.unmapped.C_49919963;
import net.minecraft.unmapped.C_52156807;
import net.minecraft.unmapped.C_53729405;
import net.minecraft.unmapped.C_61522066;
import net.minecraft.unmapped.C_62933986;
import net.minecraft.unmapped.C_64282894;
import net.minecraft.unmapped.C_65195890;
import net.minecraft.unmapped.C_68445866;
import net.minecraft.unmapped.C_70193960;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_75191757;
import net.minecraft.unmapped.C_78726810;
import net.minecraft.unmapped.C_78776045;
import net.minecraft.unmapped.C_81132206;
import net.minecraft.unmapped.C_84972798;
import net.minecraft.unmapped.C_92666871;
import net.minecraft.unmapped.C_96959155;
import net.minecraft.unmapped.C_97598839;
import net.minecraft.unmapped.C_48216712.C_26678328;
import net.minecraft.unmapped.C_48216712.C_47499961;
import net.minecraft.unmapped.C_48216712.C_86577839;
import net.minecraft.unmapped.C_70759607.C_20916865;

public final class ScenePackets {
   private static final Set<Class<?>> OTHERS = Set.of(
      C_48216712.class,
      C_47499961.class,
      C_26678328.class,
      C_86577839.class,
      C_14614014.class,
      C_27971442.class,
      C_53729405.class,
      C_81132206.class,
      C_20396934.class,
      C_47185453.class,
      C_26036426.class,
      C_23459903.class,
      C_34303511.class,
      C_61522066.class,
      C_37218927.class,
      C_48105049.class,
      C_10931475.class,
      C_96959155.class,
      C_28545193.class,
      C_70193960.class,
      C_92666871.class,
      C_36877109.class,
      C_49472060.class,
      C_01281220.class,
      C_01827895.class,
      C_64282894.class,
      C_17555991.class,
      C_75191757.class,
      C_78726810.class,
      C_84972798.class,
      C_37565076.class,
      C_43177000.class,
      C_31847740.class,
      C_65195890.class,
      C_23223837.class,
      C_62933986.class,
      C_52156807.class,
      C_49919963.class,
      C_24802826.class,
      C_68445866.class
   );
   private static final int BELOW_NAME = 2;

   private ScenePackets() {
   }

   public static Runnable wrap(C_03562565<?> packet, Runnable task) {
      return () -> {
         try {
            task.run();
         } finally {
            applied(packet);
         }
      };
   }

   public static void applied(C_03562565<?> p) {
      C_34399650 w = TickScene.waiting();
      if (w != null) {
         if (p instanceof C_61522066 ? w.m_63054104().m_63794212(2) != null : p instanceof C_34303511 || p instanceof C_37218927) {
            SceneTags.scoreboard();
         }

         if (!OTHERS.contains(p.getClass())) {
            if (p instanceof C_10010951) {
               TickScene.mark(((C_10010951)p).m_63481628(w));
            } else if (p instanceof C_42699272) {
               TickScene.mark(w.m_99124674(((C_42699272)p).m_15683224()));
            } else if (p instanceof C_44929569) {
               TickScene.mark(w.m_99124674(((C_44929569)p).m_18157545()));
            } else if (p instanceof C_11134548) {
               TickScene.mark(((C_11134548)p).m_16748207(w));
            } else if (p instanceof C_21829382) {
               TickScene.mark(w.m_99124674(((C_21829382)p).m_17125344()));
            } else if (p instanceof C_70759607) {
               tabList(((C_70759607)p).m_57710028());
            } else if (!(p instanceof C_05062620)
               && !(p instanceof C_97598839)
               && !(p instanceof C_18608044)
               && !(p instanceof C_03408293)
               && !(p instanceof C_78776045)) {
               TickScene.dirtyAll();
            } else {
               SceneLooks.changed();
            }
         }
      }
   }

   private static void tabList(C_20916865 what) {
      if (what != C_20916865.f_34018823 && what != C_20916865.f_10563050) {
         SceneLooks.changed();
      }
   }
}
