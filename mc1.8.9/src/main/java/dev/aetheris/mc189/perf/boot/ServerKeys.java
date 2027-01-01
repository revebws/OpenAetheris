package dev.aetheris.mc189.perf.boot;

import java.security.KeyPair;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

public interface ServerKeys {
   FutureTask<KeyPair> aetheris$keys();

   static FutureTask<KeyPair> make(Callable<KeyPair> maker) {
      FutureTask<KeyPair> keys = new FutureTask<>(maker);
      Thread t = new Thread(keys, "Aetheris server keys");
      t.setDaemon(true);
      t.start();
      return keys;
   }

   static KeyPair await(FutureTask<KeyPair> keys) {
      boolean interrupted = false;

      try {
         while (true) {
            try {
               return keys.get();
            } catch (InterruptedException var7) {
               interrupted = true;
            } catch (ExecutionException var8) {
               throw new IllegalStateException("no keys for this world", var8.getCause());
            }
         }
      } finally {
         if (interrupted) {
            Thread.currentThread().interrupt();
         }
      }
   }
}
