package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.replay.Playtime;
import net.minecraft.client.Minecraft;

public final class WorldModules {
   public static final StopwatchHud STOPWATCH = new StopwatchHud();
   private static final SessionTimeHud SESSION_TIME = new SessionTimeHud();
   public static final MinimapHud MINIMAP = new MinimapHud();
   private static WorldHud[] modules;

   private WorldModules() {
   }

   public static void register(AetherisCore core) {
      modules = new WorldHud[]{
         core.modules.register(new CoordinatesHud()),
         core.modules.register(new DirectionHud()),
         core.modules.register(new SpeedHud()),
         core.modules.register(new ClockHud()),
         core.modules.register(SESSION_TIME),
         core.modules.register(new ServerAddressHud()),
         core.modules.register(new MemoryHud()),
         core.modules.register(new BiomeHud()),
         core.modules.register(new PlayerCountHud()),
         core.modules.register(new PackDisplayHud()),
         core.modules.register(new ComboHud()),
         core.modules.register(new TpsHud()),
         core.modules.register(STOPWATCH)
      };
      core.modules.register(MINIMAP);
   }

   public static Playtime playtime() {
      return SESSION_TIME.counted(System.nanoTime());
   }

   public static void tick(Minecraft mc) {
      if (modules != null) {
         for (WorldHud module : modules) {
            module.tick(mc);
         }

         MINIMAP.tick(mc);
      }
   }
}
