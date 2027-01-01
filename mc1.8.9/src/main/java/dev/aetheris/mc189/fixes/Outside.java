package dev.aetheris.mc189.fixes;

import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.Sys;

public final class Outside {
   private Outside() {
   }

   public static void run(Runnable open) {
      Thread t = new Thread(open, "Aetheris open outside");
      t.setDaemon(true);
      t.start();
   }

   public static void folder(File dir, Runnable failed) {
      run(() -> {
         try {
            Files.createDirectories(dir.toPath());
            open(dir);
         } catch (Error | Exception var3) {
            LogManager.getLogger("aetheris").warn("Could not open {}", dir, var3);
            failed.run();
         }
      });
   }

   private static void open(File dir) throws IOException {
      if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.OPEN)) {
         Desktop.getDesktop().open(dir);
      } else {
         Sys.openURL(dir.toURI().toString());
      }
   }
}
