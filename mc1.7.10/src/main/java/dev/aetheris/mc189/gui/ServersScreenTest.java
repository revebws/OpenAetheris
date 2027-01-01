package dev.aetheris.mc189.gui;

public final class ServersScreenTest {
   private ServersScreenTest() {
   }

   public static boolean badPortRefused() {
      return ServersScreen.checkAddress("example.net:99999") != null
         && ServersScreen.checkAddress("example.net:x") != null
         && ServersScreen.checkAddress("a b") != null
         && ServersScreen.checkAddress("example.net:25565") == null
         && ServersScreen.checkAddress("example.net") == null;
   }
}
