package dev.aetheris.mc189.perf.chunk;

import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import java.util.Iterator;
import java.util.Queue;
import java.util.Set;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_68333747;

public final class ChunkFeed {
   private static final long UPLOAD_MIN_NS = Math.max(0, PerfConfig.integer("aetheris.chunkfeed.uploadUs", 500)) * 1000L;
   private static final long QUEUE_MAX_NS = Math.max(0, PerfConfig.integer("aetheris.chunkfeed.queueUs", 500)) * 1000L;
   private static final boolean SCHED = Opt.enabled("chunksched");
   private static final int WORKERS = SCHED ? ChunkSched.WORKERS : 2;
   public static final int QUEUE_TARGET = Math.max(1, Math.min(100, PerfConfig.integer("aetheris.chunkfeed.queue", 8 * WORKERS)));

   private ChunkFeed() {
   }

   public static boolean update(C_17334338 dispatcher, Queue<C_10443251> compileQueue, Set<C_68333747> toUpdate, long finishTimeNano) {
      long now = System.nanoTime();
      long uploadEnd = SCHED ? ChunkSched.uploadDeadline(finishTimeNano) : finishTimeNano;
      uploadEnd = Math.max(uploadEnd, now + UPLOAD_MIN_NS);
      boolean uploaded = dispatcher.m_53592476(uploadEnd);
      if (!toUpdate.isEmpty()) {
         long queueEnd = System.nanoTime() + QUEUE_MAX_NS;
         Iterator<C_68333747> it = toUpdate.iterator();

         while (it.hasNext()) {
            C_68333747 chunk = it.next();
            if (!dispatcher.m_33532799(chunk)) {
               break;
            }

            chunk.m_53687520(false);
            it.remove();
            long t = System.nanoTime();
            if (t >= finishTimeNano && (compileQueue.size() >= QUEUE_TARGET || t >= queueEnd)) {
               break;
            }
         }
      }

      return uploaded;
   }
}
