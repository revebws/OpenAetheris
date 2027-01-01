package dev.aetheris.mc189.start;

import java.io.File;
import java.nio.file.Path;

public final class Baked {
   private static final String BRAND = "fabric";
   private static volatile Path gameDir;
   private static volatile String version;

   private Baked() {
   }

   static void set(Path dir, String aetheris) {
      gameDir = dir;
      version = aetheris;
   }

   public static boolean on() {
      return gameDir != null;
   }

   public static Path gameDir() {
      return gameDir;
   }

   public static String version() {
      return version;
   }

   public static String insertBranding(String brand) {
      return brand != null && !brand.isEmpty() && !brand.equals("vanilla") ? brand + ",fabric" : "fabric";
   }

   public static void startClient(File dir, Object game) {
   }

   public static void setGameInstance(Object game) {
   }
}
