package dev.aetheris.core;

import java.net.MalformedURLException;
import java.net.URL;

public final class ServerPackAddress {
   private static final String LEVEL = "level://";

   private ServerPackAddress() {
   }

   public static boolean allowed(String address, String ownWorld) {
      if (address.startsWith("level://")) {
         return ownWorld != null && address.equals("level://" + ownWorld + "/resources.zip");
      } else {
         try {
            String protocol = new URL(address).getProtocol();
            return protocol.equalsIgnoreCase("http") || protocol.equalsIgnoreCase("https");
         } catch (MalformedURLException var3) {
            return false;
         }
      }
   }
}
