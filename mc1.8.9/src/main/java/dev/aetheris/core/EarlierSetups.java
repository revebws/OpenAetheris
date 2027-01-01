package dev.aetheris.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public final class EarlierSetups {
   public static final int KEPT = 5;
   private final Path dir;
   private final Path old;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

   EarlierSetups(Path dir, Path old) {
      this.dir = dir;
      this.old = old;
   }

   public List<EarlierSetups.Entry> list() {
      this.takeOver();
      List<EarlierSetups.Entry> out = new ArrayList<>();

      for (StoredFile f : StoredFile.jsonIn(this.dir)) {
         JsonObject setup = f.newestJson(1);
         if (setup != null) {
            out.add(entry(f.path(), setup));
         }
      }

      out.sort((a, b) -> Long.compare(b.when, a.when));
      return out;
   }

   private static EarlierSetups.Entry entry(Path file, JsonObject setup) {
      JsonElement e = setup.get("kept");
      JsonObject kept = e != null && e.isJsonObject() ? e.getAsJsonObject() : new JsonObject();
      JsonElement when = kept.get("when");
      JsonElement profile = kept.get("profile");
      long millis = 0L;

      try {
         millis = when != null ? when.getAsLong() : Files.getLastModifiedTime(file).toMillis();
      } catch (RuntimeException | IOException var9) {
      }

      return new EarlierSetups.Entry(file, setup, millis, profile != null && profile.isJsonPrimitive() ? profile.getAsString() : null, kept.has("when"));
   }

   private void takeOver() {
      try {
         if (Files.isRegularFile(this.old)) {
            Files.createDirectories(this.dir);
            Files.move(this.old, this.free(Files.getLastModifiedTime(this.old).toMillis()));
         }
      } catch (IOException var2) {
      }
   }

   private Path free(long millis) {
      Path file;
      do {
         file = this.dir.resolve("setup-" + millis++ + ".json");
      } while (Files.exists(file) || StoredFile.of(file).pending() != null);

      return file;
   }

   List<EarlierSetups.Entry> keep(JsonObject setup, String profile, EarlierSetups.Entry back, Predicate<JsonObject> inProfile) {
      List<EarlierSetups.Entry> there = this.list();
      long now = System.currentTimeMillis();
      long newest = there.isEmpty() ? 0L : there.get(0).when;
      if (newest >= now && newest < now + 1000L) {
         now = newest + 1L;
      }

      Path file = null;

      for (EarlierSetups.Entry e : there) {
         boolean less = e.setup.has("keybinds") && !setup.has("keybinds");
         if (!less && ProfileStore.same(e.setup, setup)) {
            file = e.file;
            profile = e.known && e.profile == null ? null : profile;
            there.remove(e);
            break;
         }
      }

      JsonObject kept = new JsonObject();
      kept.addProperty("when", now);
      if (profile != null) {
         kept.addProperty("profile", profile);
      }

      setup.add("kept", kept);
      StoredFile.of(file == null ? this.free(now) : file).replaceLater(this.gson.toJson((JsonElement)setup));
      setup.remove("kept");
      List<EarlierSetups.Entry> gone = new ArrayList<>();
      Collections.reverse(there);
      there.removeIf(ex -> back != null && ex.file.equals(back.file));
      int room = 5 - (back == null ? 1 : 2);

      while (there.size() > room) {
         EarlierSetups.Entry ex = first(there, x -> inProfile.test(x.setup));
         boolean lost = ex == null;
         ex = lost ? first(there, x -> x.profile != null) : ex;
         ex = ex == null ? there.get(0) : ex;
         there.remove(ex);
         StoredFile.of(ex.file).cancel();

         try {
            Files.deleteIfExists(ex.file);
            if (lost) {
               gone.add(ex);
            }
         } catch (IOException var17) {
         }
      }

      return gone;
   }

   private static EarlierSetups.Entry first(List<EarlierSetups.Entry> of, Predicate<EarlierSetups.Entry> which) {
      for (EarlierSetups.Entry e : of) {
         if (which.test(e)) {
            return e;
         }
      }

      return null;
   }

   public static final class Entry {
      final Path file;
      final JsonObject setup;
      public final long when;
      public final String profile;
      final boolean known;

      Entry(Path file, JsonObject setup, long when, String profile, boolean known) {
         this.file = file;
         this.setup = setup;
         this.when = when;
         this.profile = profile;
         this.known = known;
      }

      public String title() {
         return this.profile != null ? "“" + this.profile + "” with changes" : (this.known ? "Your own setup" : "An earlier setup");
      }
   }
}
