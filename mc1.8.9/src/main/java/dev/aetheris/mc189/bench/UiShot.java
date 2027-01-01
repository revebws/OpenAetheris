package dev.aetheris.mc189.bench;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.HudEditorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42672517;
import net.minecraft.unmapped.C_51413985;

public final class UiShot {
   private static final int FRAMES_PER_STEP = 120;
   private final Minecraft mc;
   private int frame;
   private int step;

   public UiShot(Minecraft mc) {
      this.mc = mc;
   }

   public static boolean requested() {
      return Boolean.getBoolean("aetheris.uishot");
   }

   public void afterRender() {
      AetherisCore core = AetherisClient.core();
      this.frame++;
      if (this.frame % 120 == 0) {
         HudModule fps = core.fpsCounter;
         switch (this.step++) {
            case 0:
               this.shot("ui-1-hud.png");
               this.mc.m_52715402(new AetherisScreen(null));
               break;
            case 1:
               this.shot("ui-2-modules.png");
               AetherisScreen s = new AetherisScreen(null);
               s.openModule(core.fpsCounter);
               this.mc.m_52715402(s);
               break;
            case 2:
               this.shot("ui-3-fps-settings.png");
               this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.PERFORMANCE));
               break;
            case 3:
               this.shot("ui-4-performance.png");
               this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.CLIENT));
               break;
            case 4:
               this.shot("ui-5-client.png");
               fps.getElement().placeAt(1000000.0F, 1000000.0F, 960.0F, 540.0F);
               fps.getElement().clampToScreen(960.0F, 540.0F);
               this.mc.m_52715402(new HudEditorScreen(null));
               break;
            case 5:
               this.shot("ui-6-hud-editor.png");
               core.fpsCounter.shadow.set(false);
               core.fpsCounter.background.set(false);
               this.mc.m_52715402(null);
               break;
            case 6:
               this.shot("ui-7-hud-no-shadow-no-bg.png");
               core.fpsCounter.shadow.set(true);
               core.fpsCounter.background.set(true);
               fps.resetLayout();
               this.mc.m_52715402(new C_42672517(null, this.mc.f_58088711));
               break;
            case 7:
               this.shot("ui-8-vanilla-video-settings.png");
               core.modules.video.fog.set(false);
               this.mc.m_52715402(null);
               break;
            case 8:
               this.shot("ui-9-fog-off.png");
               core.modules.video.fog.set(true);
               this.mc.m_52715402(new FontTestScreen());
               break;
            case 9:
               this.shot("ui-10-fonttest.png");
               this.mc.m_52715402(null);
         }
      }
   }

   private void shot(String name) {
      C_51413985.m_82944719(this.mc.f_25803373, name, this.mc.f_31800787, this.mc.f_74192110, this.mc.m_17688331());
   }
}
