package dev.aetheris.mc189.uitest;

import dev.aetheris.core.ClientSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.ChatView;
import dev.aetheris.mc189.gui.ShotPreview;
import dev.aetheris.mc189.screenshot.Screenshots;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_69136080;

final class ShotChatChecks {
   private static final int COPY = 5635925;
   private static final int OTHER = 16733695;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final List<File> made = new ArrayList<>();
   private Set<String> before;
   private int firstRow;

   ShotChatChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      boolean[] focus = new boolean[1];
      this.t.steps.add(() -> {
         this.mc.m_52715402(null);
         focus[0] = this.mc.f_92501186;
         C_51094326 chat = this.mc.f_28235293.m_20387035();
         chat.m_41669221();
         C_69136080 line = new C_69136080("MMMM");
         line.m_07293437().m_28212849(C_49122968.f_67885109);
         chat.m_01836522(line);
         this.t.waitTicks(10);
      });
      this.press("the first screenshot");
      this.window("after the first screenshot", 1);
      this.press("the second one, while the first one's message is there");
      this.window("after the second screenshot", 2);
      this.t.steps.add(() -> {
         this.mc.m_52715402(new C_63704535());
         this.t.waitTicks(3);
      });
      this.press("the third one, with the chat open");
      this.window("after the third screenshot", 3);
      this.t.steps.add(() -> {
         this.mc.m_52715402(null);
         this.mc.f_28235293.m_20387035().m_41669221();
      });
      this.copyAndPreview();
      this.t.steps.add(() -> {
         this.mc.f_92501186 = focus[0];
         this.mc.f_28235293.m_20387035().m_41669221();
         this.made.forEach(File::delete);
      });
   }

   private void copyAndPreview() {
      ClientSettings settings = this.t.core.modules.client;
      BufferedImage[] copied = new BufferedImage[1];
      BufferedImage[] shots = new BufferedImage[2];
      Consumer<BufferedImage> usual = Screenshots.clipboard;
      long[] until = new long[1];
      int[][] window = new int[1][];
      int[] size = new int[2];
      int[][] place = new int[1][];
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Screenshots: nothing is copied or shown small at first",
                     !settings.screenshotCopy.get() && !settings.screenshotPreview.get() && !ShotPreview.inSight(),
                     ""
                  );
               settings.screenshotCopy.set(true);
               settings.screenshotPreview.set(true);
               Screenshots.clipboard = image -> copied[0] = image;
            }
         );
      this.taken("one with both settings", shots, 0);
      this.t.steps.add(() -> until[0] = System.nanoTime() + 5000000000L);
      this.t
         .steps
         .add(
            () -> {
               if ((copied[0] == null || !ShotPreview.inSight()) && System.nanoTime() < until[0]) {
                  this.t.again();
               } else {
                  this.t
                     .check(
                        "Screenshots: it is copied by itself",
                        copied[0] != null && copied[0].getWidth() == this.mc.f_31800787 && copied[0].getHeight() == this.mc.f_74192110,
                        String.valueOf(copied[0] == null ? null : copied[0].getWidth())
                     );
                  this.t.check("Screenshots: it is shown small", ShotPreview.inSight(), "");
                  this.t.waitMillis(400L);
               }
            }
         );
      this.t.steps.add(() -> {
         place[0] = ShotPreview.place();
         if (ArcFrame.full()) {
            ArcFrame.requestCapture();
         } else {
            this.t.shot("uitest-shotpreview.png");
         }
      });
      this.t.steps.add(() -> {
         File file = new File(this.folder(), "uitest-shotpreview.png");
         if (ArcFrame.full()) {
            window[0] = ArcFrame.takeCapture(size);
            if (window[0] == null && System.nanoTime() < until[0]) {
               this.t.again();
               return;
            }

            if (window[0] != null) {
               BufferedImage image = new BufferedImage(size[0], size[1], 1);
               image.setRGB(0, 0, size[0], size[1], window[0], 0, size[0]);
               ImageIO.write(image, "png", file);
            }
         } else {
            BufferedImage image = ImageIO.read(file);
            window[0] = rgb(image);
            size[0] = image.getWidth();
         }

         double off = window[0] != null && shots[0] != null ? apart(window[0], rgb(shots[0]), size[0], place[0]) : 0.0;
         this.t.check("Screenshots: the small one covers its corner", off > 4.0, "apart by " + off + " in " + Arrays.toString(place[0]));
      });
      this.taken("the next one, while the small one shows", shots, 1);
      this.t.steps.add(() -> {
         double off = shots[0] != null && shots[1] != null ? apart(rgb(shots[1]), rgb(shots[0]), size[0], place[0]) : 99.0;
         this.t.check("Screenshots: the next one does not contain it", off < 2.0, "apart by " + off);
         settings.screenshotCopy.reset();
         settings.screenshotPreview.reset();
         Screenshots.clipboard = usual;
         until[0] = System.nanoTime() + 9000000000L;
         this.t.waitMillis(500L);
      });
      this.t.steps.add(() -> {
         if (ShotPreview.inSight() && System.nanoTime() < until[0]) {
            this.t.again();
         } else {
            this.t.check("Screenshots: the small one goes away by itself", !ShotPreview.inSight(), "");
         }
      });
   }

   private static double apart(int[] a, int[] b, int width, int[] place) {
      long sum = 0L;

      for (int y = place[1]; y < place[1] + place[3]; y++) {
         for (int x = place[0]; x < place[0] + place[2]; x++) {
            int p = a[y * width + x];
            int q = b[y * width + x];
            sum += Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)) + Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)) + Math.abs((p & 0xFF) - (q & 0xFF));
         }
      }

      return sum / 3.0 / place[2] / place[3];
   }

   private void taken(String what, BufferedImage[] into, int at) {
      long[] until = new long[1];
      this.t.steps.add(() -> {
         this.before = this.files();
         until[0] = System.nanoTime() + 5000000000L;
         KeyInjector.tap(this.mc.f_58088711.f_17783657.m_31350030());
      });
      this.t.steps.add(() -> {
         for (String name : this.files()) {
            if (!this.before.contains(name) && !ArcFrame.screenshotBusy()) {
               try {
                  into[at] = ImageIO.read(new File(this.folder(), name));
               } catch (IOException var8) {
               }

               if (into[at] != null) {
                  this.made.add(new File(this.folder(), name));
                  return;
               }
            }
         }

         if (System.nanoTime() < until[0]) {
            this.t.again();
         } else {
            this.t.check("Screenshots: " + what + " is saved", false, "");
         }
      });
   }

   private File folder() {
      return new File(this.mc.f_25803373, "screenshots");
   }

   private Set<String> files() {
      String[] names = this.folder().list();
      return (Set<String>)(names == null ? Set.of() : new HashSet<>(Arrays.asList(names)));
   }

   private void press(String what) {
      long[] until = new long[1];
      this.t.steps.add(() -> {
         this.before = this.files();
         until[0] = System.nanoTime() + 5000000000L;
         KeyInjector.tap(this.mc.f_58088711.f_17783657.m_31350030());
      });
      this.t
         .steps
         .add(
            () -> {
               BufferedImage image = null;
               File file = null;

               for (String name : this.files()) {
                  if (!this.before.contains(name)) {
                     file = new File(this.folder(), name);

                     try {
                        image = ArcFrame.screenshotBusy() ? null : ImageIO.read(file);
                     } catch (IOException var8) {
                     }
                  }
               }

               if (image == null && System.nanoTime() < until[0]) {
                  this.t.again();
               } else if (image == null) {
                  this.t.check("Screenshots: " + what + " is saved", false, String.valueOf(file));
               } else {
                  this.made.add(file);
                  int[] other = find(rgb(image), image.getWidth(), 16733695);
                  int[] copy = find(rgb(image), image.getWidth(), 5635925);
                  if (this.made.size() == 1) {
                     this.firstRow = other[1];
                  }

                  this.t.check("Screenshots: " + what + " shows no message about screenshots", copy[0] == 0, copy[0] + " pixels of a button");
                  this.t
                     .check(
                        "Screenshots: " + what + " shows the other message in its place",
                        other[0] > 0 && other[1] == this.firstRow,
                        other[0] + " pixels, from row " + other[1] + ", in the first picture from " + this.firstRow
                     );
               }
            }
         );
   }

   private void window(String when, int messages) {
      int[][] pixels = new int[1][];
      int[] size = new int[2];
      long[] until = new long[1];
      this.t.steps.add(() -> {
         until[0] = System.nanoTime() + 5000000000L;
         this.t.waitFrames(3);
      });
      String name = "uitest-shotchat.png";
      this.t.steps.add(() -> {
         if (ArcFrame.full()) {
            ArcFrame.requestCapture();
         } else {
            this.t.shot(name);
         }
      });
      this.t
         .steps
         .add(
            () -> {
               if (ArcFrame.full()) {
                  pixels[0] = ArcFrame.takeCapture(size);
               } else {
                  File file = new File(this.folder(), name);
                  BufferedImage image = ImageIO.read(file);
                  pixels[0] = rgb(image);
                  size[0] = image.getWidth();
                  file.delete();
               }

               if (pixels[0] == null && System.nanoTime() < until[0]) {
                  this.t.again();
               } else {
                  int[] copy = pixels[0] == null ? new int[2] : find(pixels[0], size[0], 5635925);
                  int lines = ((ChatView)this.mc.f_28235293.m_20387035()).aetheris$counts()[0];
                  AetherisClient.LOGGER.info("[uitest] screenshots: {} the chat has {} messages, {} pixels of buttons", when, lines, copy[0]);
                  this.t
                     .check(
                        "Screenshots: " + when + " the chat shows the messages",
                        copy[0] > 0 && lines == messages + 1,
                        lines + " messages, " + copy[0] + " pixels of the buttons"
                     );
               }
            }
         );
   }

   private static int[] rgb(BufferedImage image) {
      return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
   }

   private static int[] find(int[] pixels, int width, int color) {
      int n = 0;
      int row = -1;

      for (int i = 0; i < pixels.length; i++) {
         if ((pixels[i] & 16777215) == color) {
            row = n++ == 0 ? i / width : row;
         }
      }

      return new int[]{n, row};
   }
}
