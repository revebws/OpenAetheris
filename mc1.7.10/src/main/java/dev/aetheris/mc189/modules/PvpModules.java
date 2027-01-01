package dev.aetheris.mc189.modules;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ModuleManager;
import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_98888256;
import org.lwjgl.input.Mouse;

public final class PvpModules {
   public static final Crosshair CROSSHAIR = new Crosshair();
   private static PvpHud[] huds;
   private static ClicksHud clicks;
   private static KeystrokesHud keystrokes;
   private static AttackDistanceHud attackDistance;
   private static ItemCounterHud itemCounter;
   private static PickupsHud pickups;
   private static HeightLimitHud heightLimit;
   private static C_34399650 world;
   private static C_57778754 player;

   private PvpModules() {
   }

   public static void register(AetherisCore core) {
      world = null;
      player = null;
      ModuleManager modules = core.modules;
      modules.register(CROSSHAIR);
      huds = new PvpHud[]{
         modules.register(new ArmorHud()),
         modules.register(new PotionHud()),
         modules.register(new HeldItemHud()),
         modules.register(new ArrowsHud()),
         clicks = modules.register(new ClicksHud()),
         keystrokes = modules.register(new KeystrokesHud()),
         modules.register(new HealthHud()),
         modules.register(new HungerHud()),
         modules.register(new ExperienceHud()),
         modules.register(new ItemUseHud()),
         attackDistance = modules.register(new AttackDistanceHud()),
         itemCounter = modules.register(new ItemCounterHud()),
         modules.register(new InventoryHud()),
         pickups = modules.register(new PickupsHud()),
         modules.register(new PaperDollHud()),
         heightLimit = modules.register(new HeightLimitHud())
      };
   }

   public static String pickups() {
      return pickups.log();
   }

   public static HeightLimitHud heightLimit() {
      return heightLimit;
   }

   public static int[] itemCounts() {
      return itemCounter.counts();
   }

   public static C_98888256 itemCounterBlock() {
      return itemCounter.block();
   }

   public static void tick(Minecraft mc) {
      if (huds != null) {
         if (world != mc.f_26407825 || player != mc.f_28396371) {
            world = mc.f_26407825;
            player = mc.f_28396371;

            for (PvpHud hud : huds) {
               hud.clearSession();
            }
         }

         if (world != null && player != null) {
            for (PvpHud hud : huds) {
               if (hud.isEnabled()) {
                  hud.sample(mc, player);
                  hud.ready = true;
               }
            }
         }
      }
   }

   public static void onMouseEvent(Minecraft mc) {
      if (Recorder.isWriting() && mc.f_70816363 == null && mc.f_92501186 && Mouse.getEventButton() >= 0 && Mouse.getEventButtonState()) {
         Recorder.click(Mouse.getEventButton());
      }

      if (clicks != null
         && (clicks.isEnabled() || keystrokes.isEnabled())
         && player != null
         && player == mc.f_28396371
         && world == mc.f_26407825
         && mc.f_70816363 == null
         && mc.f_92501186) {
         int button = Mouse.getEventButton();
         if (button >= 0 && Mouse.getEventButtonState()) {
            if (button < 2 && clicks.isEnabled()) {
               clicks.record(button);
            }

            if (keystrokes.isEnabled()) {
               keystrokes.record(button);
            }
         }
      }
   }

   public static void replayClick(Minecraft mc, int button) {
      if (clicks != null && button >= 0) {
         if (button < 2 && clicks.isEnabled()) {
            clicks.record(button);
         }

         if (keystrokes.isEnabled()) {
            keystrokes.record(button);
         }
      }
   }

   public static void onKeyPress(Minecraft mc, int code) {
      if (keystrokes != null
         && keystrokes.isEnabled()
         && player != null
         && player == mc.f_28396371
         && world == mc.f_26407825
         && mc.f_70816363 == null
         && mc.f_92501186) {
         keystrokes.onKeyPress(code);
      }
   }

   public static void observeTarget(Minecraft mc, float partialTicks) {
      if (attackDistance != null && (attackDistance.isEnabled() || Recorder.isWriting()) && player != null && player == mc.f_28396371 && world == mc.f_26407825
         )
       {
         attackDistance.observeTarget(mc, player, partialTicks);
      }
   }

   public static void onAttack(Minecraft mc) {
      if (attackDistance != null && attackDistance.isEnabled() && player != null && !player.isSpectator() && player == mc.f_28396371 && world == mc.f_26407825) {
         attackDistance.record(mc);
      }
   }

   public static double distanceTo(C_42232651 target) {
      return attackDistance == null ? -1.0 : attackDistance.distanceTo(target);
   }

   public static void replayAttack(Minecraft mc, C_42232651 target, double blocks) {
      if (attackDistance != null && attackDistance.isEnabled()) {
         attackDistance.show(mc, target, blocks);
      }
   }
}
