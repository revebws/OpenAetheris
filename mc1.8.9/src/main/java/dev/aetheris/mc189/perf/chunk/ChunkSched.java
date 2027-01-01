package dev.aetheris.mc189.perf.chunk;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.PerfConfig;
import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_94152763;
import net.minecraft.unmapped.C_95807626;

public final class ChunkSched {
   private static final int CORES = Runtime.getRuntime().availableProcessors();
   public static final int WORKERS = Math.max(1, Math.min(PerfConfig.integer("aetheris.chunksched.workers", Math.min(6, CORES - 2)), 12));
   public static final int BUILDERS = Math.max(5, WORKERS + 3);
   private static final long UPLOAD_BUDGET_NS = Math.max(0, PerfConfig.integer("aetheris.chunksched.uploadBudgetUs", 1500)) * 1000L;
   private static final boolean ASYNC_NEAR = PerfConfig.bool("aetheris.chunksched.asyncNear", true);
   private static final LinkedBlockingQueue<C_10443251> URGENT = new LinkedBlockingQueue<>();
   private static Thread urgentThread;
   private static final ArrayList<C_68333747> NEAR = new ArrayList<>();

   private ChunkSched() {
   }

   public static boolean updateNear(C_17334338 dispatcher, C_68333747 chunk) {
      if (!ASYNC_NEAR) {
         return dispatcher.m_95706872(chunk);
      } else {
         ensureThread(dispatcher);
         chunk.m_93895693().lock();

         boolean var3;
         try {
            final C_10443251 task = chunk.m_68642710();
            task.m_09644687(new Runnable() {
               @Override
               public void run() {
                  ChunkSched.URGENT.remove(task);
               }
            });
            URGENT.add(task);
            var3 = true;
         } finally {
            chunk.m_93895693().unlock();
         }

         return var3;
      }
   }

   public static void takenNear(C_68333747 chunk) {
      NEAR.add(chunk);
   }

   public static void unqueueNear(Set<C_68333747> toUpdate) {
      if (!NEAR.isEmpty()) {
         for (int i = 0; i < NEAR.size(); i++) {
            toUpdate.remove(NEAR.get(i));
         }

         NEAR.clear();
      }
   }

   public static void clearUrgent() {
      C_10443251 t;
      while ((t = URGENT.poll()) != null) {
         t.m_04233180();
      }
   }

   public static long uploadDeadline(long vanillaDeadlineNanos) {
      long budgetEnd = System.nanoTime() + UPLOAD_BUDGET_NS;
      return vanillaDeadlineNanos == 0L ? 0L : Math.min(vanillaDeadlineNanos, budgetEnd);
   }

   private static synchronized void ensureThread(C_17334338 dispatcher) {
      if (urgentThread == null) {
         Thread t = new Thread(new ChunkSched.UrgentWorker(dispatcher), "Chunk Batcher (near)");
         t.setDaemon(true);
         urgentThread = t;
         t.start();
         AetherisClient.LOGGER.info("[chunksched] {} chunk workers + 1 near worker, {} buffer sets", WORKERS, BUILDERS);
      }
   }

   private static final class UrgentWorker extends C_94152763 {
      UrgentWorker(C_17334338 dispatcher) {
         super(dispatcher);
      }

      @Override
      public void run() {
         while (true) {
            try {
               this.m_02857117(ChunkSched.URGENT.take());
            } catch (InterruptedException var4) {
               return;
            } catch (Throwable var5) {
               C_95807626 report = C_95807626.m_88527793(var5, "Batching chunks (near)");
               Minecraft mc = Minecraft.m_20213497();
               mc.m_90231421(mc.m_82863806(report));
               return;
            }
         }
      }
   }
}
