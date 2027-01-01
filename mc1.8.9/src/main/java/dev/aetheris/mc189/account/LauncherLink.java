package dev.aetheris.mc189.account;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.mc189.AetherisClient;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.ProcessBuilder.Redirect;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public final class LauncherLink {
   private static final String EXE = told("aetheris.launcher", "AETHERIS_LAUNCHER");
   private static final String DATA = told("aetheris.launcher.data", "AETHERIS_LAUNCHER_DATA");
   private static final long ANSWER_MILLIS = 30000L;
   private static final long SIGN_IN_MILLIS = 1200000L;
   private static final int MOST_WAITING = 16;
   private final List<String> command;
   private final long answerMillis;
   private final long signInMillis;
   private final AtomicInteger ids = new AtomicInteger();
   private Map<Integer, CompletableFuture<JsonObject>> pending = new ConcurrentHashMap<>();
   private volatile Consumer<JsonObject> events = e -> {};
   private Process process;
   private OutputStream in;
   private int unanswered;

   public LauncherLink() {
      this(List.of(EXE, "--account-service", "--data-dir", DATA), 30000L, 1200000L);
   }

   LauncherLink(List<String> command, long answerMillis, long signInMillis) {
      this.command = command;
      this.answerMillis = answerMillis;
      this.signInMillis = signInMillis;
   }

   private static String told(String property, String variable) {
      String value = System.getProperty(property, System.getenv(variable));
      return value == null ? "" : value;
   }

   public static boolean available() {
      return !EXE.isEmpty() && new File(EXE).isFile();
   }

   public void onEvent(Consumer<JsonObject> listener) {
      this.events = listener;
   }

   public synchronized CompletableFuture<JsonObject> call(String op, JsonObject args) {
      CompletableFuture<JsonObject> f = new CompletableFuture<>();

      try {
         this.ensureStarted();
         if (this.pending.size() >= 16) {
            f.completeExceptionally(new TimeoutException("the launcher has not answered " + this.pending.size() + " requests"));
            return f;
         }

         int id = this.ids.incrementAndGet();
         JsonObject req = args == null ? new JsonObject() : args;
         req.addProperty("id", id);
         req.addProperty("op", op);
         this.pending.put(id, f);
         Process p = this.process;
         Map<Integer, CompletableFuture<JsonObject>> asked = this.pending;
         int before = this.unanswered;
         long limit = "signin".equals(op) ? this.signInMillis : this.answerMillis;
         CompletableFuture.delayedExecutor(limit, TimeUnit.MILLISECONDS).execute(() -> {
            if (asked.remove(id) != null) {
               this.noAnswer(p, op, before);
               f.completeExceptionally(new TimeoutException("no answer to " + op));
            }
         });
         this.in.write((req + "\n").getBytes(StandardCharsets.UTF_8));
         this.in.flush();
      } catch (IOException var11) {
         this.stop();
         f.completeExceptionally(var11);
      }

      return f;
   }

   private synchronized void noAnswer(Process p, String op, int before) {
      if (p == this.process) {
         if (before >= this.unanswered) {
            this.unanswered++;
         }

         if (this.unanswered >= 2 || "cancel".equals(op) || "signin".equals(op)) {
            AetherisClient.LOGGER.warn("The launcher's account service does not answer, closing it");
            this.stop();
         }
      }
   }

   private synchronized void answered(Process p) {
      if (p == this.process) {
         this.unanswered = 0;
      }
   }

   private void ensureStarted() throws IOException {
      if (this.process == null || !this.process.isAlive()) {
         if (!this.command.get(0).isEmpty() && new File(this.command.get(0)).isFile()) {
            ProcessBuilder pb = new ProcessBuilder(this.command);
            pb.redirectError(Redirect.DISCARD);
            this.process = pb.start();
            this.unanswered = 0;
            this.in = this.process.getOutputStream();
            Process p = this.process;
            Map<Integer, CompletableFuture<JsonObject>> asked = new ConcurrentHashMap<>();
            this.pending = asked;
            Thread reader = new Thread(() -> this.read(p, asked), "Aetheris account service");
            reader.setDaemon(true);
            reader.start();
         } else {
            throw new IOException("the game was not started by the Aetheris launcher");
         }
      }
   }

   private void read(Process p, Map<Integer, CompletableFuture<JsonObject>> asked) {
      try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
         label51:
         while (true) {
            JsonObject msg;
            while (true) {
               String line;
               if ((line = r.readLine()) == null) {
                  break label51;
               }

               try {
                  msg = new JsonParser().parse(line).getAsJsonObject();
                  break;
               } catch (RuntimeException var8) {
               }
            }

            this.answered(p);
            if (msg.has("event")) {
               this.events.accept(msg);
            } else if (msg.has("id")) {
               CompletableFuture<JsonObject> f = asked.remove(msg.get("id").getAsInt());
               if (f != null) {
                  f.complete(msg);
               }
            }
         }
      } catch (RuntimeException | IOException var10) {
         AetherisClient.LOGGER.debug("Account service closed", var10);
      }

      IOException gone = new IOException("the launcher's account service stopped");

      for (CompletableFuture<JsonObject> f : asked.values()) {
         f.completeExceptionally(gone);
      }

      asked.clear();
   }

   public synchronized void stop() {
      if (this.process != null) {
         try {
            this.in.close();
         } catch (IOException var3) {
         }

         Process p = this.process;
         this.process = null;
         Thread killer = new Thread(() -> {
            try {
               if (!p.waitFor(3L, TimeUnit.SECONDS)) {
                  p.destroy();
               }
            } catch (InterruptedException var2x) {
               p.destroy();
            }
         }, "Aetheris account service stop");
         killer.setDaemon(true);
         killer.start();
      }
   }
}
