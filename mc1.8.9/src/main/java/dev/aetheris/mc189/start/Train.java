package dev.aetheris.mc189.start;

import dev.aetheris.mc189.startup.ClassNames;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public final class Train {
   static final String LIST = "/aetheris/startup/train-1.8.9.txt";

   private Train() {
   }

   public static void main(String[] args) throws IOException {
      long t0 = System.nanoTime();
      Collection<String> names = (Collection<String>)(args.length > 0 ? Files.readAllLines(Path.of(args[0])) : names());
      ClassLoader loader = Train.class.getClassLoader();
      int missing = 0;

      for (String name : names) {
         try {
            Class.forName(name, false, loader);
         } catch (ClassNotFoundException | LinkageError var9) {
            missing++;
         }
      }

      System.out.println("[train] " + (names.size() - missing) + " classes in " + (System.nanoTime() - t0) / 1000000L + " ms, " + missing + " not there");
   }

   static Set<String> names() throws IOException {
      Set<String> names = new LinkedHashSet<>(ClassNames.in("/aetheris/startup/train-1.8.9.txt"));
      names.addAll(ClassNames.in("/aetheris/startup/preload-1.8.9.txt"));
      return names;
   }
}
