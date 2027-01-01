package dev.aetheris.mc189.gui;

import dev.aetheris.core.Category;
import java.util.Locale;

final class Icons {
   private Icons() {
   }

   static String forModule(String id) {
      String var1 = id.replace("_", "").toLowerCase(Locale.ROOT);
      switch (var1) {
         case "fps":
            return "gauge";
         case "ping":
         case "pingcounter":
            return "wifi";
         case "tps":
            return "activity";
         case "clearglass":
            return "square";
         case "minimap":
            return "map";
         case "lightlevels":
            return "hash";
         case "shopclicks":
            return "square-mouse-pointer";
         case "armor":
         case "armorhud":
            return "shield";
         case "arrows":
         case "arrowcount":
         case "arrowshud":
            return "arrow-up";
         case "helditem":
         case "helditemhud":
            return "hand";
         case "itemuse":
            return "hourglass";
         case "potions":
         case "potionhud":
            return "flask-conical";
         case "health":
         case "healthhud":
            return "heart";
         case "hunger":
         case "hungerhud":
            return "apple";
         case "experience":
         case "experiencehud":
         case "xp":
            return "star";
         case "keystrokes":
            return "keyboard";
         case "cps":
            return "mouse";
         case "reach":
         case "attackdistance":
         case "hitdistance":
            return "target";
         case "direction":
            return "compass";
         case "coordinates":
            return "map-pin";
         case "clock":
            return "clock";
         case "sessiontime":
            return "calendar";
         case "biome":
            return "mountain";
         case "serveraddress":
            return "server";
         case "speed":
            return "zap";
         case "togglesprint":
            return "rabbit";
         case "animations":
            return "history";
         case "hurtcam":
            return "camera";
         case "memory":
            return "memory-stick";
         case "fullbright":
            return "sun";
         case "playercount":
            return "users";
         case "crosshair":
            return "crosshair";
         case "nametags":
            return "tag";
         case "userlogo":
            return "gem";
         case "blockoverlay":
            return "box";
         case "nickhider":
            return "venetian-mask";
         case "customsky":
            return "cloud";
         case "zoom":
            return "zoom-in";
         case "lowfire":
            return "flame";
         case "hitboxes":
            return "square-dashed";
         case "chat":
            return "message-square";
         case "scoreboard":
            return "list-ordered";
         case "title":
            return "heading";
         case "tablist":
            return "list";
         case "ambience":
            return "sun-moon";
         case "combo":
            return "swords";
         case "itemcounter":
            return "boxes";
         case "packdisplay":
            return "images";
         case "bossbar":
            return "skull";
         case "hitcolor":
            return "droplet";
         case "itemsize":
            return "scaling";
         case "guiscale":
            return "maximize";
         case "customglint":
            return "wand-sparkles";
         case "itemphysics":
            return "orbit";
         case "chunkborders":
            return "grid-3x3";
         case "autogg":
            return "party-popper";
         case "gamestats":
            return "trophy";
         case "waypoints":
            return "flag";
         case "motionblur":
            return "wind";
         case "tooltips":
            return "info";
         case "perspective":
            return "video";
         case "freelook":
            return "camera";
         case "particles":
            return "sparkles";
         case "sounds":
            return "volume-2";
         case "quickcommands":
            return "fast-forward";
         case "stopwatch":
            return "timer";
         case "lowhealth":
            return "triangle-alert";
         case "hitsound":
            return "music";
         case "voidsound":
            return "skull";
         case "togglesneak":
            return "ghost";
         case "placefirst":
            return "pickaxe";
         case "slotlock":
            return "lock";
         case "inventory":
            return "package-open";
         case "itempickups":
            return "package-plus";
         case "containersearch":
            return "search";
         case "paperdoll":
            return "user";
         case "hungerbar":
            return "apple";
         case "statusbars":
            return "gauge";
         case "viewbobbing":
            return "waves";
         case "cape":
            return "shirt";
         case "killeffect":
            return "zap";
         case "dynamiclights":
            return "flame-kindling";
         case "height_limit":
            return "arrow-up-down";
         default:
            return "activity";
      }
   }

   static String forCategory(Category c) {
      if (c == null) {
         return "layers";
      } else {
         switch (c) {
            case HUD:
               return "panels-top-left";
            case GAMEPLAY:
               return "sword";
            case VISUAL:
               return "eye";
            case PERFORMANCE:
               return "gauge";
            default:
               return "activity";
         }
      }
   }
}
