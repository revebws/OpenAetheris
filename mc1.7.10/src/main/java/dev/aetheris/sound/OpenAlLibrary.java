package dev.aetheris.sound;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.Consumer;

public final class OpenAlLibrary {
   private static boolean done;

   private OpenAlLibrary() {
   }

   public static synchronized void loadAhead(Consumer<String> log) {
      if (!done && System.getProperty("os.name", "").startsWith("Windows")) {
         done = true;
         Path file = needed(
            System.getProperty("os.arch", "").contains("64") ? "OpenAL64.dll" : "OpenAL32.dll",
            System.getProperty("org.lwjgl.librarypath"),
            System.getProperty("java.library.path")
         );
         if (file != null) {
            try {
               System.load(file.toString());
               log.accept("[sound] OpenAL loaded ahead of LWJGL, which cannot open its folder (letters outside ASCII)");
            } catch (SecurityException | UnsatisfiedLinkError var3) {
               log.accept("[sound] OpenAL could not be loaded ahead of LWJGL: " + var3.getClass().getSimpleName());
            }
         }
      }
   }

   static Path needed(String name, String... folders) {
      for (String list : folders) {
         if (list != null) {
            for (String folder : list.split(File.pathSeparator)) {
               try {
                  Path file = folder.isEmpty() ? null : Paths.get(folder, name).toAbsolutePath();
                  if (file != null && Files.isRegularFile(file)) {
                     return ascii(folder) ? null : file;
                  }
               } catch (InvalidPathException var11) {
               }
            }
         }
      }

      return null;
   }

   private static boolean ascii(String s) {
      return s.chars().allMatch(c -> c < 128);
   }
}
