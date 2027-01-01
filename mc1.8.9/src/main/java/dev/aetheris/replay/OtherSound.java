package dev.aetheris.replay;

import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.ProcessBuilder.Redirect;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public final class OtherSound {
   static final int RATE = 48000;
   static final int AAC = 1024;
   private static final String END = ".aac";
   private static final long SAME_CLOCK = 1000000000L;
   private static final long WRITTEN_NANOS = 1800000000L;
   private static final AtomicInteger FOLDERS = new AtomicInteger();
   private final File folder;
   private final int keepSeconds;
   private final Consumer<OtherSound> begun;
   private final Consumer<String> failed;
   private final Thread thread;
   private Process process;
   private boolean stopped;
   private int holds;
   private volatile Long start;

   public static boolean possible() {
      return System.getProperty("os.name", "").startsWith("Windows") && VideoEncoder.available();
   }

   public OtherSound(File folder, int keepSeconds, Consumer<OtherSound> begun, Consumer<String> failed) {
      this.folder = folder;
      this.keepSeconds = keepSeconds;
      this.begun = begun;
      this.failed = failed;
      this.thread = new Thread(this::run, "Aetheris other sound");
      this.thread.setDaemon(true);
      this.thread.start();
   }

   public static OtherSound beside(Recording rec, Consumer<String> failed) {
      return new OtherSound(rec.dir, 0, sound -> RecordingStore.hasSound(rec, sound.start - rec.clock), failed);
   }

   public static OtherSound forBuffer(int seconds, Consumer<String> failed) {
      return new OtherSound(bufferFolder(), seconds + 60, sound -> {}, failed);
   }

   public Long start() {
      return this.start;
   }

   private void run() {
      String why = null;

      try {
         File program = VideoEncoder.locate();
         Process p;
         synchronized (this) {
            if (this.stopped) {
               return;
            }

            p = this.process = new ProcessBuilder(program.getAbsolutePath()).redirectErrorStream(true).start();
         }

         p.getOutputStream().write((this.settings() + "\n").getBytes(StandardCharsets.UTF_8));
         p.getOutputStream().flush();
         BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));

         String line;
         try {
            while ((line = in.readLine()) != null) {
               if (line.startsWith("start ")) {
                  this.start = clock(Long.parseLong(line.substring(6).trim()), System.nanoTime());
                  this.begun.accept(this);
               } else if (line.startsWith("error ")) {
                  why = line.substring(6);
               } else {
                  ReplayHost.get().info("Other programs' sound: " + line);
               }
            }
         } catch (Throwable var8) {
            try {
               in.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }

            throw var8;
         }

         in.close();
         if (why == null && !this.stopped()) {
            why = VideoEncoder.describeExit(p.waitFor());
         }
      } catch (RuntimeException | IOException var10) {
         why = var10.getMessage() == null ? var10.toString() : var10.getMessage();
      } catch (InterruptedException var11) {
         Thread.currentThread().interrupt();
      }

      if (why != null && !this.stopped()) {
         this.failed.accept(why);
      }
   }

   static long clock(long said, long now) {
      long since = now - said;
      return since >= 0L && since < 1000000000L ? said : now;
   }

   private String settings() {
      JsonObject o = new JsonObject();
      o.addProperty("listen", this.folder.getAbsolutePath());
      String only = System.getProperty("aetheris.othersound.only", "");
      if (only.isEmpty()) {
         o.addProperty("without", ProcessHandle.current().pid());
      } else {
         o.addProperty("only", Long.parseLong(only));
      }

      if (this.keepSeconds > 0) {
         o.addProperty("keep_seconds", this.keepSeconds);
      }

      return o.toString();
   }

   private synchronized boolean stopped() {
      return this.stopped;
   }

   public void stop() {
      Process p;
      synchronized (this) {
         this.stopped = true;
         p = this.process;
      }

      if (p != null) {
         try {
            try (OutputStream out = p.getOutputStream()) {
               out.write(69);
            } catch (IOException var8) {
            }

            if (!p.waitFor(4L, TimeUnit.SECONDS)) {
               p.destroyForcibly();
            }
         } catch (InterruptedException var9) {
            p.destroyForcibly();
            Thread.currentThread().interrupt();
         }
      }
   }

   public synchronized void hold() {
      this.holds++;
   }

   public void into(Recording rec, Long to) {
      try {
         if (to != null) {
            while (System.nanoTime() - to < 1800000000L && !this.stopped()) {
               Thread.sleep(50L);
            }

            if (this.stopped()) {
               this.stop();
            }

            if (this.copy(rec.clock, to, rec.dir) > 0) {
               RecordingStore.hasSound(rec, this.start - rec.clock);
            }

            return;
         }
      } catch (InterruptedException var17) {
         Thread.currentThread().interrupt();
         return;
      } finally {
         synchronized (this) {
            this.holds--;
            this.notifyAll();
         }
      }
   }

   public void drop() {
      this.stop();
      synchronized (this) {
         try {
            long until = System.nanoTime() + 60000000000L;

            while (this.holds > 0 && System.nanoTime() < until) {
               this.wait(1000L);
            }
         } catch (InterruptedException var5) {
            Thread.currentThread().interrupt();
         }
      }

      clear(this.folder);
   }

   static TreeMap<Long, File> pieces(File folder) {
      TreeMap<Long, File> found = new TreeMap<>();
      File[] files = folder.listFiles((d, name) -> name.endsWith(".aac"));
      if (files != null) {
         for (File f : files) {
            String number = f.getName().substring(0, f.getName().length() - ".aac".length());
            if (!number.isEmpty() && number.length() < 16 && number.chars().allMatch(c -> c >= 48 && c <= 57)) {
               found.put(Long.parseLong(number), f);
            }
         }
      }

      return found;
   }

   public int copy(long from, long to, File into) {
      Long begin = this.start;
      if (begin == null) {
         return 0;
      } else {
         TreeMap<Long, File> all = pieces(this.folder);
         long first = aacFrame(from - begin) - 8L;
         Long under = all.floorKey(first);
         int n = 0;

         for (Entry<Long, File> e : all.tailMap(under == null ? Long.MIN_VALUE : under, true).entrySet()) {
            if (e.getKey() > aacFrame(to - begin) + 8L) {
               break;
            }

            try {
               Files.copy(e.getValue().toPath(), new File(into, e.getValue().getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
               n++;
            } catch (IOException var15) {
               ReplayHost.get().warn("A piece of the other programs' sound could not be kept", var15);
            }
         }

         return n;
      }
   }

   private static long aacFrame(long nanos) {
      return Math.floorDiv(sample(nanos), 1024);
   }

   static long sample(long nanos) {
      return Math.floorDiv(nanos, 1000000000L) * 48000L + Math.floorMod(nanos, 1000000000L) * 48000L / 1000000000L;
   }

   public static boolean in(Recording rec) {
      return rec.otherSound != null && !pieces(rec.dir).isEmpty();
   }

   private static File bufferRoot() {
      return new File(ReplayHost.get().gameDir(), "aetheris/sound-buffer");
   }

   private static File bufferFolder() {
      File mine = new File(bufferRoot(), ProcessHandle.current().pid() + "-" + FOLDERS.incrementAndGet());
      mine.mkdirs();
      return mine;
   }

   public static void sweep() {
      File[] old = bufferRoot().listFiles(File::isDirectory);
      if (old != null) {
         long own = ProcessHandle.current().pid();

         for (File f : old) {
            String name = f.getName();

            try {
               long pid = Long.parseLong(name.substring(0, Math.max(0, name.indexOf(45))));
               if (pid != own && ProcessHandle.of(pid).isEmpty()) {
                  clear(f);
               }
            } catch (NumberFormatException var10) {
            }
         }
      }
   }

   static void clear(File folder) {
      pieces(folder).values().forEach(File::delete);
      folder.delete();
   }

   public static final class Reader implements AudioMix.Others, Closeable {
      private final double speed;
      private final float volume;
      private Process process;
      private InputStream in;
      private double at;
      private final float[] before = new float[2];
      private final float[] after = new float[2];
      private final byte[] block = new byte[16384];
      private int used;
      private int filled;

      public Reader(Recording rec, long from, long nanos, double speed, float volume) {
         this.speed = speed;
         this.volume = volume;
         Long begun = rec.otherSound;

         try {
            if (begun == null || OtherSound.pieces(rec.dir).isEmpty()) {
               return;
            }

            JsonObject o = new JsonObject();
            o.addProperty("hear", rec.dir.getAbsolutePath());
            o.addProperty("from", OtherSound.sample(from - begun));
            o.addProperty("count", OtherSound.sample(nanos) + 48000L);
            this.process = new ProcessBuilder(VideoEncoder.locate().getAbsolutePath()).redirectError(Redirect.DISCARD).start();

            try (OutputStream out = this.process.getOutputStream()) {
               out.write((o + "\n").getBytes(StandardCharsets.UTF_8));
            }

            this.in = this.process.getInputStream();
            StringBuilder line = new StringBuilder();

            int c;
            while ((c = this.in.read()) != 10) {
               if (c < 0 || line.length() > 500) {
                  throw new IOException("the program ended: " + line);
               }

               line.append((char)c);
            }

            if (!line.toString().trim().equals("ready")) {
               throw new IOException(line.toString());
            }

            this.next();
            this.next();
         } catch (IOException var16) {
            this.broken(var16);
         }
      }

      private void broken(IOException e) {
         ReplayHost.get().warn("Export: the other programs' sound cannot be read", e);
         this.close();
      }

      private void next() throws IOException {
         if (this.filled - this.used < 4) {
            int rest = this.filled - this.used;
            System.arraycopy(this.block, this.used, this.block, 0, rest);
            this.used = 0;
            this.filled = rest;

            while (this.filled < 4) {
               int n = this.in.read(this.block, this.filled, this.block.length - this.filled);
               if (n < 0) {
                  throw new EOFException("it ended early");
               }

               this.filled += n;
            }
         }

         this.before[0] = this.after[0];
         this.before[1] = this.after[1];
         this.after[0] = (short)(this.block[this.used] & 255 | this.block[this.used + 1] << 8) / 32768.0F;
         this.after[1] = (short)(this.block[this.used + 2] & 255 | this.block[this.used + 3] << 8) / 32768.0F;
         this.used += 4;
      }

      @Override
      public void add(float[] mix, int frames) {
         if (this.in != null) {
            try {
               for (int i = 0; i < frames; i++) {
                  while (this.at >= 1.0) {
                     this.at--;
                     this.next();
                  }

                  float f = (float)this.at;
                  mix[i * 2] = mix[i * 2] + (this.before[0] + (this.after[0] - this.before[0]) * f) * this.volume;
                  mix[i * 2 + 1] = mix[i * 2 + 1] + (this.before[1] + (this.after[1] - this.before[1]) * f) * this.volume;
                  this.at = this.at + this.speed;
               }
            } catch (IOException var5) {
               this.broken(var5);
            }
         }
      }

      @Override
      public void close() {
         this.in = null;
         Arrays.fill(this.after, 0.0F);
         if (this.process != null) {
            this.process.destroyForcibly();
            this.process = null;
         }
      }
   }
}
