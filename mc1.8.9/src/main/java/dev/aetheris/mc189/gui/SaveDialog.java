package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.D3d11Probe;
import dev.aetheris.mc189.fixes.Outside;
import dev.aetheris.system.WindowsCalls;
import java.io.File;
import net.minecraft.client.Minecraft;

final class SaveDialog {
   private static final WindowsCalls WINDOWS = WindowsCalls.open();
   private volatile File chosen;
   private volatile boolean closed;

   private SaveDialog() {
   }

   static boolean possible() {
      return WINDOWS != null;
   }

   static SaveDialog open(String title, File suggested, String kind, String extension) {
      SaveDialog d = new SaveDialog();
      long owner = Minecraft.m_20213497().m_57789599() ? 0L : D3d11Probe.gameHwnd();
      Outside.run(() -> {
         try {
            String path = WINDOWS.saveAs(owner, title, suggested.getAbsolutePath(), kind, extension);
            d.chosen = path == null ? null : new File(path);
         } catch (LinkageError | RuntimeException var11) {
            AetherisClient.LOGGER.warn("No window for the name of a file", var11);
         } finally {
            d.closed = true;
         }
      });
      return d;
   }

   boolean closed() {
      return this.closed;
   }

   File chosen() {
      return this.chosen;
   }
}
