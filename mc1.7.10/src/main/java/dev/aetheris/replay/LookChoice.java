package dev.aetheris.replay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.StoredFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class LookChoice {
   public static final String FILE = "look.json";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final int MOST_PACKS = 4096;
   private final StoredFile file;
   private JsonObject read = new JsonObject();
   private List<LookChoice.Item> packs;
   private String shader;
   private Map<String, String> shaderSettings = Map.of();
   private final Map<String, Map<String, String>> shaderOptions = new LinkedHashMap<>();
   private final ViewChoice view = new ViewChoice();

   private LookChoice(File dir) {
      this.file = StoredFile.of(new File(dir, "look.json").toPath());
   }

   public static LookChoice of(File dir) {
      LookChoice c = new LookChoice(dir);
      JsonObject o = c.file.newestJson(2);
      if (o != null) {
         c.take(o);
      }

      c.view.setChangeListener(c::saveLater);
      return c;
   }

   private void take(JsonObject o) {
      this.read = o;

      try {
         this.packs = o.has("packs") ? items(o.getAsJsonArray("packs")) : null;
         this.shader = o.has("shader") && isName(o.get("shader").getAsString()) ? o.get("shader").getAsString() : null;
         this.shaderSettings = o.has("shaderSettings") ? strings(o.getAsJsonObject("shaderSettings")) : Map.of();
         if (o.has("shaderOptions")) {
            for (Entry<String, JsonElement> e : o.getAsJsonObject("shaderOptions").entrySet()) {
               this.shaderOptions.put(e.getKey(), strings(e.getValue().getAsJsonObject()));
            }
         }

         if (o.has("view")) {
            this.view.load(o.getAsJsonObject("view"));
         }
      } catch (RuntimeException var4) {
         this.file.damaged();
      }
   }

   private static List<LookChoice.Item> items(JsonArray a) {
      List<LookChoice.Item> out = new ArrayList<>();

      for (JsonElement e : a) {
         JsonObject o = e.getAsJsonObject();
         String id = o.get("id").getAsString();
         boolean server = o.get("kind").getAsString().equals("server");
         if (server ? PackSet.isSha1(id) : !id.isEmpty()) {
            out.add(new LookChoice.Item(server ? LookChoice.Kind.SERVER : LookChoice.Kind.OWN, id, flag(o, "on"), server && flag(o, "whole")));
         }

         if (out.size() > 4096) {
            throw new IllegalStateException("too many packs");
         }
      }

      return List.copyOf(out);
   }

   private static boolean flag(JsonObject o, String key) {
      return o.has(key) && o.get(key).getAsBoolean();
   }

   private static Map<String, String> strings(JsonObject o) {
      Map<String, String> out = new LinkedHashMap<>();

      for (Entry<String, JsonElement> e : o.entrySet()) {
         out.put(e.getKey(), e.getValue().getAsString());
      }

      return out;
   }

   private static boolean isName(String s) {
      return !s.equals("..") && !s.equals(".") && s.chars().noneMatch(c -> c == 47 || c == 92 || c == 58 || c < 32);
   }

   public List<LookChoice.Item> packs() {
      return this.packs;
   }

   public void packs(List<LookChoice.Item> packs) {
      this.packs = packs == null ? null : List.copyOf(packs);
   }

   public String shader() {
      return this.shader;
   }

   public void shader(String name) {
      this.shader = name;
   }

   public Map<String, String> shaderSettings() {
      return this.shaderSettings;
   }

   public void shaderSettings(Map<String, String> settings) {
      this.shaderSettings = new LinkedHashMap<>(settings);
   }

   public Map<String, String> shaderOptions(String pack) {
      return this.shaderOptions.get(pack);
   }

   public void shaderOptions(String pack, Map<String, String> options) {
      this.shaderOptions.put(pack, new LinkedHashMap<>(options));
   }

   public boolean hasShaderValues() {
      return !this.shaderSettings.isEmpty() || !this.shaderOptions.isEmpty();
   }

   public ViewChoice view() {
      return this.view;
   }

   public boolean asRecorded() {
      return this.packs == null && this.shader == null && !this.hasShaderValues();
   }

   public void clear() {
      this.packs = null;
      this.shader = null;
      this.shaderSettings = Map.of();
      this.shaderOptions.clear();
   }

   public String line() {
      StringBuilder b = new StringBuilder("As recorded");
      if (this.packs != null) {
         long n = this.packs.stream().filter(LookChoice.Item::on).count();
         b = new StringBuilder("Custom: ").append(n == 0L ? "no" : String.valueOf(n)).append(n == 1L ? " pack" : " packs");
      }

      if (this.shader != null) {
         b.append(", ").append(this.shader.isEmpty() ? "shaders off" : this.shader);
      }

      return b.toString();
   }

   public List<LookChoice.Layer> loaded(List<String> own, PackSet now) {
      List<LookChoice.Layer> out = new ArrayList<>();
      Set<String> there = new HashSet<>();

      for (PackSet.Pack p : now.packs()) {
         there.add(p.sha1());
      }

      if (this.packs == null) {
         for (String name : base(own, now)) {
            out.add(new LookChoice.Layer(LookChoice.Kind.OWN, name));
         }
      } else {
         for (LookChoice.Item i : this.packs) {
            if (i.on && (i.kind == LookChoice.Kind.OWN || i.whole || there.contains(i.id))) {
               out.add(new LookChoice.Layer(i.kind, i.id));
            }
         }
      }

      for (PackSet.Pack p : now.packs()) {
         if (!p.sha1().isEmpty() && !this.lists(LookChoice.Kind.SERVER, p.sha1())) {
            LookChoice.Layer l = new LookChoice.Layer(LookChoice.Kind.SERVER, p.sha1());
            out.remove(l);
            out.add(l);
         }
      }

      return out;
   }

   public static List<String> base(List<String> own, PackSet now) {
      return now.own() == null ? own : now.own();
   }

   public Set<String> whole() {
      Set<String> out = new HashSet<>();

      for (LookChoice.Item i : (Iterable<LookChoice.Item>)this.packs == null ? List.<LookChoice.Item>of() : this.packs) {
         if (i.on && i.whole) {
            out.add(i.id);
         }
      }

      return out;
   }

   public boolean off(String sha1) {
      return this.packs != null && this.packs.stream().anyMatch(i -> i.is(LookChoice.Kind.SERVER, sha1) && !i.on);
   }

   private boolean lists(LookChoice.Kind kind, String id) {
      return this.packs != null && this.packs.stream().anyMatch(i -> i.is(kind, id));
   }

   public List<LookChoice.Item> list(List<String> own, Collection<String> available, Collection<String> recorded) {
      return list(this.packs, own, available, recorded);
   }

   public void choose(List<LookChoice.Item> items, List<String> own, Collection<String> available, Collection<String> recorded) {
      this.packs(on(items).equals(on(list(null, own, available, recorded))) ? null : items);
   }

   private static List<LookChoice.Item> on(List<LookChoice.Item> items) {
      return items.stream().filter(LookChoice.Item::on).toList();
   }

   private static List<LookChoice.Item> list(List<LookChoice.Item> packs, List<String> own, Collection<String> available, Collection<String> recorded) {
      List<LookChoice.Item> out = new ArrayList<>();
      if (packs == null) {
         for (String name : own) {
            out.add(new LookChoice.Item(LookChoice.Kind.OWN, name, true));
         }
      } else {
         for (LookChoice.Item i : packs) {
            if (i.on || (i.kind == LookChoice.Kind.OWN ? available : recorded).contains(i.id)) {
               out.add(i);
            }
         }
      }

      int bottom = 0;

      for (String name : available) {
         if (out.stream().noneMatch(ix -> ix.is(LookChoice.Kind.OWN, name))) {
            out.add(bottom++, new LookChoice.Item(LookChoice.Kind.OWN, name, false));
         }
      }

      for (String sha1 : recorded) {
         if (out.stream().noneMatch(ix -> ix.is(LookChoice.Kind.SERVER, sha1))) {
            out.add(new LookChoice.Item(LookChoice.Kind.SERVER, sha1, true));
         }
      }

      return out;
   }

   public void saveLater() {
      for (String key : new String[]{"packs", "shader", "shaderSettings", "shaderOptions", "view"}) {
         this.read.remove(key);
      }

      if (this.asRecorded() && this.view.asRecorded() && this.read.entrySet().isEmpty()) {
         this.file.cancel();

         try {
            Files.deleteIfExists(this.file.path());
            return;
         } catch (IOException var5) {
         }
      }

      if (this.packs != null) {
         JsonArray a = new JsonArray();

         for (LookChoice.Item i : this.packs) {
            JsonObject o = new JsonObject();
            o.addProperty("kind", i.kind == LookChoice.Kind.SERVER ? "server" : "own");
            o.addProperty("id", i.id);
            o.addProperty("on", i.on);
            if (i.whole) {
               o.addProperty("whole", true);
            }

            a.add(o);
         }

         this.read.add("packs", a);
      }

      if (this.shader != null) {
         this.read.addProperty("shader", this.shader);
      }

      if (!this.shaderSettings.isEmpty()) {
         this.read.add("shaderSettings", json(this.shaderSettings));
      }

      if (!this.shaderOptions.isEmpty()) {
         JsonObject o = new JsonObject();
         this.shaderOptions.forEach((pack, values) -> o.add(pack, json((Map<String, String>)values)));
         this.read.add("shaderOptions", o);
      }

      if (!this.view.asRecorded()) {
         JsonObject o = new JsonObject();
         this.view.save(o);
         this.read.add("view", o);
      }

      this.file.writeLater(GSON.toJson((JsonElement)this.read));
   }

   private static JsonObject json(Map<String, String> m) {
      JsonObject o = new JsonObject();
      m.forEach(o::addProperty);
      return o;
   }

   public record Item(LookChoice.Kind kind, String id, boolean on, boolean whole) {
      public Item(LookChoice.Kind kind, String id, boolean on) {
         this(kind, id, on, false);
      }

      public LookChoice.Item on(boolean on) {
         return new LookChoice.Item(this.kind, this.id, on, this.whole);
      }

      public LookChoice.Item whole(boolean whole) {
         return new LookChoice.Item(this.kind, this.id, this.on, whole);
      }

      boolean is(LookChoice.Kind kind, String id) {
         return this.kind == kind && this.id.equals(id);
      }
   }

   public static enum Kind {
      OWN,
      SERVER;
   }

   public record Layer(LookChoice.Kind kind, String id) {
   }
}
