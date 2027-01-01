package dev.aetheris.replay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.aetheris.core.StoredFile;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

public final class Recording {
   public static final String STREAM = "stream.bin";
   public static final String PART = "stream.part";
   public static final String META = "meta.json";
   public static final String PACKS = "packs.json";
   private static final Set<String> KEYS = Set.of(
      "name",
      "address",
      "singleplayer",
      "player",
      "uuid",
      "client",
      "minecraft",
      "started",
      "durationMs",
      "frames",
      "ticks",
      "bytes",
      "starred",
      "complete",
      "bookmarks",
      "packs",
      "playtime",
      "attacks",
      "otherSound"
   );
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public final File dir;
   public String name = "";
   public String address = "";
   public boolean singleplayer;
   public String player = "";
   public UUID uuid;
   public String client = "";
   public String minecraft = ReplayHost.get().minecraft();
   public long started;
   public Playtime playtime;
   public boolean attacks;
   public Long otherSound;
   public volatile long clock;
   public long durationMs;
   public long frames;
   public long ticks;
   public long bytes;
   public boolean starred;
   public boolean complete;
   public final List<Long> bookmarks = new ArrayList<>();
   public boolean known = true;
   private final Set<String> packs = new LinkedHashSet<>();
   private boolean packsListed;
   private JsonObject more = new JsonObject();
   private final StoredFile meta;

   public Recording(File dir) {
      this.dir = dir;
      this.meta = StoredFile.of(new File(dir, "meta.json").toPath());
   }

   public synchronized List<String> packs() {
      return List.copyOf(this.packs);
   }

   public synchronized void addPack(String sha1) {
      if (PackSet.isSha1(sha1) && this.packs.add(sha1)) {
         this.packsListed = false;
         this.saveLater();
      }
   }

   public File stream() {
      File f = new File(this.dir, "stream.bin");
      return f.isFile() ? f : new File(this.dir, "stream.part");
   }

   public String id() {
      return this.dir.getName();
   }

   public double averageFps() {
      return this.durationMs > 0L ? this.frames * 1000.0 / this.durationMs : 0.0;
   }

   public long size() {
      long n = 0L;
      File[] files = this.dir.listFiles();
      if (files != null) {
         for (File f : files) {
            n += f.length();
         }
      }

      return n;
   }

   public static Recording load(File dir) {
      Recording r = new Recording(dir);
      JsonObject o = r.meta.newestJson(2);
      r.name = dir.getName();
      if (o == null) {
         r.known = r.meta.state() == StoredFile.State.MISSING;
         if (r.known && !new File(dir, "stream.part").isFile() && !new File(dir, "stream.bin").isFile()) {
            return null;
         } else {
            r.started = dir.lastModified();
            r.readPackList();
            return r;
         }
      } else {
         try {
            r.starred = flag(o, "starred");
            r.name = str(o, "name", dir.getName());
            r.address = str(o, "address", "");
            r.singleplayer = flag(o, "singleplayer");
            r.player = str(o, "player", "");

            try {
               r.uuid = o.has("uuid") ? UUID.fromString(o.get("uuid").getAsString()) : null;
            } catch (IllegalArgumentException var5) {
               r.uuid = null;
            }

            r.client = str(o, "client", "");
            r.minecraft = str(o, "minecraft", r.minecraft);
            r.started = num(o, "started");
            r.playtime = Playtime.read(o.get("playtime"));
            r.attacks = flag(o, "attacks");
            r.otherSound = o.has("otherSound") ? num(o, "otherSound") : null;
            r.durationMs = num(o, "durationMs");
            r.frames = num(o, "frames");
            r.ticks = num(o, "ticks");
            r.bytes = num(o, "bytes");
            r.complete = flag(o, "complete");
            if (o.has("bookmarks") && o.get("bookmarks").isJsonArray()) {
               for (JsonElement b : o.getAsJsonArray("bookmarks")) {
                  r.bookmarks.add(b.getAsLong());
               }
            }

            if (!r.takePacks(o)) {
               r.readPackList();
            }

            for (Entry<String, JsonElement> e : o.entrySet()) {
               if (!KEYS.contains(e.getKey())) {
                  r.more.add(e.getKey(), e.getValue());
               }
            }
         } catch (RuntimeException var6) {
            r.meta.damaged();
            r.known = false;
         }

         return r;
      }
   }

   private boolean takePacks(JsonObject o) {
      if (o.has("packs") && o.get("packs").isJsonArray()) {
         for (JsonElement p : o.getAsJsonArray("packs")) {
            if (PackSet.isSha1(p.getAsString())) {
               this.packs.add(p.getAsString());
            }
         }
      }

      return !this.packs.isEmpty();
   }

   private void readPackList() {
      StoredFile file = StoredFile.of(new File(this.dir, "packs.json").toPath());
      JsonObject list = file.newestJson(2);
      if (list != null) {
         this.packsListed = this.takePacks(list);
      } else if (file.state() == StoredFile.State.UNREADABLE) {
         this.known = false;
      }
   }

   public void update(Recording o) {
      this.name = o.name;
      this.address = o.address;
      this.singleplayer = o.singleplayer;
      this.player = o.player;
      this.uuid = o.uuid;
      this.client = o.client;
      this.minecraft = o.minecraft;
      this.started = o.started;
      this.playtime = o.playtime;
      this.attacks = o.attacks;
      this.otherSound = o.otherSound;
      this.durationMs = o.durationMs;
      this.frames = o.frames;
      this.ticks = o.ticks;
      this.bytes = o.bytes;
      this.starred = o.starred;
      this.complete = o.complete;
      this.known = o.known;
      this.more = o.more;
      this.bookmarks.clear();
      this.bookmarks.addAll(o.bookmarks);
      List<String> needed = o.packs();
      synchronized (this) {
         this.packs.clear();
         this.packs.addAll(needed);
         this.packsListed = false;
      }
   }

   public void saveLater() {
      this.meta.writeLater(this.json());
      synchronized (this) {
         if (!this.packsListed && !this.packs.isEmpty()) {
            this.packsListed = true;
            JsonObject list = new JsonObject();
            list.add("packs", packList(this.packs));
            StoredFile.of(new File(this.dir, "packs.json").toPath()).writeLater(GSON.toJson((JsonElement)list));
         }
      }
   }

   private String json() {
      JsonObject o = new JsonObject();
      o.addProperty("format", 1);
      o.addProperty("name", this.name);
      o.addProperty("address", this.address);
      o.addProperty("singleplayer", this.singleplayer);
      o.addProperty("player", this.player);
      if (this.uuid != null) {
         o.addProperty("uuid", this.uuid.toString());
      }

      o.addProperty("client", this.client);
      o.addProperty("minecraft", this.minecraft);
      o.addProperty("started", this.started);
      if (this.playtime != null) {
         o.add("playtime", this.playtime.json());
      }

      if (this.attacks) {
         o.addProperty("attacks", true);
      }

      if (this.otherSound != null) {
         o.addProperty("otherSound", this.otherSound);
      }

      o.addProperty("durationMs", this.durationMs);
      o.addProperty("frames", this.frames);
      o.addProperty("ticks", this.ticks);
      o.addProperty("bytes", this.bytes);
      o.addProperty("starred", this.starred);
      o.addProperty("complete", this.complete);
      JsonArray marks = new JsonArray();

      for (long b : this.bookmarks) {
         marks.add(new JsonPrimitive(b));
      }

      o.add("bookmarks", marks);
      List<String> needed = this.packs();
      if (!needed.isEmpty()) {
         o.add("packs", packList(needed));
      }

      for (Entry<String, JsonElement> e : this.more.entrySet()) {
         o.add(e.getKey(), e.getValue());
      }

      return GSON.toJson((JsonElement)o);
   }

   private static JsonArray packList(Collection<String> packs) {
      JsonArray list = new JsonArray();

      for (String p : packs) {
         list.add(new JsonPrimitive(p));
      }

      return list;
   }

   private static boolean flag(JsonObject o, String key) {
      return o.has(key) && o.get(key).getAsBoolean();
   }

   private static String str(JsonObject o, String key, String fallback) {
      return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : fallback;
   }

   private static long num(JsonObject o, String key) {
      return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsLong() : 0L;
   }
}
