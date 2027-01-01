package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;

public class ParticlesModule extends Module {
   public final SliderSetting critical = this.add(new SliderSetting("critical", "Critical hits", 2.0, 1.0, 5.0, 1.0).suffix("x"))
      .describe("How many particles a critical hit throws. 1x is vanilla's amount.");
   public final SliderSetting enchanted = this.add(new SliderSetting("enchanted", "Enchanted hits", 2.0, 1.0, 5.0, 1.0).suffix("x"))
      .describe("The same for the particles of Sharpness, Smite and Bane of Arthropods.");
   public final BooleanSetting always = this.add(new BooleanSetting("always", "Enchantment particles on every hit", false))
      .describe("Your hits throw them without the enchantment too.");
   public final BooleanSetting hideOwn = this.add(new BooleanSetting("hideOwn", "Hide your own particles", false))
      .describe("Those of other players always stay, and so does the dust where you land: the server does not say whose it is.");
   public final BooleanSetting ownFirstPerson = this.add(new BooleanSetting("ownFirstPerson", "Only in first person", false)).visibleWhen(this.hideOwn::get);
   public final BooleanSetting ownPotions = this.add(new BooleanSetting("ownPotions", "Potion effects", true)).visibleWhen(this.hideOwn::get);
   public final BooleanSetting ownHits = this.add(new BooleanSetting("ownHits", "Hits you take", true))
      .describe("Critical and enchanted ones. What your hits throw on others stays.")
      .visibleWhen(this.hideOwn::get);
   public final BooleanSetting ownMovement = this.add(new BooleanSetting("ownMovement", "Movement", true))
      .describe("Dust while you sprint, splashes and bubbles.")
      .visibleWhen(this.hideOwn::get);
   public final BooleanSetting ownEating = this.add(new BooleanSetting("ownEating", "Eating and drinking", true))
      .describe("Also an item that breaks.")
      .visibleWhen(this.hideOwn::get);

   public ParticlesModule() {
      super("particles", "Particles", "More particles on hits, fewer around yourself.", Category.VISUAL, false);
   }

   public final boolean hides(Object thrower, Object self, ParticlesModule.Own what, boolean firstPerson) {
      if (this.hidesOwn() && self != null && thrower == self && (firstPerson || !this.ownFirstPerson.get())) {
         return switch (what) {
            case POTIONS -> this.ownPotions.get();
            case HITS -> this.ownHits.get();
            case MOVEMENT -> this.ownMovement.get();
            case EATING -> this.ownEating.get();
         };
      } else {
         return false;
      }
   }

   public final boolean hidesOwn() {
      return this.isEnabled() && this.hideOwn.get();
   }

   public static enum Own {
      POTIONS,
      HITS,
      MOVEMENT,
      EATING;
   }
}
