package dev.aetheris.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

final class WrittenProfiles {
   private static final int MOST = 500;
   private final Path file;
   private final Supplier<List<StoredFile>> profiles;
   private boolean usedBefore;
   private boolean wasComplete;
   private boolean begun;
   private final Set<String> waiting = new LinkedHashSet<>();

   WrittenProfiles(Path file, Supplier<List<StoredFile>> profiles) {
      this.file = file;
      this.profiles = profiles;
   }

   void begin(boolean usedBefore, boolean wasComplete) {
      this.usedBefore = usedBefore;
      this.wasComplete = wasComplete;
      this.lists(5);
   }

   boolean complete() {
      return this.begun && this.waiting.isEmpty() && StoredFile.of(this.file).pending() == null;
   }

   boolean has(String text) {
      WrittenProfiles.Lists known = this.lists(1);
      return known == null || known.own.contains(hash(text));
   }

   void add(String text) {
      this.waiting.add(hash(text));
      this.lists(5);
   }

   void other(String text) {
      WrittenProfiles.Lists known = this.lists(1);
      String hash = hash(text);
      if (known != null && !known.own.contains(hash) && known.others.add(hash)) {
         this.write(known);
      }
   }

   private WrittenProfiles.Lists lists(int attempts) {
      StoredFile stored = StoredFile.of(this.file);
      JsonObject root = stored.newestJson(attempts);
      if (root == null && stored.state() == StoredFile.State.UNREADABLE) {
         return null;
      } else {
         boolean there = root != null && root.has("sha256");
         WrittenProfiles.Lists known = new WrittenProfiles.Lists(hashes(root, "sha256"), hashes(root, "others"));
         boolean changed = !there;
         if (!this.begun || !there) {
            boolean own = this.begun || (there ? !this.wasComplete : this.usedBefore);
            boolean all = true;

            for (StoredFile f : this.profiles.get()) {
               String text = f.newestText(attempts);
               if (text == null) {
                  all &= f.state() != StoredFile.State.UNREADABLE;
               } else if (!known.own.contains(hash(text)) && !known.others.contains(hash(text))) {
                  (own ? known.own : known.others).add(hash(text));
                  changed = true;
               }
            }

            this.begun = all;
         }

         for (String hash : this.waiting) {
            known.others.remove(hash);
            known.own.remove(hash);
            known.own.add(hash);
            changed = true;
         }

         this.waiting.clear();
         if (changed) {
            this.write(known);
         }

         return known;
      }
   }

   private static Set<String> hashes(JsonObject root, String name) {
      Set<String> out = new LinkedHashSet<>();
      JsonElement list = root == null ? null : root.get(name);
      if (list != null && list.isJsonArray()) {
         for (JsonElement e : list.getAsJsonArray()) {
            if (e.isJsonPrimitive()) {
               out.add(e.getAsString());
            }
         }
      }

      return out;
   }

   private void write(WrittenProfiles.Lists known) {
      JsonObject root = new JsonObject();
      root.addProperty("version", 1);
      root.add("sha256", newest(known.own));
      root.add("others", newest(known.others));
      StoredFile.of(this.file).replaceLater(root.toString());
   }

   private static JsonArray newest(Set<String> hashes) {
      JsonArray list = new JsonArray();
      int skip = hashes.size() - 500;

      for (String hash : hashes) {
         if (skip-- <= 0) {
            list.add(new JsonPrimitive(hash));
         }
      }

      return list;
   }

   private static String hash(String text) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
      } catch (NoSuchAlgorithmException var2) {
         throw new IllegalStateException(var2);
      }
   }

   private record Lists(Set<String> own, Set<String> others) {
   }
}
