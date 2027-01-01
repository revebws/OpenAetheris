package dev.aetheris.replay;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class RecStream {
   private static final long FLUSH_NANOS = 250000000L;
   public final Recording rec;
   public final RecordWriter writer;
   private final RecStream.Sink sink;
   private List<Supplier<byte[]>> held;
   private final int flushBytes;
   private final long flushNanos;
   public final RecBuf buf = new RecBuf(65536);
   public final long start = System.nanoTime();
   public long lastFrame = this.start;
   private long lastFlush = this.start;
   public long frames;
   public long ticks;
   private final Map<String, Integer> strings = new HashMap<>();
   private String chatText = "";
   private String debugText = "";
   private int displayW = -1;
   private int displayH = -1;
   private float fov = Float.NaN;
   private int flags = -1;
   private int screen = -1;
   private int keys = -1;
   private int mouseX = -1;
   private int mouseY = -1;
   private int fps = -1;

   public RecStream(Recording rec) {
      this(rec, new RecordWriter(new File(rec.dir, "stream.part")));
   }

   RecStream(Recording rec, RecordWriter writer) {
      this.rec = rec;
      this.writer = writer;
      this.sink = new RecStream.Sink() {
         public void accept(byte[] part) {
            writer.submit(part);
         }

         @Override
         public void later(Supplier<byte[]> part) {
            writer.submitLater(part);
         }
      };
      this.flushBytes = 65536;
      this.flushNanos = 250000000L;
      header(this.buf);
      rec.clock = this.start;
   }

   public RecStream(RecStream.Sink sink) {
      this.rec = null;
      this.writer = null;
      this.sink = sink;
      this.flushBytes = 262144;
      this.flushNanos = 2000000000L;
   }

   static void header(RecBuf out) {
      out.i32(1095062083).var(1).var(ReplayHost.get().protocol());
   }

   public void resetDeltas() {
      this.displayW = -1;
      this.displayH = -1;
      this.debugText = "";
      this.chatText = "";
      this.fov = Float.NaN;
      this.flags = -1;
      this.screen = -1;
      this.keys = -1;
      this.mouseX = -1;
      this.mouseY = -1;
      this.fps = -1;
      this.strings.clear();
   }

   public void display(int w, int h) {
      if (w != this.displayW || h != this.displayH) {
         this.displayW = w;
         this.displayH = h;
         this.buf.u8(15).var(w).var(h);
      }
   }

   public void debugText(String text) {
      if (!text.equals(this.debugText)) {
         this.debugText = text;
         this.buf.u8(14).str(text);
      }
   }

   public void chatText(String typed) {
      String text = ChatMask.mask(typed);
      if (!text.equals(this.chatText)) {
         this.chatText = text;
         this.buf.u8(9).str(text);
      }
   }

   public void frame(long now, float pt, float yaw, float pitch, float f, int fl, int sc, int k, boolean mouse, int mx, int my, int fp) {
      if (!mouse) {
         mx = this.mouseX;
         my = this.mouseY;
      }

      int mask = (f != this.fov ? 1 : 0)
         | (fl != this.flags ? 2 : 0)
         | (sc != this.screen ? 4 : 0)
         | (k != this.keys ? 8 : 0)
         | (mx == this.mouseX && my == this.mouseY ? 0 : 16)
         | (fp != this.fps ? 32 : 0);
      this.buf.u8(3).varLong(now - this.lastFrame).f32(pt).f32(yaw).f32(pitch).u8(mask);
      if ((mask & 1) != 0) {
         this.buf.f32(f);
         this.fov = f;
      }

      if ((mask & 2) != 0) {
         this.buf.var(fl);
         this.flags = fl;
      }

      if ((mask & 4) != 0) {
         this.buf.u8(sc);
         this.screen = sc;
      }

      if ((mask & 8) != 0) {
         this.buf.var(k);
         this.keys = k;
      }

      if ((mask & 16) != 0) {
         this.buf.var(Math.max(0, mx)).var(Math.max(0, my));
         this.mouseX = mx;
         this.mouseY = my;
      }

      if ((mask & 32) != 0) {
         this.buf.var(fp);
         this.fps = fp;
      }

      this.lastFrame = now;
      this.frames++;
      if (this.buf.size() > this.flushBytes || now - this.lastFlush > this.flushNanos) {
         this.flush();
      }
   }

   public void sound(
      String file, boolean stream, boolean loop, float x, float y, float z, int attenuation, float distance, float volume, float pitch, float master
   ) {
      Integer index = this.strings.get(file);
      this.buf.u8(4);
      if (index == null) {
         this.strings.put(file, this.strings.size());
         this.buf.var(0).str(file);
      } else {
         this.buf.var(index + 1);
      }

      this.buf.u8((stream ? 1 : 0) | (loop ? 2 : 0) | attenuation << 2);
      this.buf.f32(x).f32(y).f32(z).f32(distance).f32(volume).f32(pitch).f32(master);
   }

   public void bookmark() {
      long ms = (System.nanoTime() - this.start) / 1000000L;
      if (this.rec != null) {
         this.rec.bookmarks.add(ms);
      }

      this.buf.u8(10).varLong(ms);
   }

   public void flush() {
      if (this.buf.size() > 0) {
         byte[] part = this.buf.copy();
         this.buf.reset();
         if (this.held != null) {
            this.held.add(() -> part);
         } else {
            this.sink.accept(part);
         }

         if (this.writer != null) {
            RecordWriter.Mark here = new RecordWriter.Mark(this.lastFrame, this.frames, this.ticks);
            if (this.held != null) {
               this.held.add(here);
            } else {
               this.sink.later(here);
            }
         }
      }

      this.lastFlush = System.nanoTime();
   }

   public void later(Supplier<byte[]> records) {
      this.flush();
      if (this.held != null) {
         this.held.add(records);
      } else {
         this.sink.later(records);
      }
   }

   public void hold() {
      this.flush();
      if (this.held == null) {
         this.held = new ArrayList<>();
      }
   }

   public boolean holding() {
      return this.held != null;
   }

   public void ahead(byte[] records) {
      this.waits();
      this.sink.accept(records);
   }

   public void ahead(Supplier<byte[]> records) {
      this.waits();
      this.sink.later(records);
   }

   public String ended(String error) {
      String why = switch (error) {
         case "the disk is too slow", "the disk is full", "the disk does not answer" -> error;
         default -> "it could not be written to the disk";
      };
      synchronized (this.rec) {
         return "Recording stopped: " + why + "." + (this.rec.complete ? " The first " + ExportPace.time(this.rec.durationMs * 1000000L) + " are saved." : "");
      }
   }

   private void waits() {
      if (this.held == null) {
         throw new IllegalStateException("the stream does not wait");
      }
   }

   public void release() {
      List<Supplier<byte[]>> waited = this.held;
      this.held = null;
      if (waited != null) {
         waited.forEach(this.sink::later);
      }
   }

   public String finish() {
      this.release();
      boolean ended = this.writer.close(60000L);
      File part = new File(this.rec.dir, "stream.part");
      File done = new File(this.rec.dir, "stream.bin");
      String error = !ended && this.writer.error() == null ? "the disk does not answer" : this.writer.error();
      RecordWriter.Mark end = error == null ? new RecordWriter.Mark(this.lastFrame, this.frames, this.ticks) : this.writer.kept();
      if (end == null) {
         end = new RecordWriter.Mark(this.start, 0L, 0L);
      }

      boolean whole = ended && this.writer.whole() && (error == null || end.frames() > 0L) && part.renameTo(done);
      synchronized (this.rec) {
         this.rec.complete = whole;
         this.rec.durationMs = (end.lastFrame() - this.start) / 1000000L;
         this.rec.frames = end.frames();
         this.rec.ticks = end.ticks();
         if (error != null) {
            this.rec.bookmarks.removeIf(at -> at > this.rec.durationMs);
         }

         this.rec.bytes = done.isFile() ? done.length() : part.length();
         this.rec.saveLater();
         return error;
      }
   }

   public interface Sink extends Consumer<byte[]> {
      default void later(Supplier<byte[]> part) {
         this.accept(part.get());
      }
   }
}
