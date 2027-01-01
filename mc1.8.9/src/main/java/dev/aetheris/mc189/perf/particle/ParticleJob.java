package dev.aetheris.mc189.perf.particle;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.limits.ParticleCull;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_93577926;
import net.minecraft.unmapped.C_96603444;

public final class ParticleJob {
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.particleJobCheck");
   public static final boolean AB = CHECK || Boolean.getBoolean("aetheris.diag.particleJobAB");
   private static final int MIN_CORES = PerfConfig.integer("aetheris.particlejob.mincores", 6);
   private static final int MIN_PARTICLES = Math.max(1, PerfConfig.integer("aetheris.particlejob.min", 32));
   private static final boolean CULL = Opt.enabled("particles");
   private static final int GROUPS = 6;
   private static final int INTS_PER_VERTEX = 7;
   private static final int BUFFER_INTS = 262144;
   private static final int MAX_LIST = 8000;
   private static final ClassValue<Boolean> GAME_CLASS = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> type) {
         return type.getName().startsWith("net.minecraft.");
      }
   };
   private static boolean enabled = Opt.enabled("particlejob") && Runtime.getRuntime().availableProcessors() >= MIN_CORES;
   private static Thread worker;
   private static final C_47540058[][] snapshot = new C_47540058[6][];
   private static final int[] sizes = new int[6];
   private static final float[][] planes = new float[6][4];
   private static C_42232651 view;
   private static float partialTicks;
   private static float rotX;
   private static float rotZ;
   private static float rotYZ;
   private static float rotXY;
   private static float rotXZ;
   private static final int[][] data = new int[6][];
   private static final int[] lengths = new int[6];
   private static Throwable error;
   private static boolean foreign;
   private static volatile int requested;
   private static volatile int done;
   private static int seq;
   private static boolean pending;
   private static boolean active;
   private static int cursor;
   private static int row;
   private static boolean rowOn = !AB;
   private static long jobs;
   private static long used;
   private static long waitNanos;
   private static long checkedInts;
   private static long mismatches;
   private static C_93396801 checkBuffer;
   private static int[] checkInts;
   private static long planesChanged;
   private static boolean foreignLogged;
   private static final float[][] checkScales = new float[6][];
   static boolean held;

   private ParticleJob() {
   }

   private static void worldLeft() {
      settle();
      view = null;
   }

   private static boolean on() {
      return enabled && rowOn && !held;
   }

   public static void start(Object effectRenderer, C_42232651 viewEntity, float pt) {
      settle();
      if (on() && effectRenderer != null && viewEntity != null && !ParticlePack.listed()) {
         List<C_47540058>[][] layers = ((ParticleJob.Layers)effectRenderer).aetheris$fxLayers();
         int total = 0;

         for (int g = 0; g < 6; g++) {
            List<C_47540058> list = layers[g >> 1][g & 1];
            int n = list.size();
            if (n > 8000) {
               for (int h = 0; h < g; h++) {
                  clear(h, sizes[h]);
               }

               return;
            }

            C_47540058[] s = snapshot[g];
            if (s == null || s.length <= n) {
               snapshot[g] = s = new C_47540058[Math.max(n + 1, s == null ? 64 : s.length * 2)];
            }

            if (list.toArray(s) != s) {
               for (int h = 0; h <= g; h++) {
                  clear(h, h == g ? n : sizes[h]);
               }

               return;
            }

            sizes[g] = n;
            total += n;
         }

         if (total < MIN_PARTICLES) {
            for (int g = 0; g < 6; g++) {
               clear(g, sizes[g]);
            }
         } else {
            if (worker == null) {
               worker = new Thread(ParticleJob::work, "Aetheris particles");
               worker.setDaemon(true);
               worker.start();
            }

            view = viewEntity;
            partialTicks = pt;
            rotX = C_93577926.m_31936200();
            rotZ = C_93577926.m_45107731();
            rotYZ = C_93577926.m_75620942();
            rotXY = C_93577926.m_53664240();
            rotXZ = C_93577926.m_22523009();
            C_47540058.f_37914722 = viewEntity.f_09368719 + (viewEntity.f_78826675 - viewEntity.f_09368719) * pt;
            C_47540058.f_59479165 = viewEntity.f_93723721 + (viewEntity.f_31030949 - viewEntity.f_93723721) * pt;
            C_47540058.f_68501249 = viewEntity.f_84066837 + (viewEntity.f_97691941 - viewEntity.f_84066837) * pt;
            if (CULL) {
               float[][] p = ParticleCull.planes();

               for (int i = 0; i < 6; i++) {
                  System.arraycopy(p[i], 0, planes[i], 0, 4);
               }
            }

            error = null;
            seq++;
            pending = true;
            jobs++;
            requested = seq;
            LockSupport.unpark(worker);
         }
      }
   }

   private static void clear(int group, int filled) {
      for (int i = 0; i < filled; i++) {
         snapshot[group][i] = null;
      }
   }

   public static void settle() {
      if (pending) {
         pending = false;
         if (done != seq) {
            long t0 = System.nanoTime();
            int spins = 0;

            while (done != seq) {
               if (++spins < 20000) {
                  Thread.onSpinWait();
               } else {
                  Thread.yield();
               }
            }

            waitNanos = waitNanos + (System.nanoTime() - t0);
         }

         for (int g = 0; g < 6; g++) {
            clear(g, sizes[g]);
         }
      }
   }

   public static void beginRender(Object effectRenderer, C_42232651 viewEntity, float pt) {
      active = false;
      cursor = 0;
      if (pending) {
         settle();
         Throwable t = error;
         if (t != null) {
            error = null;
            enabled = false;
            AetherisClient.LOGGER.error("[particlejob] the particle worker failed, particles are built on the client thread from now on", t);
         } else if (foreign) {
            if (!foreignLogged) {
               foreignLogged = true;
               AetherisClient.LOGGER.info("[particlejob] a particle class from outside the game is alive: frames with it build particles the vanilla way");
            }
         } else if (viewEntity == view
            && pt == partialTicks
            && rotX == C_93577926.m_31936200()
            && rotZ == C_93577926.m_45107731()
            && rotYZ == C_93577926.m_75620942()
            && rotXY == C_93577926.m_53664240()
            && rotXZ == C_93577926.m_22523009()) {
            List<C_47540058>[][] layers = ((ParticleJob.Layers)effectRenderer).aetheris$fxLayers();

            for (int g = 0; g < 6; g++) {
               if (layers[g >> 1][g & 1].size() != sizes[g]) {
                  return;
               }
            }

            active = true;
            used++;
            if (CHECK) {
               check();
            }
         }
      }
   }

   private static void check() {
      if (checkBuffer == null) {
         checkBuffer = new C_93396801(262144);
      }

      if (CULL) {
         float[][] now = ParticleCull.planes();

         for (int i = 0; i < 6; i++) {
            if (!Arrays.equals(now[i], planes[i])) {
               if (planesChanged++ < 3L) {
                  AetherisClient.LOGGER.warn("[particlejob] the frustum planes changed between the entity and particle passes");
               }
               break;
            }
         }
      }

      C_93396801 wr = checkBuffer;

      for (int g = 0; g < 6; g++) {
         int n = sizes[g];
         if (n != 0) {
            List<C_47540058> list = ((ParticleJob.Layers)Minecraft.m_20213497().f_49464910).aetheris$fxLayers()[g >> 1][g & 1];
            wr.m_90389466(7, C_90362304.f_53443463);

            for (int ix = 0; ix < n; ix++) {
               C_47540058 fx = list.get(ix);
               if (!CULL || ParticleCull.visible(fx, partialTicks, checkScales[g][ix], planes)) {
                  fx.m_32469004(wr, view, partialTicks, rotX, rotXZ, rotZ, rotYZ, rotXY);
               }
            }

            wr.m_21091689();
            int ints = wr.m_34710145() * 7;
            if (checkInts == null || checkInts.length < ints) {
               checkInts = new int[Math.max(ints, 4096)];
            }

            ((ParticleJob.Ints)wr).aetheris$copyInts(checkInts, ints);
            checkedInts += ints;
            boolean same = ints == lengths[g];

            for (int ixx = 0; same && ixx < ints; ixx++) {
               same = checkInts[ixx] == data[g][ixx];
            }

            if (!same && mismatches++ < 5L) {
               AetherisClient.LOGGER.warn("[particlejob] group {} differs: {} ints on the client thread, {} from the worker", g, ints, lengths[g]);
            }
         }
      }
   }

   public static boolean active() {
      return active;
   }

   public static void fill() {
      if (active) {
         while (cursor < 6 && sizes[cursor] == 0) {
            cursor++;
         }

         if (cursor < 6) {
            int g = cursor++;
            if (lengths[g] > 0) {
               C_93396801 wr = C_96603444.m_23865043().m_74061400();
               ((ParticleJob.Ints)wr).aetheris$appendInts(data[g], lengths[g]);
            }
         }
      }
   }

   public static void endRender() {
      active = false;
   }

   private static void work() {
      C_93396801 wr = new C_93396801(262144);
      int handled = 0;

      while (true) {
         int want = requested;
         if (requested == handled) {
            LockSupport.park();
         } else {
            try {
               build(wr);
            } catch (Throwable var4) {
               error = var4;
            }

            handled = want;
            done = want;
         }
      }
   }

   private static void build(C_93396801 wr) {
      C_42232651 v = view;
      float pt = partialTicks;
      foreign = false;

      for (int g = 0; g < 6; g++) {
         lengths[g] = 0;
         C_47540058[] s = snapshot[g];
         int i = 0;

         for (int n = sizes[g]; i < n; i++) {
            if (!GAME_CLASS.get(s[i].getClass())) {
               foreign = true;
               return;
            }
         }
      }

      for (int g = 0; g < 6; g++) {
         int nx = sizes[g];
         lengths[g] = 0;
         if (nx != 0) {
            C_47540058[] s = snapshot[g];
            wr.m_90389466(7, C_90362304.f_53443463);

            try {
               for (int i = 0; i < nx; i++) {
                  C_47540058 fx = s[i];
                  float scale = CULL ? ParticleCull.scale(fx) : 0.0F;
                  if (CHECK) {
                     float[] cs = checkScales[g];
                     if (cs == null || cs.length < nx) {
                        checkScales[g] = cs = new float[Math.max(nx, 64)];
                     }

                     cs[i] = scale;
                  }

                  if (!CULL || ParticleCull.visible(fx, pt, scale, planes)) {
                     fx.m_32469004(wr, v, pt, rotX, rotXZ, rotZ, rotYZ, rotXY);
                  }
               }
            } finally {
               wr.m_21091689();
            }

            int var17 = wr.m_34710145() * 7;
            int[] out = data[g];
            if (out == null || out.length < var17) {
               data[g] = out = new int[Math.max(var17, out == null ? 4096 : out.length * 2)];
            }

            ((ParticleJob.Ints)wr).aetheris$copyInts(out, var17);
            lengths[g] = var17;
         }
      }
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + jobs + "," + used + "," + waitNanos / 1000L + "," + checkedInts + "," + mismatches + "," + planesChanged;
      checkedInts = 0L;
      jobs = 0L;
      used = 0L;
      waitNanos = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 >>> row & 1) != 0;
      }

      return fields;
   }

   static {
      WorldEnd.onLeave(ParticleJob::worldLeft);
   }

   public interface Ints {
      void aetheris$appendInts(int[] var1, int var2);

      void aetheris$copyInts(int[] var1, int var2);
   }

   public interface Layers {
      List<C_47540058>[][] aetheris$fxLayers();
   }
}
