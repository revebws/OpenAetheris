package dev.aetheris.mc189.start;

import java.io.IOException;
import java.io.InputStream;
import java.lang.Runtime.Version;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

record BakeRecord(String version, String java, List<String> mods, List<String> options, List<String> opts) {
   static final String FILE = "aetheris/baked.txt";
   private static final String FORMAT = "aetheris baked classes 1";
   private static final String VERSION = "version ";
   private static final String JAVA = "java ";
   private static final String MOD = "mod ";
   private static final String OPTION = "option ";
   private static final List<String> CHANGING = List.of(
      "aetheris.opt.", "aetheris.diag.", "aetheris.cbfree.", "aetheris.abshot.", "aetheris.perf", "aetheris.startup.trace"
   );

   static String java(Version v) {
      return Integer.toString(v.feature());
   }

   static List<String> options(Properties of) {
      return of.stringPropertyNames().stream().filter(n -> CHANGING.stream().anyMatch(n::startsWith)).sorted().map(n -> n + "=" + of.getProperty(n)).toList();
   }

   static BakeRecord read() throws IOException {
      BakeRecord var1;
      try (InputStream in = BakeRecord.class.getResourceAsStream("/aetheris/baked.txt")) {
         if (in == null) {
            throw new IOException("no baked classes");
         }

         var1 = parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
      }

      return var1;
   }

   static BakeRecord parse(String text) throws IOException {
      List<String> lines = text.lines().toList();
      if (lines.size() >= 3 && lines.get(0).equals("aetheris baked classes 1") && lines.get(1).startsWith("version ") && lines.get(2).startsWith("java ")) {
         List<String> mods = new ArrayList<>();
         List<String> options = new ArrayList<>();
         List<String> opts = new ArrayList<>();

         for (String l : lines.subList(3, lines.size())) {
            if (l.startsWith("mod ")) {
               mods.add(l.substring("mod ".length()));
            } else if (l.startsWith("option ")) {
               options.add(l.substring("option ".length()));
            } else {
               opts.add(l);
            }
         }

         return new BakeRecord(
            lines.get(1).substring("version ".length()), lines.get(2).substring("java ".length()), List.copyOf(mods), List.copyOf(options), List.copyOf(opts)
         );
      } else {
         throw new IOException("the record of the baked classes is not readable");
      }
   }

   String text() {
      StringBuilder s = new StringBuilder("aetheris baked classes 1")
         .append('\n')
         .append("version ")
         .append(this.version)
         .append('\n')
         .append("java ")
         .append(this.java)
         .append('\n');
      this.mods.forEach(m -> s.append("mod ").append(m).append('\n'));
      this.options.forEach(o -> s.append("option ").append(o).append('\n'));
      this.opts.forEach(o -> s.append(o).append('\n'));
      return s.toString();
   }

   String stale(Path gameDir) throws IOException {
      if (!this.java.equals(java(Runtime.version()))) {
         return "the classes were baked with Java " + this.java;
      } else if (!options(System.getProperties()).equals(this.options)) {
         return "the options have changed since the classes were baked";
      } else {
         return Boot.mods(gameDir).equals(this.mods) ? null : "the mods folder has changed since the classes were baked";
      }
   }
}
