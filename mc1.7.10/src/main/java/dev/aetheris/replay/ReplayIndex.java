package dev.aetheris.replay;

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.function.DoubleConsumer;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

public final class ReplayIndex {
   private static final long SECOND = 1000000000L;
   private static final long YEAR = 31622400000000000L;
   private static final int MOST_BOOKMARKS = 10000;
   public int count;
   private final IntColumn timeLow = new IntColumn();
   private final IntColumn timeHigh = new IntColumn();
   private final IntColumn ticks = new IntColumn();
   private final IntColumn partial = new IntColumn();
   private final IntColumn yaw = new IntColumn();
   private final IntColumn pitch = new IntColumn();
   private final IntColumn fov = new IntColumn();
   private final IntColumn flags = new IntColumn();
   private final IntColumn screen = new IntColumn();
   private final IntColumn keys = new IntColumn();
   private final IntColumn mouseX = new IntColumn();
   private final IntColumn mouseY = new IntColumn();
   private final IntColumn fps = new IntColumn();
   private final Pauses pauses = new Pauses();
   public long[] bookmarks = new long[0];
   public int totalTicks;
   public boolean midSession;
   public long packets;
   public long sounds;
   public boolean truncated;
   public boolean damaged;
   public boolean cut;
   public boolean full;

   public static InputStream open(File file) throws IOException {
      return new InflaterInputStream(new BufferedInputStream(new FileInputStream(file), 65536), new Inflater(true), 65536);
   }

   public static void header(RecIn in) throws IOException {
      if (in.i32() != 1095062083) {
         throw new IOException("not an Aetheris recording");
      } else {
         int version = in.var();
         if (version > 1) {
            throw new IOException("recorded by a newer Aetheris (format " + version + ")");
         } else {
            int protocol = in.var();
            if (protocol != ReplayHost.get().protocol()) {
               throw new IOException("recorded with protocol " + protocol);
            }
         }
      }
   }

   public static ReplayIndex build(File file, DoubleConsumer progress) throws IOException {
      return build(file, progress, Runtime.getRuntime().maxMemory() / 2L);
   }

   static ReplayIndex build(File file, DoubleConsumer progress, long mostBytes) throws IOException {
      ReplayIndex idx = new ReplayIndex();
      long size = Math.max(1L, file.length());
      FileInputStream fileIn = new FileInputStream(file);
      InputStream raw = new InflaterInputStream(new BufferedInputStream(fileIn, 65536), new Inflater(true), 65536);

      try {
         RecIn in = new RecIn(raw);

         try {
            header(in);
         } catch (EOFException var33) {
            throw new IOException("nothing was saved in it (it stopped right after it started)", var33);
         }

         long t = 0L;
         int tickCount = 0;
         float curFov = 70.0F;
         int curFlags = 0;
         int curScreen = 0;
         int curKeys = 0;
         int curMx = 0;
         int curMy = 0;
         int curFps = 0;
         int ticksBefore = 0;
         float curYaw = 0.0F;
         float curPitch = 0.0F;
         long[] marks = new long[8];
         int markCount = 0;
         ReplayHost host = ReplayHost.get();
         int n = 0;

         try {
            while (!idx.full) {
               int type = in.peekType();
               if (type < 0) {
                  break;
               }

               switch (type) {
                  case 2:
                     host.tick(in, null);
                     tickCount++;
                     break;
                  case 3:
                     long step = in.varLong();
                     if (step < -1000000000L || step > 31622400000000000L || t + step > 3162240000000000000L) {
                        throw new IOException("a frame " + step + " ns after the last");
                     }

                     t += step;
                     float p = in.f32();
                     curYaw = finite(in.f32(), curYaw);
                     curPitch = finite(in.f32(), curPitch);
                     int mask = in.u8();
                     if ((mask & 1) != 0) {
                        curFov = finite(in.f32(), curFov);
                     }

                     if ((mask & 2) != 0) {
                        curFlags = in.var();
                     }

                     if ((mask & 4) != 0) {
                        curScreen = in.u8();
                     }

                     if ((mask & 8) != 0) {
                        curKeys = in.var();
                     }

                     if ((mask & 16) != 0) {
                        curMx = in.var();
                        curMy = in.var();
                     }

                     if ((mask & 32) != 0) {
                        curFps = in.var();
                     }

                     idx.add(
                        n == 0 ? t : Math.max(t, idx.end()),
                        tickCount,
                        p >= -1.0F && p <= 2.0F ? p : 0.0F,
                        curYaw,
                        curPitch,
                        curFov,
                        curFlags,
                        curScreen,
                        curKeys,
                        curMx,
                        curMy,
                        curFps
                     );
                     idx.pauses.frame(idx.end(), tickCount > ticksBefore);
                     ticksBefore = tickCount;
                     if ((++n & 4095) == 0) {
                        if (progress != null) {
                           progress.accept(Math.min(0.99, (double)fileIn.getChannel().position() / size));
                        }

                        idx.full = idx.bytes() > mostBytes || n > 2147475455;
                     }
                     break;
                  case 10:
                     long ms = in.varLong();
                     if (ms >= 0L && ms <= 3162240000000L && markCount != 10000) {
                        if (markCount == marks.length) {
                           marks = Arrays.copyOf(marks, markCount * 2);
                        }

                        marks[markCount++] = ms * 1000000L;
                     }
                     break;
                  default:
                     skip(in, type);
                     if (type == 16 && n == 0) {
                        idx.midSession = true;
                     }

                     if (type == 1) {
                        idx.packets++;
                     }

                     if (type == 4) {
                        idx.sounds++;
                     }
               }
            }
         } catch (RuntimeException | IOException var34) {
            boolean early = var34 instanceof EOFException;
            if (idx.count == 0 && !early) {
               throw var34 instanceof IOException io ? io : new IOException("it is damaged", var34);
            }

            idx.truncated = true;
            idx.damaged = !early;
            idx.cut = early;
         }

         idx.cut = idx.cut | in.cut();
         idx.totalTicks = tickCount;
         idx.bookmarks = Arrays.copyOf(marks, markCount);
      } catch (Throwable var35) {
         try {
            raw.close();
         } catch (Throwable var32) {
            var35.addSuppressed(var32);
         }

         throw var35;
      }

      raw.close();
      if (idx.count == 0) {
         throw new IOException("the recording has no frames");
      } else {
         return idx;
      }
   }

   private static float finite(float value, float last) {
      return Float.isFinite(value) ? value : last;
   }

   private long bytes() {
      return this.timeLow.bytes()
         + this.timeHigh.bytes()
         + this.ticks.bytes()
         + this.partial.bytes()
         + this.yaw.bytes()
         + this.pitch.bytes()
         + this.fov.bytes()
         + this.flags.bytes()
         + this.screen.bytes()
         + this.keys.bytes()
         + this.mouseX.bytes()
         + this.mouseY.bytes()
         + this.fps.bytes();
   }

   public static void skip(RecIn in, int type) throws IOException {
      switch (type) {
         case 1:
         case 9:
         case 14:
            in.blob();
            break;
         case 2:
         case 3:
         case 10:
         default:
            throw new IOException("unknown record " + type);
         case 4:
            if (in.var() == 0) {
               in.blob();
            }

            in.skip(29);
            break;
         case 5:
            in.skip(8);
            in.var();
            break;
         case 6:
            in.u8();
            in.blob();
            break;
         case 7:
            in.skip(8);
            in.svar();
            break;
         case 8:
         case 16:
            in.u8();
            break;
         case 11:
            in.var();
            in.skip(8);
            in.svar();
            break;
         case 12:
            in.skip(9);
            break;
         case 13:
         case 15:
            in.var();
            in.var();
      }
   }

   public void add(long t, int tk, float p, float y, float pi, float f, int fl, int sc, int k, int mx, int my, int fp) {
      this.timeLow.add((int)t);
      this.timeHigh.add((int)(t >>> 32));
      this.ticks.add(tk);
      this.partial.add(Float.floatToRawIntBits(p));
      this.yaw.add(Float.floatToRawIntBits(y));
      this.pitch.add(Float.floatToRawIntBits(pi));
      this.fov.add(Float.floatToRawIntBits(f));
      this.flags.add(fl);
      this.screen.add((byte)sc);
      this.keys.add(k);
      this.mouseX.add(mx);
      this.mouseY.add(my);
      this.fps.add(fp);
      this.count++;
   }

   public long time(int i) {
      return (long)this.timeHigh.get(i) << 32 | this.timeLow.get(i) & 4294967295L;
   }

   public float yaw(int i) {
      return Float.intBitsToFloat(this.yaw.get(i));
   }

   public float pitch(int i) {
      return Float.intBitsToFloat(this.pitch.get(i));
   }

   public float fov(int i) {
      return Float.intBitsToFloat(this.fov.get(i));
   }

   public int flags(int i) {
      return this.flags.get(i);
   }

   public byte screen(int i) {
      return (byte)this.screen.get(i);
   }

   public int keys(int i) {
      return this.keys.get(i);
   }

   public int mouseX(int i) {
      return this.mouseX.get(i);
   }

   public int mouseY(int i) {
      return this.mouseY.get(i);
   }

   public int fps(int i) {
      return this.fps.get(i);
   }

   public long start() {
      return this.time(0);
   }

   public long end() {
      return this.time(this.count - 1);
   }

   public long paused(long t) {
      return this.pauses.until(t);
   }

   public long duration() {
      return this.end() - this.start();
   }

   public int frameAt(long t) {
      int low = 0;
      int high = this.count - 1;

      while (low < high) {
         int mid = low + high + 1 >>> 1;
         if (this.time(mid) <= t) {
            low = mid;
         } else {
            high = mid - 1;
         }
      }

      return low;
   }

   public double tickPos(int i) {
      return (double)this.ticks.get(i) + Float.intBitsToFloat(this.partial.get(i));
   }
}
