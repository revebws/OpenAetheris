package dev.aetheris.mc189.replay;

import dev.aetheris.hud.GuiScales;
import dev.aetheris.replay.RecBuf;
import dev.aetheris.replay.RecIn;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import net.minecraft.client.Minecraft;

public final class RecordedWindow {
   private static final String CHANNEL = "AE|Gui";
   private static final int PLUGIN_MESSAGE = 63;
   int width;
   int height;
   int guiScale = -1;

   RecordedWindow(int width, int height) {
      this.width = width;
      this.height = height;
   }

   static byte[] message(int guiScale) {
      return new RecBuf(16).var(63).str("AE|Gui").var(guiScale).copy();
   }

   static int read(byte[] packet) throws IOException {
      RecIn in = new RecIn(new ByteArrayInputStream(packet));
      return in.var() == 63 && in.str().equals("AE|Gui") ? in.var() : -1;
   }

   public int width() {
      return this.width;
   }

   public int height() {
      return this.height;
   }

   private int scale(Minecraft mc) {
      return GuiScales.game(this.guiScale < 0 ? mc.f_58088711.f_16434998 : this.guiScale, this.width, this.height, mc.m_51603172());
   }

   private int[] picture(Minecraft mc) {
      return GuiScales.around(this.width, this.height, mc.f_31800787, mc.f_74192110);
   }

   public boolean differs(Minecraft mc) {
      return this.width > 0
         && this.height > 0
         && (
            this.width != mc.f_31800787
               || this.height != mc.f_74192110
               || this.scale(mc) != GuiScales.game(mc.f_58088711.f_16434998, this.width, this.height, mc.m_51603172())
         );
   }

   public void lay(Minecraft mc, Runnable part) {
      if (!this.differs(mc)) {
         part.run();
      } else {
         int w = mc.f_31800787;
         int h = mc.f_74192110;
         int option = mc.f_58088711.f_16434998;
         int scale = this.scale(mc);
         int[] picture = this.picture(mc);

         try {
            mc.f_31800787 = picture[0];
            mc.f_74192110 = picture[1];
            mc.f_58088711.f_16434998 = scale;
            part.run();
         } finally {
            mc.f_31800787 = w;
            mc.f_74192110 = h;
            mc.f_58088711.f_16434998 = option;
         }
      }
   }

   double x(Minecraft mc, int px) {
      int w = this.picture(mc)[0];
      return (px + (w - this.width) / 2.0) * mc.f_31800787 / w;
   }

   double y(Minecraft mc, int py) {
      int h = this.picture(mc)[1];
      return (py + (h - this.height) / 2.0) * mc.f_74192110 / h;
   }

   double pixel(Minecraft mc) {
      return (double)mc.f_31800787 / this.picture(mc)[0];
   }
}
