package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_07878706;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37649976;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42875126;
import net.minecraft.unmapped.C_53169103;
import net.minecraft.unmapped.C_81412501;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class PoseMemo {
   public static final boolean ON = CaptureFast.ON && Opt.enabled("posememo") && Opt.enabled("modeldirect");
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.poseMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.poseMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.ModelBipedAnimationsMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelBipedPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelPlayerPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelArmorStandArmorPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelArmorStandPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelZombiePoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelZombieVillagerPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelSkeletonPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirect.ModelBipedModelDirectMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirect.ModelPlayerModelDirectMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirect.ModelArmorStandModelDirectMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirectcheck.ModelBipedModelDirectCheckMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirectcheck.ModelPlayerModelDirectCheckMixin",
      "dev.aetheris.mc189.perf.mixin.tickscene.ModelPlayerSceneAccessor",
      "dev.aetheris.mc189.perf.mixin.modeldirectcheck.ModelArmorStandModelDirectCheckMixin"
   );
   private static int gate;
   private static boolean on = ON && !AB;
   private static boolean rowOn = !AB;
   private static boolean pairOn = true;
   private static int row;
   private static long skipped;
   private static long posed;
   private static long mismatches;
   private static int logs;

   private PoseMemo() {
   }

   private static boolean handled(Class<?> c) {
      return c == C_82280655.class
         || c == C_06682593.class
         || c == C_42875126.class
         || c == C_53169103.class
         || c == C_37649976.class
         || c == C_81412501.class
         || c == C_07878706.class;
   }

   private static int flags(C_82280655 m) {
      return (m.f_12948580 ? 1 : 0) | (m.f_60604394 ? 2 : 0) | (m.f_73607057 ? 4 : 0);
   }

   public static void begin(C_82280655 m) {
      if (on && !EntityCapture.ctx().isHelper()) {
         ((PoseMemo.Holder)m).aetheris$pose().serial = -1;
      }
   }

   public static void end(C_82280655 m, Class<?> cls, C_42232651 e, float a, float b, float c, float d, float f, float scale) {
      if (on && m.getClass() == cls && !EntityCapture.ctx().isHelper() && handled(cls)) {
         PoseMemo.Inputs in = ((PoseMemo.Holder)m).aetheris$pose();
         boolean kept = EntityCapture.MAIN.capturing;
         in.serial = kept ? EntityCapture.MAIN.serial : -1;
         in.entity = e == null ? 0 : e.m_27036738();
         in.a = Float.floatToRawIntBits(a);
         in.b = Float.floatToRawIntBits(b);
         in.c = Float.floatToRawIntBits(c);
         in.d = Float.floatToRawIntBits(d);
         in.f = Float.floatToRawIntBits(f);
         in.scale = Float.floatToRawIntBits(scale);
         in.swing = Float.floatToRawIntBits(m.f_48140049);
         in.flags = flags(m);
         in.heldLeft = m.f_42635055;
         in.heldRight = m.f_91462512;
      }
   }

   private static boolean open() {
      if (gate == 0) {
         String other = otherMixin();
         gate = other == null ? 1 : 2;
         if (other == null) {
            AetherisClient.LOGGER.info("[posememo] on: only Aetheris mixins on the posed model classes");
         } else {
            AetherisClient.LOGGER.info("[posememo] off: {}", other);
         }
      }

      return gate == 1;
   }

   private static String otherMixin() {
      try {
         for (Class<?> c : new Class[]{
            C_36076665.class, C_82280655.class, C_06682593.class, C_53169103.class, C_42875126.class, C_37649976.class, C_81412501.class, C_07878706.class
         }) {
            for (IMixinInfo mixin : MixinTargets.on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               if (!KNOWN.contains(name) && !MixinTargets.onlySits(mixin, c)) {
                  return "mixin " + name + " is applied to " + c.getName();
               }
            }
         }

         return null;
      } catch (Throwable var7) {
         return "mixin class info not readable (" + var7 + ")";
      }
   }

   static void pose(C_82280655 m, C_42232651 e, float a, float b, float c, float d, float f, float scale) {
      if (on && open() && same(m, e, a, b, c, d, f, scale)) {
         if (COUNT) {
            skipped++;
            if (CHECK) {
               check(m, e, a, b, c, d, f, scale);
            }
         }
      } else {
         if (COUNT) {
            posed++;
         }

         m.m_42818616(a, b, c, d, f, scale, e);
      }
   }

   private static boolean same(C_82280655 m, C_42232651 e, float a, float b, float c, float d, float f, float scale) {
      PoseMemo.Inputs in = ((PoseMemo.Holder)m).aetheris$pose();
      return in.serial == EntityCapture.MAIN.serial
         && EntityCapture.MAIN.capturing
         && e != null
         && in.entity == e.m_27036738()
         && handled(m.getClass())
         && in.a == Float.floatToRawIntBits(a)
         && in.b == Float.floatToRawIntBits(b)
         && in.c == Float.floatToRawIntBits(c)
         && in.d == Float.floatToRawIntBits(d)
         && in.f == Float.floatToRawIntBits(f)
         && in.scale == Float.floatToRawIntBits(scale)
         && in.swing == Float.floatToRawIntBits(m.f_48140049)
         && in.flags == flags(m)
         && in.heldLeft == m.f_42635055
         && in.heldRight == m.f_91462512;
   }

   private static void check(C_82280655 m, C_42232651 e, float a, float b, float c, float d, float f, float scale) {
      List<C_94760802> parts = m.f_00516604;
      int n = parts.size();
      int[] before = new int[n * 12 + 7];
      snapshot(m, parts, before);
      m.m_42818616(a, b, c, d, f, scale, e);
      int[] after = new int[before.length];
      snapshot(m, parts, after);

      for (int i = 0; i < before.length; i++) {
         if (before[i] != after[i]) {
            mismatches++;
            if (logs < 20) {
               logs++;
               AetherisClient.LOGGER.warn("[posememo] check: {} field {} of {} changed when posed again", m.getClass().getSimpleName(), i, before.length);
            }

            return;
         }
      }
   }

   private static void snapshot(C_82280655 m, List<C_94760802> parts, int[] out) {
      int k = 0;
      int i = 0;

      for (int n = parts.size(); i < n; i++) {
         C_94760802 p = parts.get(i);
         out[k++] = Float.floatToRawIntBits(p.f_15806199);
         out[k++] = Float.floatToRawIntBits(p.f_79014262);
         out[k++] = Float.floatToRawIntBits(p.f_52640217);
         out[k++] = Float.floatToRawIntBits(p.f_79022849);
         out[k++] = Float.floatToRawIntBits(p.f_84162593);
         out[k++] = Float.floatToRawIntBits(p.f_99846060);
         out[k++] = Float.floatToRawIntBits(p.f_45650245);
         out[k++] = Float.floatToRawIntBits(p.f_31509258);
         out[k++] = Float.floatToRawIntBits(p.f_92520601);
         out[k++] = p.f_44206281 ? 1 : 0;
         out[k++] = p.f_98170859 ? 1 : 0;
         out[k++] = p.f_11419808 ? 1 : 0;
      }

      out[k++] = Float.floatToRawIntBits(m.f_48140049);
      out[k++] = flags(m);
      out[k++] = m.f_42635055;
      out[k++] = m.f_91462512;
      out[k++] = m.f_34563511 ? 1 : 0;
      out[k++] = 0;
      out[k] = 0;
   }

   public static void pair(boolean on) {
      pairOn = on;
      PoseMemo.on = ON && rowOn && pairOn;
   }

   public static String finishRow() {
      String s = "," + (on ? 1 : 0) + "," + skipped + "," + posed + "," + mismatches;
      skipped = 0L;
      posed = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 >>> row & 1) != 0;
         on = ON && rowOn && pairOn;
      }

      return s;
   }

   public interface Holder {
      PoseMemo.Inputs aetheris$pose();
   }

   public static final class Inputs {
      int serial = -1;
      int entity;
      int a;
      int b;
      int c;
      int d;
      int f;
      int scale;
      int swing;
      int flags;
      int heldLeft;
      int heldRight;
   }
}
