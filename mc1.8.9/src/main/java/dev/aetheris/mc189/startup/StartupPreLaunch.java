package dev.aetheris.mc189.startup;

import dev.aetheris.mc189.perf.JitHints;
import dev.aetheris.mc189.perf.RuntimePriority;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class StartupPreLaunch implements PreLaunchEntrypoint {
   @Override
   public void onPreLaunch() {
      StartupTimeline.mark("loader");
      RuntimePriority.start();
      JitHints.start();
      ClassPreloader.start();
   }
}
