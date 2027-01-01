package dev.aetheris.shaders;

import dev.aetheris.core.StoredFile;
import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class ShaderPack implements Closeable {
   private final PackFiles files;
   private final ShaderOptions options = new ShaderOptions();
   private final Map<String, String> values = new LinkedHashMap<>();

   private ShaderPack(PackFiles files) {
      this.files = files;
   }

   public static ShaderPack open(Path file) throws IOException {
      PackFiles f = PackFiles.open(file);
      if (f == null) {
         return null;
      } else {
         ShaderPack p = new ShaderPack(f);

         try {
            p.scanOptions();
            return p;
         } catch (RuntimeException | IOException var4) {
            f.close();
            throw var4;
         }
      }
   }

   public String name() {
      return this.files.name();
   }

   public PackFiles files() {
      return this.files;
   }

   public ShaderOptions options() {
      return this.options;
   }

   public Map<String, String> values() {
      return Collections.unmodifiableMap(this.values);
   }

   public String value(String option) {
      String v = this.values.get(option);
      if (v != null) {
         return v;
      } else {
         ShaderOptions.Option o = this.options.get(option);
         return o == null ? null : o.defaultValue;
      }
   }

   public void setValue(String option, String value) {
      ShaderOptions.Option o = this.options.get(option);
      if (o != null && o.changeable() && o.values.contains(value)) {
         if (value.equals(o.defaultValue)) {
            this.values.remove(option);
         } else {
            this.values.put(option, value);
         }
      }
   }

   public void resetValues() {
      this.values.clear();
   }

   private void scanOptions() throws IOException {
      List<String> folders = new ArrayList<>();
      folders.add("shaders");

      for (String e : this.files.list("shaders")) {
         if (e.startsWith("world") && e.endsWith("/")) {
            folders.add("shaders/" + e.substring(0, e.length() - 1));
         }
      }

      for (String folder : folders) {
         for (String ex : this.files.list(folder)) {
            if (ex.endsWith(".vsh") || ex.endsWith(".fsh") || ex.endsWith(".gsh")) {
               String program = ex.substring(0, ex.length() - 4);
               if (ShaderPrograms.isProgram(program)) {
                  try {
                     this.options.scan(ShaderSource.expand(this.files, folder + "/" + ex));
                  } catch (ShaderSource.TooLargeException var8) {
                     throw var8;
                  } catch (IOException var9) {
                  }
               }
            }
         }
      }
   }

   public void loadValues(Path txt) throws IOException {
      this.values.clear();
      StoredFile stored = StoredFile.of(txt);
      String text = stored.newestText(5);
      if (text == null && stored.state() == StoredFile.State.UNREADABLE) {
         throw new IOException(txt.getFileName() + " could not be read");
      } else if (text != null) {
         for (String line : text.split("\\R")) {
            String l = line.trim();
            int eq = l.indexOf(61);
            if (!l.isEmpty() && !l.startsWith("#") && eq > 0) {
               this.setValue(l.substring(0, eq).trim(), l.substring(eq + 1).trim());
            }
         }
      }
   }

   public void saveValues(Path txt) throws IOException {
      if (this.values.isEmpty()) {
         StoredFile.of(txt).cancel();
         Files.deleteIfExists(txt);
      } else {
         StringBuilder b = new StringBuilder();

         for (Entry<String, String> e : this.values.entrySet()) {
            b.append(e.getKey()).append('=').append(e.getValue()).append('\n');
         }

         StoredFile.of(txt).writeLater(b.toString());
      }
   }

   public List<String> programs(int dimension) {
      String folder = ShaderSource.programFolder(this.files, dimension);
      List<String> out = new ArrayList<>();

      for (String p : ShaderPrograms.all()) {
         if (this.files.isFile(folder + "/" + p + ".vsh") && this.files.isFile(folder + "/" + p + ".fsh")) {
            out.add(p);
         }
      }

      return out;
   }

   public String programPath(String program, int dimension) {
      String folder = ShaderSource.programFolder(this.files, dimension);
      return folder.equals("shaders") ? program : folder.substring("shaders/".length()) + "/" + program;
   }

   public ShaderPack.Sources sources(String program, int dimension, String macros) throws IOException {
      String base = ShaderSource.programFolder(this.files, dimension) + "/" + program;
      String v = this.prepare(base + ".vsh", macros);
      String f = this.prepare(base + ".fsh", macros);
      String g = this.files.isFile(base + ".gsh") ? this.prepare(base + ".gsh", macros) : null;
      return new ShaderPack.Sources(program, v, g, f);
   }

   private String prepare(String path, String macros) throws IOException {
      return ShaderSource.withMacros(this.options.apply(ShaderSource.expand(this.files, path), this.values), macros);
   }

   public String properties() throws IOException {
      return this.files.isFile("shaders/shaders.properties") ? this.files.readText("shaders/shaders.properties") : "";
   }

   @Override
   public void close() throws IOException {
      this.files.close();
   }

   public static final class Sources {
      public final String program;
      public final String vertex;
      public final String geometry;
      public final String fragment;

      Sources(String program, String vertex, String geometry, String fragment) {
         this.program = program;
         this.vertex = vertex;
         this.geometry = geometry;
         this.fragment = fragment;
      }
   }
}
