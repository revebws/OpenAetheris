package dev.aetheris.mc1710.bench;

import dev.aetheris.mc1710.mixin.ShownFpsAccessor;
import dev.aetheris.mc1710.perf.present.PresentDefer;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class FpsLog {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final long ROW_NANOS = 1000000000L;
   private static final FpsLog.Game MINECRAFT = new FpsLog.Game() {
      @Override
      public int f3() {
         return ShownFpsAccessor.aetheris$shownFps();
      }

      @Override
      public int players() {
         C_34399650 world = Minecraft.m_20213497().f_26407825;
         return world == null ? -1 : world.f_51003174.size();
      }

      @Override
      public int entities() {
         C_34399650 world = Minecraft.m_20213497().f_26407825;
         return world == null ? -1 : world.f_97717459.size();
      }
   };
   private final FpsLog.Game game;
   private final BufferedWriter csv;
   private final FileChannel frames;
   private final ByteBuffer buf = ByteBuffer.allocateDirect(65536).order(ByteOrder.LITTLE_ENDIAN);
   private long rowStart;
   private long lastRendered;
   private int rendered;
   private int loops;
   private long framesTotal;
   private long presentsAtRow;
   private long swapNanosAtRow;
   private long waitNanosAtRow;
   private boolean failed;

   FpsLog(Path file, FpsLog.Game game) throws IOException {
      this.game = game;
      Path parent = file.toAbsolutePath().getParent();
      if (parent != null) {
         Files.createDirectories(parent);
      }

      this.csv = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
      this.csv.write("unix_ms,dt_ms,rendered,presents,loop,f3,f3_loop,frames_total,swap_us,wait_us,interval_us,counted_by,players,entities\n");
      this.csv.flush();
      this.frames = FileChannel.open(Paths.get(file + ".frames"), StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
   }

   public static FpsLog createIfRequested() {
      String path = System.getProperty("aetheris.fpslog");
      if (path != null && !path.trim().isEmpty()) {
         try {
            FpsLog log = new FpsLog(Paths.get(path.trim()), MINECRAFT);
            LOGGER.info("[fpslog] writing per-second frame counts to {}", path.trim());
            return log;
         } catch (IOException var2) {
            LOGGER.error("[fpslog] cannot write {}", path, var2);
            return null;
         }
      } else {
         return null;
      }
   }

   public void onLoop(long now, boolean previousRendered) {
      if (previousRendered && !AetherisClient.gpuCounts()) {
         if (this.lastRendered != 0L) {
            if (this.buf.remaining() < 4) {
               this.flushFrames();
            }

            this.buf.putInt((int)Math.min(2147483647L, Math.max(0L, now - this.lastRendered)));
            this.framesTotal++;
         }

         this.lastRendered = now;
         if (this.rowStart != 0L) {
            this.rendered++;
         }
      }

      if (this.rowStart == 0L) {
         this.rowStart = now;
         this.loops = 1;
      } else {
         if (now - this.rowStart >= 1000000000L) {
            this.writeRow(now);
         }

         this.loops++;
      }
   }

   public void onRenderedFrame(long endNanos) {
      if (this.lastRendered != 0L) {
         if (this.buf.remaining() < 4) {
            this.flushFrames();
         }

         this.buf.putInt((int)Math.min(2147483647L, Math.max(0L, endNanos - this.lastRendered)));
         this.framesTotal++;
      }

      this.lastRendered = endNanos;
      if (this.rowStart != 0L) {
         this.rendered++;
      }
   }

   private void writeRow(long now) {
      if (!this.failed) {
         int f3 = this.game.f3();
         boolean gpu = PresentDefer.countsGpuFrames();
         long presents = this.loops;
         double swapUs = -1.0;
         double waitUs = -1.0;
         long intervalUs = -1L;
         int f3Loop = f3;
         if (ArcFrame.full()) {
            presents = ArcFrame.presentsTotal() - this.presentsAtRow;
         } else if (gpu) {
            presents = PresentDefer.presents() - this.presentsAtRow;
            swapUs = presents > 0L ? (PresentDefer.swapNanos() - this.swapNanosAtRow) / 1000.0 / presents : 0.0;
            waitUs = this.rendered > 0 ? (PresentDefer.fenceWaitNanos() - this.waitNanosAtRow) / 1000.0 / this.rendered : 0.0;
            intervalUs = PresentDefer.intervalNanos() / 1000L;
            f3Loop = PresentDefer.lastLoopFrames() >= 0 ? PresentDefer.lastLoopFrames() : f3;
         }

         String row = String.format(
            Locale.ROOT,
            "%d,%.3f,%d,%d,%d,%d,%d,%d,%.2f,%.3f,%d,%s,%d,%d%n",
            System.currentTimeMillis(),
            (now - this.rowStart) / 1000000.0,
            this.rendered,
            presents,
            this.loops,
            f3,
            f3Loop,
            this.framesTotal,
            swapUs,
            waitUs,
            intervalUs,
            AetherisClient.gpuCounts() ? "gpu" : "loop",
            this.game.players(),
            this.game.entities()
         );
         this.presentsAtRow = ArcFrame.full() ? ArcFrame.presentsTotal() : PresentDefer.presents();
         this.swapNanosAtRow = PresentDefer.swapNanos();
         this.waitNanosAtRow = PresentDefer.fenceWaitNanos();
         this.flushFrames();

         try {
            this.csv.write(row);
            this.csv.flush();
         } catch (IOException var16) {
            this.failed = true;
            LOGGER.error("[fpslog] row write failed", var16);
         }

         this.rowStart = now;
         this.rendered = 0;
         this.loops = 0;
      }
   }

   private void flushFrames() {
      this.buf.flip();

      try {
         while (this.buf.hasRemaining()) {
            this.frames.write(this.buf);
         }
      } catch (IOException var2) {
         this.failed = true;
         LOGGER.error("[fpslog] frame write failed", var2);
      }

      this.buf.clear();
   }

   public interface Game {
      int f3();

      int players();

      int entities();
   }
}
