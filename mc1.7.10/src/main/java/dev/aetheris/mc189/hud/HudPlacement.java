package dev.aetheris.mc189.hud;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.hud.GuiScales;
import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.HudPlaces;
import dev.aetheris.mc189.AetherisClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public final class HudPlacement {
   private HudPlacement() {
   }

   public static void tick(Minecraft mc, AetherisCore core) {
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         place(mc, core);
      }
   }

   public static void place(Minecraft mc, AetherisCore core) {
      List<HudModule> modules = core.modules.getHudModules();
      int i = 0;

      for (int n = modules.size(); i < n; i++) {
         HudModule m = modules.get(i);
         if (!m.isPlaced() && m.isHudEnabled()) {
            places(mc, m, modules).place();
         }
      }
   }

   public static void placeInEditor(Minecraft mc, HudModule m, List<HudModule> modules) {
      places(mc, m, modules).placeInEditor(mc.f_31800787, mc.f_74192110, (w, h) -> scales(w, h, mc.m_51603172()));
   }

   private static int[] scales(int width, int height, boolean unicode) {
      GuiScales.Size[] sizes = GuiScales.Size.values();
      int[] out = new int[sizes.length];

      for (int i = 0; i < sizes.length; i++) {
         out[i] = GuiScales.allowed(sizes[i], width, height, unicode);
      }

      return out;
   }

   private static HudPlaces places(Minecraft mc, HudModule m, List<HudModule> modules) {
      ScaledResolution screen = AetherisClient.hud().resolution(mc);
      return new HudPlaces(m, modules, AetherisClient.hud().canvas(mc), screen.m_39119333(), screen.m_16103615(), (w, h) -> overlay(mc, w, h));
   }

   private static List<float[]> overlay(Minecraft mc, int sw, int sh) {
      List<float[]> taken = new ArrayList<>();

      for (Overlay.Part p : Overlay.PARTS) {
         if (p != Overlay.TITLE && p.isHudEnabled()) {
            float[] place = p.place(mc, sw, sh);
            if (p == Overlay.HOTBAR && !p.isMoved()) {
               place[0] = (sw - place[2]) / 2.0F;
               place[1] = sh - place[3];
            }

            taken.add(place);
         }
      }

      if (!Overlay.SCOREBOARD.isMoved() && Overlay.SCOREBOARD.isHudEnabled()) {
         taken.add(HudPlaces.sidebar(sw, sh));
      }

      return taken;
   }
}
