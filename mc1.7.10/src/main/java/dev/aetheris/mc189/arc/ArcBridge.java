package dev.aetheris.mc189.arc;

import dev.aetheris.hud.HudModule;
import java.util.List;
import net.minecraft.client.gui.ScaledResolution;

public final class ArcBridge {
   private ArcBridge() {
   }

   public static boolean hudActive() {
      return false;
   }

   public static ArcBridge.Hud hud() {
      return null;
   }

   public interface Hud {
      void render(List<HudModule> var1, ScaledResolution var2);
   }
}
