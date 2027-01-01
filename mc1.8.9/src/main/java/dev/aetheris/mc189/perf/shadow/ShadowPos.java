package dev.aetheris.mc189.perf.shadow;

import dev.aetheris.mc189.AetherisClient;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_32594356.C_55814880;

public final class ShadowPos implements Iterable<C_55814880>, Iterator<C_55814880> {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.shadowPosAB");
   public static final boolean CHECK = ShadowFast.CHECK;
   public static final boolean COUNT = AB || CHECK;
   private static final ShadowPos WALK = new ShadowPos();
   private static final C_55814880 FROM = new C_55814880();
   private static final C_55814880 TO = new C_55814880();
   private static final C_55814880 DOWN = new C_55814880();
   private static boolean on = !AB;
   private static int row;
   private static long walks;
   private static long mismatches;
   private static int logs;
   private final C_55814880 pos = new C_55814880();
   private int x0;
   private int y0;
   private int z0;
   private int x1;
   private int y1;
   private int z1;
   private boolean started;
   private boolean done;
   private Iterator<C_55814880> expected;

   private ShadowPos() {
   }

   public static C_32594356 from(int x, int y, int z) {
      return (C_32594356)(on ? FROM.m_53471696(x, y, z) : new C_32594356(x, y, z));
   }

   public static C_32594356 to(int x, int y, int z) {
      return (C_32594356)(on ? TO.m_53471696(x, y, z) : new C_32594356(x, y, z));
   }

   public static Iterable<C_55814880> box(C_32594356 from, C_32594356 to) {
      if (!on) {
         return C_32594356.m_84075973(from, to);
      } else {
         ShadowPos w = WALK;
         w.x0 = Math.min(from.m_32364273(), to.m_32364273());
         w.y0 = Math.min(from.m_62825721(), to.m_62825721());
         w.z0 = Math.min(from.m_23514936(), to.m_23514936());
         w.x1 = Math.max(from.m_32364273(), to.m_32364273());
         w.y1 = Math.max(from.m_62825721(), to.m_62825721());
         w.z1 = Math.max(from.m_23514936(), to.m_23514936());
         w.started = false;
         w.done = false;
         if (COUNT) {
            walks++;
            if (CHECK) {
               w.expected = C_32594356.m_84075973(new C_32594356(from), new C_32594356(to)).iterator();
            }
         }

         return w;
      }
   }

   public static C_32594356 down(C_32594356 pos) {
      if (!on) {
         return pos.m_23145905();
      } else {
         C_55814880 d = DOWN.m_53471696(pos.m_32364273(), pos.m_62825721() - 1, pos.m_23514936());
         if (CHECK && !d.equals(pos.m_23145905())) {
            mismatch("block below " + pos);
         }

         return d;
      }
   }

   @Override
   public Iterator<C_55814880> iterator() {
      return this;
   }

   @Override
   public boolean hasNext() {
      boolean more = !this.done && (!this.started || this.pos.m_32364273() != this.x1 || this.pos.m_62825721() != this.y1 || this.pos.m_23514936() != this.z1);
      if (CHECK && this.expected != null && this.expected.hasNext() != more) {
         mismatch("walk length");
         this.expected = null;
      }

      return more;
   }

   public C_55814880 next() {
      if (!this.hasNext()) {
         this.done = true;
         throw new NoSuchElementException();
      } else {
         if (!this.started) {
            this.started = true;
            this.pos.m_53471696(this.x0, this.y0, this.z0);
         } else {
            int x = this.pos.m_32364273();
            int y = this.pos.m_62825721();
            int z = this.pos.m_23514936();
            if (x < this.x1) {
               x++;
            } else if (y < this.y1) {
               x = this.x0;
               y++;
            } else {
               x = this.x0;
               y = this.y0;
               z++;
            }

            this.pos.m_53471696(x, y, z);
         }

         if (CHECK && this.expected != null) {
            C_32594356 e = this.expected.next();
            if (!this.pos.equals(e)) {
               mismatch("walk position " + this.pos + " for " + e);
               this.expected = null;
            }
         }

         return this.pos;
      }
   }

   private static void mismatch(String what) {
      mismatches++;
      if (logs < 20) {
         logs++;
         AetherisClient.LOGGER.warn("[shadowpos] check: {} differs", what);
      }
   }

   public static void pair(boolean on) {
      ShadowPos.on = on;
   }

   public static String finishRow() {
      String f = "," + (on ? 1 : 0) + "," + walks + "," + mismatches;
      walks = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         on = (150 >>> row & 1) != 0;
      }

      return f;
   }
}
