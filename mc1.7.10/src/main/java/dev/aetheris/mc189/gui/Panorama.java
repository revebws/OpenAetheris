package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ClientSettings;
import dev.aetheris.core.Daylight;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.mixin.GuiMainMenuPanoramaAccessor;
import java.io.IOException;
import java.time.LocalTime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_34530577;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95462098;

public final class Panorama {
   private static final int PLAIN = -16249835;
   private static final int STOPPED_AT = Integer.getInteger("aetheris.test.panorama", -1);
   private static final C_22168528 OF_THE_GAME = new C_22168528("textures/gui/title/background/panorama_0.png");
   private static final float TURN = 0.03F;
   private static final float START = 32.0F;
   private static final float[] SHADE = new float[]{0.42F, 0.6F, 0.6F, 0.55F};
   private static final float[] SHADE_TITLE = new float[]{0.25F, 0.06F, 0.06F, 0.22F};
   private static final long MOVE_NS = 3500000000L;
   private static final long SHADE_NS = 1500000000L;
   private static C_95462098 hidden;
   private static int ticks;
   private static int unseen;
   private static Daylight.Moment now;
   private static boolean game;
   private static long lookedAt;
   private static boolean morning = true;
   private static long movedAt;
   private static long shadedAt;
   private static Boolean fromPack;

   private Panorama() {
   }

   public static boolean isHidden(C_85740840 screen) {
      return screen != null && screen == hidden;
   }

   public static boolean enabled() {
      AetherisCore core = AetherisCore.get();
      return core == null || core.modules.client.menuPanorama.get();
   }

   private static boolean ours(Minecraft mc) {
      long time = System.nanoTime();
      if (now == null && !game || time - lookedAt > 1000000000L) {
         lookedAt = time;
         AetherisCore core = AetherisCore.get();
         ClientSettings.MenuView chosen = core == null ? ClientSettings.MenuView.TIME : core.modules.client.menuView.get();
         game = chosen == ClientSettings.MenuView.GAME || chosen == ClientSettings.MenuView.TIME && packHasOne(mc);
         if (chosen == ClientSettings.MenuView.TIME) {
            now = Daylight.at(LocalTime.now().toSecondOfDay() / 60);
            if (morning && now.dark() && StartPicture.end() != null) {
               now = StartPicture.end();
            }
         } else if (chosen != ClientSettings.MenuView.GAME) {
            now = Daylight.Moment.of(chosen);
         }
      }

      return !game && now != null && Scenery.works(now);
   }

   static boolean ofTheGame(Minecraft mc) {
      return !ours(mc);
   }

   public static void look() {
      now = null;
      game = false;
      fromPack = null;
   }

   private static boolean packHasOne(Minecraft mc) {
      if (fromPack == null) {
         try {
            C_34530577 found = mc.m_11332062().m_47960211(OF_THE_GAME);
            found.m_96038928().close();
            fromPack = Game.fromPack(mc, OF_THE_GAME, found);
         } catch (IOException var2) {
            fromPack = false;
         }
      }

      return fromPack;
   }

   public static Daylight.Moment landscape() {
      return Scenery.cover() < 1.0F ? null : Scenery.shown();
   }

   static float bright() {
      float start = StartPicture.active() ? Scenery.ink(StartPicture.end()) : 0.0F;
      return start + (Scenery.ink() - start) * Scenery.cover();
   }

   public static void tickEnd(Minecraft mc) {
      if (++unseen > 40 && mc.f_26407825 != null) {
         Scenery.free();
         StartPicture.free();
         morning = false;
      }
   }

   public static void tick() {
      ticks++;
      if (hidden != null && STOPPED_AT < 0) {
         GuiMainMenuPanoramaAccessor a = (GuiMainMenuPanoramaAccessor)hidden;
         a.aetheris$setPanoramaTimer(a.aetheris$getPanoramaTimer() + 1);
      }
   }

   public static void draw(Minecraft mc, int mouseX, int mouseY, float partialTicks, int width, int height, int shade) {
      draw(mc, mouseX, mouseY, partialTicks, width, height, shade, SHADE);
   }

   static void drawTitle(Minecraft mc, int mouseX, int mouseY, float partialTicks, int width, int height, int shade) {
      draw(mc, mouseX, mouseY, partialTicks, width, height, shade, SHADE_TITLE);
   }

   private static void draw(Minecraft mc, int mouseX, int mouseY, float partialTicks, int width, int height, int shade, float[] shades) {
      if (enabled() && ours(mc)) {
         if (Scenery.cover() >= 1.0F) {
            StartPicture.free();
         } else if (StartPicture.active()) {
            StartPicture.draw(mc, width, height);
         } else {
            Draw.rect(0.0F, 0.0F, width, height, -16249835);
         }

         unseen = 0;
         float own = own();
         Scenery.draw(mc, now, 32.0F * own + (STOPPED_AT < 0 ? ticks + partialTicks : STOPPED_AT) * 0.03F, own);
         int dark = Math.round((shade >>> 24) * shaded() * now.mix(shades[now.from().ordinal() - 1], shades[now.to().ordinal() - 1]));
         Draw.rect(0.0F, 0.0F, width, height, dark << 24 | shade & 16777215);
      } else if (enabled()) {
         Scenery.free();
         StartPicture.free();
         if (hidden == null) {
            hidden = new C_95462098();
            hidden.m_55923303(mc, width, height);
            if (STOPPED_AT >= 0) {
               ((GuiMainMenuPanoramaAccessor)hidden).aetheris$setPanoramaTimer(STOPPED_AT);
            }
         }

         hidden.f_05230747 = width;
         hidden.f_07021018 = height;
         GlStateManager.disableAlpha();
         ((GuiMainMenuPanoramaAccessor)hidden).aetheris$renderSkybox(mouseX, mouseY, STOPPED_AT < 0 ? partialTicks : 0.0F);
         GlStateManager.enableAlpha();
         Draw.rect(0.0F, 0.0F, width, height, shade);
      } else {
         Scenery.free();
         StartPicture.free();
         Draw.rect(0.0F, 0.0F, width, height, -16249835);
      }
   }

   static float shaded() {
      if (StartPicture.end() != null && STOPPED_AT < 0) {
         long time = System.nanoTime();
         if (shadedAt == 0L) {
            shadedAt = time;
         }

         float t = Math.min(1.0F, (float)(time - shadedAt) / 1.5E9F);
         return t * t * (3.0F - 2.0F * t);
      } else {
         return 1.0F;
      }
   }

   private static float own() {
      if (StartPicture.end() != null && STOPPED_AT < 0) {
         if (movedAt == 0L) {
            if (Scenery.cover() < 1.0F) {
               return 0.0F;
            }

            movedAt = System.nanoTime();
         }

         float t = Math.min(1.0F, (float)(System.nanoTime() - movedAt) / 3.5E9F);
         return t * t * (3.0F - 2.0F * t);
      } else {
         return 1.0F;
      }
   }
}
