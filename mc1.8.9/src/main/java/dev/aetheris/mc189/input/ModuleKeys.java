package dev.aetheris.mc189.input;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Module;
import dev.aetheris.core.SettingsGroup;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.QuickCommands;
import dev.aetheris.mc189.features.ServerSwitch;
import dev.aetheris.mc189.features.Waypoints;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.worldhud.WorldModules;
import dev.aetheris.ui.KeyBindsSearch;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_38554624;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class ModuleKeys {
   public static final String PROFILE_KEY = "profileKey";
   private static final int[] PRESSED = new int[16];
   private static int count;

   private ModuleKeys() {
   }

   public static void pressed(int code) {
      if (code <= 0 || !Keyboard.isRepeatEvent()) {
         if (code != 0 && Minecraft.m_20213497().f_70816363 == null) {
            Recorder.keyPressed(code);
         }

         if (code != 0 && count < PRESSED.length && Minecraft.m_20213497().f_70816363 == null) {
            PRESSED[count++] = code;
         }
      }
   }

   public static void onTickEnd(AetherisCore core) {
      int n = count;
      count = 0;

      for (int i = 0; i < n; i++) {
         int code = PRESSED[i];

         for (Module m : core.modules.getModules()) {
            if (m.toggleKey.get() == code) {
               m.toggle();
            }
         }

         Minecraft mc = Minecraft.m_20213497();
         Waypoints waypoints = Features.WAYPOINTS;
         if (waypoints.isEnabled() && waypoints.addKey.get() == code) {
            waypoints.addHere(mc, null);
         }

         Features.QUICK_COMMANDS.pressed(mc, code);
         Features.CHAT.pressed(code);
         WorldModules.STOPWATCH.pressed(code);
         ServerSwitch.pressed(mc, core, code);
      }
   }

   public static String conflicts(KeySetting key) {
      int code = key.get();
      AetherisCore core = AetherisCore.get();
      Minecraft mc = Minecraft.m_20213497();
      if (code != 0 && core != null && mc.f_58088711 != null) {
         List<String> names = new ArrayList<>();
         boolean menuKey = key == core.modules.client.openGuiKey;

         for (C_23708450 b : mc.f_58088711.f_41636781) {
            if (b.m_31350030() == code && (!menuKey || b != MenuKey.get())) {
               names.add(C_38554624.m_54126296(b.m_82538581()));
            }
         }

         for (Module m : core.modules.getModules()) {
            if (m.toggleKey != key && m.toggleKey.get() == code) {
               names.add(m.getName());
            }

            addKeys(m, key, code, names);
         }

         addKeys(core.modules.recording, key, code, names);

         for (QuickCommands.Command c : Features.QUICK_COMMANDS.commands()) {
            if (c.key != key && c.key.get() == code) {
               names.add(c.text.get().isEmpty() ? "a quick command" : c.text.get());
            }
         }

         if (!key.getId().equals("profileKey")) {
            for (String profile : core.modules.profileKeys.with(code)) {
               names.add("the profile " + profile);
            }
         }

         return names.isEmpty() ? null : KeyBindsSearch.others(names);
      } else {
         return null;
      }
   }

   private static void addKeys(SettingsGroup group, KeySetting key, int code, List<String> names) {
      for (Setting<?> s : group.getSettings()) {
         if (s instanceof KeySetting other && other != key && other.get() == code) {
            names.add(other.getName());
         }
      }
   }

   public static boolean down(int code) {
      if (code > 0) {
         return code < 256 && Keyboard.isKeyDown(code);
      } else {
         int button = code + 100;
         return code < 0 && button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
      }
   }
}
