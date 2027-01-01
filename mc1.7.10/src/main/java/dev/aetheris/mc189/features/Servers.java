package dev.aetheris.mc189.features;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ServerAddress;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.replay.Recording;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_91543234;

public final class Servers {
   public static boolean testHypixel;

   private Servers() {
   }

   public static boolean isHypixel(String host) {
      return host.equals("hypixel.net") || host.endsWith(".hypixel.net");
   }

   public static String key(String typed) {
      return isHypixel(ServerAddress.host(typed)) ? "hypixel.net" : ServerAddress.key(typed);
   }

   public static String address(String host, int port) {
      return (host.indexOf(58) >= 0 ? "[" + host + "]" : host) + (port == 25565 ? "" : ":" + port);
   }

   public static String title(String name, String address, boolean hide) {
      return !hide && !name.equals(address) ? name + "  ·  " + address : name(name, address, hide);
   }

   public static String name(String name, String address, boolean hide) {
      return hide && tells(name, address) ? "Multiplayer" : name;
   }

   public static boolean tells(String name, String address) {
      String host = ServerAddress.host(address);
      return !host.isEmpty() && name.toLowerCase(Locale.ROOT).contains(host);
   }

   static boolean leadsToHypixel(String typed) {
      AetherisCore core = AetherisCore.get();
      return isHypixel(ServerAddress.host(typed)) || core != null && ServerAddress.listed(core.modules.client.hypixelAddresses.get(), typed);
   }

   public static boolean onHypixel(Minecraft mc) {
      if (testHypixel) {
         return true;
      } else {
         Recording rec = Replay.recording();
         if (rec != null) {
            return leadsToHypixel(rec.address);
         } else {
            C_91543234 server = mc.m_73689431();
            return server != null && (leadsToHypixel(server.f_01631523) || mc.f_28396371 != null && namesHypixel(mc.f_28396371.m_72721885()));
         }
      }
   }

   static boolean namesHypixel(String brand) {
      return brand != null && brand.toLowerCase(Locale.ROOT).contains("hypixel");
   }
}
