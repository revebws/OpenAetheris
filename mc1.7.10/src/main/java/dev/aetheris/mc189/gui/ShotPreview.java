package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.screenshot.ShotChat;
import dev.aetheris.mc189.screenshot.Thumbnails;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public final class ShotPreview {
   private static final long SHOWN = 4000000000L;
   private static final long COMES = 220000000L;
   private static final long LEAVES = 260000000L;
   private static final long LATE = 6000000000L;
   private static final float WIDEST = 260.0F;
   private static final float BORDER = 5.0F;
   private static final float MARGIN = 14.0F;
   private static final float BELOW = 18.0F;
   private static Thumbnails pictures;
   private static File file;
   private static long asked;
   private static long since;
   private static int[] place;

   private ShotPreview() {
   }

   public static void show(File written) {
      end();
      if (written.length() > 0L) {
         file = written;
         asked = System.nanoTime();
      }
   }

   public static boolean inSight() {
      return since != 0L;
   }

   public static int[] place() {
      return since == 0L ? null : place;
   }

   private static void end() {
      if (file != null && pictures != null) {
         pictures.forget(file);
      }

      file = null;
      since = 0L;
   }

   public static void draw(Minecraft mc) {
      if (file != null && !ShotChat.waiting() && !Replay.capturing()) {
         long now = System.nanoTime();
         if (since == 0L ? now - asked <= 6000000000L : now - since < 4000000000L) {
            float ui = ScaledScreen.scaleFor(mc.f_31800787, mc.f_74192110);
            float hud = AetherisClient.hud().resolution(mc).m_51467571();
            float width = mc.f_31800787 / ui;
            float height = mc.f_74192110 / ui;
            int room = Math.round(Math.min(260.0F, width * 0.24F) * ui);
            if (pictures == null) {
               pictures = new Thumbnails();
            }

            pictures.size(room, room);
            Thumbnails.Picture picture = pictures.get(file);
            if (picture != null && !picture.loading()) {
               if (picture.texture() == 0) {
                  end();
               } else {
                  if (since == 0L) {
                     since = now;
                  }

                  float in = Widgets.ease(Math.min(1.0F, (float)(now - since) / 2.2E8F));
                  float out = Math.min(1.0F, (float)(4000000000L - (now - since)) / 2.6E8F);
                  float w = picture.width() / ui;
                  float h = picture.height() / ui;
                  float x = Math.round((width - 14.0F - 5.0F - w) * ui) / ui;
                  float y = Math.round((height - 14.0F - 18.0F * hud / ui - 5.0F - h) * ui) / ui;
                  place = new int[]{Math.round(x * ui), Math.round(y * ui), picture.width(), picture.height()};
                  Paint p = Paint.get();
                  GlStateManager.pushMatrix();
                  GlStateManager.scale(ui / hud, ui / hud, 1.0F);
                  p.begin(ui);
                  p.setAlpha(in * out);
                  p.setOffset(Math.round((1.0F - in) * 24.0F * ui) / ui, 0.0F);
                  p.shadow(x - 5.0F, y - 5.0F, w + 10.0F, h + 10.0F, 8.0F, 14.0F, 1879048192);
                  p.round(x - 5.0F, y - 5.0F, w + 10.0F, h + 10.0F, 8.0F, -233695975);
                  p.stroke(x - 5.0F, y - 5.0F, w + 10.0F, h + 10.0F, 8.0F, 1.0F, 620756991);
                  p.image(picture.texture(), x, y, w, h, 0.0F, 0.0F, 1.0F, 1.0F, -1);
                  p.setOffset(0.0F, 0.0F);
                  p.setAlpha(1.0F);
                  p.flush();
                  GlStateManager.popMatrix();
                  Draw.endOverlay();
               }
            }
         } else {
            end();
         }
      }
   }
}
