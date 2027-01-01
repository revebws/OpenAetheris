package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.AetherisClient;

public final class WaitSpins {
   private static final Long WORKER_US = Long.getLong("aetheris.arc.workerSpinUs");
   private static final Long CLIENT_US = Long.getLong("aetheris.arc.clientSpinUs");
   private static final String CLIENT_LONG = System.getProperty("aetheris.arc.clientLongSpin");
   private static ArcRenderer tuned;

   private WaitSpins() {
   }

   static void apply(ArcRenderer r) {
      if (r != null && r != tuned && (WORKER_US != null || CLIENT_US != null || CLIENT_LONG != null)) {
         tuned = r;
         StringBuilder b = new StringBuilder();
         if (WORKER_US != null && !WorkerSpin.AB) {
            b.append(" worker ").append(WORKER_US).append(" us: ").append(r.tune(11, WORKER_US) ? "set" : "not available");
         }

         if (CLIENT_US != null) {
            b.append(" client ").append(CLIENT_US).append(" us: ").append(r.tune(13, CLIENT_US) ? "set" : "not available");
         }

         if (CLIENT_LONG != null) {
            boolean on = Boolean.parseBoolean(CLIENT_LONG);
            b.append(" client long spin ").append(on ? "on" : "off").append(": ").append(r.tune(14, on ? 1L : 0L) ? "set" : "not available");
         }

         AetherisClient.LOGGER.info("[threads] wait spins:{}", b);
      }
   }
}
