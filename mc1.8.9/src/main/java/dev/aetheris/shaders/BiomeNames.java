package dev.aetheris.shaders;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class BiomeNames {
   static final String PREFIX = "BIOME_";
   static final double NONE = -1.0;
   private static final String[] NEWER = new String[]{
      "EXTREME_HILLS MOUNTAINS WINDSWEPT_HILLS",
      "SWAMPLAND SWAMP",
      "HELL NETHER NETHER_WASTES",
      "FROZENOCEAN FROZEN_OCEAN",
      "FROZENRIVER FROZEN_RIVER",
      "ICE_PLAINS SNOWY_TUNDRA SNOWY_PLAINS",
      "ICE_MOUNTAINS SNOWY_MOUNTAINS",
      "MUSHROOMISLAND MUSHROOM_FIELDS",
      "MUSHROOMISLANDSHORE MUSHROOM_FIELD_SHORE",
      "DESERTHILLS DESERT_HILLS",
      "FORESTHILLS WOODED_HILLS",
      "TAIGAHILLS TAIGA_HILLS",
      "EXTREME_HILLS_EDGE MOUNTAIN_EDGE",
      "JUNGLEHILLS JUNGLE_HILLS",
      "JUNGLEEDGE JUNGLE_EDGE SPARSE_JUNGLE",
      "STONE_BEACH STONE_SHORE STONY_SHORE",
      "COLD_BEACH SNOWY_BEACH",
      "ROOFED_FOREST DARK_FOREST",
      "COLD_TAIGA SNOWY_TAIGA",
      "COLD_TAIGA_HILLS SNOWY_TAIGA_HILLS",
      "MEGA_TAIGA GIANT_TREE_TAIGA OLD_GROWTH_PINE_TAIGA",
      "MEGA_TAIGA_HILLS GIANT_TREE_TAIGA_HILLS",
      "EXTREME_HILLS_PLUS WOODED_MOUNTAINS WINDSWEPT_FOREST",
      "MESA BADLANDS",
      "MESA_PLATEAU_F WOODED_BADLANDS_PLATEAU WOODED_BADLANDS",
      "MESA_PLATEAU BADLANDS_PLATEAU",
      "DESERT_M DESERT_LAKES",
      "EXTREME_HILLS_M GRAVELLY_MOUNTAINS WINDSWEPT_GRAVELLY_HILLS",
      "TAIGA_M TAIGA_MOUNTAINS",
      "SWAMPLAND_M SWAMP_HILLS",
      "ICE_PLAINS_SPIKES ICE_SPIKES",
      "JUNGLE_M MODIFIED_JUNGLE",
      "JUNGLEEDGE_M MODIFIED_JUNGLE_EDGE",
      "BIRCH_FOREST_M TALL_BIRCH_FOREST OLD_GROWTH_BIRCH_FOREST",
      "BIRCH_FOREST_HILLS_M TALL_BIRCH_HILLS",
      "ROOFED_FOREST_M DARK_FOREST_HILLS",
      "COLD_TAIGA_M SNOWY_TAIGA_MOUNTAINS",
      "MEGA_SPRUCE_TAIGA GIANT_SPRUCE_TAIGA OLD_GROWTH_SPRUCE_TAIGA",
      "REDWOOD_TAIGA_HILLS_M GIANT_SPRUCE_TAIGA_HILLS",
      "EXTREME_HILLS_PLUS_M MODIFIED_GRAVELLY_MOUNTAINS",
      "SAVANNA_M SHATTERED_SAVANNA WINDSWEPT_SAVANNA",
      "SAVANNA_PLATEAU_M SHATTERED_SAVANNA_PLATEAU",
      "MESA_BRYCE ERODED_BADLANDS",
      "MESA_PLATEAU_F_M MODIFIED_WOODED_BADLANDS_PLATEAU",
      "MESA_PLATEAU_M MODIFIED_BADLANDS_PLATEAU"
   };

   private BiomeNames() {
   }

   public static Map<String, Double> constants(Map<String, Integer> biomes) {
      Map<String, Double> m = new HashMap<>();

      for (Entry<String, Integer> b : biomes.entrySet()) {
         String n = b.getKey().toUpperCase(Locale.ROOT).replace("+", " PLUS").replaceAll("[^A-Z0-9]+", "_").replaceAll("_$", "");
         m.put("BIOME_" + n, (double)b.getValue().intValue());
      }

      for (String line : NEWER) {
         String[] names = line.split(" ");
         Double id = m.get("BIOME_" + names[0]);

         for (int i = 1; i < names.length && id != null; i++) {
            m.putIfAbsent("BIOME_" + names[i], id);
         }
      }

      return m;
   }
}
