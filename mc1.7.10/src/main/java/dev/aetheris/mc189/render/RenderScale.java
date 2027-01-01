package dev.aetheris.mc189.render;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public final class RenderScale {
   private static boolean active;
   private static int regionWidth;
   private static int regionHeight;
   public static int lastWidth;
   public static int lastHeight;
   public static long frames;

   private RenderScale() {
   }

   public static boolean beginWorld(Minecraft mc, int x, int y, int w, int h) {
      int percent = percent();
      if (percent < 100 && x == 0 && y == 0 && w == mc.f_31800787 && h == mc.f_74192110 && w > 0 && h > 0 && canStretch(mc)) {
         regionWidth = Math.max(1, Math.round(w * percent / 100.0F));
         regionHeight = Math.max(1, Math.round(h * percent / 100.0F));
         active = true;
         return true;
      } else {
         active = false;
         return false;
      }
   }

   public static int worldWidth(Minecraft mc) {
      return active ? regionWidth : mc.f_31800787;
   }

   public static int worldHeight(Minecraft mc) {
      return active ? regionHeight : mc.f_74192110;
   }

   public static void afterWorld(Minecraft mc) {
      if (active) {
         active = false;
         boolean done = CompatRecorder.full()
            ? CompatRecorder.post(1.0F, 1.0F, 0.0F, 0.0F, false, regionWidth, regionHeight)
            : GlPost.apply(mc, 1.0F, 1.0F, 0.0F, 0.0F, false, regionWidth, regionHeight);
         GlStateManager.viewport(0, 0, mc.f_31800787, mc.f_74192110);
         if (done) {
            lastWidth = regionWidth;
            lastHeight = regionHeight;
            frames++;
         }
      }
   }

   private static int percent() {
      if (Replay.exporting()) {
         return 100;
      } else {
         AetherisCore core = AetherisCore.get();
         return core == null ? 100 : core.modules.video.renderScale.getInt();
      }
   }

   private static boolean canStretch(Minecraft mc) {
      if (mc.f_48619021 != null && !Game.outlines(mc.f_48619021)) {
         return CompatRecorder.full() ? CompatRecorder.canPost() : GlPost.ready(mc);
      } else {
         return false;
      }
   }
}
