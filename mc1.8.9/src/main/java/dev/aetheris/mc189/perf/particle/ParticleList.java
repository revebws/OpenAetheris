package dev.aetheris.mc189.perf.particle;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.List;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_93577926;

public final class ParticleList {
   public static final boolean ON = ParticlePack.ON && Opt.enabled("particlelist");
   private static final boolean ASKED = Boolean.getBoolean("aetheris.opt.particlelist");
   private static final int PROCESSORS = Runtime.getRuntime().availableProcessors();
   private static final int INTS = 15;
   private static final int BY_CLIENT = 32;
   private static final int WAIT_TICKS = 20;
   private static final int PLAIN = 0;
   private static final int GROWS = 1;
   private static final int PORTAL = 2;
   private static final int FLAME = 3;
   private static final int LAVA = 4;
   private static final int FLASH = 5;
   private static final ParticleList.Kept[] KEPT = new ParticleList.Kept[6];
   private static final int[] WORDS = new int[16];
   private static boolean use = true;
   static boolean tested;
   private static int serial;
   private static double tickX;
   private static double tickY;
   private static double tickZ;
   private static long tickEpoch;
   static long testPrepared;
   private static int ticks;
   private static int resumeAt;
   private static int byClient;
   private static long sent;
   private static long sentRecords;
   private static C_93396801 checkBuffer;
   private static int[] checkInts = new int[28];
   private static final float[] QUAD = new float[20];
   private static int warned;

   private ParticleList() {
   }

   public static void pair(boolean on) {
      use = on;
      resumeAt = ticks;
   }

   static void ticking() {
      ticks++;
   }

   static boolean ready() {
      return ON && use && ticks - resumeAt >= 0 && taken();
   }

   static boolean pays(boolean integrated, int processors) {
      return !integrated || processors <= 2;
   }

   private static boolean taken() {
      return CompatRecorder.takesParticles() && (ASKED || tested || pays(CompatRecorder.deferAvailable(), PROCESSORS));
   }

   static void beginRender() {
      byClient = 0;
   }

   static void endRender() {
      if (byClient > 32) {
         resumeAt = ticks + 20;
      }
   }

   static boolean draw(int g, ParticlePack.Pack p, float partialTicks) {
      if (ON && use && taken()) {
         ParticleList.Kept k = KEPT[g];
         if (k == null) {
            KEPT[g] = k = new ParticleList.Kept();
         }

         long epoch = CompatRecorder.meshEpoch();
         boolean jumped = far(k.x - C_47540058.f_37914722) || far(k.y - C_47540058.f_59479165) || far(k.z - C_47540058.f_68501249);
         if (k.changes != p.changes || k.epoch != epoch || jumped) {
            update(k, p, epoch, !jumped, C_47540058.f_37914722, C_47540058.f_59479165, C_47540058.f_68501249);
         } else if (k.early) {
            testPrepared++;
         }

         k.early = false;
         if (!k.usable) {
            byClient = byClient + p.count;
            return false;
         } else {
            int[] w = WORDS;
            w[0] = g;
            w[1] = k.serial;
            w[2] = k.count;
            w[4] = k.sent ? 0 : k.from;
            w[5] = 0;
            w[6] = k.count;
            w[7] = bits((float)(k.x - C_47540058.f_37914722));
            w[8] = bits((float)(k.y - C_47540058.f_59479165));
            w[9] = bits((float)(k.z - C_47540058.f_68501249));
            w[10] = bits(partialTicks);
            w[11] = bits(C_93577926.m_31936200());
            w[12] = bits(C_93577926.m_22523009());
            w[13] = bits(C_93577926.m_45107731());
            w[14] = bits(C_93577926.m_75620942());
            w[15] = bits(C_93577926.m_53664240());
            if (!CompatRecorder.particles(w, k.ints, w[4] * 15, k.sent ? 0 : (k.count - k.from) * 15, k.last)) {
               return false;
            } else {
               if (!k.sent) {
                  k.sent = true;
                  sent++;
                  sentRecords = sentRecords + (k.count - k.from);
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static boolean far(double d) {
      return !(Math.abs(d) < 512.0);
   }

   static void beginTick() {
      tickX = C_47540058.f_37914722;
      tickY = C_47540058.f_59479165;
      tickZ = C_47540058.f_68501249;
      tickEpoch = CompatRecorder.meshEpoch();
   }

   static void prepare(ParticlePack.Pack p) {
      ParticleList.Kept k = KEPT[p.group];
      if (k != null) {
         update(k, p, tickEpoch, false, tickX, tickY, tickZ);
         k.early = true;
      }
   }

   private static void update(ParticleList.Kept k, ParticlePack.Pack p, long epoch, boolean goesOn, double x, double y, double z) {
      goesOn = goesOn && k.usable && k.epoch == epoch && k.changes - p.rewritten >= 0 && k.count <= p.count;
      int first = goesOn ? k.count : 0;
      if (!goesOn || k.sent) {
         k.from = first;
      }

      if (first == 0) {
         k.x = Math.floor(x);
         k.y = Math.floor(y);
         k.z = Math.floor(z);
      }

      k.changes = p.changes;
      k.epoch = epoch;
      k.sent = false;
      k.usable = make(k, p, first);
      if (k.from == 0) {
         if (++serial == 0) {
            serial = 1;
         }

         k.serial = serial;
      }
   }

   private static int bits(float f) {
      return Float.floatToRawIntBits(f);
   }

   private static boolean make(ParticleList.Kept k, ParticlePack.Pack p, int first) {
      int n = p.count;
      if (k.ints.length < n * 15) {
         k.ints = Arrays.copyOf(k.ints, Math.max(n, k.ints.length / 15 * 2) * 15);
      }

      k.count = n;
      int[] out = k.ints;
      int i = first;

      for (int o = first * 15; i < n; o += 15) {
         int l = i * 4;
         int cell = p.look[l];
         int light = p.look[l + 2];
         if (cell < 0 || (light & -268374016) != 0) {
            return false;
         }

         int q = i * 6;
         out[o] = bits((float)(p.pos[q] - k.x));
         out[o + 1] = bits((float)(p.pos[q + 2] - k.y));
         out[o + 2] = bits((float)(p.pos[q + 4] - k.z));
         out[o + 3] = bits((float)(p.pos[q + 1] - k.x));
         out[o + 4] = bits((float)(p.pos[q + 3] - k.y));
         out[o + 5] = bits((float)(p.pos[q + 5] - k.z));
         out[o + 6] = p.look[l + 3];
         out[o + 7] = bits(p.age[i * 2]);
         out[o + 8] = bits(p.age[i * 2 + 1]);
         out[o + 9] = p.look[l + 1];
         out[o + 10] = light & 4095 | light >>> 16 << 12 | curve(cell) << 24;
         if ((cell & 32768) != 0) {
            out[o + 11] = bits(p.uv[l]);
            out[o + 12] = bits(p.uv[l + 1]);
            out[o + 13] = bits(p.uv[l + 2]);
            out[o + 14] = bits(p.uv[l + 3]);
         } else {
            int u = cell & 31;
            int v = (cell >> 5 & 15) + 1;
            out[o + 11] = ParticlePack.FAR[u];
            out[o + 12] = ParticlePack.NEAR[u];
            out[o + 13] = ParticlePack.NEAR[v];
            out[o + 14] = ParticlePack.FAR[v];
         }

         i++;
      }

      if (n > 0) {
         i = (n - 1) * 15;
         k.last.putInt(12, out[i + 12]).putInt(16, out[i + 14]).putInt(20, out[i + 9]).putInt(24, p.look[(n - 1) * 4 + 2]);
      }

      return true;
   }

   private static int curve(int cell) {
      if ((cell & 30208) == 0) {
         return 0;
      } else {
         return (cell & 512) != 0 ? 1 : ((cell & 1024) != 0 ? 2 : ((cell & 4096) != 0 ? 3 : ((cell & 8192) != 0 ? 4 : 5)));
      }
   }

   static boolean check(int g, List<C_47540058> list, C_42232651 view, float partialTicks) {
      C_93396801 w = checkBuffer;
      if (w == null) {
         checkBuffer = w = new C_93396801(4096);
      }

      ParticleList.Kept k = KEPT[g];
      int wrong = 0;
      String first = null;

      for (int i = 0; i < k.count; i++) {
         C_47540058 fx = list.get(i);
         w.m_90389466(7, C_90362304.f_53443463);
         fx.m_32469004(
            w, view, partialTicks, C_93577926.m_31936200(), C_93577926.m_22523009(), C_93577926.m_45107731(), C_93577926.m_75620942(), C_93577926.m_53664240()
         );
         w.m_21091689();
         String why = null;
         if (w.m_34710145() == 0) {
            why = Float.intBitsToFloat(k.ints[i * 15 + 6]) == 0.0F ? null : "it draws nothing";
         } else {
            ((ParticleJob.Ints)w).aetheris$copyInts(checkInts, 28);
            long colourAndLight = quad(k, i, partialTicks);
            float reach = 1.0E-4F + 1.0E-4F * Math.abs(Float.intBitsToFloat(k.ints[i * 15 + 6]));

            for (int v = 0; v < 4 && why == null; v++) {
               for (int a = 0; a < 5; a++) {
                  float want = Float.intBitsToFloat(checkInts[v * 7 + a]);
                  if (!(Math.abs(want - QUAD[v * 5 + a]) <= (a < 3 ? reach : 1.0E-6F))) {
                     why = "vertex " + v + "[" + a + "] " + QUAD[v * 5 + a] + " for " + want;
                  }
               }

               if (checkInts[v * 7 + 5] != (int)(colourAndLight >>> 32) || checkInts[v * 7 + 6] != (int)colourAndLight) {
                  why = String.format("colour and light %016x for %08x%08x", colourAndLight, checkInts[v * 7 + 5], checkInts[v * 7 + 6]);
               }
            }
         }

         if (why != null && wrong++ == 0) {
            first = fx.getClass().getSimpleName() + " " + i + ": " + why;
         }
      }

      if (wrong > 0 && warned++ < 5) {
         AetherisClient.LOGGER.warn("[particlelist] {} of {} particles differ from their own quads, first {}", wrong, k.count, first);
      }

      return wrong == 0;
   }

   private static long quad(ParticleList.Kept k, int i, float partialTicks) {
      int[] r = k.ints;
      int o = i * 15;
      float scale = Float.intBitsToFloat(r[o + 6]);
      float age = Float.intBitsToFloat(r[o + 7]);
      float f = (age + partialTicks) / Float.intBitsToFloat(r[o + 8]);
      int colour = r[o + 9];
      int block = r[o + 10] & 4095;
      int sky = r[o + 10] >> 12 & 4095;
      switch (r[o + 10] >>> 24) {
         case 1:
            scale *= C_45510667.m_08389758(f * 32.0F, 0.0F, 1.0F);
            break;
         case 2:
            scale *= 1.0F - (1.0F - f) * (1.0F - f);
            break;
         case 3:
            scale *= 1.0F - f * f * 0.5F;
            block = Math.min(block + (int)(C_45510667.m_08389758(f, 0.0F, 1.0F) * 15.0F * 16.0F), 240);
            break;
         case 4:
            scale *= 1.0F - f * f;
            break;
         case 5:
            float t = age + partialTicks - 1.0F;
            scale *= (float)Math.sin(t * (float) (Math.PI / 4));
            colour = colour & 16777215 | (int)(C_45510667.m_08389758(0.6F - t * 0.125F, 0.0F, 1.0F) * 255.0F) << 24;
      }

      float s = 0.1F * scale;

      for (int v = 0; v < 4; v++) {
         float a = v >= 2 ? s : -s;
         float b = v != 1 && v != 2 ? -s : s;
         int q = v * 5;
         QUAD[q] = place(r, o, partialTicks, k.x - C_47540058.f_37914722) + C_93577926.m_31936200() * a + C_93577926.m_75620942() * b;
         QUAD[q + 1] = place(r, o + 1, partialTicks, k.y - C_47540058.f_59479165) + C_93577926.m_22523009() * b;
         QUAD[q + 2] = place(r, o + 2, partialTicks, k.z - C_47540058.f_68501249) + C_93577926.m_45107731() * a + C_93577926.m_53664240() * b;
         QUAD[q + 3] = Float.intBitsToFloat(r[o + (v >= 2 ? 12 : 11)]);
         QUAD[q + 4] = Float.intBitsToFloat(r[o + (v != 1 && v != 2 ? 14 : 13)]);
      }

      return (long)colour << 32 | block | (long)sky << 16;
   }

   private static float place(int[] r, int o, float partialTicks, double origin) {
      float from = Float.intBitsToFloat(r[o]);
      return from + (Float.intBitsToFloat(r[o + 3]) - from) * partialTicks + (float)origin;
   }

   static long sent() {
      long n = sent;
      sent = 0L;
      return n;
   }

   static long sentRecords() {
      long n = sentRecords;
      sentRecords = 0L;
      return n;
   }

   public static String offReason() {
      return !ON
         ? "switched off by property"
         : (
            !CompatRecorder.takesParticles()
               ? "not with this renderer"
               : (
                  !taken()
                     ? "integrated GPU with more than two processors (-Daetheris.opt.particlelist=true turns it on)"
                     : (ParticlePack.offReason() != null ? ParticlePack.offReason() : (ticks - resumeAt < 0 ? "particles of another mod" : null))
               )
         );
   }

   private static final class Kept {
      int[] ints = new int[960];
      int count;
      boolean early;
      int from;
      int changes = -1;
      long epoch;
      boolean usable;
      boolean sent;
      int serial;
      double x;
      double y;
      double z;
      final ByteBuffer last = ByteBuffer.allocateDirect(28).order(ByteOrder.nativeOrder());
   }
}
