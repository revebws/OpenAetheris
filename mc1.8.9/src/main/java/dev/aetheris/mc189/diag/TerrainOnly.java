package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.perf.PerfConfig;

public final class TerrainOnly {
   public static final boolean ON = PerfConfig.bool("aetheris.terrainonly", false);

   private TerrainOnly() {
   }
}
