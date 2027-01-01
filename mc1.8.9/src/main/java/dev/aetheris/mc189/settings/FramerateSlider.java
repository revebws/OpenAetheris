package dev.aetheris.mc189.settings;

import dev.aetheris.mc189.mixin.GameOptionAccessor;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_76792751.C_92207510;
import org.lwjgl.opengl.Display;

public final class FramerateSlider {
   private FramerateSlider() {
   }

   public static void loaded(C_76792751 gs, boolean fileExists) {
      ((GameOptionAccessor)(Object)C_92207510.f_94800606).aetheris$setValueMin(0.0F);
      if (!fileExists) {
         gs.f_70387569 = false;
         gs.f_35709851 = (int)C_92207510.f_94800606.m_82024153();
      } else if (gs.f_70387569) {
         gs.f_35709851 = 0;
      } else if (gs.f_35709851 <= 0) {
         gs.f_70387569 = true;
      }
   }

   public static void moved(C_76792751 gs) {
      boolean vsync = gs.f_35709851 <= 0;
      if (vsync != gs.f_70387569) {
         gs.f_70387569 = vsync;
         if (Display.isCreated()) {
            Display.setVSyncEnabled(vsync);
         }
      }
   }

   public static String valueText(int limit) {
      if (limit <= 0) {
         return "VSync";
      } else {
         return limit >= C_92207510.f_94800606.m_82024153() ? C_38554624.m_54126296("options.framerateLimit.max") : limit + " fps";
      }
   }
}
