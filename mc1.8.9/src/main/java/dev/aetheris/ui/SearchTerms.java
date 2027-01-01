package dev.aetheris.ui;

import dev.aetheris.core.Module;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.hud.SharedLook;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class SearchTerms {
   private static final Map<String, String> ALSO = new HashMap<>();
   private static final int MIN_SETTING_WORD = 3;

   private SearchTerms() {
   }

   public static void also(String id, String words) {
      ALSO.put(id, " " + words);
   }

   public static List<SearchTerms.Found> find(List<Module> modules, String[] words) {
      List<SearchTerms.Found> out = new ArrayList<>();
      List<SearchTerms.Found> settings = new ArrayList<>();

      for (Module m : modules) {
         if (matches(m, words)) {
            out.add(new SearchTerms.Found(m, null));
         } else {
            Setting<?> s = named(m, words);
            if (s != null) {
               settings.add(new SearchTerms.Found(m, s));
            }
         }
      }

      for (SearchTerms.Found f : settings) {
         if (!everywhere(f.setting, words)) {
            out.add(f);
         }
      }

      return out.isEmpty() ? settings : out;
   }

   public static String[] words(String query) {
      return query.toLowerCase(Locale.ROOT).trim().split("\\s+");
   }

   public static String about(Module m) {
      return m.getName().toLowerCase(Locale.ROOT) + "\n" + m.getId() + "\n" + of(m.getId()) + ALSO.getOrDefault(m.getId(), "");
   }

   public static boolean matches(String about, String[] words) {
      for (String word : words) {
         if (!about.contains(word)) {
            return false;
         }
      }

      return true;
   }

   public static boolean matches(Module m, String[] words) {
      return matches(about(m), words);
   }

   public static boolean matches(Setting<?> s, String about, String[] words) {
      String own = (s.getName() + "\n" + s.getDescription()).toLowerCase(Locale.ROOT);
      boolean found = false;

      for (String word : words) {
         if (own.contains(word)) {
            found = true;
         } else if (!about.contains(word)) {
            return false;
         }
      }

      return found;
   }

   public static Setting<?> named(Module m, String[] words) {
      String about = about(m);
      Setting<?> best = null;
      int most = 0;

      for (Setting<?> s : m.getSettings()) {
         String name = s.getName().toLowerCase(Locale.ROOT);
         int own = 0;
         boolean all = true;
         boolean enough = false;

         for (String word : words) {
            if (name.contains(word)) {
               own++;
               enough |= word.length() >= 3;
            } else {
               all &= about.contains(word);
            }
         }

         if (all && enough && own > most) {
            best = s;
            most = own;
         }
      }

      return best;
   }

   public static boolean everywhere(Setting<?> s, String[] words) {
      return SharedLook.IDS.contains(s.getId()) && matches(s.getName().toLowerCase(Locale.ROOT), words);
   }

   private static String of(String id) {
      switch (id) {
         case "fps":
            return "frames per second counter";
         case "ping":
            return "latency ms delay connection";
         case "tps":
            return "ticks per second server lag tick rate";
         case "minimap":
            return "world map radar terrain waypoints overview";
         case "lightlevels":
            return "mob spawn monsters torch block light numbers dark brightness";
         case "clearglass":
            return "stained transparent connected window pane texture";
         case "shopclicks":
            return "bedwars bed wars shop middle click buy upgrades hypixel";
         case "togglesprint":
            return "auto run";
         case "fullbright":
            return "gamma brightness night vision";
         case "animations":
            return "1.7 old animations block hitting sword";
         case "hurtcam":
            return "damage tilt shake";
         case "viewbobbing":
            return "walk shake sway hand camera steady bob";
         case "dynamiclights":
            return "torch hand held glow fire dark night cave";
         case "killeffect":
            return "death lightning thunder flames hearts blood explosion firework final kill";
         case "height_limit":
            return "build limit max height overlay my height y level blocks left bed wars bedwars map";
         case "cape":
            return "cloak cosmetic skin minecon migrator mojang";
         case "keystrokes":
            return "wasd keys";
         case "cps":
            return "clicks per second";
         case "armor_hud":
            return "armour status durability equipment";
         case "potion_hud":
            return "effects speed strength timer";
         case "health_hud":
            return "hearts hp absorption";
         case "hunger_hud":
            return "food saturation";
         case "hungerbar":
            return "food saturation eat steak";
         case "experience_hud":
            return "xp level";
         case "attack_distance":
            return "range hit distance";
         case "item_use":
            return "bow charge eating blocking";
         case "held_item":
            return "hand durability";
         case "itemcounter":
            return "blocks gapples pearls iron gold diamonds emeralds tnt fireball resources";
         case "crosshair":
            return "cursor aim dot vanilla invert draw custom";
         case "sessiontime":
            return "session timer play time";
         case "memory":
            return "ram heap";
         case "elytra":
            return "wings gliding flying altitude pitch angle firework";
         case "speed":
            return "movement blocks per second bps";
         case "coordinates":
            return "coords position xyz nether portal";
         case "direction":
            return "compass facing yaw pitch";
         case "serveraddress":
            return "server ip";
         case "packdisplay":
            return "resource pack texture pack";
         case "combo":
            return "hits";
         case "nametags":
            return "own name tag third person";
         case "userlogo":
            return "badge icon users friends name tag nametag tab list player list who uses online";
         case "blockoverlay":
            return "block outline selection";
         case "nickhider":
            return "hide name streamer";
         case "customsky":
            return "skybox sky pack";
         case "zoom":
            return "optifine zoom fov spyglass";
         case "lowfire":
            return "fire overlay flames";
         case "hitboxes":
            return "f3 b bounding box";
         case "chat":
            return "history timestamps message face head tabs filter hide spam lobby join party guild smooth animation scroll";
         case "scoreboard":
            return "sidebar red numbers";
         case "title":
            return "titles subtitle";
         case "tablist":
            return "player list ping heads scale own name";
         case "ambience":
            return "time changer weather day night rain snow";
         case "bossbar":
            return "boss health wither dragon";
         case "hitcolor":
            return "damage tint red flash";
         case "itemsize":
            return "held item position hand viewmodel left hand";
         case "guiscale":
            return "gui size interface resize hotbar hearts crosshair inventory chest crafting furnace";
         case "customglint":
            return "enchantment glint enchant color colour";
         case "itemphysics":
            return "dropped items ground";
         case "chunkborders":
            return "f3 g chunk lines";
         case "autogg":
            return "good game gg";
         case "gamestats":
            return "bedwars bed wars skywars sky wars overlay stats statistics fkdr kdr wlr star stars level hypixel api key tab";
         case "waypoints":
            return "marker beacon death location";
         case "motionblur":
            return "blur smear smooth trail ghosting frame blend shutter";
         case "tooltips":
            return "scroll lore item description durability enchantment map";
         case "statusbars":
            return "horse mount riding hunger food experience xp locator bar jump";
         case "toasts":
            return "popup pop-up advancement recipe tutorial notification corner";
         case "perspective":
            return "f5 third person camera view behind front";
         case "placefirst":
            return "build break dig multi action 1.7 block placing right click";
         case "freelook":
            return "freelook 360 camera look around behind third person perspective snaplook";
         case "particles":
            return "sharpness critical crit enchant multiplier hit hide own potion effects eating running";
         case "sounds":
            return "volume mute audio noise";
         case "quickcommands":
            return "hotkey shortcut macro bind play queue lobby hypixel message auto text autotext";
         case "stopwatch":
            return "timer count time";
         case "lowhealth":
            return "hearts hp warning red screen edge vignette damage";
         case "hitsound":
            return "hit marker ding attack audio";
         case "voidsound":
            return "fall death scream abyss audio own custom file wav ogg";
         case "togglesneak":
            return "crouch shift hold";
         case "slotlock":
            return "drop throw sword hotbar";
         case "inventory":
            return "items slots";
         case "itempickups":
            return "picked up collected resources gained lost log";
         case "containersearch":
            return "chest find filter inventory items shulker highlight";
         case "paperdoll":
            return "own player figure model skin armor armour character preview";
         case "clock":
            return "time date day";
         default:
            return "";
      }
   }

   public record Found(Module module, Setting<?> setting) {
   }
}
