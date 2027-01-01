package dev.aetheris.mc189.perf.font;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.users.LogoPicture;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_52359403;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_88095733;

public final class LogoGlyph {
   public static final char CHAR = '\udffe';
   public static final int SIZE = 8;
   public static final int ADVANCE = 10;
   public static final C_22168528 TEXTURE = new C_22168528("aetheris", "user_logo");
   private static final float BIAS = -0.5F;
   private static CompletableFuture<int[][]> made;
   private static int loaded;

   private LogoGlyph() {
   }

   public static boolean ready() {
      if (loaded == 0) {
         if (made == null) {
            made = new CompletableFuture<>();
            Thread t = new Thread(LogoGlyph::make, "Aetheris logo");
            t.setDaemon(true);
            t.setPriority(1);
            t.start();
         }

         if (made.isDone()) {
            loaded = ((int[][])made.join()).length > 0 && Minecraft.m_20213497().m_65924382().m_33729172(TEXTURE, new LogoGlyph.Picture()) ? 1 : -1;
            made = null;
         }
      }

      return loaded > 0;
   }

   private static void make() {
      try {
         made.complete(LogoPicture.levels());
      } catch (Error | RuntimeException var1) {
         AetherisClient.LOGGER.warn("The logo beside names cannot be drawn", var1);
         made.complete(new int[0][]);
      }
   }

   private static final class Picture extends C_52359403 {
      private boolean uploaded;

      @Override
      public void m_18285387(C_52500310 packs) {
         if (!this.uploaded) {
            int[][] levels = LogoGlyph.made.join();
            Game.allocateTexture(this.m_94041999(), levels.length - 1, 512, 512);
            C_88095733.m_59643096(levels, 512, 512, 0, 0, true, true);
            TextureMirror.texParameterf(3553, 34049, -0.5F);
            this.uploaded = true;
         }
      }
   }
}
