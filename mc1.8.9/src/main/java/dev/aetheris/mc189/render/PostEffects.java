package dev.aetheris.mc189.render;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.video.Antialiasing;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_85740840;

public final class PostEffects {
   private static final long MENU_FADE_NS = 150000000L;
   private static boolean menuOpen;
   private static long menuSinceNs;
   public static float lastSaturation = 1.0F;
   public static float lastContrast = 1.0F;
   public static float lastBlur;
   public static long frames;

   private PostEffects() {
   }

   public static void afterWorld(Minecraft mc) {
      Antialiasing.endWorld(mc);
      RenderScale.afterWorld(mc);
      WorldBlur.afterWorld(mc);
      AetherisCore core = AetherisCore.get();
      if (core != null && mc.f_26407825 != null) {
         long now = System.nanoTime();
         float saturation = core.modules.video.saturation.getInt() / 100.0F;
         float contrast = core.modules.video.contrast.getInt() / 100.0F;
         float blur = menuBlur(mc, core, now);
         if (saturation != 1.0F || contrast != 1.0F || blur != 0.0F) {
            boolean done = CompatRecorder.full()
               ? CompatRecorder.post(saturation, contrast, 0.0F, blur, false)
               : GlPost.apply(mc, saturation, contrast, 0.0F, blur, false);
            if (done) {
               lastSaturation = saturation;
               lastContrast = contrast;
               lastBlur = blur;
               frames++;
            }
         }
      }
   }

   private static float menuBlur(Minecraft mc, AetherisCore core, long now) {
      boolean enabled = core.modules.client.menuBlur.get();
      long openFor;
      if (Replay.active()) {
         menuOpen = false;
         openFor = enabled && Replay.drawsScreen() ? Replay.screenOpenFor(150000000L) : -1L;
      } else {
         C_85740840 s = mc.f_70816363;
         boolean open = enabled && s != null && !(s instanceof C_63704535) && !(s instanceof HudEditorScreen);
         if (open && !menuOpen) {
            menuSinceNs = now;
         }

         menuOpen = open;
         openFor = open ? now - menuSinceNs : -1L;
      }

      if (openFor < 0L) {
         return 0.0F;
      } else {
         float t = Math.min(1.0F, (float)openFor / 1.5E8F);
         float ease = 1.0F - (1.0F - t) * (1.0F - t);
         float sigma = core.modules.client.menuBlurStrength.getInt() * mc.f_74192110 / 1080.0F;
         return Math.min(8.0F, sigma) * ease;
      }
   }

   public static void resetForTest() {
      menuOpen = false;
      menuSinceNs = 0L;
      frames = 0L;
      WorldBlur.resetForTest();
   }
}
