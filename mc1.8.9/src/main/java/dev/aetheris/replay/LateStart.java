package dev.aetheris.replay;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class LateStart {
   private volatile CompletableFuture<Boolean> question;
   private volatile boolean closed;

   public boolean ask(long millis) {
      CompletableFuture<Boolean> q = new CompletableFuture<>();
      this.question = q;
      if (this.closed) {
         return false;
      } else {
         try {
            return q.get(millis, TimeUnit.MILLISECONDS);
         } catch (TimeoutException var5) {
         } catch (InterruptedException var6) {
            Thread.currentThread().interrupt();
         } catch (ExecutionException var7) {
            throw new IllegalStateException(var7);
         }

         q.complete(false);
         return q.join();
      }
   }

   public boolean asked() {
      return this.question != null;
   }

   public boolean answer(boolean can) {
      CompletableFuture<Boolean> q = this.question;
      this.question = null;
      return q != null && q.complete(can) && can;
   }

   public void close() {
      this.closed = true;
      this.answer(false);
   }
}
