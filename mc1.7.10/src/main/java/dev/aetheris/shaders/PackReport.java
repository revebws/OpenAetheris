package dev.aetheris.shaders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PackReport {
   private static final int MOST_NAMES = 12;
   private final Map<String, Set<String>> found = new LinkedHashMap<>();
   private static final Set<String> SWITCHES = new HashSet<>(
      Arrays.asList(
         "oldHandLight",
         "dynamicHandLight",
         "oldLighting",
         "shadowTranslucent",
         "shadowTerrain",
         "shadowEntities",
         "shadowBlockEntities",
         "underwaterOverlay",
         "sun",
         "moon",
         "vignette",
         "backFace.solid",
         "backFace.cutout",
         "backFace.cutoutMipped",
         "backFace.translucent",
         "rain.depth",
         "beacon.beam.depth",
         "separateAo",
         "frustum.culling"
      )
   );
   private static final String NOT_1_8_9 = "shaders.properties settings that OptiFine 1.8.9 does not have (no effect)";
   private static final String BAD_VALUE = "shaders.properties values that are not understood (no effect)";
   private static final String NO_PROGRAM = "shaders.properties settings for programs or buffers that do not exist (no effect)";
   private static final Pattern NAME = Pattern.compile("[A-Za-z_]\\w*+");

   private PackReport() {
   }

   public static List<String> of(ShaderPack pack, PackProperties p, PackCompiler.Result r, CustomUniforms custom) {
      PackReport f = new PackReport();
      f.properties(p.lines, pack.options());
      f.options(pack, p.screens);
      f.programs(r, custom);
      return f.text();
   }

   static List<String> properties(List<String> lines) {
      PackReport f = new PackReport();
      f.properties(lines, new ShaderOptions());
      return f.text();
   }

   private void add(String what, String name) {
      this.found.computeIfAbsent(what, k -> new TreeSet<>()).add(name);
   }

   private List<String> text() {
      List<String> out = new ArrayList<>();

      for (Entry<String, Set<String>> e : this.found.entrySet()) {
         List<String> names = new ArrayList<>(e.getValue());
         int more = names.size() - 12;
         out.add(e.getKey() + ": " + String.join(", ", names.subList(0, Math.min(12, names.size()))) + (more > 0 ? " and " + more + " more" : ""));
      }

      return out;
   }

   private void properties(List<String> lines, ShaderOptions options) {
      for (Entry<String, String> e : PackBlob.properties(lines).entrySet()) {
         String k = e.getKey();
         String v = e.getValue();
         if (SWITCHES.contains(k)) {
            this.check(v.equals("true") || v.equals("false"), k, v);
         } else if (k.equals("clouds")) {
            this.check(v.equals("fast") || v.equals("fancy") || v.equals("off"), k, v);
         } else if (!k.equals("sliders")
            && !k.equals("screen")
            && !k.startsWith("screen.")
            && !k.startsWith("profile.")
            && !k.startsWith("version.")
            && !k.startsWith("uniform.")
            && !k.startsWith("variable.")) {
            if (k.startsWith("texture.")) {
               this.texture(k);
            } else if (k.startsWith("blend.")) {
               String program = k.substring(6);
               if (program.indexOf(46) > 0) {
                  this.add("shaders.properties settings that OptiFine 1.8.9 does not have (no effect)", "blend.<program>.<buffer>");
               } else if (this.program(k, program)) {
                  this.check(ProgramState.off(v) || ProgramState.blend(v) != null, k, v);
               }
            } else if (k.startsWith("alphaTest.")) {
               if (this.program(k, k.substring(10))) {
                  this.check(ProgramState.off(v) || ProgramState.alphaTest(v) != null, k, v);
               }
            } else if (k.startsWith("scale.")) {
               if (this.pass(k, k.substring(6))) {
                  this.check(PackBlob.scale(v) != null || v.matches("1(\\.0*)?(\\s+0(\\.0*)?\\s+0(\\.0*)?)?"), k, v);
               }
            } else if (k.startsWith("flip.")) {
               int dot = k.lastIndexOf(46);
               String program = dot > 5 ? k.substring(5, dot) : "";
               if ((program.equals("deferred_pre") || program.equals("composite_pre") || this.pass(k, program)) && this.buffer(k, k.substring(dot + 1))) {
                  this.check(v.equals("true") || v.equals("false"), k, v);
               }
            } else if (k.startsWith("size.buffer.")) {
               String b = k.substring(12);
               if (this.buffer(k, b)) {
                  this.check(PackBlob.bufferSize(Map.of(k, v), PackConfig.bufferIndex(b.trim())) != null, k, v);
               }
            } else if (k.startsWith("program.") && k.endsWith(".enabled")) {
               if (this.program(k, k.substring(8, Math.max(8, k.length() - 8)))) {
                  this.condition(v, options);
               }
            } else {
               this.add("shaders.properties settings that OptiFine 1.8.9 does not have (no effect)", k);
            }
         }
      }
   }

   private void check(boolean understood, String key, String value) {
      if (!understood) {
         this.add("shaders.properties values that are not understood (no effect)", key + "=" + (value.length() > 60 ? value.substring(0, 60) + "..." : value));
      }
   }

   private boolean program(String key, String program) {
      String n = program.startsWith("world") && program.indexOf(47) > 0 ? program.substring(program.indexOf(47) + 1) : program;
      if (!ShaderPrograms.isProgram(n) && !n.equals("gbuffers_line") && !n.equals("gbuffers_terrain_cutout_mip")) {
         this.add("shaders.properties settings for programs or buffers that do not exist (no effect)", key);
         return false;
      } else {
         return true;
      }
   }

   private boolean pass(String key, String program) {
      if (ShaderPrograms.passIndex(program) >= 0) {
         return true;
      } else {
         this.add("shaders.properties settings for programs or buffers that do not exist (no effect)", key);
         return false;
      }
   }

   private boolean buffer(String key, String buffer) {
      if (PackConfig.bufferIndex(buffer.trim()) >= 0) {
         return true;
      } else {
         this.add("shaders.properties settings for programs or buffers that do not exist (no effect)", key);
         return false;
      }
   }

   private void texture(String key) {
      if (!key.equals("texture.noise")) {
         String[] k = key.split("\\.");
         int kind = k.length < 3 ? -1 : (k[1].equals("gbuffers") ? 0 : (!k[1].equals("deferred") && !k[1].equals("composite") ? -1 : 2));
         if (kind < 0) {
            this.add("shaders.properties settings that OptiFine 1.8.9 does not have (no effect)", key);
         } else if (PackTextures.unit(k[2], kind) < 0) {
            this.add("shaders.properties settings for programs or buffers that do not exist (no effect)", key);
         }
      }
   }

   private void condition(String expr, ShaderOptions options) {
      Matcher m = NAME.matcher(expr);

      while (m.find()) {
         String n = m.group();
         if (options.get(n) == null && !n.equals("true") && !n.equals("false") && !n.startsWith("MC_")) {
            this.add("options that program.<program>.enabled names and the pack does not have (off)", n);
         }
      }
   }

   private void options(ShaderPack pack, OptionScreens screens) {
      for (ShaderOptions.Option o : pack.options().all().values()) {
         if (o.ambiguous()) {
            this.add("options with different defaults in different files (cannot be changed)", o.name);
         }
      }

      for (String s : screens.unknown()) {
         this.add("profiles and screens name what the pack does not have", s);
      }
   }

   private void programs(PackCompiler.Result r, CustomUniforms custom) {
      for (PackCompiler.Compiled c : r.programs) {
         if (!c.name.startsWith("aetheris_fixed_")) {
            for (ProgramInfo.CBuffer b : c.info.cbuffers) {
               for (ProgramInfo.Uniform u : b.uniforms) {
                  this.uniform(c, u, custom);
               }
            }

            for (ProgramInfo.Texture t : c.info.textures) {
               if (!t.name.startsWith("aet_") && PackTextures.unit(t.name, c.kind) < 0) {
                  this.add("textures that this kind of program does not have (they read unit 0)", t.name + " in " + c.name);
               }
            }
         }
      }

      for (String e : r.config.errors) {
         this.add("configuration lines that are not understood (the default stays)", e);
      }

      for (String n : custom.parameters()) {
         if (!StandardUniforms.NAMES.contains(n)) {
            this.add("names in custom uniforms that nothing sets (0)", n);
         }
      }
   }

   private void uniform(PackCompiler.Compiled c, ProgramInfo.Uniform u, CustomUniforms custom) {
      if (!PackBlob.builtin(u.name)) {
         if (FrameLayout.bytes(u.type) < 0) {
            this.add("uniforms of a type that cannot be set (0)", u.type + " " + u.name);
         } else {
            CustomUniforms.Uniform x = custom.get(u.name);
            if ((x == null || !x.uniform) && !StandardUniforms.NAMES.contains(u.name) && !c.info.defaults.containsKey(u.name)) {
               this.add("uniforms that nothing sets (0)", u.name);
            }
         }
      }
   }
}
