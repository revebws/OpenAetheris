package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.replay.Replay;
import java.io.File;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;

public final class VoidSound extends Module {
   public final EnumSetting<VoidSound.Sound> sound = this.add(new EnumSetting<>("sound", "Sound", VoidSound.Sound.GHAST))
      .describe("My files plays an .ogg or .wav file from your sound folder. With several, a random one.");
   public final SliderSetting volume = this.add(new SliderSetting("volume", "Volume", 60.0, 5.0, 100.0, 5.0).suffix("%"));
   public final SliderSetting pitch = this.add(new SliderSetting("pitch", "Pitch", 100.0, 50.0, 200.0, 5.0).suffix("%"));
   public final SliderSetting after = this.add(new SliderSetting("after", "Blocks fallen first", 6.0, 1.0, 40.0, 1.0))
      .describe("Shorter falls stay without the sound.");
   private boolean done;
   private int played;
   private int found;
   private long foundAt;

   public VoidSound() {
      super("voidsound", "Void Sound", "Play a sound when you fall into the void.", Category.GAMEPLAY, false);
   }

   void tick(Minecraft mc) {
      C_40996800 p = mc.f_28396371;
      if (!this.isEnabled() || p == null || mc.f_26407825 == null || p.f_47825615 || p.f_80036488 <= 0.0F || p.f_77844715.f_86452611 || Replay.active()) {
         this.done = false;
      } else if (!this.done && p.f_80036488 >= this.after.getFloat() && nothingUnder(mc.f_26407825, p)) {
         this.done = true;
         this.played++;
         this.play();
      }
   }

   private static boolean nothingUnder(C_64041439 world, C_40996800 p) {
      C_32594356 at = new C_32594356(p.f_78826675, Math.min(255.0, p.f_31030949 - Game.overFeet(p)), p.f_97691941);
      if (!world.m_09893682(new C_32594356(at.m_32364273(), 64, at.m_23514936()))) {
         return false;
      } else {
         for (int y = at.m_62825721(); y >= 0; y--) {
            if (world.m_77852500(new C_32594356(at.m_32364273(), y, at.m_23514936())).m_41958956() != C_53524147.f_11276734) {
               return false;
            }
         }

         return true;
      }
   }

   public void play() {
      float loud = this.volume.getFloat() / 100.0F;
      float high = this.pitch.getFloat() / 100.0F;
      if (this.sound.get() != VoidSound.Sound.OWN) {
         Minecraft.m_20213497().m_08508000().m_76360080(new HitSound.Played(this.sound.get().event, loud, high));
      } else {
         List<File> files = OwnSounds.files();
         if (!files.isEmpty()) {
            OwnSounds.play(files.get(ThreadLocalRandom.current().nextInt(files.size())), loud, high);
         }
      }
   }

   public String found() {
      long now = System.nanoTime();
      if (this.foundAt == 0L || now - this.foundAt > 1000000000L) {
         this.foundAt = now;
         this.found = OwnSounds.files().size();
      }

      int n = this.found;
      return n == 0 ? "There is no .ogg or .wav file in the folder yet." : (n == 1 ? "1 file is in the folder." : n + " files are in the folder.");
   }

   public int played() {
      return this.played;
   }

   public static enum Sound {
      GHAST("Ghast scream", "mob.ghast.scream"),
      ENDERMAN("Enderman scream", "mob.endermen.scream"),
      VILLAGER("Villager", "mob.villager.no"),
      DRAGON("Dragon growl", "mob.enderdragon.growl"),
      CAVE("Cave", "ambient.cave.cave"),
      OWN("My files", null);

      private final String label;
      final C_22168528 event;

      private Sound(String label, String event) {
         this.label = label;
         this.event = event == null ? null : new C_22168528(event);
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
