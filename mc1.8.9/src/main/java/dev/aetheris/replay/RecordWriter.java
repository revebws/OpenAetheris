package dev.aetheris.replay;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

public final class RecordWriter implements Runnable {
   public static final String TOO_SLOW = "the disk is too slow";
   public static final String FULL = "the disk is full";
   public static final String NO_ANSWER = "the disk does not answer";
   private static final Supplier<byte[]> END = () -> null;
   private static final byte[] NOTHING = new byte[0];
   private static final byte[] LAST_BLOCK = new byte[]{3, 0};
   private static final long FLUSH_NANOS = 3000000000L;
   private static final long NO_ROOM = 1048576L;
   private static final long MOST_QUEUED = Math.max(134217728L, Runtime.getRuntime().maxMemory() / 4L);
   private final LinkedBlockingQueue<Supplier<byte[]>> queue = new LinkedBlockingQueue<>();
   private final File file;
   private final Thread thread;
   private final AtomicLong written = new AtomicLong();
   private final AtomicLong queued = new AtomicLong();
   private final long mostQueued;
   private final RecordWriter.Opener opener;
   private final long flushNanos;
   private volatile String error;
   private RecordWriter.Mark passed;
   private long flushed;
   private volatile RecordWriter.Mark kept;
   private volatile boolean whole;

   public RecordWriter(File file) {
      this(file, MOST_QUEUED, FileOutputStream::new);
   }

   public RecordWriter(File file, long mostQueued, RecordWriter.Opener opener) {
      this(file, mostQueued, 3000000000L, opener);
   }

   RecordWriter(File file, long mostQueued, long flushNanos, RecordWriter.Opener opener) {
      this.file = file;
      this.flushNanos = flushNanos;
      this.mostQueued = mostQueued;
      this.opener = opener;
      this.thread = new Thread(this, "Aetheris recording writer");
      this.thread.setDaemon(true);
      this.thread.setPriority(4);
      this.thread.start();
   }

   public void submit(byte[] chunk) {
      if (chunk.length != 0 && this.error == null) {
         if (this.queued.get() > this.mostQueued) {
            this.error = "the disk is too slow";
            this.queue.add(END);
         } else {
            this.queued.addAndGet(chunk.length);
            this.queue.add(() -> {
               this.queued.addAndGet(-chunk.length);
               return chunk;
            });
         }
      }
   }

   public void submitLater(Supplier<byte[]> chunk) {
      if (this.error == null) {
         this.queue.add(chunk);
      }
   }

   public void submitSlowly(byte[] chunk, long most, long stallMillis) throws IOException {
      long left = this.queued.get();
      long moved = System.nanoTime();

      while (this.error == null && left > most) {
         try {
            Thread.sleep(2L);
         } catch (InterruptedException var12) {
            Thread.currentThread().interrupt();
            throw new IOException("it was interrupted");
         }

         long now = this.queued.get();
         if (now != left) {
            left = now;
            moved = System.nanoTime();
         } else if (System.nanoTime() - moved > stallMillis * 1000000L) {
            throw new IOException("the disk does not answer");
         }
      }

      this.submit(chunk);
      if (this.error != null) {
         throw new IOException(this.error);
      }
   }

   public long queued() {
      return this.queued.get();
   }

   public long written() {
      return this.written.get();
   }

   public String error() {
      return this.error;
   }

   public boolean whole() {
      return this.whole;
   }

   public RecordWriter.Mark kept() {
      return this.kept;
   }

   public boolean close(long stallMillis) {
      this.queue.add(END);
      long left = this.queued.get();
      long out = this.written.get();
      long moved = System.nanoTime();

      try {
         while (true) {
            this.thread.join(Math.max(1L, Math.min(100L, stallMillis)));
            if (!this.thread.isAlive()) {
               return true;
            }

            long leftNow = this.queued.get();
            long outNow = this.written.get();
            if (leftNow == left && outNow == out) {
               if (System.nanoTime() - moved > stallMillis * 1000000L) {
                  return false;
               }
            } else {
               left = leftNow;
               out = outNow;
               moved = System.nanoTime();
            }
         }
      } catch (InterruptedException var13) {
         Thread.currentThread().interrupt();
         return false;
      }
   }

   @Override
   public void run() {
      Deflater deflater = new Deflater(1, true);

      try {
         this.write(deflater);
         this.kept = this.passed;
         this.whole = true;
      } catch (InterruptedException var7) {
         this.error = "it was interrupted";
         Thread.currentThread().interrupt();
      } catch (Throwable var8) {
         this.error = var8 instanceof IOException && this.full() ? "the disk is full" : why(var8);
         ReplayHost.get().warn("Recording could not be written to " + this.file, var8);
         this.whole = this.cutBack();
      } finally {
         if (this.error != null) {
            this.queue.clear();
            this.queued.set(0L);
         }

         deflater.end();
      }
   }

   private void write(Deflater deflater) throws IOException, InterruptedException {
      try (
         OutputStream fileOut = this.opener.open(this.file);
         OutputStream out = new DeflaterOutputStream(new RecordWriter.CountingStream(new BufferedOutputStream(fileOut, 65536)), deflater, 65536, true);
      ) {
         long lastFlush = System.nanoTime();

         while (true) {
            Supplier<byte[]> part = this.queue.take();
            if (part == END) {
               break;
            }

            byte[] bytes;
            try {
               bytes = part.get();
            } catch (OutOfMemoryError | RuntimeException var13) {
               this.error = why(var13);
               ReplayHost.get().warn("A part of a recording could not be made for " + this.file, var13);
               break;
            }

            out.write(bytes);
            boolean mark = part instanceof RecordWriter.Mark;
            if (mark) {
               this.passed = (RecordWriter.Mark)part;
            }

            long now = System.nanoTime();
            if (now - lastFlush > this.flushNanos && (mark || this.passed == null && this.queue.isEmpty())) {
               out.flush();
               this.flushed = this.written.get();
               this.kept = this.passed;
               lastFlush = now;
            }
         }

         out.flush();
      }
   }

   private static String why(Throwable e) {
      return e.getMessage() == null ? e.toString() : e.getMessage();
   }

   private boolean full() {
      File dir = this.file.getAbsoluteFile().getParentFile();
      return dir.getTotalSpace() > 0L && dir.getUsableSpace() < 1048576L;
   }

   private boolean cutBack() {
      if (this.flushed != 0L && this.file.length() >= this.flushed) {
         try {
            boolean var2;
            try (RandomAccessFile f = new RandomAccessFile(this.file, "rw")) {
               f.setLength(this.flushed);
               f.seek(this.flushed);
               f.write(LAST_BLOCK);
               var2 = true;
            }

            return var2;
         } catch (IOException var6) {
            ReplayHost.get().warn("The recording could not be ended: " + this.file, var6);
            return false;
         }
      } else {
         return false;
      }
   }

   private final class CountingStream extends OutputStream {
      private final OutputStream out;

      CountingStream(OutputStream out) {
         this.out = out;
      }

      @Override
      public void write(int b) throws IOException {
         this.out.write(b);
         RecordWriter.this.written.incrementAndGet();
      }

      @Override
      public void write(byte[] b, int off, int len) throws IOException {
         this.out.write(b, off, len);
         RecordWriter.this.written.addAndGet(len);
      }

      @Override
      public void flush() throws IOException {
         this.out.flush();
      }

      @Override
      public void close() throws IOException {
         this.out.close();
      }
   }

   public record Mark(long lastFrame, long frames, long ticks) implements Supplier<byte[]> {
      public byte[] get() {
         return RecordWriter.NOTHING;
      }
   }

   public interface Opener {
      OutputStream open(File var1) throws IOException;
   }
}
