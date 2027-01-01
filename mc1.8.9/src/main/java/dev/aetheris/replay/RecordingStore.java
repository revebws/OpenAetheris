package dev.aetheris.replay;

import dev.aetheris.core.StoredFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class RecordingStore {
   private static final Object EDIT = new Object();
   private static final List<Recording> OPEN = new CopyOnWriteArrayList<>();
   private static final AtomicInteger FINISHED = new AtomicInteger();

   private RecordingStore() {
   }

   public static File root() {
      return new File(ReplayHost.get().gameDir(), "aetheris/recordings");
   }

   public static File videos() {
      return new File(ReplayHost.get().gameDir(), "aetheris/videos");
   }

   public static void opened(Recording r) {
      OPEN.add(r);
   }

   public static void closed(Recording r) {
      OPEN.remove(r);
      FINISHED.incrementAndGet();
   }

   public static int finished() {
      return FINISHED.get();
   }

   public static boolean writing(Recording but) {
      for (Recording r : OPEN) {
         if (r != but) {
            return true;
         }
      }

      return false;
   }

   public static Recording recordingTo(File dir) {
      for (Recording r : OPEN) {
         if (r.dir.equals(dir)) {
            return r;
         }
      }

      return null;
   }

   public static boolean isRecordingTo(File dir) {
      return recordingTo(dir) != null;
   }

   public static List<Recording> list() {
      return list(root());
   }

   public static List<Recording> list(File root) {
      List<Recording> out = new ArrayList<>();
      File[] dirs = root.listFiles(File::isDirectory);
      if (dirs != null) {
         for (File d : dirs) {
            Recording r = Recording.load(d);
            if (r != null) {
               out.add(r);
            }
         }
      }

      out.sort(Comparator.<Recording>comparingLong(rx -> rx.started).reversed());
      return out;
   }

   public static File newFolder(long now) {
      return newFolder(root(), now);
   }

   public static File newFolder(File root, long now) {
      root.mkdirs();
      String base = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date(now));

      for (int i = 1; i < 1000; i++) {
         File d = new File(root, i == 1 ? base : base + "_" + i);
         if (d.mkdir()) {
            return d;
         }

         if (!d.exists()) {
            break;
         }
      }

      throw new IllegalStateException("the recordings folder cannot be written to");
   }

   public static boolean delete(Recording r) {
      synchronized (EDIT) {
         return !isRecordingTo(r.dir) && deleteRecording(r);
      }
   }

   private static boolean deleteRecording(Recording r) {
      if (isLink(r.dir)) {
         return deleteFolder(r.dir);
      } else {
         File stream = r.stream();
         List<String> packs = r.packs();
         if ((stream.delete() || !stream.exists()) && deleteFolder(r.dir)) {
            File root = r.dir.getAbsoluteFile().getParentFile();
            PackStore.beside(root).removeUnused(packs, () -> withOpen(list(root)));
            return true;
         } else {
            return false;
         }
      }
   }

   private static List<Recording> withOpen(List<Recording> listed) {
      List<Recording> all = new ArrayList<>(listed);
      all.addAll(OPEN);
      return all;
   }

   public static boolean deleteFolder(File dir) {
      for (String name : new String[]{"meta.json", "packs.json", "look.json"}) {
         StoredFile.of(new File(dir, name).toPath()).cancel();
      }

      return deleteTree(dir);
   }

   private static boolean deleteTree(File f) {
      File[] kids = isLink(f) ? null : f.listFiles();
      if (kids != null) {
         for (File k : kids) {
            deleteTree(k);
         }
      }

      return f.delete() || !f.exists();
   }

   private static boolean isLink(File f) {
      Path p = f.toPath().toAbsolutePath();

      try {
         BasicFileAttributes a = Files.readAttributes(p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
         return a.isSymbolicLink() || a.isOther() && !p.toRealPath().equals(p.getParent().toRealPath().resolve(p.getFileName()));
      } catch (IOException var3) {
         return true;
      }
   }

   public static boolean setStarred(Recording r, boolean starred) {
      return edit(r, now -> now.starred = starred);
   }

   public static boolean rename(Recording r, String name) {
      return edit(r, now -> now.name = name);
   }

   public static boolean needsPack(Recording r, String sha1) {
      return edit(r, now -> now.addPack(sha1));
   }

   public static boolean hasSound(Recording r, long begins) {
      return edit(r, now -> now.otherSound = begins);
   }

   public static void releasePacks(Collection<String> packs) {
      File root = root();
      PackStore.beside(root).removeUnused(packs, () -> withOpen(list(root)));
   }

   private static boolean edit(Recording r, Consumer<Recording> change) {
      synchronized (EDIT) {
         Recording open = recordingTo(r.dir);
         if (open != null) {
            synchronized (open) {
               change.accept(open);
               open.saveLater();
            }

            change.accept(r);
            return true;
         } else {
            Recording now = Recording.load(r.dir);
            if (now != null && now.known) {
               change.accept(now);
               now.saveLater();
               r.update(now);
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public static long starredBytes(List<Recording> all) {
      return bytes(all, r -> r.starred);
   }

   private static long bytes(List<Recording> all, Predicate<Recording> which) {
      long n = 0L;

      for (Recording r : all) {
         if (which.test(r)) {
            n += r.size();
         }
      }

      return n;
   }

   public static List<Recording> overLimit(List<Recording> newestFirst, long limitBytes, Predicate<Recording> keep) {
      return overLimit(newestFirst, limitBytes, keep, Set.of());
   }

   private static List<Recording> overLimit(List<Recording> newestFirst, long limitBytes, Predicate<Recording> keep, Set<String> without) {
      List<Recording> out = new ArrayList<>();
      RecordingStore.PackUse packs = new RecordingStore.PackUse(newestFirst, without);
      long total = bytes(newestFirst, rx -> !rx.starred && rx.known) + packs.countedBytes();

      for (int i = newestFirst.size() - 1; i > 0 && total > limitBytes; i--) {
         Recording r = newestFirst.get(i);
         if (!r.starred && r.known && !keep.test(r)) {
            out.add(r);
            total -= r.size() + packs.without(r);
         }
      }

      return out;
   }

   public static long packBytes(List<Recording> all) {
      return new RecordingStore.PackUse(all, Set.of()).countedBytes();
   }

   public static boolean roomForPack(File root, long limitBytes, long size) {
      List<Recording> all = list(root);
      long used = bytes(all, r -> !r.starred && r.known) + packBytes(all) + size;
      removeUnneeded(root, all, limitBytes - used);
      return used <= limitBytes;
   }

   private static void removeUnneeded(File root, List<Recording> all, long left) {
      PackStore store = PackStore.beside(root);
      Set<String> unneeded = new HashSet<>(store.all());

      for (Recording r : all) {
         unneeded.removeAll(r.packs());
      }

      long bytes = 0L;

      for (String p : unneeded) {
         bytes += store.size(p);
      }

      if (bytes > left) {
         store.removeUnused(unneeded, () -> withOpen(list(root)));
      }
   }

   public static RecordingStore.Limit enforceLimit(long limitBytes, File made) {
      return enforceLimit(root(), limitBytes, made);
   }

   public static RecordingStore.Limit enforceLimit(File root, long limitBytes, File made) {
      List<Recording> all = list(root);
      removeUnneeded(root, all, limitBytes - bytes(all, rx -> !rx.starred && rx.known) - packBytes(all));
      Predicate<Recording> keep = rx -> rx.dir.equals(made) || isRecordingTo(rx.dir);
      int leftOut = leaveOutPacks(root, all, limitBytes, made, keep);

      for (Recording r : overLimit(all, limitBytes, keep)) {
         synchronized (EDIT) {
            Recording now = Recording.load(r.dir);
            if (now != null && !now.starred && now.known && !isRecordingTo(r.dir) && deleteRecording(now)) {
               ReplayHost.get().info("Removed recording " + r.dir.getName() + " for the storage limit");
            }
         }
      }

      return new RecordingStore.Limit(starredBytes(all) >= limitBytes, leftOut);
   }

   private static int leaveOutPacks(File root, List<Recording> all, long limitBytes, File made, Predicate<Recording> keep) {
      PackStore store = PackStore.beside(root);
      List<String> own = new ArrayList<>();

      for (Recording r : all) {
         if (r.dir.equals(made)) {
            own.addAll(r.packs());
         }
      }

      for (Recording rx : all) {
         if (!rx.dir.equals(made)) {
            own.removeAll(rx.packs());
         }
      }

      own.removeIf(p -> store.size(p) == 0L);
      own.sort(Comparator.comparingLong(store::size));
      int removed = overLimit(all, limitBytes, keep, Set.copyOf(own)).size();
      int n = 0;

      while (!own.isEmpty() && overLimit(all, limitBytes, keep).size() > removed && store.leaveOut(own.remove(own.size() - 1))) {
         n++;
      }

      return n;
   }

   public static void ensureRoot() {
      try {
         Files.createDirectories(root().toPath());
      } catch (IOException var1) {
      }
   }

   public record Limit(boolean starredFill, int packsLeftOut) {
   }

   private static final class PackUse {
      private final Map<String, Integer> users = new HashMap<>();
      private final Map<String, Long> bytes = new HashMap<>();

      PackUse(List<Recording> all, Set<String> without) {
         if (!all.isEmpty() && all.stream().allMatch(rx -> rx.known)) {
            PackStore store = PackStore.beside(all.get(0).dir.getAbsoluteFile().getParentFile());

            for (Recording r : all) {
               for (String p : r.packs()) {
                  if (!without.contains(p)) {
                     this.users.merge(p, r.starred ? 1048576 : 1, Integer::sum);
                     this.bytes.computeIfAbsent(p, store::size);
                  }
               }
            }
         }
      }

      long countedBytes() {
         long n = 0L;

         for (Entry<String, Integer> e : this.users.entrySet()) {
            n += e.getValue() < 1048576 ? this.bytes.get(e.getKey()) : 0L;
         }

         return n;
      }

      long without(Recording r) {
         long n = 0L;

         for (String p : r.packs()) {
            if (this.users.containsKey(p) && this.users.merge(p, -1, Integer::sum) == 0) {
               n += this.bytes.get(p);
            }
         }

         return n;
      }
   }
}
