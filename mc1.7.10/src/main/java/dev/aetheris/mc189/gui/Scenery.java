package dev.aetheris.mc189.gui;

import dev.aetheris.core.ClientSettings;
import dev.aetheris.core.Daylight;
import dev.aetheris.mc189.AetherisClient;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReferenceArray;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_88095733;
import org.lwjgl.util.glu.Project;

final class Scenery {
   static final int TILES = 6;
   static final int ACROSS = 1022;
   static final int WIDTH = 1024;
   static final int HEIGHT = 1280;
   private static final float TOP = 0.785F;
   private static final float PIXEL = 0.0010246552F;
   private static final int STRIPS = 16;
   private static final float FOV = 60.0F;
   private static final float UP = 4.5F;
   private static final long FADE_NS = 700000000L;
   private static final long CHANGE_NS = 1500000000L;
   private static Scenery.Loading loading;
   private static Scenery.Loading shown;
   private static long shownAt;
   private static Scenery.Loading before;
   private static long changedAt;
   private static Daylight.Moment broken;

   private Scenery() {
   }

   static String file(ClientSettings.MenuView view, int tile) {
      return "/assets/aetheris/scenery/" + view.name().toLowerCase(Locale.ROOT) + "-" + tile + ".jpg";
   }

   static float cover() {
      return shown == null ? 0.0F : Widgets.ease(Math.min(1.0F, (float)(System.nanoTime() - shownAt) / 7.0E8F));
   }

   private static float change() {
      return before == null ? 1.0F : Widgets.ease(Math.min(1.0F, (float)(System.nanoTime() - changedAt) / 1.5E9F));
   }

   static float ink() {
      return shown == null ? 0.0F : (before == null ? ink(shown.moment) : ink(before.moment) + (ink(shown.moment) - ink(before.moment)) * change());
   }

   static float ink(Daylight.Moment moment) {
      return moment.mix(ink(moment.from()), ink(moment.to())) > 0.65F ? 1.0F : 0.0F;
   }

   private static float ink(ClientSettings.MenuView view) {
      return view != ClientSettings.MenuView.MORNING && view != ClientSettings.MenuView.DAY ? 0.0F : 1.0F;
   }

   static boolean works(Daylight.Moment moment) {
      return !moment.equals(broken);
   }

   static void draw(Minecraft mc, Daylight.Moment moment, float turn, float own) {
      prepare(moment);
      if (shown != null) {
         GlStateManager.matrixMode(5889);
         GlStateManager.pushMatrix();
         GlStateManager.loadIdentity();
         float window = (float)mc.f_31800787 / Math.max(1, mc.f_74192110);
         float fov = 60.0F;
         if (own < 1.0F) {
            float half = StartPicture.seen(window) / 2.0F;
            fov = (float)Math.toDegrees(2.0 * Math.atan(half + (Math.tan(Math.toRadians(30.0)) - half) * own));
            GlStateManager.translate(0.0F, -0.26F * (1.0F - own), 0.0F);
         }

         Project.gluPerspective(fov, window, 0.05F, 10.0F);
         GlStateManager.matrixMode(5888);
         GlStateManager.pushMatrix();
         GlStateManager.loadIdentity();
         GlStateManager.rotate(-4.5F * own, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(turn, 0.0F, 1.0F, 0.0F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.disableAlpha();
         GlStateManager.disableCull();
         GlStateManager.disableDepth();
         GlStateManager.depthMask(false);
         if (before != null) {
            around(before, 1.0F);
         }

         around(shown, before == null ? cover() : change());
         GlStateManager.matrixMode(5889);
         GlStateManager.popMatrix();
         GlStateManager.matrixMode(5888);
         GlStateManager.popMatrix();
         GlStateManager.depthMask(true);
         GlStateManager.enableCull();
         GlStateManager.enableDepth();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   private static void around(Scenery.Loading pictures, float alpha) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer buffer = tessellator.getWorldRenderer();
      float bottom = -0.5265586F;

      for (int tile = 0; tile < 6; tile++) {
         GlStateManager.bindTexture(pictures.textures[tile]);
         buffer.begin(7, DefaultVertexFormats.POSITION_TEX);

         for (int i = 0; i < 16; i++) {
            edge(buffer, tile, i, 0.785F, 0, bottom, 1);
            edge(buffer, tile, i + 1, bottom, 1, 0.785F, 0);
         }

         tessellator.draw();
      }
   }

   private static void edge(WorldRenderer buffer, int tile, int strip, float y0, int v0, float y1, int v1) {
      double angle = ((tile + strip / 16.0) / 6.0 - 0.5) * 2.0 * Math.PI;
      double u = (1.0 + strip / 16.0 * 1022.0) / 1024.0;
      double x = Math.sin(angle);
      double z = -Math.cos(angle);
      buffer.pos(x, y0, z).tex(u, v0).endVertex();
      buffer.pos(x, y1, z).tex(u, v1).endVertex();
   }

   private static void prepare(Daylight.Moment moment) {
      if (before != null && change() >= 1.0F) {
         free(before);
         before = null;
      }

      if (loading == null && before == null && (shown == null || !shown.moment.equals(moment)) && works(moment)) {
         Scenery.Loading next = loading = new Scenery.Loading(moment);
         Thread reader = new Thread(() -> read(next), "Aetheris menu pictures");
         reader.setDaemon(true);
         reader.setPriority(1);
         reader.start();
      }

      Scenery.Loading l = loading;
      if (l != null) {
         if (l.failed) {
            loading = null;
            broken = l.moment;
            free(l);
         } else {
            BufferedImage image = l.read.getAndSet(l.uploaded, null);
            if (image != null) {
               int texture = l.textures[l.uploaded++] = C_88095733.m_92095050();
               C_88095733.m_49028535(texture, image, true, true);
               if (l.uploaded == 6) {
                  if (shown == null) {
                     shownAt = System.nanoTime();
                  } else {
                     before = shown;
                     changedAt = System.nanoTime();
                  }

                  shown = l;
                  loading = null;
               }
            }
         }
      }
   }

   private static void read(Scenery.Loading l) {
      for (int tile = 0; tile < 6; tile++) {
         try {
            BufferedImage picture = read(l.moment.from(), tile);
            if (l.moment.share() > 0) {
               mix(pixels(picture), pixels(read(l.moment.to(), tile)), l.moment.share());
            }

            l.read.set(tile, picture);
         } catch (RuntimeException | OutOfMemoryError | IOException var3) {
            AetherisClient.LOGGER.warn("The menu picture {} of {} cannot be shown: {}", tile, l.moment, var3.toString());
            l.failed = true;
            return;
         }
      }
   }

   private static BufferedImage read(ClientSettings.MenuView view, int tile) throws IOException {
      BufferedImage var5;
      try (InputStream in = Scenery.class.getResourceAsStream(file(view, tile))) {
         BufferedImage picture = in == null ? null : ImageIO.read(in);
         if (picture == null || picture.getWidth() != 1024 || picture.getHeight() != 1280) {
            throw new IOException("not the picture that belongs there");
         }

         BufferedImage plain = new BufferedImage(1024, 1280, 2);
         picture.getRGB(0, 0, 1024, 1280, pixels(plain), 0, 1024);
         var5 = plain;
      }

      return var5;
   }

   private static int[] pixels(BufferedImage plain) {
      return ((DataBufferInt)plain.getRaster().getDataBuffer()).getData();
   }

   static void mix(int[] to, int[] other, int share) {
      int rest = 12 - share;

      for (int i = 0; i < to.length; i++) {
         int a = to[i];
         int b = other[i];
         int red = ((a >> 16 & 0xFF) * rest + (b >> 16 & 0xFF) * share + 6) / 12;
         int green = ((a >> 8 & 0xFF) * rest + (b >> 8 & 0xFF) * share + 6) / 12;
         int blue = ((a & 0xFF) * rest + (b & 0xFF) * share + 6) / 12;
         to[i] = 0xFF000000 | red << 16 | green << 8 | blue;
      }
   }

   static Daylight.Moment shown() {
      return shown != null && before == null ? shown.moment : null;
   }

   static void free() {
      if (shown != null) {
         free(shown);
         shown = null;
      }

      if (before != null) {
         free(before);
         before = null;
      }

      if (loading != null) {
         free(loading);
         loading = null;
      }
   }

   private static void free(Scenery.Loading l) {
      for (int i = 0; i < l.uploaded; i++) {
         C_88095733.m_63913887(l.textures[i]);
      }

      l.uploaded = 0;
   }

   private static final class Loading {
      final Daylight.Moment moment;
      final AtomicReferenceArray<BufferedImage> read = new AtomicReferenceArray<>(6);
      final int[] textures = new int[6];
      int uploaded;
      volatile boolean failed;

      Loading(Daylight.Moment moment) {
         this.moment = moment;
      }
   }
}
