package dev.aetheris.mc189.startup;

import dev.aetheris.mc189.perf.Opt;
import java.io.IOException;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ClassPreloader {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final String LIST = "/aetheris/startup/preload-1.8.9.txt";
   private static final boolean LINK = !"false".equalsIgnoreCase(System.getProperty("aetheris.classpreload.link"));

   private ClassPreloader() {
   }

   public static void start() {
      if (Boolean.getBoolean("aetheris.classpreload") && Opt.enabled("classpreload")) {
         List<String> names = list();
         if (!names.isEmpty()) {
            ClassLoader loader = ClassPreloader.class.getClassLoader();
            Thread t = new Thread(() -> run(names, loader), "Aetheris class preloader");
            t.setDaemon(true);
            t.start();
         }
      }
   }

   private static List<String> list() {
      try {
         return ClassNames.in("/aetheris/startup/preload-1.8.9.txt");
      } catch (IOException var1) {
         LOGGER.warn("[classpreload] cannot read {}: {}", "/aetheris/startup/preload-1.8.9.txt", var1.toString());
         return List.of();
      }
   }

   private static void run(List<String> names, ClassLoader loader) {
      long t0 = System.nanoTime();
      int missing = 0;

      for (String name : names) {
         try {
            Class<?> c = Class.forName(name, false, loader);
            if (LINK) {
               c.getDeclaredFields();
            }
         } catch (Throwable var8) {
            missing++;
         }
      }

      long us = (System.nanoTime() - t0) / 1000L;
      StartupTimeline.phase("classpreload", us);
      LOGGER.info("[classpreload] {} classes {} in {} ms ({} not loadable)", names.size() - missing, LINK ? "loaded and linked" : "loaded", us / 1000L, missing);
   }
}
