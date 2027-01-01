package dev.aetheris.replay;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public final class ReplayBuffer<S extends RecStream> {
   private static final long BUDGET_NANOS = 300000L;
   private static final long FLUSH_BYTES = 262144L;
   private static final long CLIP_QUEUED = 16777216L;
   private static final long CLIP_STALL_MILLIS = 30000L;
   private static final long COUNTED = 1000000000L;
   private static final ReplayBuffer.Job STOP = () -> {};
   public static final Object SAVING = new Object();
   public final S s;
   private final ReplayBuffer.Source source;
   private final ArrayDeque<ReplayBuffer.Segment> segments = new ArrayDeque<>();
   private final List<byte[]> scratch = new ArrayList<>();
   private final LinkedBlockingQueue<ReplayBuffer.Job> jobs = new LinkedBlockingQueue<>();
   public final Thread worker;
   private volatile Throwable failed;
   private ReplayBuffer.Segment current;
   private ReplayBuffer.Snapshot capture;
   private long captureStarted;
   private boolean interrupted;
   private Deflater deflater;

   public ReplayBuffer(Function<RecStream.Sink, S> stream, ReplayBuffer.Source source) {
      this.s = stream.apply(new RecStream.Sink() {
         public void accept(byte[] raw) {
            ReplayBuffer.this.take(() -> raw);
         }

         @Override
         public void later(Supplier<byte[]> raw) {
            ReplayBuffer.this.take(raw);
         }
      });
      this.source = source;
      this.worker = new Thread(this::work, "Aetheris replay buffer");
      this.worker.setDaemon(true);
      this.worker.setPriority(4);
      this.worker.start();
   }

   public void tick(long keepNanos) {
      Throwable why = this.failed;
      if (why != null) {
         throw new IllegalStateException("what was played could not be kept: " + why, why);
      } else {
         long now = System.nanoTime();
         long period = Math.max(10000000000L, Math.min(60000000000L, keepNanos / 3L));
         if (this.capture == null && !this.source.ready()) {
            this.prune(now, keepNanos);
         } else {
            if (this.current != null && !this.interrupted && (this.capture != null || now - this.current.began < period)) {
               this.step();
            } else {
               this.roll();
            }

            this.prune(now, keepNanos);
         }
      }
   }

   public void step() {
      if (this.capture != null) {
         if (this.capture.stale()) {
            this.capture = null;
            this.interrupted = true;
            if (this.source.ready()) {
               this.roll();
            }
         } else {
            long running = System.nanoTime() - this.captureStarted;
            long budget = 300000L << (int)Math.min(4L, running / 2000000000L);
            this.scratch.clear();
            boolean done = this.capture.step(this.scratch, budget);
            this.write(this.scratch);
            if (done) {
               this.s.buf.u8(16).u8(0);
               this.current.ready = System.nanoTime();
               this.capture = null;
            }
         }
      }
   }

   private void roll() {
      this.interrupted = false;
      this.s.flush();
      this.current = new ReplayBuffer.Segment(this.s.lastFrame);
      this.segments.add(this.current);
      this.s.resetDeltas();
      this.s.buf.u8(16).u8(1);
      this.scratch.clear();
      this.capture = this.source.begin(this.scratch);
      this.captureStarted = System.nanoTime();
      this.write(this.scratch);
      this.step();
   }

   private void write(List<byte[]> packets) {
      for (byte[] p : packets) {
         this.s.buf.u8(64).blob(p);
      }

      this.scratch.clear();
      if (this.s.buf.size() > 262144L) {
         this.s.flush();
      }
   }

   private void prune(long now, long keepNanos) {
      ReplayBuffer.Segment start = this.newestReadyBy(now - keepNanos);
      if (start != null) {
         while (this.segments.peekFirst() != start) {
            this.segments.removeFirst();
         }
      }

      long cap = Math.min(268435456L, Runtime.getRuntime().maxMemory() / 8L);

      while (this.segments.size() > 1 && this.held() > cap) {
         this.segments.removeFirst();
      }
   }

   private ReplayBuffer.Segment newestReadyBy(long t) {
      ReplayBuffer.Segment found = null;

      for (ReplayBuffer.Segment g : this.segments) {
         if (g.ready <= t) {
            found = g;
         }
      }

      return found;
   }

   public long held() {
      long n = 0L;

      for (ReplayBuffer.Segment g : this.segments) {
         n += g.bytes();
      }

      return n;
   }

   public long reachMillis(long keepNanos) {
      long now = System.nanoTime();
      ReplayBuffer.Segment from = this.newestReadyBy(now - keepNanos);
      if (from == null) {
         from = this.oldestReady();
      }

      return from == null ? 0L : Math.min(keepNanos, now - from.ready) / 1000000L;
   }

   private ReplayBuffer.Segment oldestReady() {
      for (ReplayBuffer.Segment g : this.segments) {
         if (g.ready != Long.MAX_VALUE) {
            return g;
         }
      }

      return null;
   }

   public ReplayBuffer.Result save(Recording rec, long keepNanos) {
      long now = System.nanoTime();
      long wall = System.currentTimeMillis();
      ReplayBuffer.Segment from = this.newestReadyBy(now - keepNanos);
      if (from == null) {
         from = this.oldestReady();
      }

      if (from == null) {
         return null;
      } else {
         long startAt = Math.max(now - keepNanos, from.ready);
         this.s.flush();
         List<ReplayBuffer.Segment> segs = new ArrayList<>();
         boolean on = false;

         for (ReplayBuffer.Segment g : this.segments) {
            on |= g == from;
            if (on) {
               segs.add(g);
            }
         }

         ReplayBuffer.Save save = new ReplayBuffer.Save(rec, segs, startAt, this.s.start, now, wall);
         save.result.from = from.began;
         this.add(save);
         return save.result;
      }
   }

   public void add(ReplayBuffer.Job job) {
      this.jobs.add(job);
   }

   public void close() {
      this.capture = null;
      this.segments.clear();
      this.jobs.add(STOP);
   }

   private void take(Supplier<byte[]> raw) {
      ReplayBuffer.Segment g = this.current;
      if (g != null && this.failed == null) {
         this.add(() -> {
            byte[] packed = this.deflate(raw.get());
            synchronized (g.parts) {
               g.parts.add(packed);
               g.bytes += packed.length;
            }
         });
      }
   }

   private void work() {
      try {
         while (true) {
            ReplayBuffer.Job job = this.jobs.take();
            if (job != STOP) {
               try {
                  if (this.failed == null) {
                     job.run();
                  }
               } catch (Throwable var7) {
                  this.failed = var7;
               }

               if (this.failed != null) {
                  giveUp(job, this.failed);
               }
               continue;
            }
         }
      } catch (InterruptedException var8) {
         Thread.currentThread().interrupt();
      } finally {
         if (this.deflater != null) {
            this.deflater.end();
         }
      }
   }

   private static void giveUp(ReplayBuffer.Job job, Throwable why) {
      try {
         job.giveUp(why);
      } catch (Throwable var3) {
         ReplayHost.get().warn("Replay buffer: could not give up a save", var3);
      }
   }

   private byte[] deflate(byte[] raw) {
      if (this.deflater == null) {
         this.deflater = new Deflater(1, true);
      }

      this.deflater.reset();
      this.deflater.setInput(raw);
      this.deflater.finish();
      byte[] out = new byte[Math.max(256, raw.length / 3)];

      int n;
      for (n = 0; !this.deflater.finished(); n += this.deflater.deflate(out, n, out.length - n)) {
         if (n == out.length) {
            out = Arrays.copyOf(out, out.length * 2);
         }
      }

      return Arrays.copyOf(out, n);
   }

   public static long writeClip(Recording rec, List<ReplayBuffer.Segment> segs, long startAt, long ringStart, long now, long wall) throws IOException {
      File part = new File(rec.dir, "stream.part");
      RecordWriter w = new RecordWriter(part);
      RecBuf out = new RecBuf(65536);
      RecStream.header(out);
      ReplayHost host = ReplayHost.get();
      Map<String, Integer> outStrings = new HashMap<>();
      ReplayHost.Moving moving = host.moving();
      boolean kept = false;
      long first = 0L;
      long last = 0L;
      long frames = 0L;
      long ticks = 0L;
      long ticksBefore = 0L;
      Pauses pauses = new Pauses();
      float fov = 70.0F;
      int flags = 0;
      int screen = 0;
      int keys = 0;
      int mx = 0;
      int my = 0;
      int fps = 0;

      boolean ended;
      try {
         Iterator done = segs.iterator();

         label478:
         while (true) {
            if (done.hasNext()) {
               ReplayBuffer.Segment g = (ReplayBuffer.Segment)done.next();
               boolean snapshot = g == segs.get(0);
               List<byte[]> parts;
               synchronized (g.parts) {
                  parts = new ArrayList<>(g.parts);
               }

               ReplayBuffer.Parts raw = new ReplayBuffer.Parts(parts.iterator());

               try {
                  RecIn in = new RecIn(new BufferedInputStream(raw, 65536));
                  List<String> strings = new ArrayList<>();
                  long time = g.base;

                  while (true) {
                     int type = in.peekType();
                     if (type < 0) {
                        continue label478;
                     }

                     switch (type) {
                        case 1:
                        case 64:
                           byte[] packet = in.blob();
                           if (type == 1 || snapshot) {
                              out.u8(1).blob(packet);
                              moving.packet(packet, time);
                           }
                           break;
                        case 2:
                           out.u8(2);
                           host.tick(in, out);
                           ticks++;
                           break;
                        case 3:
                           long delta = in.varLong();
                           time += delta;
                           float pt = in.f32();
                           float yaw = in.f32();
                           float pitch = in.f32();
                           int mask = in.u8();
                           if ((mask & 1) != 0) {
                              fov = in.f32();
                           }

                           if ((mask & 2) != 0) {
                              flags = in.var();
                           }

                           if ((mask & 4) != 0) {
                              screen = in.u8();
                           }

                           if ((mask & 8) != 0) {
                              keys = in.var();
                           }

                           if ((mask & 16) != 0) {
                              mx = in.var();
                              my = in.var();
                           }

                           if ((mask & 32) != 0) {
                              fps = in.var();
                           }

                           if (kept || time >= startAt) {
                              if (!kept) {
                                 kept = true;
                                 first = time;
                                 rec.clock = time;
                                 delta = 0L;
                                 mask = 63;
                                 byte[] moved = moving.at(time);
                                 if (moved != null) {
                                    out.u8(1).blob(moved);
                                 }
                              }

                              out.u8(3).varLong(delta).f32(pt).f32(yaw).f32(pitch).u8(mask);
                              if ((mask & 1) != 0) {
                                 out.f32(fov);
                              }

                              if ((mask & 2) != 0) {
                                 out.var(flags);
                              }

                              if ((mask & 4) != 0) {
                                 out.u8(screen);
                              }

                              if ((mask & 8) != 0) {
                                 out.var(keys);
                              }

                              if ((mask & 16) != 0) {
                                 out.var(mx).var(my);
                              }

                              if ((mask & 32) != 0) {
                                 out.var(fps);
                              }

                              last = time;
                              frames++;
                              pauses.frame(time, ticks > ticksBefore);
                              ticksBefore = ticks;
                           }
                           break;
                        case 4:
                           int idx = in.var();
                           String file;
                           if (idx == 0) {
                              file = in.str();
                              strings.add(file);
                           } else {
                              file = strings.get(idx - 1);
                           }

                           int fl = in.u8();
                           float[] v = new float[7];

                           for (int i = 0; i < 7; i++) {
                              v[i] = in.f32();
                           }

                           if (kept) {
                              Integer known = outStrings.get(file);
                              out.u8(4);
                              if (known == null) {
                                 outStrings.put(file, outStrings.size());
                                 out.var(0).str(file);
                              } else {
                                 out.var(known + 1);
                              }

                              out.u8(fl);

                              for (float f : v) {
                                 out.f32(f);
                              }
                           }
                           break;
                        case 5: {
                           long pos = in.i64();
                           out.u8(type).i64(pos).var(in.var());
                           break;
                        }
                        case 6:
                           int slot = in.u8();
                           out.u8(type).u8(slot).blob(in.blob());
                           break;
                        case 7: {
                           long pos = in.i64();
                           out.u8(type).i64(pos).svar(in.svar());
                           break;
                        }
                        case 8:
                           int button = in.u8();
                           if (kept || startAt - time < 1000000000L) {
                              out.u8(type).u8(button);
                           }
                           break;
                        case 9:
                        case 14:
                           out.u8(type).blob(in.blob());
                           break;
                        case 10:
                           long at = ringStart + in.varLong() * 1000000L;
                           if (kept) {
                              long ms = Math.max(0L, (at - first) / 1000000L);
                              out.u8(type).varLong(ms);
                              rec.bookmarks.add(ms);
                           }
                           break;
                        case 11: {
                           int kind = in.var();
                           long pos = in.i64();
                           int data = in.svar();
                           if (kept || kind == 16724) {
                              out.u8(type).var(kind).i64(pos).svar(data);
                           }
                           break;
                        }
                        case 12: {
                           long pos = in.i64();
                           int side = in.u8();
                           if (kept) {
                              out.u8(type).i64(pos).u8(side);
                           }
                           break;
                        }
                        case 13:
                           int id = in.var();
                           int particle = in.var();
                           if (kept) {
                              out.u8(type).var(id).var(particle);
                           }
                           break;
                        case 15:
                           int dw = in.var();
                           out.u8(type).var(dw).var(in.var());
                           break;
                        case 16:
                           int begins = in.u8();
                           if (snapshot) {
                              out.u8(type).u8(begins);
                           }
                           break;
                        case 17:
                        case 18:
                        case 19:
                        case 20:
                        case 21:
                        case 22:
                        case 23:
                        case 24:
                        case 25:
                        case 26:
                        case 27:
                        case 28:
                        case 29:
                        case 30:
                        case 31:
                        case 32:
                        case 33:
                        case 34:
                        case 35:
                        case 36:
                        case 37:
                        case 38:
                        case 39:
                        case 40:
                        case 41:
                        case 42:
                        case 43:
                        case 44:
                        case 45:
                        case 46:
                        case 47:
                        case 48:
                        case 49:
                        case 50:
                        case 51:
                        case 52:
                        case 53:
                        case 54:
                        case 55:
                        case 56:
                        case 57:
                        case 58:
                        case 59:
                        case 60:
                        case 61:
                        case 62:
                        case 63:
                        default:
                           throw new IOException("unknown record " + type);
                     }

                     if (out.size() > 65536) {
                        w.submitSlowly(out.copy(), 16777216L, 30000L);
                        out.reset();
                     }
                  }
               } finally {
                  raw.end();
               }
            }

            if (frames == 0L) {
               throw new IOException("no frames were rendered in the kept time");
            }

            w.submitSlowly(out.copy(), 16777216L, 30000L);
            break;
         }
      } finally {
         ended = w.close(30000L);
      }

      if (!ended) {
         throw new IOException("the disk does not answer");
      } else if (w.error() != null) {
         throw new IOException(w.error());
      } else {
         File done = new File(rec.dir, "stream.bin");
         if (!part.renameTo(done)) {
            throw new IOException("could not finish " + done);
         } else {
            synchronized (rec) {
               rec.complete = true;
               long since = (now - first) / 1000000L;
               rec.started = wall - since;
               if (rec.playtime != null) {
                  rec.playtime = rec.playtime.after(-since, -pauses.until(now) / 1000000L, !rec.singleplayer);
               }

               rec.durationMs = (last - first) / 1000000L;
               rec.frames = frames;
               rec.ticks = ticks;
               rec.bytes = done.length();
               rec.saveLater();
            }

            return rec.durationMs;
         }
      }
   }

   public interface Job {
      void run();

      default void giveUp(Throwable why) {
      }
   }

   private static final class Parts extends InputStream {
      private final Iterator<byte[]> parts;
      private final Inflater inflater = new Inflater(true);
      private final byte[] one = new byte[1];
      private boolean open;

      Parts(Iterator<byte[]> parts) {
         this.parts = parts;
      }

      @Override
      public int read() throws IOException {
         int n = this.read(this.one, 0, 1);
         return n < 0 ? -1 : this.one[0] & 0xFF;
      }

      @Override
      public int read(byte[] b, int off, int len) throws IOException {
         if (len == 0) {
            return 0;
         } else {
            while (true) {
               if (!this.open) {
                  if (!this.parts.hasNext()) {
                     return -1;
                  }

                  this.inflater.reset();
                  this.inflater.setInput(this.parts.next());
                  this.open = true;
               }

               int n;
               try {
                  n = this.inflater.inflate(b, off, len);
               } catch (DataFormatException var6) {
                  throw new IOException(var6);
               }

               if (n > 0) {
                  return n;
               }

               if (!this.inflater.finished() && !this.inflater.needsInput()) {
                  throw new IOException("replay buffer part cannot be read");
               }

               this.open = false;
            }
         }
      }

      void end() {
         this.inflater.end();
      }
   }

   public static final class Result {
      public volatile boolean done;
      public volatile String error;
      public volatile long millis;
      public volatile long from;

      public static ReplayBuffer.Result failed(String why) {
         ReplayBuffer.Result r = new ReplayBuffer.Result();
         r.error = why;
         r.done = true;
         return r;
      }
   }

   public static final class Save implements ReplayBuffer.Job {
      final ReplayBuffer.Result result = new ReplayBuffer.Result();
      private final Recording rec;
      private final List<ReplayBuffer.Segment> segs;
      private final long startAt;
      private final long ringStart;
      private final long now;
      private final long wall;

      Save(Recording rec, List<ReplayBuffer.Segment> segs, long startAt, long ringStart, long now, long wall) {
         this.rec = rec;
         this.segs = segs;
         this.startAt = startAt;
         this.ringStart = ringStart;
         this.now = now;
         this.wall = wall;
      }

      @Override
      public void run() {
         List<ReplayBuffer.Segment> all = new ArrayList<>();

         for (ReplayBuffer.Segment g : this.segs) {
            all.add(g.copy());
         }

         Thread t = new Thread(() -> this.write(all), "Aetheris replay save");
         t.setDaemon(true);
         t.setPriority(4);
         t.start();
      }

      private void write(List<ReplayBuffer.Segment> all) {
         Throwable why = null;

         try {
            synchronized (ReplayBuffer.SAVING) {
               this.result.millis = ReplayBuffer.writeClip(this.rec, all, this.startAt, this.ringStart, this.now, this.wall);
            }

            ReplayHost.get().info("Replay buffer: saved " + this.result.millis + " ms as " + this.rec.dir.getName());
         } catch (Throwable var6) {
            why = var6;
         }

         this.end(why);
      }

      @Override
      public void giveUp(Throwable why) {
         this.end(why);
      }

      private void end(Throwable why) {
         try {
            RecordingStore.closed(this.rec);
            if (why != null) {
               this.result.error = why.getMessage() == null ? why.toString() : why.getMessage();
               ReplayHost.get().warn("Replay buffer: could not save " + this.rec.dir.getName(), why);
               RecordingStore.deleteFolder(this.rec.dir);
            }
         } finally {
            this.result.done = true;
         }
      }
   }

   public static final class Segment {
      final long base;
      final long began = System.nanoTime();
      volatile long ready = Long.MAX_VALUE;
      public final List<byte[]> parts = new ArrayList<>();
      long bytes;

      public Segment(long base) {
         this.base = base;
      }

      long bytes() {
         synchronized (this.parts) {
            return this.bytes;
         }
      }

      ReplayBuffer.Segment copy() {
         ReplayBuffer.Segment c = new ReplayBuffer.Segment(this.base);
         synchronized (this.parts) {
            c.parts.addAll(this.parts);
            return c;
         }
      }
   }

   public interface Snapshot {
      boolean stale();

      boolean step(List<byte[]> var1, long var2);
   }

   public interface Source {
      boolean ready();

      ReplayBuffer.Snapshot begin(List<byte[]> var1);
   }
}
