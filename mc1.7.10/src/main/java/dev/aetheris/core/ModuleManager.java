package dev.aetheris.core;

import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.OverlayLayout;
import dev.aetheris.hud.SharedLook;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
   private final Map<String, Module> modules = new LinkedHashMap<>();
   private final List<Module> moduleList = new ArrayList<>();
   private final List<HudModule> hudModules = new ArrayList<>();
   private int worldChanges;
   private final List<Module> moduleView = Collections.unmodifiableList(this.moduleList);
   private final List<HudModule> hudView = Collections.unmodifiableList(this.hudModules);
   public final ClientSettings client = new ClientSettings();
   public final VideoSettings video = new VideoSettings();
   public final RecordingSettings recording = new RecordingSettings();
   public OverlayLayout overlay = new OverlayLayout();
   public final ServerProfiles serverProfiles = new ServerProfiles();
   public final ProfileKeys profileKeys = new ProfileKeys();
   public final SharedLook look = new SharedLook(this.hudView);

   public <M extends Module> M register(M module) {
      if (this.modules.put(module.getId(), module) != null) {
         throw new IllegalStateException("Duplicate module id " + module.getId());
      } else {
         this.moduleList.add(module);
         if (module instanceof HudModule) {
            this.hudModules.add((HudModule)module);
         }

         return module;
      }
   }

   public void leaveOut(Module module) {
      this.modules.remove(module.getId());
      this.moduleList.remove(module);
      this.hudModules.remove(module);
   }

   public List<Module> getModules() {
      return this.moduleView;
   }

   public List<HudModule> getHudModules() {
      return this.hudView;
   }

   public Module get(String id) {
      return this.modules.get(id);
   }

   public List<Module> inCategory(Category category) {
      List<Module> out = new ArrayList<>();

      for (Module m : this.moduleList) {
         if (m.getCategory() == category) {
            out.add(m);
         }
      }

      return out;
   }

   public int worldChanges() {
      return this.worldChanges;
   }

   public void setChangeListener(Runnable listener) {
      Runnable counted = () -> {
         this.worldChanges++;
         listener.run();
      };
      this.client.setChangeListener(listener);
      this.video.setChangeListener(counted);
      this.recording.setChangeListener(listener);
      this.overlay.setChangeListener(listener);
      this.serverProfiles.setChangeListener(listener);
      this.profileKeys.setChangeListener(listener);

      for (Module m : this.moduleList) {
         m.setChangeListener(m instanceof HudModule ? listener : counted);
      }
   }
}
