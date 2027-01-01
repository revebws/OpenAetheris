package net.minecraft.util;

import java.util.HashMap;
import java.util.Map;

public enum EnumParticleTypes {
   EXPLOSION_NORMAL("explode"),
   EXPLOSION_LARGE("largeexplode"),
   EXPLOSION_HUGE("hugeexplosion"),
   FIREWORKS_SPARK("fireworksSpark"),
   WATER_BUBBLE("bubble"),
   WATER_SPLASH("splash"),
   WATER_WAKE("wake"),
   SUSPENDED("suspended"),
   SUSPENDED_DEPTH("depthsuspend"),
   CRIT("crit"),
   CRIT_MAGIC("magicCrit"),
   SMOKE_NORMAL("smoke"),
   SMOKE_LARGE("largesmoke"),
   SPELL("spell"),
   SPELL_INSTANT("instantSpell"),
   SPELL_MOB("mobSpell"),
   SPELL_MOB_AMBIENT("mobSpellAmbient"),
   SPELL_WITCH("witchMagic"),
   DRIP_WATER("dripWater"),
   DRIP_LAVA("dripLava"),
   VILLAGER_ANGRY("angryVillager"),
   VILLAGER_HAPPY("happyVillager"),
   TOWN_AURA("townaura"),
   NOTE("note"),
   PORTAL("portal"),
   ENCHANTMENT_TABLE("enchantmenttable"),
   FLAME("flame"),
   LAVA("lava"),
   FOOTSTEP("footstep"),
   CLOUD("cloud"),
   REDSTONE("reddust"),
   SNOWBALL("snowballpoof"),
   SNOW_SHOVEL("snowshovel"),
   SLIME("slime"),
   HEART("heart"),
   BARRIER(null),
   ITEM_CRACK("iconcrack_"),
   BLOCK_CRACK("blockcrack_"),
   BLOCK_DUST("blockdust_"),
   WATER_DROP(null),
   ITEM_TAKE(null),
   MOB_APPEARANCE(null);

   private static final EnumParticleTypes[] ALL = values();
   private static final Map<String, EnumParticleTypes> WORDS = new HashMap<>();
   private final String word;

   private EnumParticleTypes(String word) {
      this.word = word;
   }

   public int getParticleID() {
      return this.ordinal();
   }

   public static EnumParticleTypes getParticleFromId(int id) {
      return id >= 0 && id < ALL.length ? ALL[id] : null;
   }

   public String name(int... of) {
      if (this.word == null || !this.word.endsWith("_")) {
         return String.valueOf(this.word);
      } else {
         return this == ITEM_CRACK ? this.word + of[0] + "_" + (of.length > 1 ? of[1] : 0) : this.word + (of[0] & 4095) + "_" + (of[0] >> 12 & 15);
      }
   }

   public static EnumParticleTypes of(String word) {
      int end = word.indexOf("crack_");
      if (end < 0) {
         end = word.indexOf("dust_");
      }

      return WORDS.get(end < 0 ? word : word.substring(0, word.indexOf(95) + 1));
   }

   static {
      for (EnumParticleTypes t : ALL) {
         if (t.word != null) {
            WORDS.put(t.word, t);
         }
      }
   }
}
