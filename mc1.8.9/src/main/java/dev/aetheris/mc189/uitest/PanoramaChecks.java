package dev.aetheris.mc189.uitest;

import dev.aetheris.core.ClientSettings;
import dev.aetheris.core.Daylight;
import dev.aetheris.mc189.gui.Panorama;
import dev.aetheris.mc189.gui.TitleScreen;
import dev.aetheris.mc189.perf.present.PresentDefer;
import java.awt.image.BufferedImage;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_95462098;

final class PanoramaChecks {
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final Map<ClientSettings.MenuView, BufferedImage> pictures = new EnumMap<>(ClientSettings.MenuView.class);
   private ClientSettings.MenuView before;
   private int width;
   private int height;
   private long deadline;

   PanoramaChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(() -> {
         this.before = this.t.core.modules.client.menuView.get();
         this.width = this.mc.f_31800787;
         this.height = this.mc.f_74192110;
      });

      for (ClientSettings.MenuView view : ClientSettings.MenuView.values()) {
         if (view != ClientSettings.MenuView.TIME) {
            this.title(view);
         }
      }

      this.t
         .steps
         .add(
            () -> {
               double night = light(this.pictures.get(ClientSettings.MenuView.NIGHT));
               double morning = light(this.pictures.get(ClientSettings.MenuView.MORNING));
               double day = light(this.pictures.get(ClientSettings.MenuView.DAY));
               double evening = light(this.pictures.get(ClientSettings.MenuView.EVENING));
               this.t.check("Panorama: the morning is lighter than the night", night > 4.0 && morning > night + 25.0, night + " and " + morning);
               this.t
                  .check(
                     "Panorama: the evening is between them, and noon is as light as the morning",
                     evening > night + 10.0 && evening < morning - 10.0 && day > evening + 25.0,
                     night + ", " + morning + ", " + day + " and " + evening
                  );
               StringBuilder alike = new StringBuilder();

               for (ClientSettings.MenuView a : this.pictures.keySet()) {
                  for (ClientSettings.MenuView b : this.pictures.keySet()) {
                     if (a.ordinal() < b.ordinal() && this.difference(a, b) <= 8.0) {
                        alike.append(a).append(" and ").append(b).append(' ').append(this.difference(a, b)).append("; ");
                     }
                  }
               }

               this.t.check("Panorama: every view is another picture", this.pictures.size() == 5 && alike.length() == 0, alike.toString());
            }
         );
      this.t.steps.add(() -> {
         this.t.core.modules.client.menuView.set(ClientSettings.MenuView.TIME);
         this.t.waitFrames(30);
      });
      this.wait("Panorama: the time of day chooses what the sky shows", () -> Daylight.at(LocalTime.now().toSecondOfDay() / 60).equals(Panorama.landscape()));
      int[][] sizes = new int[][]{{640, 480}, {1600, 600}, {700, 900}};

      for (ClientSettings.MenuView viewx : new ClientSettings.MenuView[]{ClientSettings.MenuView.NIGHT, ClientSettings.MenuView.EVENING}) {
         this.t.steps.add(() -> this.t.core.modules.client.menuView.set(viewx));

         for (int[] size : sizes) {
            this.t.steps.add(() -> {
               this.t.changeResolution(size[0], size[1]);
               this.t.waitFrames(6);
            });
            this.wait("Panorama: " + viewx + " in a window of " + size[0] + " x " + size[1], () -> Daylight.Moment.of(viewx).equals(Panorama.landscape()));
            this.t.steps.add(() -> this.t.shotAfter("uitest-133-" + name(viewx) + "-" + size[0] + "x" + size[1] + ".png", 4));
         }

         this.t.steps.add(() -> this.t.changeResolution(this.width, this.height));
      }

      this.t.steps.add(() -> {
         this.mc.m_52715402(null);
         this.t.core.modules.client.menuView.set(this.before);
      });
      this.wait("Panorama: nothing of it is kept in a world", () -> Panorama.landscape() == null);
      this.t.steps.add(() -> this.t.shotAfter("uitest-135-world-after.png", 6));
   }

   private void title(ClientSettings.MenuView view) {
      this.t.steps.add(() -> {
         this.t.core.modules.client.menuView.set(view);
         this.mc.m_52715402(new C_95462098());
         this.t.waitFrames(6);
      });
      this.wait(
         "Panorama: the title screen shows " + view,
         () -> this.mc.f_70816363 instanceof TitleScreen && (view == ClientSettings.MenuView.GAME || Daylight.Moment.of(view).equals(Panorama.landscape()))
      );
      this.t.steps.add(() -> {
         PresentDefer.blitSkipAbOff = true;
         this.t.postShotNamed("uitest-132-title-" + name(view) + ".png");
      });
      this.t.steps.add(() -> {
         BufferedImage image = this.t.postShotOrRetry();
         if (image != null || System.nanoTime() >= this.t.deadline) {
            PresentDefer.blitSkipAbOff = false;
            this.pictures.put(view, image);
            this.t.check("Panorama: a picture of " + view, image != null, "");
         }
      });
   }

   private void wait(String name, BooleanSupplier holds) {
      this.t.steps.add(() -> {
         if (this.deadline == 0L) {
            this.deadline = System.nanoTime() + 10000000000L;
         }

         boolean ok = holds.getAsBoolean();
         if (!ok && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitMillis(50L);
         } else {
            this.deadline = 0L;
            this.t.check(name, ok, ok ? "" : Panorama.landscape() + " on " + this.mc.f_70816363);
         }
      });
   }

   private static String name(ClientSettings.MenuView view) {
      return view.name().toLowerCase(Locale.ROOT);
   }

   private double difference(ClientSettings.MenuView a, ClientSettings.MenuView b) {
      BufferedImage p = this.pictures.get(a);
      BufferedImage q = this.pictures.get(b);
      return p != null && q != null && p.getWidth() == q.getWidth() && p.getHeight() == q.getHeight() ? mean(p, q) : 0.0;
   }

   private static double light(BufferedImage image) {
      return image == null ? 0.0 : mean(image, null);
   }

   private static double mean(BufferedImage a, BufferedImage b) {
      long sum = 0L;

      for (int gy = 0; gy < 27; gy++) {
         for (int gx = 0; gx < 48; gx++) {
            int x = a.getWidth() * gx / 48;
            int y = a.getHeight() * gy / 27;
            int p = a.getRGB(x, y);
            int q = b == null ? 0 : b.getRGB(x, y);

            for (int shift = 0; shift <= 16; shift += 8) {
               sum += Math.abs((p >> shift & 0xFF) - (q >> shift & 0xFF));
            }
         }
      }

      return sum / 3888.0;
   }
}
