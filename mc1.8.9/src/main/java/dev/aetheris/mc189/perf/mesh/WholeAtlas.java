package dev.aetheris.mc189.perf.mesh;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.perf.Opt;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_74688326;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class WholeAtlas {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final boolean ON = Opt.enabled("wholequads");
   private static volatile WholeSprites sprites;
   private static Set<C_74688326> whole;
   private static boolean making;

   private WholeAtlas() {
   }

   public static WholeSprites sprites() {
      return sprites;
   }

   public static void stitching() {
      sprites = null;
      whole = null;
      making = true;
   }

   public static void stitched(Collection<C_74688326> of) {
      if (ON) {
         making = false;
         long t0 = System.nanoTime();
         Set<C_74688326> known = whole;
         whole = null;
         WholeSprites s = WholeSprites.of(of, p -> known == null ? !WholeSprites.whole(p) : !known.contains(p));
         sprites = s;
         LOGGER.info(
            "[wholequads] {} in {} us",
            s == null ? "off: the pictures lie in no usual atlas" : s.whole + " of " + s.all + " pictures have no hole, and none beside them",
            (System.nanoTime() - t0) / 1000L
         );
      }
   }

   public static void placed(List<C_74688326> of, int width, int height) {
      if (ON && making) {
         long t0 = System.nanoTime();
         Set<C_74688326> none = Collections.newSetFromMap(new IdentityHashMap<>());
         int[] kinds = new int[of.size()];
         int i = 0;

         for (C_74688326 s : of) {
            if (WholeSprites.whole(s)) {
               none.add(s);
               kinds[i] = Game.mostOfLand(s.m_27627210()) ? 2 : 1;
            }

            i++;
         }

         whole = none;
         int changed = WholePlaces.arrange(of, kinds, width, height);
         LOGGER.info(
            "[wholequads] {} of {} pictures have no hole; {} changed places in {} us", none.size(), kinds.length, changed, (System.nanoTime() - t0) / 1000L
         );
      }
   }
}
