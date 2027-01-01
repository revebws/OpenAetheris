package dev.aetheris.mc189.start;

import dev.aetheris.mc189.perf.BakedOpts;
import dev.aetheris.mc189.startup.StartupPreLaunch;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Boot {
   private static final String KNOT = "net.fabricmc.loader.impl.launch.knot.KnotClient";
   private static final String GAME = "net.minecraft.client.main.Main";
   private static final String STALE = "aetheris.baked.stale";

   private Boot() {
   }

   public static void main(String[] args) throws Throwable {
      Logger log = LogManager.getLogger("aetheris");
      Properties before = (Properties)System.getProperties().clone();
      BakeRecord record = null;

      String why;
      try {
         record = BakeRecord.read();
         Path dir = gameDir(args);
         why = record.stale(dir);
         if (why == null) {
            Baked.set(dir, record.version());
            BakedOpts.begin();
            why = BakedOpts.differs(record.opts());
         }
      } catch (RuntimeException | LinkageError | IOException var6) {
         why = var6.toString();
      }

      if (why == null) {
         BakedOpts.take(record.opts());
         log.info("[start] from the baked classes");
         new StartupPreLaunch().onPreLaunch();
         run("net.minecraft.client.main.Main", args);
      } else {
         log.info("[start] with the mod loader: {}", why);
         note(why);
         Baked.set(null, null);
         restore(before);
         BakedOpts.handOver();
         System.setProperty("java.class.path", without(System.getProperty("java.class.path"), 1));
         run("net.fabricmc.loader.impl.launch.knot.KnotClient", args);
      }
   }

   private static void run(String main, String[] args) throws Throwable {
      try {
         Class.forName(main).getMethod("main", String[].class).invoke(null, args);
      } catch (InvocationTargetException var3) {
         throw var3.getCause();
      }
   }

   private static void restore(Properties before) {
      for (String name : System.getProperties().stringPropertyNames()) {
         if (before.getProperty(name) == null) {
            System.clearProperty(name);
         }
      }

      before.stringPropertyNames().forEach(namex -> System.setProperty(namex, before.getProperty(namex)));
   }

   private static void note(String why) {
      String file = System.getProperty("aetheris.baked.stale");
      if (file != null) {
         try {
            Files.writeString(Path.of(file), why);
         } catch (RuntimeException | IOException var3) {
            LogManager.getLogger("aetheris").warn("[start] {} not written: {}", file, var3.toString());
         }
      }
   }

   static String without(String classPath, int n) {
      String rest = classPath;

      for (int i = 0; i < n; i++) {
         int at = rest.indexOf(File.pathSeparatorChar);
         if (at < 0) {
            return "";
         }

         rest = rest.substring(at + 1);
      }

      return rest;
   }

   static Path gameDir(String[] args) {
      for (int i = 0; i + 1 < args.length; i++) {
         if (args[i].equals("--gameDir")) {
            return Path.of(args[i + 1]).toAbsolutePath().normalize();
         }
      }

      return Path.of("").toAbsolutePath();
   }

   static List<String> mods(Path gameDir) throws IOException {
      Path mods = gameDir.resolve("mods");
      if (!Files.isDirectory(mods)) {
         return List.of();
      } else {
         Object var9;
         try (Stream<Path> all = Files.list(mods)) {
            List<Path> jars = all.filter(px -> px.toString().endsWith(".jar") && !px.getFileName().toString().startsWith(".") && Files.isRegularFile(px))
               .sorted()
               .toList();
            List<String> out = new ArrayList<>();

            for (Path p : jars) {
               out.add(Files.size(p) + " " + Files.getLastModifiedTime(p).toMillis() + " " + mods.relativize(p));
            }

            var9 = out;
         }

         return (List<String>)var9;
      }
   }
}
