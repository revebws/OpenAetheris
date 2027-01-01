package dev.aetheris.replay;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.aetheris.system.SharedMemory;
import dev.aetheris.system.WindowsCalls;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class VideoEncoder {
   private static final String OS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
   private static final boolean LINUX = OS.startsWith("linux");
   public static final String FILE_NAME = LINUX ? "aetheris_encode" : "aetheris_encode.exe";
   public static final String RESOURCE = (LINUX ? "/natives/linux-x64/" : "/natives/windows-x64/") + FILE_NAME;
   private static final int QUEUE = 3;
   private static final int FRAMES = 5;
   private static final int KEPT = 3;
   private static final boolean PIPE = Boolean.getBoolean("aetheris.encoder.pipe");
   private static final boolean NAMED = !"false".equals(System.getProperty("aetheris.encoder.adapter"));
   private static final int TEXTURES = 6;
   private static final int MOST_TEXTURES = 10;
   private static final long TEXTURE_BYTES = 268435456L;
   private static final long LARGE_FRAME = 67108864L;
   private static final Set<String> REFUSED = ConcurrentHashMap.newKeySet();
   private static final int PIECE = 1048576;
   private static final long STUCK_NANOS = 30000000000L;
   public static final String STUCK = "The video encoder does not respond.";
   private static final int DLL_NOT_FOUND = -1073741515;
   public static final String NO_MEDIA_PACK = "Windows is missing the Media Feature Pack. Add it in Settings, Optional features.";
   private final Process process;
   private final File out;
   private final byte[] header;
   private final long stuckNanos;
   private final boolean card;
   private final OutputStream pipe;
   private final BlockingQueue<Object> queue = new ArrayBlockingQueue<>(5);
   private final VideoEncoder.Frame[] frames;
   private final BlockingQueue<VideoEncoder.Frame> free;
   private int made;
   private final SharedMemory memory;
   private final long slotBytes;
   private final CountDownLatch answered = new CountDownLatch(1);
   private volatile boolean shares;
   private volatile VideoEncoder.Textures offered;
   private volatile BlockingQueue<Integer> freeTextures;
   private volatile String again;
   private final String rate;
   private final List<Long> sums = new CopyOnWriteArrayList<>();
   private final Thread writer;
   private final Thread reader;
   private final int frameBytes;
   private volatile String error;
   private volatile boolean ready;
   private volatile long doneBytes = -1L;
   private volatile boolean closed;
   private volatile boolean writing = true;
   private volatile long progress = System.nanoTime();
   private volatile long pipeNanos;
   private final long started = System.nanoTime();
   private volatile long readyNanos;
   private static final Object END = new Object();

   public VideoEncoder(VideoEncoder.Config c) throws IOException {
      this(c, new ProcessBuilder(locate().getAbsolutePath()).redirectErrorStream(true).start(), share(c), 30000000000L);
   }

   public VideoEncoder(VideoEncoder.Config c, Process process, SharedMemory memory, long stuckNanos) {
      this.process = process;
      this.stuckNanos = stuckNanos;
      boolean textures = c.card && c.adapter != 0L && (long)c.width * c.height * 4L <= 67108864L;
      this.card = textures || c.two;
      this.memory = memory;
      this.out = c.out;
      this.pipe = process.getOutputStream();
      this.frameBytes = c.width * c.height * 4;
      this.slotBytes = slotBytes(c);
      this.frames = new VideoEncoder.Frame[frames(c)];
      this.free = new ArrayBlockingQueue<>(this.frames.length);
      JsonObject h = new JsonObject();
      h.addProperty("width", c.width);
      h.addProperty("height", c.height);
      h.addProperty("fps", c.fps);
      h.addProperty("codec", c.codec);
      h.addProperty("hardware", c.hardware);
      h.addProperty("rate_control", c.rateControl);
      h.addProperty("bitrate_kbps", c.bitrateKbps);
      h.addProperty("quality", c.quality);
      h.addProperty("keyframe_frames", c.keyframeFrames);
      h.addProperty("audio", c.audio);
      h.addProperty("audio_rate", 48000);
      h.addProperty("audio_kbps", c.audioKbps);
      h.addProperty("samples", c.samples);
      this.rate = c.codec + " " + c.width + "x" + c.height + " " + c.fps + " " + c.hardware;
      if (REFUSED.contains(this.rate)) {
         h.addProperty("refused", true);
      }

      if (!NAMED) {
         h.addProperty("named", false);
      }

      if (c.adapter != 0L) {
         h.addProperty("adapter", Long.toHexString(c.adapter));
      }

      if (textures) {
         h.addProperty("card", true);
         h.addProperty("textures", (int)Math.max(6L, Math.min(10L, 268435456L / this.frameBytes)));
         if (c.failCard > 0) {
            h.addProperty("fail_card", c.failCard);
         }
      }

      if (c.two) {
         h.addProperty("two", true);
         if (c.secondFails != null) {
            h.addProperty("turns", "always");
            h.addProperty("second_fails", c.secondFails);
            h.addProperty("second_fails_at", c.secondFailsAt);
         }
      }

      if (c.sums) {
         h.addProperty("sums", true);
      }

      if (c.weights != null) {
         JsonArray w = new JsonArray();

         for (float f : c.weights) {
            w.add(new JsonPrimitive(f));
         }

         h.add("weights", w);
         h.addProperty("blend", c.linearBlend ? "linear" : "gamma");
      }

      long handle = this.letRead();
      if (handle != 0L) {
         h.addProperty("shared", handle);
         h.addProperty("shared_slots", this.frames.length);
         h.addProperty("shared_slot_bytes", this.slotBytes);
      } else {
         this.answered.countDown();
      }

      h.addProperty("out", c.out.getAbsolutePath());
      this.header = (h.toString() + "\n").getBytes(StandardCharsets.UTF_8);
      this.reader = new Thread(() -> this.read(process.getInputStream()), "Aetheris encoder output");
      this.reader.setDaemon(true);
      this.reader.start();
      this.writer = new Thread(this::writeLoop, "Aetheris encoder input");
      this.writer.setDaemon(true);
      this.writer.start();
   }

   private static int frames(VideoEncoder.Config c) {
      return 5 + (c.samples > 1 ? 3 : 0);
   }

   private static long slotBytes(VideoEncoder.Config c) {
      return (c.width * c.height * 4L + 4095L) / 4096L * 4096L;
   }

   public static long bytes(VideoEncoder.Config c) {
      return frames(c) * slotBytes(c);
   }

   private static SharedMemory share(VideoEncoder.Config c) {
      try {
         WindowsCalls windows = PIPE ? null : WindowsCalls.open();
         return windows == null ? null : windows.share(bytes(c));
      } catch (LinkageError | RuntimeException var2) {
         ReplayHost.get().warn("No memory shared with the video encoder", var2);
         return null;
      }
   }

   private long letRead() {
      try {
         return this.memory == null ? 0L : this.memory.letRead(this.process.pid());
      } catch (RuntimeException var2) {
         ReplayHost.get().warn("The video encoder cannot read shared memory", var2);
         return 0L;
      }
   }

   private void read(InputStream in) {
      try {
         String line;
         try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            while ((line = r.readLine()) != null) {
               if (line.startsWith("free ")) {
                  this.given(Integer.parseInt(line.substring(5)));
               } else if (line.startsWith("free_texture ")) {
                  this.freeTextures.offer(Integer.parseInt(line.substring(13)));
                  this.went();
               } else if (line.startsWith("image ")) {
                  this.sums.add(Long.parseUnsignedLong(line.substring(6)));
               } else if (!line.startsWith("sum ")) {
                  if (line.equals("shared")) {
                     this.shares = true;
                  }

                  this.answered.countDown();
                  if (line.equals("ready")) {
                     this.readyNanos = System.nanoTime() - this.started;
                     this.ready = true;
                  } else if (line.startsWith("textures ")) {
                     this.offered = textures(line);
                  } else if (line.startsWith("error ")) {
                     this.error = line.substring(6);
                     ReplayHost.get().warn("Video encoder: " + this.error, null);
                  } else if (line.startsWith("again ")) {
                     this.again = line.substring(6);
                     this.error = "The graphics driver failed. Export the video again.";
                     ReplayHost.get().warn("Video encoder: " + this.again, null);
                  } else if (line.startsWith("done ")) {
                     try {
                        this.doneBytes = Long.parseLong(line.substring(5).trim());
                     } catch (NumberFormatException var12) {
                        this.doneBytes = 0L;
                     }
                  } else if (!line.equals("shared") && !line.equals("pipe")) {
                     if (line.startsWith("note the encoder was told ")) {
                        REFUSED.add(this.rate);
                     }

                     ReplayHost.get().info("Video encoder: " + line);
                  }
               }
            }
         } catch (IOException var14) {
         }
      } finally {
         this.answered.countDown();
      }
   }

   private static VideoEncoder.Textures textures(String line) {
      String[] words = line.split(" ");
      long[] handles = new long[words.length - 2];

      for (int i = 0; i < handles.length; i++) {
         handles[i] = Long.parseLong(words[i + 2]);
      }

      return new VideoEncoder.Textures(Long.parseLong(words[1]), handles);
   }

   private void given(int slot) {
      this.free.offer(this.frames[slot]);
      this.went();
   }

   private void went() {
      this.progress = System.nanoTime();
      synchronized (this.queue) {
         this.queue.notifyAll();
      }
   }

   private void writeLoop() {
      byte[] head = new byte[5];
      byte[] piece = null;

      try {
         this.pipe.write(this.header);
         this.pipe.flush();

         while (true) {
            this.writing = false;
            Object o = this.queue.take();
            this.progress = System.nanoTime();
            this.writing = true;
            synchronized (this.queue) {
               this.queue.notifyAll();
            }

            if (o == END) {
               this.pipe.write(69);
               this.pipe.flush();
               this.pipe.close();
               this.writing = false;
               return;
            }

            if (o instanceof VideoEncoder.Frame f) {
               this.answered.await();
               long start = System.nanoTime();
               int flags = f.bottomUp ? 1 : 0;
               head[0] = 86;
               if (this.shares) {
                  putU32(head, 1, flags | 2 | f.slot << 8);
                  this.pipe.write(head);
                  this.pipe.flush();
               } else {
                  putU32(head, 1, flags);
                  this.pipe.write(head);
                  if (piece == null) {
                     piece = new byte[Math.min(1048576, this.frameBytes)];
                  }

                  for (int at = 0; at < this.frameBytes; at += piece.length) {
                     int n = Math.min(piece.length, this.frameBytes - at);
                     f.pixels.get(at, piece, 0, n);
                     this.pipe.write(piece, 0, n);
                     this.progress = System.nanoTime();
                  }

                  this.given(f.slot);
               }

               this.pipeNanos = this.pipeNanos + (System.nanoTime() - start);
            } else if (o instanceof VideoEncoder.Textured t) {
               byte[] message = new byte[13];
               message[0] = 86;
               putU32(message, 1, (t.bottomUp ? 1 : 0) | 4 | t.texture << 8);
               putU32(message, 5, (int)t.ready);
               putU32(message, 9, (int)(t.ready >>> 32));
               this.pipe.write(message);
               this.pipe.flush();
            } else {
               VideoEncoder.Audio a = (VideoEncoder.Audio)o;
               head[0] = 65;
               putU32(head, 1, a.frames);
               this.pipe.write(head);
               byte[] b = new byte[a.frames * 4];
               int i = 0;

               for (int o2 = 0; i < a.frames * 2; o2 += 2) {
                  short s = a.pcm[i];
                  b[o2] = (byte)s;
                  b[o2 + 1] = (byte)(s >> 8);
                  i++;
               }

               this.pipe.write(b);
            }
         }
      } catch (IOException var11) {
         if (!this.closed) {
            this.ended("The video encoder stopped: " + var11.getMessage(), 3000L);
         }
      } catch (InterruptedException var12) {
         Thread.currentThread().interrupt();
      }
   }

   private static void putU32(byte[] b, int at, int v) {
      b[at] = (byte)v;
      b[at + 1] = (byte)(v >> 8);
      b[at + 2] = (byte)(v >> 16);
      b[at + 3] = (byte)(v >> 24);
   }

   private void ended(String otherwise, long waitMillis) {
      try {
         if (this.process.waitFor(waitMillis, TimeUnit.MILLISECONDS)) {
            this.reader.join(1000L);
         }
      } catch (InterruptedException var5) {
         Thread.currentThread().interrupt();
      }

      if (this.error == null) {
         if (this.process.isAlive()) {
            this.error = otherwise;
         } else {
            this.died(this.process.exitValue());
         }
      }
   }

   private void died(int code) {
      if (code < 0 && code != -1073741515) {
         this.failed(describeExit(code));
      } else {
         this.error = describeExit(code);
      }
   }

   private void failed(String message) {
      if (this.card) {
         this.again = message;
      }

      this.error = message;
   }

   public static String describeExit(int code) {
      return code == -1073741515
         ? "Windows is missing the Media Feature Pack. Add it in Settings, Optional features."
         : "The video encoder ended unexpectedly (exit " + (code < 0 ? String.format("0x%08X", code) : code) + ").";
   }

   private boolean stuck(boolean waits) {
      return (this.writing || waits) && System.nanoTime() - this.progress > this.stuckNanos;
   }

   private boolean full() {
      BlockingQueue<Integer> textures = this.freeTextures;
      return textures != null ? textures.isEmpty() : this.made == this.frames.length && this.free.isEmpty();
   }

   private boolean keeps() {
      BlockingQueue<Integer> textures = this.freeTextures;
      return this.made != this.free.size() || textures != null && textures.size() != this.offered.handles.length;
   }

   public boolean behind(long millis) {
      long until = System.nanoTime() + millis * 1000000L;
      synchronized (this.queue) {
         while ((this.queue.remainingCapacity() < 2 || this.full()) && this.error == null && this.process.isAlive()) {
            if (this.stuck(this.full())) {
               this.failed("The video encoder does not respond.");
               return false;
            }

            long left = (until - System.nanoTime()) / 1000000L;
            if (left <= 0L) {
               return true;
            }

            try {
               this.queue.wait(Math.min(left, 100L));
            } catch (InterruptedException var10) {
               Thread.currentThread().interrupt();
               return false;
            }
         }

         return false;
      }
   }

   public long readyNanos() {
      return this.readyNanos;
   }

   public long pipeNanos() {
      return this.pipeNanos;
   }

   public boolean shares() {
      return this.shares;
   }

   public VideoEncoder.Textures offered() {
      return this.offered;
   }

   public long process() {
      return this.process.pid();
   }

   public void use() {
      BlockingQueue<Integer> all = new ArrayBlockingQueue<>(this.offered.handles.length);

      for (int i = 0; i < this.offered.handles.length; i++) {
         all.add(i);
      }

      this.freeTextures = all;
   }

   public boolean textures() {
      return this.freeTextures != null;
   }

   public int texture() {
      BlockingQueue<Integer> textures = this.freeTextures;
      Integer t = textures == null ? null : textures.poll();
      return t == null ? -1 : t;
   }

   public void back(int texture) {
      this.freeTextures.offer(texture);
   }

   public boolean video(int texture, long ready, boolean bottomUp) {
      return this.put(new VideoEncoder.Textured(texture, ready, bottomUp));
   }

   public String again() {
      return this.again;
   }

   public List<Long> sums() {
      return this.sums;
   }

   public VideoEncoder.Frame frame() {
      try {
         while (this.error == null && !this.closed && this.process.isAlive()) {
            VideoEncoder.Frame f = this.free.poll();
            if (f == null && this.made < this.frames.length) {
               f = new VideoEncoder.Frame(
                  this.memory == null ? ByteBuffer.allocateDirect(this.frameBytes) : this.memory.piece(this.made * this.slotBytes, this.frameBytes), this.made
               );
               this.frames[this.made++] = f;
            }

            if (f == null) {
               f = this.free.poll(200L, TimeUnit.MILLISECONDS);
            }

            if (f != null) {
               f.pixels.clear();
               return f;
            }

            if (this.stuck(true)) {
               this.failed("The video encoder does not respond.");
            }
         }
      } catch (InterruptedException var2) {
         Thread.currentThread().interrupt();
      }

      if (this.error == null) {
         this.ended("The export was interrupted.", 0L);
      }

      return null;
   }

   public void back(VideoEncoder.Frame f) {
      this.free.offer(f);
   }

   public boolean video(VideoEncoder.Frame f, boolean bottomUp) {
      f.bottomUp = bottomUp;
      return this.put(f);
   }

   public boolean audio(short[] pcm, int frames) {
      return frames <= 0 || this.put(new VideoEncoder.Audio(pcm, frames));
   }

   private boolean put(Object o) {
      try {
         while (this.error == null && this.process.isAlive()) {
            if (this.queue.offer(o, 200L, TimeUnit.MILLISECONDS)) {
               return true;
            }

            if (this.stuck(false)) {
               this.failed("The video encoder does not respond.");
            }
         }
      } catch (InterruptedException var3) {
         Thread.currentThread().interrupt();
      }

      if (this.error == null) {
         this.ended("The export was interrupted.", 0L);
      }

      return false;
   }

   public String error() {
      return this.error;
   }

   public String finish(long timeoutMs) {
      long until = System.nanoTime() + timeoutMs * 1000000L;

      try {
         if (this.put(END)) {
            while (this.error == null && !this.process.waitFor(200L, TimeUnit.MILLISECONDS)) {
               if (this.stuck(this.keeps())) {
                  this.failed("The video encoder does not respond.");
               } else if (System.nanoTime() - until > 0L) {
                  this.error = "The video encoder did not finish in time.";
               }
            }
         }

         if (this.error == null) {
            this.reader.join(1000L);
            this.writer.join(1000L);
         }
      } catch (InterruptedException var6) {
         Thread.currentThread().interrupt();
         this.ended("The export was interrupted.", 0L);
      }

      this.closed = true;
      if (this.error == null && this.process.exitValue() != 0) {
         this.died(this.process.exitValue());
      }

      if (this.error == null) {
         this.release();
      }

      return this.error;
   }

   private void release() {
      if (this.memory != null) {
         this.memory.close();
      }
   }

   public boolean discard() {
      this.kill();

      try {
         this.process.waitFor(10L, TimeUnit.SECONDS);
         this.writer.join(1000L);
         this.release();

         for (int i = 0; this.out.exists() && !this.out.delete(); i++) {
            if (i == 50) {
               ReplayHost.get().warn("Could not remove the unfinished video " + this.out, null);
               return false;
            }

            Thread.sleep(100L);
         }
      } catch (InterruptedException var2) {
         Thread.currentThread().interrupt();
      }

      return !this.out.exists();
   }

   public void kill() {
      this.closed = true;
      this.queue.clear();
      this.process.destroyForcibly();
      this.writer.interrupt();
   }

   public static File locate() throws IOException {
      String override = System.getProperty("aetheris.encoder");
      if (override != null && !override.isEmpty()) {
         File f = new File(override);
         if (!f.isFile()) {
            throw new IOException("The encoder override does not exist: " + override);
         } else {
            return f;
         }
      } else if (!supported()) {
         throw new IOException("Video export needs Windows or Linux on a 64-bit PC.");
      } else {
         byte[] bytes;
         try (InputStream in = VideoEncoder.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
               throw new IOException("The video encoder is not part of this build.");
            }

            bytes = readAll(in);
         }

         Path root = new File(ReplayHost.get().gameDir(), "aetheris/natives").toPath();
         Path dir = root.resolve(hash(bytes));
         Path file = dir.resolve(FILE_NAME);
         if (Files.isRegularFile(file) && Arrays.equals(Files.readAllBytes(file), bytes)) {
            return file.toFile();
         } else {
            Files.createDirectories(dir);
            Path tmp = Files.createTempFile(dir, "enc-", ".tmp");

            try {
               Files.write(tmp, bytes);
               if (LINUX && !tmp.toFile().setExecutable(true)) {
                  throw new IOException("The video encoder cannot be made executable.");
               }

               Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE);
            } catch (AccessDeniedException | FileAlreadyExistsException var13) {
            } finally {
               Files.deleteIfExists(tmp);
            }

            if (!Arrays.equals(Files.readAllBytes(file), bytes)) {
               throw new IOException("The video encoder is damaged and cannot be replaced: " + file);
            } else {
               return file.toFile();
            }
         }
      }
   }

   private static byte[] readAll(InputStream in) throws IOException {
      ByteArrayOutputStream out = new ByteArrayOutputStream(1048576);
      byte[] b = new byte[65536];

      int n;
      while ((n = in.read(b)) > 0) {
         out.write(b, 0, n);
      }

      return out.toByteArray();
   }

   private static String hash(byte[] bytes) {
      try {
         byte[] d = MessageDigest.getInstance("SHA-256").digest(bytes);
         StringBuilder sb = new StringBuilder();

         for (int i = 0; i < 8; i++) {
            sb.append(String.format("%02x", d[i]));
         }

         return sb.toString();
      } catch (NoSuchAlgorithmException var4) {
         throw new IllegalStateException(var4);
      }
   }

   public static boolean available() {
      String override = System.getProperty("aetheris.encoder");
      return override != null && !override.isEmpty() ? new File(override).isFile() : supported() && VideoEncoder.class.getResource(RESOURCE) != null;
   }

   private static boolean supported() {
      return OS.startsWith("windows") || LINUX && System.getProperty("os.arch", "").equals("amd64");
   }

   private static final class Audio {
      final short[] pcm;
      final int frames;

      Audio(short[] pcm, int frames) {
         this.pcm = pcm;
         this.frames = frames;
      }
   }

   public static final class Config {
      public int width;
      public int height;
      public int fps;
      public String codec = "h264";
      public boolean hardware = true;
      public String rateControl = "quality";
      public int bitrateKbps = 16000;
      public int quality = 70;
      public int keyframeFrames = 120;
      public boolean audio = true;
      public int audioKbps = 192;
      public int samples = 1;
      public float[] weights;
      public boolean linearBlend;
      public long adapter;
      public boolean card;
      public boolean two;
      public int failCard;
      public String secondFails;
      public int secondFailsAt;
      public boolean sums;
      public File out;
   }

   public static final class Frame {
      public final ByteBuffer pixels;
      private final int slot;
      private boolean bottomUp;

      private Frame(ByteBuffer pixels, int slot) {
         this.pixels = pixels;
         this.slot = slot;
      }
   }

   private static final class Textured {
      final int texture;
      final long ready;
      final boolean bottomUp;

      Textured(int texture, long ready, boolean bottomUp) {
         this.texture = texture;
         this.ready = ready;
         this.bottomUp = bottomUp;
      }
   }

   public static final class Textures {
      public final long fence;
      public final long[] handles;

      private Textures(long fence, long[] handles) {
         this.fence = fence;
         this.handles = handles;
      }
   }
}
