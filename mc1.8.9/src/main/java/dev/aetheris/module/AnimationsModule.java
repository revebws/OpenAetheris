package dev.aetheris.module;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;

public final class AnimationsModule extends Module {
   private static final String FIRST = "First person";
   private static final String PLAYERS = "Players";
   private static final String CAMERA = "Camera and HUD";
   public final BooleanSetting block = this.toggle("block", "Block hitting", true, "First person", "Your sword keeps swinging while you block.");
   public final BooleanSetting items = this.toggle(
      "items", "Held items", true, "First person", "Swords, tools, food and blocks sit in your hand where 1.7 held them."
   );
   public final BooleanSetting rod = this.toggle(
      "rod", "Fishing rod", true, "First person", "The fishing rod and the carrot on a stick are held as in 1.7, and the line starts at the rod's tip."
   );
   public final BooleanSetting bow = this.toggle("bow", "Bow", true, "First person", "The bow is held and drawn as in 1.7.");
   public final BooleanSetting eat = this.toggle(
      "eat", "Swing while using", true, "First person", "The swing keeps playing while you eat, drink or draw a bow."
   );
   public final BooleanSetting punch = this.toggle(
      "punch",
      "Punch while using",
      true,
      "First person",
      "Clicking at a block while you block, eat or draw a bow plays a swing. Only you see it: no attack is sent."
   );
   public final BooleanSetting punchAir = this.toggle(
         "punchAir", "Punch in the air", false, "First person", "Clicks that hit no block play it too. 1.7 only swung at blocks."
      )
      .visibleWhen(this.punch::get);
   public final BooleanSetting equip = this.toggle(
      "equip", "Steady item", true, "First person", "The item in your hand does not dip when its count or data changes, for example while placing blocks."
   );
   public final BooleanSetting glint = this.toggle(
      "glint", "Enchantment glint", true, "First person", "The glint follows the item's own pixels and is as dim as in 1.7."
   );
   public final BooleanSetting thirdPerson = this.toggle(
      "thirdPerson", "Third-person items", true, "Players", "Players hold swords, tools, bows, rods, food and blocks as in 1.7."
   );
   public final BooleanSetting blockPose = this.toggle(
      "blockPose", "Blocking pose", true, "Players", "Blocking players hold the sword straight across their body, without 1.8's turn of the arm."
   );
   public final BooleanSetting damage = this.toggle(
      "damage", "Red armor", true, "Players", "Armor, the held item and the cape turn red with a player who is hit."
   );
   public final BooleanSetting wideArms = this.toggle("wideArms", "Wide arms", false, "Players", "Slim skins use the wide arms every player had in 1.7.");
   public final BooleanSetting drops = this.toggle(
      "drops", "Flat dropped items", false, "Players", "Dropped items are flat and turn to face you, as 1.7 drew them on Fast graphics."
   );
   public final BooleanSetting inventory = this.toggle(
      "inventory", "Still inventory model", true, "Players", "The player in your inventory stands straight: no sneaking, blocking or aiming."
   );
   public final BooleanSetting sneak = this.toggle("sneak", "Smooth sneaking", true, "Camera and HUD", "The camera eases down and back up when you sneak.");
   public final BooleanSetting hearts = this.toggle(
      "hearts", "Health bar", true, "Camera and HUD", "Hearts blink only right after you are hurt, without the faded hearts that show lost health."
   );
   public final BooleanSetting hitbox = this.toggle(
      "hitbox", "Hitboxes", true, "Camera and HUD", "Hitboxes (F3 + B) without the eye-height box and the blue line of the look direction."
   );

   public AnimationsModule() {
      super("animations", "1.7 Animations", "Held items, swings, the camera and the health bar as 1.7 drew them.", Category.VISUAL, false);
   }

   private BooleanSetting toggle(String key, String name, boolean value, String section, String description) {
      return this.add(new BooleanSetting(key, name, value)).section(section).describe(description);
   }

   public static AnimationsModule active() {
      AetherisCore core = AetherisCore.get();
      return core != null && core.animations.isEnabled() ? core.animations : null;
   }
}
