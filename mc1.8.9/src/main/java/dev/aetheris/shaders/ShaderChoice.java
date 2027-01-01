package dev.aetheris.shaders;

import dev.aetheris.replay.LookChoice;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ShaderChoice {
   private static final String PACK_KEY = "shaderPack";
   private static final String RECORDING = "recording:";
   private final Path file;
   private final Path folder;
   private ShaderSettings own = new ShaderSettings();
   private String ownPack = "";
   private ShaderSettings settings = this.own;
   private String pack = "";
   private LookChoice look;
   private String recording;
   private Runnable changed;
   private boolean touched;

   public ShaderChoice(Path file, Path folder) {
      this.file = file;
      this.folder = folder;
   }

   public void read(String started) throws IOException {
      try {
         this.own = ShaderSettings.read(this.file);
      } finally {
         this.settings = this.own;
         this.ownPack = started != null ? started : this.own.pack;
         this.pack = this.ownPack;
      }
   }

   public String pack() {
      return this.pack;
   }

   public ShaderSettings settings() {
      return this.settings.copy();
   }

   public boolean watching() {
      return this.look != null;
   }

   public boolean follows() {
      return this.look != null && this.look.shader() == null;
   }

   public void choose(String name) throws IOException {
      this.pack = name;
      if (this.look != null) {
         this.look.shader(name);
         this.changed.run();
      } else {
         this.ownPack = name;
         this.own.pack = name;
         this.own.write(this.file);
      }
   }

   public boolean settings(ShaderSettings s) throws IOException {
      boolean again = !s.sameRendering(this.settings) && !this.pack.isEmpty();
      ShaderSettings n = s.copy();
      n.pack = this.settings.pack;
      this.settings = n;
      if (this.look != null) {
         this.touched = true;
         this.look.shader(this.pack);
         this.look.shaderSettings(values(n));
         this.changed.run();
      } else {
         this.own = n;
         this.own.write(this.file);
      }

      return again;
   }

   private static Map<String, String> values(ShaderSettings s) {
      Map<String, String> out = new LinkedHashMap<>();

      for (String line : s.lines()) {
         int eq = line.indexOf(61);
         out.put(line.substring(0, eq), line.substring(eq + 1));
      }

      out.remove("shaderPack");
      return out;
   }

   public Map<String, String> options(String name) {
      Map<String, String> o = this.look == null ? null : this.look.shaderOptions(name);
      return o == null ? null : Map.copyOf(o);
   }

   public void load(ShaderPack p, String name, Map<String, String> options) throws IOException {
      if (options == null) {
         p.loadValues(this.folder.resolve(name + ".txt"));
      } else {
         p.resetValues();
         options.forEach(p::setValue);
      }
   }

   public Object owner() {
      return this.look;
   }

   public void save(ShaderPack p, String name, Object owner) throws IOException {
      if (owner == this.look) {
         if (this.look != null) {
            this.touched = true;
            this.look.shader(this.pack);
            this.look.shaderOptions(name, p.values());
            this.changed.run();
         } else {
            p.saveValues(this.folder.resolve(name + ".txt"));
         }
      }
   }

   public boolean watch(LookChoice look, String id, Runnable changed) {
      this.look = look;
      this.changed = changed;
      this.recording = id;
      this.touched = false;
      return this.follow();
   }

   public boolean follow() {
      boolean before = this.touched;
      this.touched = this.look.hasShaderValues();
      ShaderSettings s = this.own.copy();
      if (!this.look.shaderSettings().isEmpty()) {
         Map<String, String> all = values(s);
         all.putAll(this.look.shaderSettings());
         s = ShaderSettings.parse(all.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
      }

      s.pack = this.own.pack;
      this.settings = s;
      this.pack = this.look.shader() == null ? this.ownPack : this.look.shader();
      return before || this.touched;
   }

   public boolean leave() {
      boolean again = this.touched;
      this.look = null;
      this.changed = null;
      this.recording = null;
      this.touched = false;
      this.settings = this.own;
      this.pack = this.ownPack;
      return again;
   }

   public String marker(String name) {
      return this.look == null || this.look.shader() == null && !this.look.hasShaderValues() ? name : "recording:" + this.recording + ":" + name;
   }

   public boolean still(String mark) {
      return !this.pack.isEmpty() && mark.equals(this.marker(this.pack));
   }

   public static String failure(String pack, String status) {
      String why = status.replaceFirst("^Failed(?: to load)?: ", "").trim();
      return "The shader pack " + pack + " does not work here" + (why.isEmpty() ? "." : ": " + why + (why.endsWith(".") ? "" : "."));
   }

   public static String markedRecording(String mark) {
      int end = mark.startsWith("recording:") ? mark.indexOf(58, "recording:".length()) : -1;
      return end < 0 ? null : mark.substring("recording:".length(), end);
   }

   public static String markedPack(String mark) {
      return mark.substring(mark.lastIndexOf(58) + 1);
   }
}
