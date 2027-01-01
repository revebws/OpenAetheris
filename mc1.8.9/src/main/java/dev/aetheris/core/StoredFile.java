package dev.aetheris.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class StoredFile {
   public static final int ATTEMPTS = 5;
   private static final long PAUSE_MILLIS = 40L;
   private static final int BAD_COPIES = 5;
   private static final long MOVE_MILLIS = 2000L;
   private static final long RETRY_MILLIS = 10000L;
   private static final AtomicInteger NUMBER = new AtomicInteger();
   private static final ScheduledThreadPoolExecutor WRITER = new ScheduledThreadPoolExecutor(1, r -> {
      Thread t = new Thread(r, "Aetheris file writer");
      t.setDaemon(true);
      return t;
   });
   static final Set<StoredFile> PENDING = ConcurrentHashMap.newKeySet();
   private final Path file;
   private final Object io = new Object();
   private final Object turn = new Object();
   private StoredFile.Text next;
   private StoredFile.Text current;
   private StoredFile.Text unwritten;
   private Exception failure;
   private String problem;
   private boolean dropped;
   private boolean scheduled;
   private boolean retrying;
   volatile long moveMillis = 2000L;
   volatile long retryMillis = 10000L;
   private volatile StoredFile.State state = StoredFile.State.UNREAD;
   private volatile StoredFile.Known known;
   private boolean kept;
   private volatile Path bad;

   public StoredFile(Path file) {
      this.file = file;
   }

   public static StoredFile of(Path file) {
      Path p = file.toAbsolutePath().normalize();

      for (StoredFile f : PENDING) {
         if (f.file.toAbsolutePath().normalize().equals(p)) {
            return f;
         }
      }

      return new StoredFile(file);
   }

   public static List<StoredFile> pendingIn(Path dir) {
      Path d = dir.toAbsolutePath().normalize();
      List<StoredFile> out = new ArrayList<>();

      for (StoredFile f : PENDING) {
         if (d.equals(f.file.toAbsolutePath().normalize().getParent())) {
            out.add(f);
         }
      }

      return out;
   }

   static List<StoredFile> jsonIn(Path dir) {
      List<StoredFile> out = new ArrayList<>(pendingIn(dir));
      Set<Path> names = new HashSet<>();
      out.removeIf(fx -> !fx.file.getFileName().toString().endsWith(".json"));
      out.forEach(fx -> names.add(fx.file.getFileName()));

      try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "*.json")) {
         for (Path f : files) {
            if (names.add(f.getFileName()) && Files.isRegularFile(f)) {
               out.add(new StoredFile(f));
            }
         }
      } catch (DirectoryIteratorException | IOException var8) {
      }

      return out;
   }

   public static String problem() {
      for (StoredFile f : PENDING) {
         synchronized (f.turn) {
            if (f.problem != null) {
               return f.problem;
            }
         }
      }

      return null;
   }

   public final boolean failing() {
      synchronized (this.turn) {
         return this.problem != null;
      }
   }

   public final Path path() {
      return this.file;
   }

   public final StoredFile.State state() {
      return this.state;
   }

   public final String pending() {
      synchronized (this.turn) {
         StoredFile.Text t = this.newest();
         return t == null ? null : t.text;
      }
   }

   public final long pendingSince() {
      synchronized (this.turn) {
         StoredFile.Text t = this.newest();
         return t == null ? 0L : t.millis;
      }
   }

   private StoredFile.Text newest() {
      return this.next != null ? this.next : (this.current != null ? this.current : this.unwritten);
   }

   public final String newestText(int attempts) {
      String t = this.pending();
      return t != null ? t : this.readText(attempts);
   }

   public final JsonObject newestJson(int attempts) {
      String t = this.pending();
      return t != null ? parse(t) : this.readJson(attempts);
   }

   private void giveUpUnwritten() {
      synchronized (this.turn) {
         this.unwritten = null;
         if (this.next == null && this.current == null) {
            this.problem = null;
            PENDING.remove(this);
         }
      }
   }

   public final String readText(int attempts) {
      synchronized (this.io) {
         this.giveUpUnwritten();
         int i = 1;

         while (true) {
            String text = this.readOnce();
            if (this.state != StoredFile.State.UNREADABLE || i >= attempts) {
               return text;
            }

            pause();
            i++;
         }
      }
   }

   public final JsonObject readJson(int attempts) {
      synchronized (this.io) {
         this.giveUpUnwritten();
         int i = 1;

         while (true) {
            String text = this.readOnce();
            JsonObject o = text == null ? null : parse(text);
            if (text != null && o == null) {
               this.state = StoredFile.State.DAMAGED;
               this.kept = false;
            }

            if (o != null || this.state == StoredFile.State.MISSING || i >= attempts) {
               return o;
            }

            pause();
            i++;
         }
      }
   }

   private String readOnce() {
      try {
         long modified = attributes(this.file).lastModifiedTime().to(TimeUnit.NANOSECONDS);
         byte[] b = this.load(this.file);
         this.known = new StoredFile.Known(modified, b);
         this.state = StoredFile.State.OK;
         return new String(b, StandardCharsets.UTF_8);
      } catch (NoSuchFileException var4) {
         this.known = null;
         this.state = StoredFile.State.MISSING;
      } catch (IOException var5) {
         this.state = StoredFile.State.UNREADABLE;
      }

      return null;
   }

   static JsonObject parse(String text) {
      try {
         JsonElement e = new JsonParser().parse(text);
         return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
      } catch (RuntimeException var2) {
         return null;
      }
   }

   public final void damaged() {
      synchronized (this.io) {
         if (this.state == StoredFile.State.OK) {
            this.state = StoredFile.State.DAMAGED;
            this.kept = false;
         }
      }
   }

   public final boolean changedOnDisk() {
      StoredFile.Known k = this.known;

      try {
         BasicFileAttributes a = attributes(this.file);
         return k == null || !k.looksLike(a);
      } catch (IOException var3) {
         return false;
      }
   }

   private boolean holdsAnother() {
      StoredFile.Known k = this.known;

      boolean another;
      try {
         BasicFileAttributes a = attributes(this.file);
         if (k != null && a.size() == k.bytes.length) {
            try {
               another = !Arrays.equals(this.load(this.file), k.bytes);
            } catch (NoSuchFileException var5) {
               another = false;
            } catch (IOException var6) {
               another = !k.looksLike(a);
            }
         } else {
            another = true;
         }
      } catch (IOException var7) {
         return false;
      }

      if (another) {
         this.known = null;
      }

      return another;
   }

   public final void write(String text) throws IOException {
      this.write(new StoredFile.Text(text, false, false));
   }

   public final void writeIfUnchanged(String text) throws IOException {
      this.write(new StoredFile.Text(text, true, false));
   }

   private void write(StoredFile.Text text) throws IOException {
      synchronized (this.io) {
         synchronized (this.turn) {
            this.give(text);
         }

         this.writeNext(true);
      }
   }

   private void give(StoredFile.Text text) {
      this.next = text;
      this.unwritten = null;
      PENDING.add(this);
   }

   public final void writeLater(String text) {
      this.writeLater(new StoredFile.Text(text, false, false));
   }

   public final void writeLaterIfUnchanged(String text) {
      this.writeLater(new StoredFile.Text(text, true, false));
   }

   public final void replaceLater(String text) {
      this.writeLater(new StoredFile.Text(text, false, true));
   }

   private void writeLater(StoredFile.Text text) {
      synchronized (this.turn) {
         this.give(text);
         if (this.scheduled) {
            return;
         }

         this.scheduled = true;
      }

      WRITER.execute(() -> {
         synchronized (this.io) {
            synchronized (this.turn) {
               this.scheduled = false;
            }

            try {
               this.writeNext(false);
            } catch (RuntimeException | IOException var5) {
            }
         }
      });
   }

   private void retry() {
      synchronized (this.io) {
         synchronized (this.turn) {
            this.retrying = false;
         }

         try {
            this.writeNext(true);
         } catch (RuntimeException | IOException var5) {
         }
      }
   }

   public final void flush() throws IOException {
      synchronized (this.io) {
         this.writeNext(true);
      }
   }

   public static void flushAll() {
      for (StoredFile f : PENDING) {
         try {
            f.flush();
         } catch (RuntimeException | IOException var3) {
            System.err.println("[aetheris] could not write " + f.path() + ": " + var3);
         }
      }
   }

   public final void cancel() {
      synchronized (this.turn) {
         this.next = null;
         this.unwritten = null;
         this.failure = null;
         this.problem = null;
         this.dropped = this.current != null;
         if (!this.dropped) {
            PENDING.remove(this);
         }

         this.turn.notifyAll();
      }

      synchronized (this.io) {
         ;
      }
   }

   private void writeNext(boolean again) throws IOException {
      StoredFile.Text t;
      synchronized (this.turn) {
         t = this.next != null ? this.next : (again ? this.unwritten : null);
         if (t == null) {
            return;
         }

         this.next = null;
         this.unwritten = null;
         this.current = t;
         this.dropped = false;
      }

      Exception why = new IOException("the write was broken off");

      try {
         this.put(t);
         why = null;
      } catch (RuntimeException | IOException var18) {
         why = var18;
         throw var18;
      } finally {
         synchronized (this.turn) {
            this.current = null;
            boolean failed = why != null && !this.dropped;
            this.failure = failed ? why : null;
            boolean told = this.problem != null;
            this.problem = failed ? "Could not save " + this.name() + ": " + reason(why) + ". Trying again." : null;
            if (failed && !told) {
               System.err.println("[aetheris] " + this.problem + " (" + why + ")");
            }

            this.unwritten = failed && this.next == null ? t : null;
            this.dropped = false;
            if (this.unwritten == null && this.next == null) {
               PENDING.remove(this);
            }

            if (this.unwritten != null && !this.retrying) {
               this.retrying = true;
               WRITER.schedule(this::retry, this.retryMillis, TimeUnit.MILLISECONDS);
            }
         }
      }
   }

   private String name() {
      Path dir = this.file.toAbsolutePath().getParent();
      return (dir != null && dir.getFileName() != null ? dir.getFileName() + "/" : "") + this.file.getFileName();
   }

   private static String reason(Exception e) {
      if (e instanceof AccessDeniedException) {
         return "another program may have it open";
      } else {
         String why = e instanceof FileSystemException f && f.getReason() != null ? f.getReason() : e.getMessage();
         if (why != null && !why.isBlank()) {
            why = why.strip();
            return !why.endsWith(".") && !why.endsWith("。") ? why : why.substring(0, why.length() - 1);
         } else {
            return e.toString();
         }
      }
   }

   public final boolean writing() {
      synchronized (this.turn) {
         return this.next != null || this.current != null;
      }
   }

   public final Exception takeFailure() {
      synchronized (this.turn) {
         Exception e = this.failure;
         this.failure = null;
         return e;
      }
   }

   private void put(StoredFile.Text t) throws IOException {
      if (t.look && (this.state == StoredFile.State.UNREAD || this.state == StoredFile.State.UNREADABLE)) {
         this.readJson(5);
      }

      if (this.state == StoredFile.State.UNREADABLE && Files.exists(this.file)) {
         throw new IOException(this.file.getFileName() + " could not be read, so it is not written over");
      } else {
         Files.createDirectories(this.file.toAbsolutePath().getParent());
         Path tmp = this.file
            .resolveSibling(this.file.getFileName() + "." + Long.toString(ProcessHandle.current().pid(), 36) + "-" + NUMBER.incrementAndGet() + ".tmp");

         try {
            byte[] bytes = t.text.getBytes(StandardCharsets.UTF_8);
            this.store(tmp, bytes);
            StoredFile.Known k = new StoredFile.Known(attributes(tmp).lastModifiedTime().to(TimeUnit.NANOSECONDS), bytes);
            if (this.state == StoredFile.State.DAMAGED) {
               this.keepBad();
            }

            this.moveOver(tmp, this.file, t.unchanged);
            this.known = k;
            this.state = StoredFile.State.OK;
         } catch (RuntimeException | IOException var6) {
            try {
               Files.deleteIfExists(tmp);
            } catch (IOException var5) {
            }

            throw var6;
         }
      }
   }

   private void moveOver(Path from, Path to, boolean unchanged) throws IOException {
      long start = System.nanoTime();
      long pause = 2L;
      boolean interrupted = false;

      while (true) {
         try {
            synchronized (this.turn) {
               if (this.dropped) {
                  throw new IOException("not wanted any more");
               }
            }

            if (unchanged && this.holdsAnother()) {
               throw new StoredFile.ChangedException(this.file.getFileName() + " was changed by another program meanwhile");
            }

            try {
               this.move(from, to);
            } catch (NoSuchFileException var21) {
               throw var21;
            } catch (IOException var22) {
               if (System.nanoTime() - start > this.moveMillis * 1000000L) {
                  throw var22;
               }

               synchronized (this.turn) {
                  try {
                     if (!this.dropped) {
                        this.turn.wait(pause);
                     }
                  } catch (InterruptedException var19) {
                     interrupted = true;
                  }
               }

               pause = Math.min(2L * pause, 50L);
               continue;
            }
         } finally {
            if (interrupted) {
               Thread.currentThread().interrupt();
            }
         }

         return;
      }
   }

   public final void keepBad() throws IOException {
      synchronized (this.io) {
         if (this.state == StoredFile.State.DAMAGED && !this.kept) {
            int i = 1;

            while (true) {
               Path bad = this.file.resolveSibling(this.file.getFileName() + ".bad" + (i == 1 ? "" : i));
               if (i >= 5 || !Files.exists(bad) || this.sameContent(bad)) {
                  try {
                     this.moveOver(this.file, bad, false);
                  } catch (NoSuchFileException var6) {
                  }

                  this.kept = true;
                  this.bad = bad;
                  return;
               }

               i++;
            }
         }
      }
   }

   public final Path bad() {
      return this.bad;
   }

   private boolean sameContent(Path other) {
      try {
         return Files.size(other) == Files.size(this.file) && Arrays.equals(Files.readAllBytes(other), Files.readAllBytes(this.file));
      } catch (IOException var3) {
         return false;
      }
   }

   private static BasicFileAttributes attributes(Path f) throws IOException {
      return Files.readAttributes(f, BasicFileAttributes.class);
   }

   private static void pause() {
      try {
         Thread.sleep(40L);
      } catch (InterruptedException var1) {
         Thread.currentThread().interrupt();
      }
   }

   protected byte[] load(Path from) throws IOException {
      return Files.readAllBytes(from);
   }

   protected void move(Path from, Path to) throws IOException {
      try {
         Files.move(from, to, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException var4) {
         Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
      }
   }

   protected void store(Path to, byte[] bytes) throws IOException {
      try (FileChannel c = FileChannel.open(to, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
         ByteBuffer b = ByteBuffer.wrap(bytes);

         while (b.hasRemaining()) {
            c.write(b);
         }

         c.force(true);
      }
   }

   static {
      WRITER.setKeepAliveTime(10L, TimeUnit.SECONDS);
      WRITER.allowCoreThreadTimeOut(true);
   }

   public static final class ChangedException extends IOException {
      ChangedException(String message) {
         super(message);
      }
   }

   private record Known(long modified, byte[] bytes) {
      boolean looksLike(BasicFileAttributes a) {
         return a.size() == this.bytes.length && a.lastModifiedTime().to(TimeUnit.NANOSECONDS) == this.modified;
      }
   }

   public static enum State {
      UNREAD,
      MISSING,
      OK,
      DAMAGED,
      UNREADABLE;
   }

   private record Text(String text, boolean unchanged, boolean look, long millis) {
      Text(String text, boolean unchanged, boolean look) {
         this(text, unchanged, look, System.currentTimeMillis());
      }
   }
}
