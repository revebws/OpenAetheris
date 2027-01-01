package dev.aetheris.core;

import dev.aetheris.module.AnimationsModule;
import dev.aetheris.module.FpsCounterModule;
import dev.aetheris.module.FullbrightModule;
import dev.aetheris.module.HurtCamModule;
import dev.aetheris.module.PingCounterModule;
import dev.aetheris.module.ToggleSprintModule;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

public final class AetherisCore {
   private static AetherisCore instance;
   public final ModuleManager modules = new ModuleManager();
   public final ConfigStore config;
   public final ProfileStore profiles;
   public final FpsCounterModule fpsCounter = this.modules.register(new FpsCounterModule());
   public final ToggleSprintModule toggleSprint = this.modules.register(new ToggleSprintModule());
   public final PingCounterModule pingCounter = this.modules.register(new PingCounterModule());
   public final FullbrightModule fullbright = this.modules.register(new FullbrightModule());
   public final AnimationsModule animations = this.modules.register(new AnimationsModule());
   public final HurtCamModule hurtCam = this.modules.register(new HurtCamModule());

   public AetherisCore(Path configFile) {
      this(configFile, core -> {});
   }

   private AetherisCore(Path configFile, Consumer<AetherisCore> register) {
      register.accept(this);
      this.config = new ConfigStore(configFile, this.modules);
      Path parent = configFile.toAbsolutePath().getParent();
      this.profiles = new ProfileStore(parent == null ? configFile.resolveSibling("profiles") : parent.resolve("profiles"), this.modules);
      boolean usedBefore = false;

      for (String left : new String[]{"", ".bad"}) {
         usedBefore |= Files.exists(configFile.resolveSibling(configFile.getFileName() + left));
      }

      for (String left : new String[]{"setup-before-switch.json", "waypoints.json"}) {
         usedBefore |= Files.exists(configFile.resolveSibling(left));
      }

      this.config.load();
      this.profiles.begin(usedBefore, this.config.ownProfilesWereKnown());
      this.config.setOwnProfilesKnown(this.profiles::ownAreKnown);
      this.modules.setChangeListener(this.config::markDirty);
   }

   public static synchronized AetherisCore init(Path configFile) {
      return init(configFile, core -> {});
   }

   public static synchronized AetherisCore init(Path configFile, Consumer<AetherisCore> register) {
      if (instance == null) {
         instance = new AetherisCore(configFile, register);
      }

      return instance;
   }

   public static AetherisCore get() {
      return instance;
   }
}
