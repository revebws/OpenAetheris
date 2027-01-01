package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.compat.ShadowBatch;
import dev.aetheris.mc189.diag.CompatCat;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.limits.EntityLimits;
import dev.aetheris.mc189.perf.mixin.arcentity.RenderArcEntityInvoker;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_32594356.C_55814880;

final class SceneShadows {
   static final boolean ON = TickScene.ON
      && PerfConfig.bool("aetheris.tickscene.shadows", true)
      && !ShadowBatch.ON
      && EntityLimits.SHADOW_SQ == Double.POSITIVE_INFINITY;
   private static int gate;
   private static final int H = 20;
   private static final int B = 12;
   private static final double NEAR_SQ = 400.0;
   private static final int FRONT = 7;
   private static final C_22168528 TEXTURE = new C_22168528("textures/misc/shadow.png");
   private static int[] heads = new int[640];
   private static double[] places = new double[192];
   private static int n;
   private static int[] blocks = new int[3072];
   private static int blockN;
   private static boolean send;
   private static int[] words = new int[71];
   static int left = -1;
   private static final C_55814880 POS = new C_55814880();
   private static final C_55814880 DOWN = new C_55814880();
   private static final ByteBuffer LAST = ByteBuffer.allocateDirect(24).order(ByteOrder.nativeOrder());
   private static long cKept;
   private static long cToday;
   private static long cUpdates;

   private SceneShadows() {
   }

   static boolean on() {
      if (gate == 0) {
         ask();
      }

      return gate == 1;
   }

   private static void ask() {
      String why = ON ? MixinTargets.theirs(C_53593123.class) : null;
      gate = ON && why == null ? 1 : 2;
      if (why != null) {
         AetherisClient.LOGGER.info("[tickscene] shadows stay on the usual path: {}", why);
      }
   }

   static void update(C_64041439 world, C_32232284 rm, TickScene.Slot[] slots, int count) {
      n = 0;
      blockN = 0;

      for (int i = 0; i < count; i++) {
         keep(world, rm, slots[i]);
      }

      for (int i = 0; i < n; i++) {
         int at = i * 20 + 16;
         heads[at] = (n * 20 + heads[at] * 12) / 4;
      }

      send = n > 0;
      cUpdates++;
   }

   private static void keep(C_64041439 world, C_32232284 rm, TickScene.Slot s) {
      s.shade = -1;
      C_42232651 e = s.e;
      RenderArcEntityInvoker r = (RenderArcEntityInvoker)s.rig.render;
      if (s.drawn && r.aetheris$arcShadowSize() > 0.0F && rm.m_82523525(e.f_78826675, e.f_31030949, e.f_97691941) < 400.0) {
         int first = blockN;
         if (!blocks(world, e, r.aetheris$arcShadowSize())) {
            blockN = first;
         } else {
            if (heads.length < (n + 1) * 20) {
               heads = Arrays.copyOf(heads, heads.length * 2);
               places = Arrays.copyOf(places, places.length * 2);
            }

            int o = n * 20;
            int p = n * 6;
            place(o, p, e.f_09368719);
            place(o + 2, p + 1, e.f_93723721);
            place(o + 4, p + 2, e.f_84066837);
            place(o + 6, p + 3, e.f_78826675);
            place(o + 8, p + 4, e.f_31030949);
            place(o + 10, p + 5, e.f_97691941);
            heads[o + 12] = Float.floatToRawIntBits(r.aetheris$arcShadowSize());
            heads[o + 13] = Float.floatToRawIntBits(r.aetheris$arcShadowOpaque());
            heads[o + 14] = 0;
            heads[o + 15] = s.index;
            heads[o + 16] = first;
            heads[o + 17] = blockN - first;
            s.shade = n++;
         }
      }
   }

   private static void place(int o, int p, double d) {
      places[p] = d;
      put(heads, o, d);
   }

   private static void put(int[] to, int o, double d) {
      long l = Double.doubleToRawLongBits(d);
      to[o] = (int)l;
      to[o + 1] = (int)(l >>> 32);
   }

   private static boolean blocks(C_64041439 world, C_42232651 e, float size) {
      double r = size;
      int x0 = C_45510667.m_80489169(Math.min(e.f_09368719, e.f_78826675) - r);
      int x1 = C_45510667.m_80489169(Math.max(e.f_09368719, e.f_78826675) + r);
      int y0 = C_45510667.m_80489169(Math.min(e.f_93723721, e.f_31030949) - r);
      int y1 = C_45510667.m_80489169(Math.max(e.f_93723721, e.f_31030949));
      int z0 = C_45510667.m_80489169(Math.min(e.f_84066837, e.f_97691941) - r);
      int z1 = C_45510667.m_80489169(Math.max(e.f_84066837, e.f_97691941) + r);
      if (((long)x1 - x0 + 1L) * ((long)y1 - y0 + 1L) * ((long)z1 - z0 + 1L) > 512L) {
         return false;
      } else {
         for (int z = z0; z <= z1; z++) {
            for (int y = y0; y <= y1; y++) {
               for (int x = x0; x <= x1; x++) {
                  if (!block(world, x, y, z)) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   private static boolean block(C_64041439 world, int x, int y, int z) {
      C_81592558 below = world.m_77852500(DOWN.m_53471696(x, y - 1, z)).m_41958956();
      if (below.m_43136364() != -1 && below.m_76696200()) {
         int light = world.m_71898872(POS.m_53471696(x, y, z));
         if (light <= 3) {
            return true;
         } else {
            if (blocks.length < (blockN + 1) * 12) {
               blocks = Arrays.copyOf(blocks, blocks.length * 2);
            }

            int[] b = blocks;
            int o = blockN * 12;
            b[o] = x;
            b[o + 1] = y;
            b[o + 2] = z;
            b[o + 3] = Float.floatToRawIntBits(world.f_00524883.m_55635873()[light]);
            blockN++;
            return bound(b, o + 4, below.m_48635736())
               & bound(b, o + 5, below.m_87001552())
               & bound(b, o + 6, below.m_31019677())
               & bound(b, o + 7, below.m_00876361())
               & bound(b, o + 8, below.m_61749209());
         }
      } else {
         return true;
      }
   }

   private static boolean bound(int[] b, int o, double d) {
      b[o] = Float.floatToRawIntBits((float)d);
      return (float)d == d;
   }

   static void clear() {
      n = 0;
      blockN = 0;
      send = false;
   }

   static int bytes() {
      return send ? (n * 20 + blockN * 12) * 4 + 128 : 0;
   }

   static boolean send(ArcEntity a) {
      if (!send) {
         return true;
      } else if (a.sceneWrite(5, 0, heads, 0, n * 20) && (blockN <= 0 || a.sceneWrite(5, n * 20, blocks, 0, blockN * 12))) {
         send = false;
         return true;
      } else {
         return false;
      }
   }

   static boolean shown(TickScene.Slot s, C_32232284 rm, int light) {
      C_42232651 e = s.e;
      RenderArcEntityInvoker r = (RenderArcEntityInvoker)s.rig.render;
      if (strength(rm, e.f_78826675, e.f_31030949, e.f_97691941, r.aetheris$arcShadowOpaque()) > 0.0F && !e.m_69151229()) {
         if (!asKept(s.shade, e, r)) {
            cToday++;
            return false;
         }

         cKept++;
         ArcEntityBridge.keptShadow(s);
      }

      left = light;
      return true;
   }

   private static float strength(C_32232284 rm, double x, double y, double z, float opaque) {
      return (float)((1.0 - rm.m_82523525(x, y, z) / 256.0) * opaque);
   }

   private static boolean asKept(int i, C_42232651 e, RenderArcEntityInvoker r) {
      if (i < 0) {
         return false;
      } else {
         double[] p = places;
         int o = i * 6;
         return p[o] == e.f_09368719
            && p[o + 1] == e.f_93723721
            && p[o + 2] == e.f_84066837
            && p[o + 3] == e.f_78826675
            && p[o + 4] == e.f_31030949
            && p[o + 5] == e.f_97691941
            && heads[i * 20 + 12] == Float.floatToRawIntBits(r.aetheris$arcShadowSize())
            && heads[i * 20 + 13] == Float.floatToRawIntBits(r.aetheris$arcShadowOpaque());
      }
   }

   static int run(Minecraft mc, TickScene.Slot[] slots, int from, int n) {
      int to = from;

      while (to < n && slots[to] != null) {
         to++;
      }

      C_32232284 rm = mc.m_64046137();
      if (!draw(mc, rm, slots, from, to)) {
         for (int i = from; i < to; i++) {
            today(rm, slots[i]);
         }
      }

      Arrays.fill(slots, from, to, null);
      return to;
   }

   private static boolean draw(Minecraft mc, C_32232284 rm, TickScene.Slot[] slots, int from, int to) {
      if (send) {
         return false;
      } else if (mc.f_58088711.f_53941007 && rm.m_55332185()) {
         int count = to - from;
         if (words.length < 7 + count) {
            words = new int[Math.max(7 + count, words.length * 2)];
         }

         int[] w = words;
         float t = TickScene.partial();
         put(w, 0, rm.f_38088493);
         put(w, 2, rm.f_85335818);
         put(w, 4, rm.f_51446732);
         w[6] = Float.floatToRawIntBits(t);

         for (int i = 0; i < count; i++) {
            w[7 + i] = slots[from + i].shade;
         }

         boolean tag = CompatCat.ON;
         if (tag) {
            CompatCat.push(26, CompatRecorder.scopeDepth());
         }

         boolean var10;
         try {
            C_37925375.m_94088189();
            C_37925375.m_12614319(770, 771);
            mc.m_65924382().m_69671809(TEXTURE);
            C_37925375.m_94091499(false);
            boolean drawn = CompatRecorder.sceneShadows(w, 7 + count, CompatRecorder.keepsLastVertex() ? last(rm, count, t) : null);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            C_37925375.m_72824863();
            C_37925375.m_94091499(true);
            var10 = drawn;
         } finally {
            if (tag) {
               CompatCat.pop();
            }
         }

         return var10;
      } else {
         return true;
      }
   }

   private static void today(C_32232284 rm, TickScene.Slot s) {
      C_42232651 e = s.e;
      float t = TickScene.partial();
      light(TickScene.lightOf(s.index));
      s.rig
         .render
         .m_33586647(
            e,
            e.f_09368719 + (e.f_78826675 - e.f_09368719) * t - rm.f_38088493,
            e.f_93723721 + (e.f_31030949 - e.f_93723721) * t - rm.f_85335818,
            e.f_84066837 + (e.f_97691941 - e.f_84066837) * t - rm.f_51446732,
            e.f_80130373,
            t
         );
   }

   static void leaveLight() {
      light(left);
      left = -1;
   }

   private static void light(int light) {
      C_16155876.m_37892106(C_16155876.f_37399854, light % 65536, light / 65536);
   }

   private static ByteBuffer last(C_32232284 rm, int count, float t) {
      for (int i = count - 1; i >= 0; i--) {
         if (lastOf(rm, words[7 + i], t)) {
            return LAST;
         }
      }

      return null;
   }

   private static boolean lastOf(C_32232284 rm, int i, float t) {
      int o = i * 20;
      double[] p = places;
      double x = p[i * 6] + (p[i * 6 + 3] - p[i * 6]) * t;
      double y = p[i * 6 + 1] + (p[i * 6 + 4] - p[i * 6 + 1]) * t;
      double z = p[i * 6 + 2] + (p[i * 6 + 5] - p[i * 6 + 2]) * t;
      double r = Float.intBitsToFloat(heads[o + 12]);
      float strength = strength(rm, p[i * 6 + 3], p[i * 6 + 4], p[i * 6 + 5], Float.intBitsToFloat(heads[o + 13]));
      int first = (heads[o + 16] * 4 - n * 20) / 12;
      int[] b = blocks;

      for (int k = first + heads[o + 17] - 1; k >= first; k--) {
         int q = k * 12;
         if (reached(q, x, y, z, r)) {
            double dy = y - rm.f_85335818;
            double a = (strength - (dy - (b[q + 1] + (dy - y))) / 2.0) * 0.5 * Float.intBitsToFloat(b[q + 3]);
            if (!(a < 0.0)) {
               double dx = x - rm.f_38088493;
               double dz = z - rm.f_51446732;
               double x1 = (double)b[q] + Float.intBitsToFloat(b[q + 7]) + (dx - x);
               double z0 = (double)b[q + 2] + Float.intBitsToFloat(b[q + 6]) + (dz - z);
               LAST.putFloat(12, (float)((dx - x1) / 2.0 / r + 0.5));
               LAST.putFloat(16, (float)((dz - z0) / 2.0 / r + 0.5));
               LAST.putInt(20, 16777215 | (int)((float)Math.min(a, 1.0) * 255.0F) << 24);
               return true;
            }
         }
      }

      return false;
   }

   private static boolean reached(int q, double x, double y, double z, double r) {
      int[] b = blocks;
      return b[q] >= C_45510667.m_80489169(x - r)
         && b[q] <= C_45510667.m_80489169(x + r)
         && b[q + 1] >= C_45510667.m_80489169(y - r)
         && b[q + 1] <= C_45510667.m_80489169(y)
         && b[q + 2] >= C_45510667.m_80489169(z - r)
         && b[q + 2] <= C_45510667.m_80489169(z + r);
   }

   static String compare(C_64041439 world, TickScene.Slot s, float t) {
      C_42232651 e = s.e;
      int i = s.shade;
      if (!asKept(i, e, (RenderArcEntityInvoker)s.rig.render)) {
         return null;
      } else {
         double x = e.f_09368719 + (e.f_78826675 - e.f_09368719) * t;
         double y = e.f_93723721 + (e.f_31030949 - e.f_93723721) * t;
         double z = e.f_84066837 + (e.f_97691941 - e.f_84066837) * t;
         double r = Float.intBitsToFloat(heads[i * 20 + 12]);
         int k = (heads[i * 20 + 16] * 4 - n * 20) / 12;
         int end = k + heads[i * 20 + 17];

         for (C_32594356 p : C_32594356.m_81842564(
            new C_32594356(C_45510667.m_80489169(x - r), C_45510667.m_80489169(y - r), C_45510667.m_80489169(z - r)),
            new C_32594356(C_45510667.m_80489169(x + r), C_45510667.m_80489169(y), C_45510667.m_80489169(z + r))
         )) {
            C_81592558 below = world.m_77852500(p.m_23145905()).m_41958956();
            if (below.m_43136364() != -1 && world.m_71898872(p) > 3 && below.m_76696200()) {
               while (k < end && !reached(k * 12, x, y, z, r)) {
                  k++;
               }

               if (k == end) {
                  return "a shadow without a block that lies below it";
               }

               String what = differs(world, p, below, k++ * 12);
               if (what != null) {
                  return what;
               }
            }
         }

         while (k < end) {
            if (reached(k * 12, x, y, z, r)) {
               return "a shadow on a block that takes none";
            }

            k++;
         }

         return null;
      }
   }

   private static String differs(C_64041439 world, C_32594356 p, C_81592558 below, int q) {
      int[] b = blocks;
      if (b[q] != p.m_32364273() || b[q + 1] != p.m_62825721() || b[q + 2] != p.m_23514936()) {
         return "a shadow's blocks in another order";
      } else if (Float.intBitsToFloat(b[q + 3]) != world.m_80119644(p)) {
         return "a shadow's block with another brightness";
      } else {
         return Float.intBitsToFloat(b[q + 4]) == below.m_48635736()
               && Float.intBitsToFloat(b[q + 5]) == below.m_87001552()
               && Float.intBitsToFloat(b[q + 6]) == below.m_31019677()
               && Float.intBitsToFloat(b[q + 7]) == below.m_00876361()
               && Float.intBitsToFloat(b[q + 8]) == below.m_61749209()
            ? null
            : "a shadow's block with other bounds";
      }
   }

   static String header() {
      return ",ts_shadows,ts_shadows_today,ts_shadow_updates";
   }

   static String finishRow(double frames) {
      String s = String.format(Locale.ROOT, ",%.1f,%.1f,%d", cKept / frames, cToday / frames, cUpdates);
      cKept = 0L;
      cToday = 0L;
      cUpdates = 0L;
      return s;
   }
}
