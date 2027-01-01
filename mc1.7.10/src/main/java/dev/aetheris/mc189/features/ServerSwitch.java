package dev.aetheris.mc189.features;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.EarlierSetups;
import dev.aetheris.core.ProfileStore;
import dev.aetheris.core.ProfileTexts;
import dev.aetheris.core.ServerProfiles;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.replay.Replay;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_50927867;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_91543234;

public final class ServerSwitch {
   private WeakReference<C_88014908> connection = new WeakReference<>(null);
   private boolean damageSaid;
   public static String testAddress;

   public void tick(Minecraft mc) {
      if (mc.f_28396371 != null && mc.f_28396371.f_64157656 != this.connection.get()) {
         this.connection = new WeakReference<>(mc.f_28396371.f_64157656);
         if (!Replay.active()) {
            this.joined(mc);
         }
      }
   }

   public boolean seen(Minecraft mc) {
      return mc.f_28396371 != null && mc.f_28396371.f_64157656 == this.connection.get();
   }

   public void forget() {
      this.connection = new WeakReference<>(null);
   }

   public static String currentKey(Minecraft mc) {
      C_91543234 server = mc.f_26407825 != null && !mc.m_10057689() ? mc.m_73689431() : null;
      return Servers.key(testAddress != null ? testAddress : (server == null ? null : server.f_01631523));
   }

   private void joined(Minecraft mc) {
      AetherisCore core = AetherisClient.core();
      String damage = core.config.damage();
      if (damage != null && !this.damageSaid) {
         this.damageSaid = true;
         say(mc, damage);
      }

      ServerProfiles ties = core.modules.serverProfiles;
      if (!ties.all().isEmpty()) {
         String profile = ties.forServer(currentKey(mc));
         if (profile != null) {
            ProfileStore.Change change;
            try {
               change = core.profiles.switchTo(profile);
            } catch (Exception var8) {
               AetherisClient.LOGGER.warn("Could not load the profile for this server", var8);
               say(mc, "Profile \"" + profile + "\" could not be loaded.");
               return;
            }

            String said = said(profile, change, core.profiles.exists(profile));
            if (said != null) {
               say(mc, said);
            }
         }
      }
   }

   static String said(String profile, ProfileStore.Change change, boolean there) {
      profile = profile.replace("§", "");
      if (change.what() == ProfileStore.Switch.SAME) {
         return null;
      } else if (change.what() == ProfileStore.Switch.MISSING) {
         return "Profile \"" + profile + (there ? "\" is not a readable profile." : "\" is not in the profiles folder.");
      } else {
         StringBuilder b = new StringBuilder("Profile \"")
            .append(profile)
            .append(
               change.sent().isEmpty() ? "\" loaded." : "\" loaded without the messages it would send in your name. To use them, load it in the Profiles tab."
            );
         if (change.kept()) {
            b.append(" The setup you had is kept in the Profiles tab.");
         }

         for (EarlierSetups.Entry e : change.gone()) {
            b.append(" No longer kept there: ")
               .append(e.title().replace('“', '"').replace('”', '"'))
               .append(", replaced ")
               .append(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(e.when)))
               .append('.');
         }

         return b.toString();
      }
   }

   public static void pressed(Minecraft mc, AetherisCore core, int key) {
      String profile = core.modules.profileKeys.pressed(key);
      if (profile != null) {
         String said;
         try {
            said = ProfileTexts.key(profile, core.profiles.choose(profile, false));
         } catch (Exception var6) {
            AetherisClient.LOGGER.warn("Could not load the profile of a key", var6);
            said = ProfileTexts.key(profile, null);
         }

         mc.f_28235293.m_62518566(said, false);
      }
   }

   private static void say(Minecraft mc, String text) {
      mc.f_28235293.m_20387035().m_01836522(new C_69136080(text).m_37197707(new C_50927867().m_28212849(C_49122968.f_63112394)));
   }
}
