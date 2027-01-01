package dev.aetheris.shaders;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;

public final class PackProperties {
   private final ShaderPack pack;
   public final String macros;
   public final Map<String, String> defines;
   public final List<String> lines;
   public final Map<String, String> values;
   final OptionScreens screens;
   private final Set<String> disabled;

   private PackProperties(ShaderPack pack, String macros, Map<String, String> defines, List<String> lines, OptionScreens screens) {
      this.pack = pack;
      this.macros = macros;
      this.defines = defines;
      this.lines = lines;
      this.values = PackBlob.properties(lines);
      this.screens = screens;
      this.disabled = screens.disabledPrograms(pack);
   }

   public static PackProperties read(ShaderPack pack, ShaderSettings settings, String adapter) throws IOException {
      String text = pack.properties();
      String macros = ShaderMacros.block(settings.macros(adapter, new HashMap<>()));
      Map<String, String> defines = defines(pack, macros);
      List<String> lines = PropertiesText.lines(text, defines);
      String again = ShaderMacros.block(settings.macros(adapter, PackBlob.properties(lines)));
      if (!again.equals(macros)) {
         macros = again;
         defines = defines(pack, again);
         lines = PropertiesText.lines(text, defines);
      }

      return new PackProperties(pack, macros, defines, lines, OptionScreens.read(pack, PropertiesText.macros(macros)));
   }

   static Map<String, String> defines(ShaderPack pack, String macros) {
      Map<String, String> defs = PropertiesText.macros(macros);

      for (Entry<String, ShaderOptions.Option> o : pack.options().all().entrySet()) {
         String v = pack.value(o.getKey());
         if (o.getValue().isSwitch) {
            if ("true".equals(v)) {
               defs.put(o.getKey(), "");
            }
         } else if (v != null) {
            defs.put(o.getKey(), v);
         }
      }

      return defs;
   }

   public List<String> file(String path) throws IOException {
      return this.pack.files().isFile(path) ? PropertiesText.lines(this.pack.files().readText(path), this.defines) : null;
   }

   public Predicate<String> enabled(int dimension) {
      return program -> {
         String path = this.pack.programPath(program, dimension);
         if (this.disabled.contains(path)) {
            return false;
         } else {
            String expr = this.values.get("program." + path + ".enabled");
            return expr == null || PropertiesText.condition(expr, this.defines);
         }
      };
   }
}
