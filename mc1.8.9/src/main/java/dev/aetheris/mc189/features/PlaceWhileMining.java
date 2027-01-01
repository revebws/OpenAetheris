package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_24654288.C_25850426;

public final class PlaceWhileMining extends Module {
   private final BooleanSetting held = this.add(new BooleanSetting("held", "Keep placing while held", true))
      .describe("Holding the right button places block after block, and mining waits until you let go of it. Off: one block for each click.");
   private final PlaceWhileMining.Pause pause = new PlaceWhileMining.Pause();
   private boolean pressed;
   private boolean last;

   public PlaceWhileMining() {
      super(
         "placefirst",
         "Place While Mining",
         "Right-click while you mine a block to place one. Mining stops for it and then starts again.",
         Category.GAMEPLAY,
         true
      );
   }

   public void pressed() {
      this.pressed = true;
      this.last = true;
   }

   public void attacks() {
      this.last = false;
   }

   private boolean holds(Minecraft mc) {
      return this.last && this.held.get() && mc.f_58088711.f_49149367.m_70603120();
   }

   public boolean refuses(Minecraft mc, boolean mining) {
      boolean press = this.pressed;
      this.pressed = false;
      return this.pause.refuses(mining, mining && (press || this.holds(mc)) && this.places(mc));
   }

   public boolean due(Minecraft mc) {
      return this.pause.due(mc.f_17639899.m_11505545()) && this.places(mc);
   }

   public boolean mines(Minecraft mc, boolean left) {
      return this.pause.mines(left, left && this.holds(mc) && this.places(mc));
   }

   public void tick() {
      this.pause.tick();
   }

   private boolean places(Minecraft mc) {
      C_24654288 at = mc.f_81460813;
      if (this.isEnabled() && !Replay.active() && mc.f_28396371 != null && at != null && at.f_92820457 == C_25850426.f_13890456) {
         C_88708284 held = mc.f_28396371.f_29439708.m_27760697();
         return held != null && held.m_23235460() instanceof C_71827890 block && Game.canPlace(mc, block, at, held);
      } else {
         return false;
      }
   }

   static final class Pause {
      private int left;
      private boolean asked;
      private boolean placed;

      boolean refuses(boolean mining, boolean goesFirst) {
         if (!mining) {
            this.placed = this.placed | this.left > 0;
            this.left = 0;
            return false;
         } else {
            if (goesFirst) {
               this.left = 3;
               this.asked = true;
            }

            return true;
         }
      }

      boolean due(boolean mining) {
         return this.left > 0 && !this.asked && !mining;
      }

      boolean mines(boolean held, boolean placing) {
         boolean goesOn = held && this.left == 0 && !this.placed && !placing;
         this.asked = this.placed = false;
         return goesOn;
      }

      void tick() {
         if (this.left > 0 && --this.left == 0) {
            this.asked = false;
         }
      }
   }
}
