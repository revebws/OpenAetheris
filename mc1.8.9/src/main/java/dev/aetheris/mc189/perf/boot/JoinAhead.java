package dev.aetheris.mc189.perf.boot;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.apache.logging.log4j.LogManager;

public final class JoinAhead {
   static final String CLASSES = "/aetheris/startup/join-1.8.9.txt";

   private JoinAhead() {
   }

   public static void readClasses(ClassLoader game) {
      run(
         "Aetheris classes ahead",
         1,
         () -> {
            try (InputStream in = JoinAhead.class.getResourceAsStream("/aetheris/startup/join-1.8.9.txt")) {
               if (in != null) {
                  long t0 = System.nanoTime();
                  int[] n = read(new String(in.readAllBytes(), StandardCharsets.UTF_8), game);
                  LogManager.getLogger("aetheris")
                     .info("[classesahead] {} classes of a first world read in {} ms, {} not there", n[0], (System.nanoTime() - t0) / 1000000L, n[1]);
               }
            } catch (IOException var7) {
            }
         }
      );
   }

   static int[] read(String names, ClassLoader game) {
      int[] n = new int[2];
      names.lines().filter(name -> !name.isEmpty()).forEach(name -> {
         try {
            Class.forName(name, false, game);
            n[0]++;
         } catch (LinkageError | ClassNotFoundException var4) {
            n[1]++;
         }
      });
      return n;
   }

   private static Thread run(String name, int priority, Runnable work) {
      Thread t = new Thread(work, name);
      t.setDaemon(true);
      t.setPriority(priority);
      t.start();
      return t;
   }
}
