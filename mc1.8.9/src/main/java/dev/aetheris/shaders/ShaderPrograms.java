package dev.aetheris.shaders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ShaderPrograms {
   public static final int KIND_GBUFFERS = 0;
   public static final int KIND_SHADOW = 1;
   public static final int KIND_COMPOSITE = 2;
   public static final int MAX_PASS = 99;
   private static final Map<String, String> FALLBACK = new LinkedHashMap<>();
   private static final Set<String> NOT_DRAWN = new HashSet<>(
      Arrays.asList("shadow_solid", "shadow_cutout", "gbuffers_terrain_solid", "gbuffers_terrain_cutout", "gbuffers_item", "gbuffers_entities_glowing")
   );
   public static final List<String> PASS_PREFIXES = Collections.unmodifiableList(Arrays.asList("shadowcomp", "prepare", "deferred", "composite"));

   private ShaderPrograms() {
   }

   static boolean drawn(String name) {
      return !NOT_DRAWN.contains(name);
   }

   public static List<String> all() {
      List<String> out = new ArrayList<>(FALLBACK.keySet());

      for (String p : PASS_PREFIXES) {
         for (int i = 0; i <= 99; i++) {
            out.add(i == 0 ? p : p + i);
         }
      }

      out.add("final");
      return out;
   }

   public static boolean isProgram(String name) {
      return !FALLBACK.containsKey(name) && !name.equals("final") ? passIndex(name) >= 0 : true;
   }

   public static int passIndex(String name) {
      for (String p : PASS_PREFIXES) {
         if (name.startsWith(p)) {
            String rest = name.substring(p.length());
            if (rest.isEmpty()) {
               return 0;
            }

            if (rest.length() <= 2 && rest.charAt(0) != '0') {
               for (int i = 0; i < rest.length(); i++) {
                  if (rest.charAt(i) < '0' || rest.charAt(i) > '9') {
                     return -1;
                  }
               }

               return Integer.parseInt(rest);
            }

            return -1;
         }
      }

      return -1;
   }

   public static String fallback(String name) {
      return FALLBACK.get(name);
   }

   public static int kind(String name) {
      if (!name.startsWith("shadowcomp")
         && !name.startsWith("prepare")
         && !name.startsWith("deferred")
         && !name.startsWith("composite")
         && !name.equals("final")) {
         return name.startsWith("shadow") ? 1 : 0;
      } else {
         return 2;
      }
   }

   static {
      FALLBACK.put("shadow", "");
      FALLBACK.put("shadow_solid", "shadow");
      FALLBACK.put("shadow_cutout", "shadow");
      FALLBACK.put("gbuffers_basic", "");
      FALLBACK.put("gbuffers_textured", "gbuffers_basic");
      FALLBACK.put("gbuffers_textured_lit", "gbuffers_textured");
      FALLBACK.put("gbuffers_skybasic", "gbuffers_basic");
      FALLBACK.put("gbuffers_skytextured", "gbuffers_textured");
      FALLBACK.put("gbuffers_clouds", "gbuffers_textured");
      FALLBACK.put("gbuffers_terrain", "gbuffers_textured_lit");
      FALLBACK.put("gbuffers_terrain_solid", "gbuffers_terrain");
      FALLBACK.put("gbuffers_terrain_cutout", "gbuffers_terrain");
      FALLBACK.put("gbuffers_damagedblock", "gbuffers_terrain");
      FALLBACK.put("gbuffers_block", "gbuffers_terrain");
      FALLBACK.put("gbuffers_beaconbeam", "gbuffers_textured");
      FALLBACK.put("gbuffers_item", "gbuffers_textured_lit");
      FALLBACK.put("gbuffers_entities", "gbuffers_textured_lit");
      FALLBACK.put("gbuffers_entities_glowing", "gbuffers_entities");
      FALLBACK.put("gbuffers_armor_glint", "gbuffers_textured");
      FALLBACK.put("gbuffers_spidereyes", "gbuffers_textured");
      FALLBACK.put("gbuffers_hand", "gbuffers_textured_lit");
      FALLBACK.put("gbuffers_weather", "gbuffers_textured_lit");
      FALLBACK.put("gbuffers_water", "gbuffers_terrain");
      FALLBACK.put("gbuffers_hand_water", "gbuffers_hand");
   }
}
