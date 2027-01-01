package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

public final class FrameTrace {
   private static final String FILE = System.getProperty("aetheris.diag.trace", "");
   public static final boolean ON = !FILE.isEmpty();
   private static final int CAP = 1048576;
   private static final int MASK = 1048575;
   private static long[] end;
   private static int[] begin;
   private static int[] tick;
   private static int[] show;
   private static int[] confirm;
   private static int[] flags;
   private static int[] run;
   private static long lastCycles = -1L;
   private static long count;
   private static int curBegin;
   private static long curTick;
   private static long tickStart;
   private static boolean written;
   private static final long AUTO_START = Long.getLong("aetheris.diag.trace.start", -1L);
   private static final long AUTO_SECS = Long.getLong("aetheris.diag.trace.secs", 30L);
   private static long autoFrom;
   private static long autoTo;

   private FrameTrace() {
   }

   private static void ensure() {
      if (end == null) {
         end = new long[1048576];
         begin = new int[1048576];
         tick = new int[1048576];
         show = new int[1048576];
         confirm = new int[1048576];
         flags = new int[1048576];
         run = new int[1048576];
      }
   }

   public static void beginFrame(long ns) {
      curBegin = (int)Math.min(2147483647L, ns);
   }

   public static void tickStart() {
      tickStart = System.nanoTime();
   }

   public static void tickEnd() {
      if (tickStart != 0L) {
         curTick = curTick + (System.nanoTime() - tickStart);
         tickStart = 0L;
      }
   }

   public static void frame(long endNanos, long showNs, long confirmNs, int frameFlags) {
      ensure();
      int i = (int)(count & 1048575L);
      end[i] = endNanos;
      begin[i] = curBegin;
      tick[i] = (int)Math.min(2147483647L, curTick);
      show[i] = (int)Math.min(2147483647L, showNs);
      confirm[i] = (int)Math.min(2147483647L, confirmNs);
      flags[i] = frameFlags;
      long cycles = ThreadCycles.now();
      run[i] = cycles >= 0L && lastCycles >= 0L ? (int)Math.min(2147483647L, cycles - lastCycles >> 10) : -1;
      lastCycles = cycles;
      count++;
      curBegin = 0;
      curTick = 0L;
      if (AUTO_START >= 0L && !written) {
         if (autoFrom == 0L) {
            long jvmStart = System.nanoTime() - ManagementFactory.getRuntimeMXBean().getUptime() * 1000000L;
            autoFrom = jvmStart + AUTO_START * 1000000000L;
            autoTo = autoFrom + AUTO_SECS * 1000000000L;
         }

         if (endNanos >= autoTo) {
            dump(autoFrom, autoTo);
         }
      }
   }

   public static void dump(long from, long to) {
      if (!written && end != null) {
         written = true;
         long first = Math.max(0L, count - 1048576L);
         int n = 0;

         for (long k = first; k < count; k++) {
            long e = end[(int)(k & 1048575L)];
            if (e >= from && e < to) {
               n++;
            }
         }

         ByteBuffer b = ByteBuffer.allocate(n * 32).order(ByteOrder.LITTLE_ENDIAN);

         for (long kx = first; kx < count; kx++) {
            int i = (int)(kx & 1048575L);
            if (end[i] >= from && end[i] < to) {
               b.putLong(end[i]).putInt(begin[i]).putInt(tick[i]).putInt(show[i]).putInt(confirm[i]).putInt(flags[i]).putInt(run[i]);
            }
         }

         b.flip();

         try (FileChannel ch = FileChannel.open(Paths.get(FILE), StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            while (b.hasRemaining()) {
               ch.write(b);
            }

            AetherisClient.LOGGER
               .info("[frametrace] {} frames written to {}; cycles per ns {}", n, FILE, String.format(Locale.ROOT, "%.4f", ThreadCycles.perNanosecond(10)));
         } catch (IOException var13) {
            AetherisClient.LOGGER.error("[frametrace] cannot write {}", FILE, var13);
         }
      }
   }
}
