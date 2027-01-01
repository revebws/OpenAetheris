package dev.aetheris.mc189.bench;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class BenchScenes {
   public final String worldName;
   public final long worldSeed;
   public final List<String> common = new ArrayList<>();
   private final JsonObject scenes;

   private BenchScenes(JsonObject root) {
      JsonObject world = root.getAsJsonObject("world");
      this.worldName = world.get("name").getAsString();
      this.worldSeed = world.get("seed").getAsLong();

      for (JsonElement e : root.getAsJsonArray("common")) {
         this.common.add(e.getAsString());
      }

      this.scenes = root.getAsJsonObject("scenes");
   }

   public static BenchScenes load() throws IOException {
      BenchScenes var2;
      try (InputStream in = BenchScenes.class.getResourceAsStream("/assets/aetheris/bench/scenes.json")) {
         if (in == null) {
            throw new IOException("scenes.json missing from the mod jar");
         }

         JsonElement root = new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8));
         var2 = new BenchScenes(root.getAsJsonObject());
      }

      return var2;
   }

   public BenchScenes.Scene get(String id) {
      JsonElement el = this.scenes.get(id);
      if (el == null) {
         return null;
      } else {
         JsonObject o = el.getAsJsonObject();
         BenchScenes.Scene s = new BenchScenes.Scene();
         s.id = id;
         s.description = o.get("description").getAsString();
         JsonArray pos = o.getAsJsonArray("pos");
         s.x = pos.get(0).getAsDouble();
         s.y = pos.get(1).getAsDouble();
         s.z = pos.get(2).getAsDouble();
         s.yaw = o.get("yaw").getAsFloat();
         s.pitch = o.get("pitch").getAsFloat();
         String view = System.getProperty("aetheris.bench.view");
         if (view != null && view.indexOf(44) > 0) {
            s.yaw = Float.parseFloat(view.substring(0, view.indexOf(44)).trim());
            s.pitch = Float.parseFloat(view.substring(view.indexOf(44) + 1).trim());
         }

         for (JsonElement c : o.getAsJsonArray("commands")) {
            s.commands.add(c.getAsString());
         }

         JsonObject expect = o.getAsJsonObject("expect");
         s.expectArmorStands = expect.get("armorStands").getAsInt();
         s.expectTileEntities = expect.get("tileEntities").getAsInt();
         s.expectPlayers = expect.has("players") ? expect.get("players").getAsInt() : 0;
         if (o.has("world")) {
            JsonObject w = o.getAsJsonObject("world");
            s.worldType = w.has("type") ? w.get("type").getAsString() : null;
            s.worldGenerator = w.has("generator") ? w.get("generator").getAsString() : null;
         }

         s.crowd = o.has("crowd") ? o.getAsJsonObject("crowd") : null;
         JsonObject dyn = o.has("dynamic") ? o.getAsJsonObject("dynamic") : null;
         if (dyn != null) {
            s.dynamicEvery = dyn.has("every") ? dyn.get("every").getAsInt() : 0;
            if (dyn.has("cycle")) {
               for (JsonElement c : dyn.getAsJsonArray("cycle")) {
                  s.dynamicCycle.add(c.getAsString());
               }
            }

            if (dyn.has("walk")) {
               JsonArray walk = dyn.getAsJsonArray("walk");
               s.walkX = walk.get(0).getAsDouble();
               s.walkZ = walk.get(1).getAsDouble();
            }
         }

         return s;
      }
   }

   public static final class Scene {
      public String id;
      public String description;
      public double x;
      public double y;
      public double z;
      public float yaw;
      public float pitch;
      public final List<String> commands = new ArrayList<>();
      public int expectArmorStands;
      public int expectTileEntities;
      public int dynamicEvery;
      public final List<String> dynamicCycle = new ArrayList<>();
      public double walkX;
      public double walkZ;
      public String worldType;
      public String worldGenerator;
      public JsonObject crowd;
      public int expectPlayers;

      public boolean flat() {
         return "flat".equalsIgnoreCase(this.worldType);
      }

      public boolean isDynamic() {
         return this.dynamicEvery > 0 && !this.dynamicCycle.isEmpty() || this.walkX != 0.0 || this.walkZ != 0.0;
      }

      public String teleportCommand() {
         return String.format(Locale.ROOT, "tp @p %s %s %s %s %s", this.x, this.y, this.z, this.yaw, this.pitch);
      }
   }
}
