package dev.aetheris.replay;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.LongPredicate;
import java.util.function.Supplier;

public class PackStore {
   public static final long MAX_BYTES = 262144000L;
   private static final long OLD_MILLIS = 86400000L;
   private static final Object FILES = new Object();
   private static final AtomicInteger BUSY = new AtomicInteger();
   private static ExecutorService worker;
   private final File folder;
   private final Map<String, String> checked = new ConcurrentHashMap<>();

   public PackStore(File folder) {
      this.folder = folder;
   }

   public static PackStore beside(File root) {
      return new PackStore(new File(root.getAbsoluteFile().getParentFile(), "recording-packs"));
   }

   public File file(String sha1) {
      return PackSet.isSha1(sha1) ? new File(this.folder, sha1 + ".zip") : null;
   }

   public long size(String sha1) {
      File f = this.file(sha1);
      return f == null ? 0L : f.length();
   }

   public File verified(String sha1) {
      File f = this.file(sha1);
      if (f != null && f.isFile() && f.length() <= 262144000L) {
         String stamp = f.length() + "/" + f.lastModified();
         if (stamp.equals(this.checked.get(sha1))) {
            return f;
         } else {
            try {
               if (!sha1(f.toPath()).equals(sha1)) {
                  ReplayHost.get().warn("The resource pack " + f.getName() + " of a recording is damaged", null);
                  return null;
               }
            } catch (IOException var5) {
               ReplayHost.get().warn("The resource pack " + f.getName() + " of a recording could not be read", var5);
               return null;
            }

            this.checked.put(sha1, stamp);
            return f;
         }
      } else {
         return null;
      }
   }

   public PackStore.Kept keep(String sha1, Path source, boolean link, LongPredicate room) {
      File target = this.file(sha1);
      if (target == null) {
         return PackStore.Kept.MISSING;
      } else {
         synchronized (FILES) {
            if (this.verified(sha1) != null) {
               return PackStore.Kept.YES;
            }
         }

         Path tmp = null;

         PackStore.Kept e;
         try {
            if (!Files.isRegularFile(source)) {
               return PackStore.Kept.MISSING;
            }

            if (Files.size(source) > 262144000L) {
               return PackStore.Kept.TOO_LARGE;
            }

            if (!room.test(Files.size(source))) {
               return PackStore.Kept.NO_ROOM;
            }

            Files.createDirectories(this.folder.toPath());
            this.removeLeftovers();
            tmp = this.folder.toPath().resolve(sha1 + "." + Long.toHexString(System.nanoTime()) + ".tmp");
            if (!link || !linked(source, tmp)) {
               this.copy(source, tmp);
            }

            if (sha1(tmp).equals(sha1)) {
               synchronized (FILES) {
                  Files.move(tmp, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
                  this.checked.put(sha1, target.length() + "/" + target.lastModified());
               }

               tmp = null;
               return PackStore.Kept.YES;
            }

            e = PackStore.Kept.MISSING;
         } catch (IOException var25) {
            ReplayHost.get().warn("A resource pack could not be kept for the recordings", var25);
            return PackStore.Kept.FAILED;
         } finally {
            if (tmp != null) {
               try {
                  Files.deleteIfExists(tmp);
               } catch (IOException var23) {
               }
            }
         }

         return e;
      }
   }

   private static boolean linked(Path source, Path tmp) {
      try {
         Files.createLink(tmp, source);
         return true;
      } catch (UnsupportedOperationException | SecurityException | IOException var3) {
         return false;
      }
   }

   void copy(Path source, Path tmp) throws IOException {
      try (
         InputStream in = Files.newInputStream(source);
         OutputStream out = Files.newOutputStream(tmp);
      ) {
         byte[] b = new byte[65536];
         long left = 262144000L;

         int n;
         while ((n = in.read(b)) >= 0) {
            left -= n;
            if (left < 0L) {
               throw new IOException("the pack grew while it was copied");
            }

            out.write(b, 0, n);
         }
      }
   }

   private void removeLeftovers() {
      File[] old = this.folder.listFiles((d, name) -> name.endsWith(".tmp"));
      if (old != null) {
         for (File f : old) {
            if (System.currentTimeMillis() - f.lastModified() > 86400000L) {
               f.delete();
            }
         }
      }
   }

   public void removeUnused(Collection<String> gone, Supplier<List<Recording>> left) {
      if (!gone.isEmpty()) {
         synchronized (FILES) {
            Set<String> unused = new HashSet<>(gone);

            for (Recording r : left.get()) {
               if (!r.known) {
                  return;
               }

               unused.removeAll(r.packs());
            }

            for (String sha1 : unused) {
               File f = this.file(sha1);
               if (f != null && f.exists()) {
                  this.checked.remove(sha1);
                  if (!f.delete()) {
                     ReplayHost.get().warn("The resource pack " + f.getName() + " could not be removed", null);
                  }
               }
            }
         }
      }
   }

   public List<String> all() {
      List<String> out = new ArrayList<>();
      String[] names = this.folder.list();
      if (names != null) {
         for (String n : names) {
            if (n.endsWith(".zip") && PackSet.isSha1(n.substring(0, n.length() - 4))) {
               out.add(n.substring(0, n.length() - 4));
            }
         }
      }

      return out;
   }

   boolean leaveOut(String sha1) {
      synchronized (FILES) {
         this.checked.remove(sha1);
         File f = this.file(sha1);
         return f != null && f.delete();
      }
   }

   public int missing(Collection<String> packs) {
      int n = 0;

      for (String sha1 : packs) {
         File f = this.file(sha1);
         if (f == null || !f.isFile()) {
            n++;
         }
      }

      return n;
   }

   public static String sha1(Path file) throws IOException {
      MessageDigest d;
      try {
         d = MessageDigest.getInstance("SHA-1");
      } catch (NoSuchAlgorithmException var6) {
         throw new IOException(var6);
      }

      try (InputStream in = Files.newInputStream(file)) {
         byte[] b = new byte[65536];

         int n;
         while ((n = in.read(b)) >= 0) {
            d.update(b, 0, n);
         }
      }

      return HexFormat.of().formatHex(d.digest());
   }

   public static void later(Runnable job) {
      BUSY.incrementAndGet();

      try {
         worker().execute(() -> {
            try {
               job.run();
            } catch (OutOfMemoryError | RuntimeException var5) {
               ReplayHost.get().warn("Resource packs of recordings", var5);
            } finally {
               BUSY.decrementAndGet();
            }
         });
      } catch (RuntimeException var2) {
         BUSY.decrementAndGet();
         throw var2;
      }
   }

   private static synchronized ExecutorService worker() {
      if (worker == null) {
         worker = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "Aetheris recording packs");
            t.setDaemon(true);
            t.setPriority(4);
            return t;
         });
      }

      return worker;
   }

   public static boolean busy() {
      return BUSY.get() > 0;
   }

   public void keepLater(Recording rec, String sha1, Path source, boolean link, LongPredicate room, Consumer<PackStore.Kept> then) {
      rec.addPack(sha1);
      later(() -> then.accept(this.keep(sha1, source, link, room)));
   }

   public static enum Kept {
      YES,
      MISSING,
      TOO_LARGE,
      NO_ROOM,
      FAILED;
   }
}
