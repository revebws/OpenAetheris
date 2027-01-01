package dev.aetheris.mc189.perf.alloc;

import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_32594356.C_55814880;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class CutAlloc {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final boolean ON = Opt.cutAllocRequested();
   public static final boolean ENTITY_POS = item("entitypos");
   public static final boolean FRAME_ITEM = item("frameitem");
   public static final boolean COMPAT_SCRATCH = item("compatscratch");
   public static final boolean STRIP = item("strip");
   public static final boolean SORT_UNIQUE = item("sortunique");
   public static final boolean CHECK = ON && PerfConfig.bool("aetheris.diag.cutallocCheck", false);
   public static final boolean AB = ON && System.getProperty("aetheris.abshot.opt", "").contains("cutalloc");
   public static boolean abOff;
   private static final C_55814880 ENTITY = new C_55814880();
   private static C_06774341 frame;
   private static final long[] CHECKED = new long[CutAlloc.Item.values().length];
   private static final long[] DIFFERENT = new long[CutAlloc.Item.values().length];

   private CutAlloc() {
   }

   private static boolean item(String name) {
      return ON && PerfConfig.bool("aetheris.cutalloc." + name, true);
   }

   public static boolean abOld() {
      return AB && abOff;
   }

   public static C_32594356 entityPos(C_42232651 e) {
      if (ENTITY_POS && !abOld()) {
         C_55814880 p = ENTITY.m_53471696(C_45510667.m_80489169(e.f_78826675), C_45510667.m_80489169(e.f_31030949), C_45510667.m_80489169(e.f_97691941));
         if (CHECK) {
            C_32594356 v = new C_32594356(e);
            boolean same = v.m_32364273() == p.m_32364273() && v.m_62825721() == p.m_62825721() && v.m_23514936() == p.m_23514936();
            check(CutAlloc.Item.ENTITY_POS, same, same ? null : "vanilla " + v + ", ours " + p.m_32364273() + " " + p.m_62825721() + " " + p.m_23514936());
         }

         return p;
      } else {
         return new C_32594356(e);
      }
   }

   public static C_06774341 frameItem(C_64041439 world, double x, double y, double z, C_88708284 stack) {
      if (FRAME_ITEM && !abOld()) {
         C_06774341 e = frame;
         if (e != null && e.f_94306729 == world) {
            e.m_68893196(stack);
         } else {
            e = new C_06774341(world, x, y, z, stack);
            frame = e;
         }

         if (CHECK) {
            check(CutAlloc.Item.FRAME_ITEM, e.m_93160078() == stack, "the entity's stack is not the frame's");
         }

         return e;
      } else {
         return new C_06774341(world, x, y, z, stack);
      }
   }

   public static void worldChanged() {
      frame = null;
   }

   public static synchronized void check(CutAlloc.Item item, boolean same, String detail) {
      int i = item.ordinal();
      long n = ++CHECKED[i];
      if (!same && DIFFERENT[i]++ == 0L) {
         LOGGER.warn("[perf] cutalloc check: {} differs at check {}: {}", item, n, detail);
      }

      if (n == 1L || n == 1000L || n == 10000L || n == 100000L || n == 1000000L || n == 10000000L) {
         LOGGER.info("[perf] cutalloc check: {} {} checks, {} differences", item, n, DIFFERENT[i]);
      }
   }

   public static enum Item {
      ENTITY_POS,
      FRAME_ITEM,
      STRIP,
      SORT_UNIQUE;
   }
}
