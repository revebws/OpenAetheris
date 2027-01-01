package dev.aetheris.mc189.packs;

import java.io.File;

public final class ServerPackFolder {
   private ServerPackFolder() {
   }

   public static boolean make(File dir) {
      return dir.isDirectory() || dir.mkdir() || dir.isDirectory();
   }
}
