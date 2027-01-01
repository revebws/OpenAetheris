package dev.aetheris.mc189.features;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class SoundNames {
   private static final Map<String, String> NAMES = new HashMap<>();

   private SoundNames() {
   }

   public static SoundNames.Group group(String event) {
      if (event.indexOf(58) >= 0) {
         return SoundNames.Group.OTHER;
      } else {
         switch (event) {
            case "random.successful_hit":
            case "random.bow":
            case "random.bowhit":
            case "random.break":
            case "random.explode":
            case "random.fizz":
            case "game.tnt.primed":
            case "creeper.primed":
            case "game.potion.smash":
            case "item.fireCharge.use":
            case "game.player.hurt":
            case "game.player.die":
            case "mob.endermen.portal":
               return SoundNames.Group.COMBAT;
            case "random.orb":
            case "random.levelup":
            case "random.pop":
            case "random.eat":
            case "random.drink":
            case "random.burp":
            case "random.splash":
            case "fire.ignite":
               return SoundNames.Group.PLAYER;
            case "gui.button.press":
               return SoundNames.Group.NOTES;
            default:
               int dot = event.indexOf(46);
               String var4 = dot < 0 ? event : event.substring(0, dot);
               switch (var4) {
                  case "game":
                     return event.startsWith("game.player.") ? SoundNames.Group.PLAYER : SoundNames.Group.MOBS;
                  case "mob":
                     return SoundNames.Group.MOBS;
                  case "dig":
                  case "step":
                  case "tile":
                  case "liquid":
                  case "fire":
                  case "portal":
                  case "random":
                     return SoundNames.Group.BLOCKS;
                  case "note":
                     return SoundNames.Group.NOTES;
                  case "ambient":
                  case "fireworks":
                  case "minecart":
                     return SoundNames.Group.WORLD;
                  case "music":
                  case "records":
                     return SoundNames.Group.MUSIC;
                  default:
                     return SoundNames.Group.OTHER;
               }
         }
      }
   }

   public static String name(String event) {
      String fixed = NAMES.get(event);
      if (fixed != null) {
         return fixed;
      } else {
         int colon = event.indexOf(58);
         String path = event.substring(colon + 1);
         int dot = path.indexOf(46);
         String first = dot < 0 ? path : path.substring(0, dot);
         String rest = dot < 0 ? "" : path.substring(dot + 1);

         String var10 = (switch (first) {
            case "dig" -> rest + " dug or placed";
            case "step" -> "steps on " + rest;
            case "records" -> "record " + rest;
            case "mob" -> rest;
            default -> path;
         }).replaceAll("([a-z])([A-Z])", "$1 $2").replace('.', ' ').replace('_', ' ').toLowerCase(Locale.ROOT);
         var10 = var10.replace("zombiepig zpig", "zombie pigman ")
            .replace("irongolem", "iron golem")
            .replace("enderdragon", "ender dragon")
            .replace("endermen", "enderman")
            .replace("magmacube", "magma cube")
            .replaceAll(" +", " ")
            .trim();
         return var10.isEmpty() ? event : Character.toUpperCase(var10.charAt(0)) + var10.substring(1);
      }
   }

   static {
      String[] names = new String[]{
         "random.successful_hit",
         "Your arrow hits a player",
         "random.bow",
         "Bow or thrown item",
         "random.bowhit",
         "Arrow lands",
         "random.break",
         "Item breaks",
         "random.explode",
         "Explosion",
         "random.fizz",
         "Fizz",
         "random.orb",
         "Experience orb",
         "random.levelup",
         "Level up",
         "random.pop",
         "Item picked up",
         "random.eat",
         "Eating",
         "random.drink",
         "Drinking",
         "random.burp",
         "Burp",
         "random.splash",
         "Splash",
         "random.click",
         "Click",
         "random.wood_click",
         "Wooden button",
         "random.chestopen",
         "Chest opens",
         "random.chestclosed",
         "Chest closes",
         "random.door_open",
         "Door opens",
         "random.door_close",
         "Door closes",
         "random.anvil_break",
         "Anvil breaks",
         "random.anvil_land",
         "Anvil lands",
         "random.anvil_use",
         "Anvil used",
         "game.player.hurt",
         "Player hurt",
         "game.player.die",
         "Player dies",
         "game.player.hurt.fall.big",
         "Long fall",
         "game.player.hurt.fall.small",
         "Short fall",
         "game.player.swim",
         "Swimming",
         "game.player.swim.splash",
         "Entering water",
         "game.neutral.hurt",
         "Animal hurt",
         "game.neutral.die",
         "Animal dies",
         "game.neutral.hurt.fall.big",
         "Animal, long fall",
         "game.neutral.hurt.fall.small",
         "Animal, short fall",
         "game.neutral.swim",
         "Animal swims",
         "game.neutral.swim.splash",
         "Animal enters water",
         "game.hostile.hurt",
         "Monster hurt",
         "game.hostile.die",
         "Monster dies",
         "game.hostile.hurt.fall.big",
         "Monster, long fall",
         "game.hostile.hurt.fall.small",
         "Monster, short fall",
         "game.hostile.swim",
         "Monster swims",
         "game.hostile.swim.splash",
         "Monster enters water",
         "game.potion.smash",
         "Splash potion",
         "game.tnt.primed",
         "TNT lit",
         "creeper.primed",
         "Creeper hisses",
         "fire.fire",
         "Fire",
         "fire.ignite",
         "Flint and steel",
         "item.fireCharge.use",
         "Fire charge",
         "liquid.water",
         "Flowing water",
         "liquid.lava",
         "Lava",
         "liquid.lavapop",
         "Lava pops",
         "portal.portal",
         "Nether portal",
         "portal.trigger",
         "Nether portal, entering",
         "portal.travel",
         "Nether portal, travelling",
         "tile.piston.out",
         "Piston extends",
         "tile.piston.in",
         "Piston retracts",
         "ambient.weather.rain",
         "Rain",
         "ambient.weather.thunder",
         "Thunder",
         "ambient.cave.cave",
         "Cave noises",
         "gui.button.press",
         "Menu button",
         "minecart.base",
         "Minecart",
         "minecart.inside",
         "Riding a minecart",
         "note.harp",
         "Note, harp",
         "note.pling",
         "Note, pling",
         "note.bass",
         "Note, bass",
         "note.bassattack",
         "Note, bass guitar",
         "note.bd",
         "Note, bass drum",
         "note.hat",
         "Note, sticks",
         "note.snare",
         "Note, snare drum",
         "music.game",
         "Music, overworld",
         "music.game.creative",
         "Music, creative",
         "music.game.end",
         "Music, End",
         "music.game.end.credits",
         "Music, credits",
         "music.game.end.dragon",
         "Music, dragon fight",
         "music.game.nether",
         "Music, Nether",
         "music.menu",
         "Music, menu",
         "mob.endermen.portal",
         "Enderman or pearl teleports",
         "mob.enderdragon.end",
         "Ender dragon dies",
         "mob.irongolem.throw",
         "Iron golem hits"
      };

      for (int i = 0; i < names.length; i += 2) {
         NAMES.put(names[i], names[i + 1]);
      }
   }

   public static enum Group {
      COMBAT("Combat"),
      PLAYER("Player and items"),
      BLOCKS("Blocks"),
      NOTES("Notes and menus"),
      WORLD("World"),
      MOBS("Mobs"),
      MUSIC("Music and records"),
      OTHER("From resource packs");

      public final String label;

      private Group(String label) {
         this.label = label;
      }
   }
}
