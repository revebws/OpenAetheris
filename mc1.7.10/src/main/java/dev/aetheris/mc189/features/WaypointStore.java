package dev.aetheris.mc189.features;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.StoredFile;
import dev.aetheris.mc189.AetherisClient;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;

public final class WaypointStore {
   public static final int MAX_PER_WORLD = 64;
   public static final int MAX_NAME = 32;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final long RETRY_NANOS = 5000000000L;
   private static final long EXIT_NANOS = 2000000000L;
   private Map<String, List<WaypointStore.Waypoint>> worlds = new LinkedHashMap<>();
   private Map<String, List<WaypointStore.Waypoint>> base = new LinkedHashMap<>();
   private Map<String, List<WaypointStore.Waypoint>> written;
   private StoredFile file;
   private boolean loaded;
   private boolean unsaved;
   private boolean waiting;
   private long waitUntilNanos;
   private UnaryOperator<String> keys = UnaryOperator.identity();

   synchronized void setKeys(UnaryOperator<String> today) {
      this.keys = today;
   }

   synchronized void setFile(Path path) {
      if (this.file == null || !path.equals(this.file.path())) {
         this.setFile(new StoredFile(path));
      }
   }

   synchronized void setFile(StoredFile stored) {
      this.file = stored;
      this.loaded = false;
      this.waiting = false;
      this.worlds = new LinkedHashMap<>();
      this.base = new LinkedHashMap<>();
      this.written = null;
   }

   private void ensureLoaded() {
      if (!this.loaded && this.file != null && (!this.waiting || System.nanoTime() - this.waitUntilNanos >= 0L)) {
         JsonObject root = this.file.readJson(this.waiting ? 1 : 5);
         if (this.file.state() == StoredFile.State.UNREADABLE) {
            if (!this.waiting) {
               AetherisClient.LOGGER.warn("Could not read {}; trying again while the game runs", this.file.path());
            }

            this.retryLater();
         } else {
            this.waiting = false;
            this.loaded = true;
            this.takeIn(root);
            if (this.unsaved) {
               this.save();
            }
         }
      }
   }

   private void retryLater() {
      this.waiting = true;
      this.waitUntilNanos = System.nanoTime() + 5000000000L;
   }

   private void takeIn(JsonObject root) {
      Map<String, List<WaypointStore.Waypoint>> read = new LinkedHashMap<>();
      if (root != null && !parse(root, read)) {
         this.file.damaged();
      }

      read = this.renamed(read);
      if (this.file.state() == StoredFile.State.DAMAGED) {
         AetherisClient.LOGGER.warn("{} is damaged; it is kept as .bad when waypoints are saved next", this.file.path());
      }

      if (root != null) {
         this.worlds = merge(this.base, this.worlds, read);
         this.base = copy(read);
      }
   }

   private Map<String, List<WaypointStore.Waypoint>> renamed(Map<String, List<WaypointStore.Waypoint>> read) {
      Map<String, List<WaypointStore.Waypoint>> out = new LinkedHashMap<>();

      for (Entry<String, List<WaypointStore.Waypoint>> w : read.entrySet()) {
         String key = this.keys.apply(w.getKey());
         this.unsaved = this.unsaved | !key.equals(w.getKey());
         List<WaypointStore.Waypoint> list = out.putIfAbsent(key, w.getValue());

         for (WaypointStore.Waypoint p : (Iterable<WaypointStore.Waypoint>)list == null ? List.<WaypointStore.Waypoint>of() : w.getValue()) {
            if (find(list, p) < 0 && (!p.death || !list.stream().anyMatch(o -> o.death))) {
               list.add(p);
            }
         }
      }

      return out;
   }

   private static boolean parse(JsonObject root, Map<String, List<WaypointStore.Waypoint>> out) {
      JsonElement all = root.get("worlds");
      if (all != null && all.isJsonObject()) {
         boolean whole = true;

         for (Entry<String, JsonElement> w : all.getAsJsonObject().entrySet()) {
            if (!w.getValue().isJsonArray()) {
               whole = false;
            } else {
               List<WaypointStore.Waypoint> list = new ArrayList<>();

               for (JsonElement e : w.getValue().getAsJsonArray()) {
                  WaypointStore.Waypoint p = e.isJsonObject() ? read(e.getAsJsonObject()) : null;
                  if (p != null) {
                     list.add(p);
                  } else {
                     whole = false;
                  }
               }

               if (!list.isEmpty()) {
                  out.put(w.getKey(), list);
               }
            }
         }

         return whole;
      } else {
         return false;
      }
   }

   static Map<String, List<WaypointStore.Waypoint>> merge(
      Map<String, List<WaypointStore.Waypoint>> base, Map<String, List<WaypointStore.Waypoint>> mine, Map<String, List<WaypointStore.Waypoint>> theirs
   ) {
      Map<String, List<WaypointStore.Waypoint>> out = copy(theirs);
      Set<String> names = new LinkedHashSet<>(base.keySet());
      names.addAll(mine.keySet());

      for (String world : names) {
         List<WaypointStore.Waypoint> was = base.getOrDefault(world, Collections.emptyList());
         List<WaypointStore.Waypoint> is = mine.getOrDefault(world, Collections.emptyList());
         List<WaypointStore.Waypoint> to = out.computeIfAbsent(world, k -> new ArrayList<>());

         for (WaypointStore.Waypoint p : was) {
            if (find(is, p) < 0 && find(to, p) >= 0) {
               to.remove(find(to, p));
            }
         }

         for (WaypointStore.Waypoint px : is) {
            int at = find(to, px);
            if (at >= 0) {
               to.set(at, px);
            } else if (find(was, px) < 0) {
               if (px.death) {
                  to.removeIf(o -> o.death);
               }

               to.add(px);
            }
         }

         if (to.isEmpty()) {
            out.remove(world);
         }
      }

      return out;
   }

   private static int find(List<WaypointStore.Waypoint> list, WaypointStore.Waypoint p) {
      for (int i = 0; i < list.size(); i++) {
         if (list.get(i).same(p)) {
            return i;
         }
      }

      return -1;
   }

   private static Map<String, List<WaypointStore.Waypoint>> copy(Map<String, List<WaypointStore.Waypoint>> from) {
      Map<String, List<WaypointStore.Waypoint>> out = new LinkedHashMap<>();

      for (Entry<String, List<WaypointStore.Waypoint>> w : from.entrySet()) {
         List<WaypointStore.Waypoint> list = new ArrayList<>();

         for (WaypointStore.Waypoint p : w.getValue()) {
            list.add(p.copy());
         }

         out.put(w.getKey(), list);
      }

      return out;
   }

   private static WaypointStore.Waypoint read(JsonObject o) {
      try {
         String name = o.get("name").getAsString();
         WaypointStore.Waypoint p = new WaypointStore.Waypoint(
            name.length() > 32 ? name.substring(0, 32) : name,
            o.get("x").getAsInt(),
            o.get("y").getAsInt(),
            o.get("z").getAsInt(),
            o.has("dimension") ? o.get("dimension").getAsInt() : 0,
            o.has("color") ? o.get("color").getAsInt() & 16777215 : 7110143
         );
         p.visible = !o.has("visible") || o.get("visible").getAsBoolean();
         p.death = o.has("death") && o.get("death").getAsBoolean();
         return p;
      } catch (RuntimeException var3) {
         return null;
      }
   }

   public synchronized void save() {
      this.save(1);
   }

   private void save(int attempts) {
      if (this.file != null) {
         this.unsaved = true;
         if (this.loaded) {
            this.settle();
            if (!this.file.writing() && this.file.changedOnDisk()) {
               JsonObject root = this.file.readJson(attempts);
               if (this.file.state() == StoredFile.State.UNREADABLE) {
                  this.retryLater();
                  return;
               }

               this.takeIn(root);
            }

            this.file.writeLaterIfUnchanged(GSON.toJson((JsonElement)this.toJson()));
            this.written = copy(this.worlds);
            this.unsaved = false;
            this.waiting = false;
         }
      }
   }

   private void settle() {
      if (this.written != null && !this.file.writing()) {
         Exception failure = this.file.takeFailure();
         if (failure == null) {
            this.base = this.written;
         } else {
            AetherisClient.LOGGER.warn("Could not save {}", this.file.path(), failure);
            this.unsaved = true;
            this.retryLater();
         }

         this.written = null;
      }
   }

   synchronized void tick() {
      if (this.file != null) {
         this.settle();
         if (this.unsaved && (!this.waiting || System.nanoTime() - this.waitUntilNanos >= 0L)) {
            if (this.loaded) {
               this.save();
            } else {
               this.ensureLoaded();
            }
         }
      }
   }

   public synchronized void flush() {
      if (this.file != null) {
         long start = System.nanoTime();

         for (int i = 0; i < 3; i++) {
            this.settle();
            this.waiting = false;
            if (this.unsaved && this.loaded) {
               this.save(5);
            } else if (this.unsaved) {
               this.ensureLoaded();
            }

            try {
               this.file.flush();
               this.settle();
            } catch (RuntimeException | IOException var5) {
               AetherisClient.LOGGER.warn("Could not save {}", this.file.path(), var5);
               this.file.takeFailure();
               this.written = null;
               this.unsaved = true;
               this.retryLater();
            }

            if (!this.unsaved || System.nanoTime() - start > 2000000000L) {
               return;
            }
         }
      }
   }

   private JsonObject toJson() {
      JsonObject worldsJson = new JsonObject();

      for (Entry<String, List<WaypointStore.Waypoint>> w : this.worlds.entrySet()) {
         if (!w.getValue().isEmpty()) {
            JsonArray list = new JsonArray();

            for (WaypointStore.Waypoint p : w.getValue()) {
               JsonObject o = new JsonObject();
               o.addProperty("name", p.name);
               o.addProperty("x", p.x);
               o.addProperty("y", p.y);
               o.addProperty("z", p.z);
               o.addProperty("dimension", p.dimension);
               o.addProperty("color", p.color);
               o.addProperty("visible", p.visible);
               if (p.death) {
                  o.addProperty("death", true);
               }

               list.add(o);
            }

            worldsJson.add(w.getKey(), list);
         }
      }

      JsonObject root = new JsonObject();
      root.add("worlds", worldsJson);
      return root;
   }

   public synchronized List<WaypointStore.Waypoint> list(String world) {
      this.ensureLoaded();
      List<WaypointStore.Waypoint> l = world == null ? null : this.worlds.get(world);
      return l == null ? Collections.emptyList() : Collections.unmodifiableList(l);
   }

   public synchronized boolean add(String world, WaypointStore.Waypoint p) {
      this.ensureLoaded();
      List<WaypointStore.Waypoint> l = this.worlds.computeIfAbsent(world, k -> new ArrayList<>());
      if (l.stream().filter(o -> !p.death || !o.death).count() >= 64L) {
         return false;
      } else {
         if (p.death) {
            l.removeIf(o -> o.death);
         }

         l.add(p);
         this.save();
         return true;
      }
   }

   public synchronized void remove(String world, WaypointStore.Waypoint p) {
      this.ensureLoaded();
      List<WaypointStore.Waypoint> l = this.worlds.get(world);
      if (l != null && l.remove(p)) {
         if (l.isEmpty()) {
            this.worlds.remove(world);
         }

         this.save();
      }
   }

   public static final class Waypoint {
      public String name;
      public int x;
      public int y;
      public int z;
      public int dimension;
      public int color;
      public boolean visible = true;
      public boolean death;

      public Waypoint(String name, int x, int y, int z, int dimension, int color) {
         this.name = name;
         this.x = x;
         this.y = y;
         this.z = z;
         this.dimension = dimension;
         this.color = color;
      }

      private WaypointStore.Waypoint copy() {
         WaypointStore.Waypoint c = new WaypointStore.Waypoint(this.name, this.x, this.y, this.z, this.dimension, this.color);
         c.visible = this.visible;
         c.death = this.death;
         return c;
      }

      private boolean same(WaypointStore.Waypoint o) {
         return this.x == o.x
            && this.y == o.y
            && this.z == o.z
            && this.dimension == o.dimension
            && this.color == o.color
            && this.visible == o.visible
            && this.death == o.death
            && this.name.equals(o.name);
      }
   }
}
