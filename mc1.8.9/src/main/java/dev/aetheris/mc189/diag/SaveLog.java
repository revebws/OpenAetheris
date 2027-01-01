package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import net.minecraft.server.MinecraftServer;

public final class SaveLog {
   private static final ThreadMXBean THREADS = ManagementFactory.getThreadMXBean();
   private static long startNs;
   private static long startUnixMs;
   private static long startCpuNs;

   private SaveLog() {
   }

   public static void start() {
      startUnixMs = System.currentTimeMillis();
      startNs = System.nanoTime();
      startCpuNs = THREADS.getCurrentThreadCpuTime();
   }

   public static void end(MinecraftServer server, boolean dontLog) {
      long wallUs = (System.nanoTime() - startNs) / 1000L;
      long cpuUs = (THREADS.getCurrentThreadCpuTime() - startCpuNs) / 1000L;
      AetherisClient.LOGGER
         .info("[diag] world save at unix {} ms (tick {}, unlogged {}): {} us, thread CPU {} us", startUnixMs, server.m_84943086(), dontLog, wallUs, cpuUs);
   }
}
