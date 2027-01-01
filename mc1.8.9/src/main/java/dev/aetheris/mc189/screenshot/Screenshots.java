package dev.aetheris.mc189.screenshot;

import dev.aetheris.core.ClientSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.gui.ShotPreview;
import dev.aetheris.system.WindowsCalls;
import java.awt.Desktop;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.imageio.stream.FileImageOutputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_47749898;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_50927867;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_47749898.C_56863378;
import net.minecraft.unmapped.C_63482794.C_03200280;
import org.lwjgl.Sys;

public final class Screenshots {
   private static final ScheduledExecutorService IO = Executors.newSingleThreadScheduledExecutor(r -> {
      Thread t = new Thread(r, "Aetheris screenshots");
      t.setDaemon(true);
      t.setPriority(4);
      return t;
   });
   private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
   public static C_95231345 lastDecorated;
   public static boolean background;
   private static final C_49122968 FAILED = C_49122968.f_10222237;
   public static volatile Consumer<BufferedImage> clipboard = image -> Toolkit.getDefaultToolkit()
      .getSystemClipboard()
      .setContents(new Screenshots.ImageSelection(image), null);
   private static volatile String armedDelete;
   private static volatile long armedAt;
   private static final Set<File> CLAIMED = ConcurrentHashMap.newKeySet();

   private Screenshots() {
   }

   public static boolean claim(File file) {
      try {
         if (!file.createNewFile()) {
            return false;
         }
      } catch (IOException var2) {
         return true;
      }

      CLAIMED.add(file);
      return true;
   }

   public static void unclaim(File file) {
      if (file != null && CLAIMED.remove(file)) {
         file.delete();
      }
   }

   public static File claimName(File dir, Date now) {
      String base = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(now);
      int i = 1;

      while (true) {
         File f = new File(dir, base + (i == 1 ? "" : "_" + i) + ".png");
         if (claim(f)) {
            return f;
         }

         i++;
      }
   }

   public static void writePng(BufferedImage image, File file) throws IOException {
      try (
         RandomAccessFile f = new RandomAccessFile(file, "rw");
         FileImageOutputStream out = new FileImageOutputStream(f);
      ) {
         f.setLength(0L);
         if (!ImageIO.write(image, "png", out)) {
            throw new IOException("no PNG writer");
         }
      } catch (RuntimeException | IOException var10) {
         unclaim(file);
         throw var10;
      }

      CLAIMED.remove(file);
   }

   public static boolean writeAsync(BufferedImage image, File file) {
      claim(file);
      IO.execute(() -> {
         try {
            writePng(image, file);
         } catch (Exception var3) {
            AetherisClient.LOGGER.warn("Could not save screenshot {}", file.getName(), var3);
            tell(FAILED, "Could not save " + file.getName() + ": " + var3.getMessage());
         }
      });
      return true;
   }

   public static void submit(Runnable writer) {
      IO.execute(writer);
   }

   public static void drain() {
      IO.shutdown();

      try {
         IO.awaitTermination(3L, TimeUnit.SECONDS);
      } catch (InterruptedException var2) {
         Thread.currentThread().interrupt();
      }

      for (File f : CLAIMED) {
         if (f.length() == 0L) {
            unclaim(f);
         }
      }
   }

   public static C_95231345 decorate(C_95231345 message) {
      File file = message != null && AetherisClient.core() != null ? findFile(message) : null;
      if (file == null) {
         return message;
      } else {
         ClientSettings wanted = AetherisClient.core().modules.client;
         if (wanted.screenshotCopy.get()) {
            act(Screenshots.Kind.COPY, file, Screenshots::tell);
         }

         if (wanted.screenshotPreview.get()) {
            IO.execute(() -> whenWritten(file, 0, () -> Minecraft.m_20213497().m_78135006(() -> ShotPreview.show(file))));
         }

         if (!wanted.screenshotActions.get()) {
            return message;
         } else {
            for (Screenshots.Kind kind : Screenshots.Kind.values()) {
               C_69136080 button = new C_69136080(" [" + kind.label + "]");
               C_50927867 style = new C_50927867();
               style.m_28212849(kind.colour);
               style.m_77998104(new Screenshots.Action(kind, file));
               style.m_34059425(new C_47749898(C_56863378.f_02587035, new C_69136080(kind.hint)));
               button.m_37197707(style);
               message.m_17670681(button);
            }

            lastDecorated = message;
            return message;
         }
      }
   }

   private static File findFile(C_95231345 c) {
      C_63482794 click = c.m_07293437().m_71913557();
      if (click != null && click.m_20758305() == C_03200280.f_59553737 && click.m_59751245().endsWith(".png")) {
         return new File(click.m_59751245());
      } else {
         if (c instanceof C_52592795 t) {
            for (Object arg : t.m_06410193()) {
               if (arg instanceof C_95231345 child) {
                  File f = findFile(child);
                  if (f != null) {
                     return f;
                  }
               }
            }
         }

         for (C_95231345 childx : c.m_45452323()) {
            File f = findFile(childx);
            if (f != null) {
               return f;
            }
         }

         return null;
      }
   }

   public static boolean handle(C_63482794 click) {
      if (click instanceof Screenshots.Action action) {
         act(action.kind, action.file, Screenshots::tell);
         return true;
      } else {
         return false;
      }
   }

   public static void act(Screenshots.Kind kind, File file, Screenshots.Answer to) {
      Screenshots.Answer answer = (colour, text) -> Minecraft.m_20213497().m_78135006(() -> to.say(colour, text));
      IO.execute(() -> whenWritten(file, 0, () -> run(kind, file, answer)));
   }

   private static void whenWritten(File file, int attempt, Runnable then) {
      if (file.length() == 0L && attempt < 40 && ArcFrame.screenshotBusy()) {
         IO.schedule(() -> whenWritten(file, attempt + 1, then), 50L, TimeUnit.MILLISECONDS);
      } else {
         then.run();
      }
   }

   private static void run(Screenshots.Kind kind, File file, Screenshots.Answer answer) {
      switch (kind) {
         case COPY:
            copy(file, answer);
            break;
         case OPEN:
            open(file, answer);
            break;
         case FOLDER:
            folder(file, answer);
            break;
         case DELETE:
            delete(file, answer);
      }
   }

   private static boolean present(File file, Screenshots.Answer answer) {
      if (!file.isFile()) {
         answer.say(C_49122968.f_63112394, file.getName() + " is no longer there.");
         return false;
      } else {
         return true;
      }
   }

   private static void copy(File file, Screenshots.Answer answer) {
      if (present(file, answer)) {
         try {
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
               throw new IOException("not an image");
            }

            clipboard.accept(image);
            answer.say(Screenshots.Kind.COPY.colour, "Copied " + file.getName() + " to the clipboard.");
         } catch (Error | Exception var3) {
            AetherisClient.LOGGER.warn("Could not copy screenshot {}", file.getName(), var3);
            answer.say(FAILED, "Could not copy " + file.getName() + ".");
         }
      }
   }

   private static void open(File file, Screenshots.Answer answer) {
      if (present(file, answer)) {
         if (openWith(file)) {
            answer.say(Screenshots.Kind.OPEN.colour, "Opened " + file.getName() + ".");
         } else {
            answer.say(FAILED, "Could not open " + file.getName() + ".");
         }
      }
   }

   private static void folder(File file, Screenshots.Answer answer) {
      if (present(file, answer)) {
         if (WINDOWS) {
            try {
               new ProcessBuilder("explorer.exe", "/select," + file.getAbsolutePath()).start();
               answer.say(Screenshots.Kind.FOLDER.colour, "Showing " + file.getName() + " in the screenshots folder.");
               return;
            } catch (Exception var3) {
               AetherisClient.LOGGER.warn("explorer /select failed", var3);
            }
         }

         if (openWith(file.getParentFile())) {
            answer.say(Screenshots.Kind.FOLDER.colour, "Opened the screenshots folder.");
         } else {
            answer.say(FAILED, "Could not open the screenshots folder.");
         }
      }
   }

   private static boolean openWith(File target) {
      try {
         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Desktop.getDesktop().open(target);
            return true;
         }
      } catch (Error | Exception var3) {
         AetherisClient.LOGGER.warn("Desktop.open failed for {}", target, var3);
      }

      try {
         Sys.openURL(target.toURI().toString());
         return true;
      } catch (Error | Exception var2) {
         return false;
      }
   }

   private static void delete(File file, Screenshots.Answer answer) {
      if (present(file, answer)) {
         try {
            WindowsCalls windows = WindowsCalls.open();
            if (windows != null) {
               boolean moved = windows.recycle(file.getAbsolutePath());
               answer.say(
                  moved ? Screenshots.Kind.DELETE.colour : C_49122968.f_33915063,
                  moved ? "Moved " + file.getName() + " to the Recycle Bin." : "Windows did not delete " + file.getName() + "."
               );
               return;
            }

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.MOVE_TO_TRASH) && Desktop.getDesktop().moveToTrash(file)) {
               answer.say(Screenshots.Kind.DELETE.colour, "Moved " + file.getName() + (WINDOWS ? " to the Recycle Bin." : " to the trash."));
               return;
            }

            String key = file.getAbsolutePath();
            long now = System.currentTimeMillis();
            if (!key.equals(armedDelete) || now - armedAt > 5000L) {
               armedDelete = key;
               armedAt = now;
               answer.say(
                  C_49122968.f_33915063, "This system has no recycle bin. Click Delete again within 5 seconds to delete " + file.getName() + " permanently."
               );
               return;
            }

            armedDelete = null;
            Files.delete(file.toPath());
            answer.say(Screenshots.Kind.DELETE.colour, "Deleted " + file.getName() + ".");
         } catch (Error | Exception var6) {
            AetherisClient.LOGGER.warn("Could not delete screenshot {}", file.getName(), var6);
            answer.say(FAILED, "Could not delete " + file.getName() + ".");
         }
      }
   }

   private static void tell(C_49122968 colour, String text) {
      Minecraft mc = Minecraft.m_20213497();
      mc.m_78135006(() -> {
         if (mc.f_28235293 != null) {
            C_69136080 line = new C_69136080(text);
            line.m_07293437().m_28212849(colour);
            ShotChat.say(() -> mc.f_28235293.m_20387035().m_01836522(line));
         }
      });
   }

   public static final class Action extends C_63482794 {
      final Screenshots.Kind kind;
      final File file;

      Action(Screenshots.Kind kind, File file) {
         super(C_03200280.f_59553737, file.getAbsolutePath());
         this.kind = kind;
         this.file = file;
      }
   }

   public interface Answer {
      void say(C_49122968 var1, String var2);
   }

   private static final class ImageSelection implements Transferable {
      private final Image image;

      ImageSelection(Image image) {
         this.image = image;
      }

      @Override
      public DataFlavor[] getTransferDataFlavors() {
         return new DataFlavor[]{DataFlavor.imageFlavor};
      }

      @Override
      public boolean isDataFlavorSupported(DataFlavor flavor) {
         return DataFlavor.imageFlavor.equals(flavor);
      }

      @Override
      public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
         if (!this.isDataFlavorSupported(flavor)) {
            throw new UnsupportedFlavorException(flavor);
         } else {
            return this.image;
         }
      }
   }

   public static enum Kind {
      COPY("Copy", "Copy the image to the clipboard", C_49122968.f_90479454),
      OPEN("Open", "Open the image", C_49122968.f_35034873),
      FOLDER("Folder", "Show it in the screenshots folder", C_49122968.f_37684650),
      DELETE("Delete", Screenshots.WINDOWS ? "Move it to the Recycle Bin" : "Move it to the trash", C_49122968.f_40250287);

      final String label;
      final String hint;
      final C_49122968 colour;

      private Kind(String label, String hint, C_49122968 colour) {
         this.label = label;
         this.hint = hint;
         this.colour = colour;
      }
   }
}
