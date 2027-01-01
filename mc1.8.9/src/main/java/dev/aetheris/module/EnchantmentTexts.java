package dev.aetheris.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

public final class EnchantmentTexts {
   public static final String ID = "enchantments";
   public static final String NAME = "Explain enchantments";
   public static final String DESCRIPTION = "Says in a line what an enchantment does.";
   public static final int WIDTH = 190;
   private static final Map<String, String> TEXTS = new LinkedHashMap<>();

   private EnchantmentTexts() {
   }

   public static String of(String id) {
      return TEXTS.get(id);
   }

   public static Map<String, String> all() {
      return Collections.unmodifiableMap(TEXTS);
   }

   public static List<String> wrap(String text, int width, ToIntFunction<String> measure) {
      List<String> lines = new ArrayList<>();
      String line = "";

      for (String word : text.split(" ")) {
         String longer = line.isEmpty() ? word : line + " " + word;
         if (!line.isEmpty() && measure.applyAsInt(longer) > width) {
            lines.add(line);
            line = word;
         } else {
            line = longer;
         }
      }

      lines.add(line);
      return lines;
   }

   static {
      String[] texts = new String[]{
         "aqua_affinity",
         "Mine under water as fast as on land.",
         "bane_of_arthropods",
         "More damage to spiders, silverfish and other arthropods, which are slowed too.",
         "binding_curse",
         "Once worn, it stays on until it breaks or you die.",
         "blast_protection",
         "Less damage and knockback from explosions.",
         "breach",
         "The target's armor protects it less.",
         "channeling",
         "Calls lightning on the target during a thunderstorm.",
         "density",
         "More mace damage for every block you fall.",
         "depth_strider",
         "Walk faster in water.",
         "efficiency",
         "Mine faster with the right tool.",
         "feather_falling",
         "Less damage from falls and ender pearls.",
         "fire_aspect",
         "Sets the target on fire.",
         "fire_protection",
         "Less damage from fire, and you burn for a shorter time.",
         "flame",
         "Arrows set their target on fire.",
         "fortune",
         "More drops from ores and some other blocks.",
         "frost_walker",
         "Water freezes under your feet, and magma blocks do not hurt.",
         "impaling",
         "More damage to sea creatures.",
         "infinity",
         "Normal arrows are not used up.",
         "knockback",
         "Pushes the target further away.",
         "looting",
         "More drops from mobs.",
         "loyalty",
         "A thrown trident comes back.",
         "luck_of_the_sea",
         "More treasure and less junk when fishing.",
         "lunge",
         "A jab carries you forward and costs hunger.",
         "lure",
         "Fish bite sooner.",
         "mending",
         "Experience orbs repair the item.",
         "multishot",
         "Shoots three arrows and uses one.",
         "piercing",
         "Arrows go through targets and shields.",
         "power",
         "Arrows do more damage.",
         "projectile_protection",
         "Less damage from arrows and other projectiles.",
         "protection",
         "Less damage of nearly every kind.",
         "punch",
         "Arrows push their target further away.",
         "quick_charge",
         "Loads the crossbow faster.",
         "respiration",
         "Breathe longer under water.",
         "riptide",
         "In water or rain, the thrown trident takes you with it.",
         "sharpness",
         "More damage to everything.",
         "silk_touch",
         "Blocks drop as they are.",
         "smite",
         "More damage to undead mobs.",
         "soul_speed",
         "Walk faster on soul sand and soul soil. Wears the boots down.",
         "sweeping",
         "Sweep attacks do more damage.",
         "sweeping_edge",
         "Sweep attacks do more damage.",
         "swift_sneak",
         "Sneak faster.",
         "thorns",
         "Attackers may take damage. Wears the armor down faster.",
         "unbreaking",
         "Lasts longer.",
         "vanishing_curse",
         "The item is gone when you die.",
         "wind_burst",
         "A smash with the mace throws you back into the air."
      };

      for (int i = 0; i < texts.length; i += 2) {
         TEXTS.put(texts[i], texts[i + 1]);
      }
   }

   public static enum Where {
      OFF("Off"),
      BOOKS("On books"),
      ALL("On every item");

      private final String label;

      private Where(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }

      public boolean on(boolean book) {
         return this == ALL || this == BOOKS && book;
      }
   }
}
