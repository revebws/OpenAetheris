package dev.aetheris.module;

import dev.aetheris.core.Module;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.Setting;
import java.util.ArrayList;
import java.util.List;

public final class KeyUses {
   private KeyUses() {
   }

   public static List<String> of(int code, boolean byDefault, List<Module> modules, List<String> commands, List<String> profiles) {
      List<String> names = new ArrayList<>();
      if (code == 0) {
         return names;
      } else {
         for (Module m : modules) {
            if (m.toggleKey.get() == code) {
               names.add(m.getName() + " on and off");
            }

            for (Setting<?> s : m.getSettings()) {
               if (s instanceof KeySetting k && k != m.toggleKey && k.get() == code && m.isEnabled() && (!byDefault || !k.isDefault())) {
                  names.add(k.getName());
               }
            }
         }

         for (String command : commands) {
            names.add(command.isEmpty() ? "a quick command" : command);
         }

         for (String profile : profiles) {
            names.add("the profile " + profile);
         }

         return names;
      }
   }
}
