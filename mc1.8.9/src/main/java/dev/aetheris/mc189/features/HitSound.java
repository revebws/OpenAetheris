package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_75661129;
import net.minecraft.unmapped.C_53396390.C_94767121;

public final class HitSound extends Module {
   public final EnumSetting<HitSound.Sound> sound = this.add(new EnumSetting<>("sound", "Sound", HitSound.Sound.DING));
   public final SliderSetting volume = this.add(new SliderSetting("volume", "Volume", 40.0, 5.0, 100.0, 5.0).suffix("%"));
   public final SliderSetting pitch = this.add(new SliderSetting("pitch", "Pitch", 100.0, 50.0, 200.0, 5.0).suffix("%"));
   public final BooleanSetting playersOnly = this.add(new BooleanSetting("playersOnly", "Only players", false))
      .describe("Hits on mobs stay without the sound.");
   private int played;

   public HitSound() {
      super("hitsound", "Hit Sound", "Play a sound when a hit of yours lands.", Category.GAMEPLAY, false);
   }

   void landed(C_42232651 target) {
      if (this.isEnabled() && (!this.playersOnly.get() || target instanceof C_40996800)) {
         this.played++;
         this.play();
      }
   }

   public void play() {
      Minecraft.m_20213497()
         .m_08508000()
         .m_76360080(new HitSound.Played(this.sound.get().event, this.volume.getFloat() / 100.0F, this.pitch.getFloat() / 100.0F));
   }

   public int played() {
      return this.played;
   }

   static final class Played extends C_75661129 {
      Played(C_22168528 event, float volume, float pitch) {
         super(event);
         this.f_63212442 = volume;
         this.f_79802412 = pitch;
         this.f_77504959 = C_94767121.f_76649173;
      }
   }

   public static enum Sound {
      DING("Ding", "random.successful_hit"),
      ORB("Orb", "random.orb"),
      PLING("Pling", "note.pling"),
      HAT("Hi-hat", "note.hat"),
      SNARE("Snare", "note.snare"),
      POP("Pop", "random.pop"),
      CLICK("Click", "random.click"),
      WOOD("Wood", "dig.wood"),
      STONE("Stone", "dig.stone");

      private final String label;
      final C_22168528 event;

      private Sound(String label, String event) {
         this.label = label;
         this.event = new C_22168528(event);
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
