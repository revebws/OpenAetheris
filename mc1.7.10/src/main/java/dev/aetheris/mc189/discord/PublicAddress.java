package dev.aetheris.mc189.discord;

import java.net.IDN;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PublicAddress {
   private static final String[] LOCAL = new String[]{
      "localhost", "local", "lan", "home", "internal", "intranet", "localdomain", "corp", "private", "test", "example", "invalid", "arpa", "onion"
   };
   private static final String[] PERSONAL = new String[]{
      "duckdns.org",
      "ddns.net",
      "no-ip.org",
      "no-ip.com",
      "no-ip.biz",
      "no-ip.info",
      "noip.me",
      "noip.com",
      "hopto.org",
      "zapto.org",
      "sytes.net",
      "myftp.org",
      "myftp.biz",
      "myvnc.com",
      "redirectme.net",
      "servegame.com",
      "servebeer.com",
      "serveminecraft.net",
      "servehttp.com",
      "gotdns.ch",
      "bounceme.net",
      "webhop.me",
      "3utilities.com",
      "dyndns.org",
      "dyndns.tv",
      "dyn-ip.net",
      "homeip.net",
      "dynu.net",
      "dynu.com",
      "freeddns.org",
      "mywire.org",
      "giize.com",
      "gleeze.com",
      "kozow.com",
      "loseyourip.com",
      "ooguy.com",
      "theworkpc.com",
      "accesscam.org",
      "camdvr.org",
      "casacam.net",
      "ddnsfree.com",
      "ddnsgeek.com",
      "mooo.com",
      "afraid.org",
      "chickenkiller.com",
      "crabdance.com",
      "ignorelist.com",
      "jumpingcrab.com",
      "strangled.net",
      "twilightparadox.com",
      "ydns.eu",
      "dedyn.io",
      "dynv6.net",
      "changeip.com",
      "ddns.me",
      "synology.me",
      "myqnapcloud.com",
      "myds.me",
      "diskstation.me",
      "asuscomm.com",
      "tplinkdns.com",
      "mynetgear.com",
      "myfritz.net",
      "mydns.jp",
      "softether.net",
      "nip.io",
      "sslip.io",
      "xip.io",
      "ply.gg",
      "playit.gg",
      "ngrok.io",
      "ngrok.app",
      "ngrok-free.app",
      "ngrok.dev",
      "ts.net",
      "e4mc.link",
      "trycloudflare.com",
      "localto.net",
      "loca.lt",
      "pinggy.link",
      "pinggy.online",
      "bore.pub",
      "serveo.net"
   };
   private static final Pattern NUMBERS = Pattern.compile("(?<![0-9])([0-9]{1,3})[.-]([0-9]{1,3})[.-]([0-9]{1,3})[.-]([0-9]{1,3})(?![0-9])");
   private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{M}\\p{N}_-]+(\\.[\\p{L}\\p{M}\\p{N}_-]+)+");

   private PublicAddress() {
   }

   static String of(String typed, InetAddress connected) {
      if (typed != null && (connected == null || !isPrivate(connected))) {
         String a = typed.trim().toLowerCase(Locale.ROOT);
         String host = a;
         String port = "";
         int colon = a.indexOf(58);
         if (colon >= 0) {
            host = a.substring(0, colon);
            port = a.substring(colon + 1);
            if (!port.matches("[0-9]{1,5}")) {
               return null;
            }
         }

         while (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
         }

         if (host.length() <= 100 && NAME.matcher(host).matches() && isPublicName(ascii(host))) {
            return !port.isEmpty() && !port.equals("25565") ? host + ":" + port : host;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static String ascii(String host) {
      try {
         return IDN.toASCII(host, 1).toLowerCase(Locale.ROOT);
      } catch (IllegalArgumentException var2) {
         return host;
      }
   }

   private static boolean isPublicName(String host) {
      String last = host.substring(host.lastIndexOf(46) + 1);
      if (last.matches("[0-9]+|0x[0-9a-f]*")) {
         return false;
      } else {
         for (String s : LOCAL) {
            if (last.equals(s)) {
               return false;
            }
         }

         for (String sx : PERSONAL) {
            if (host.equals(sx) || host.endsWith("." + sx)) {
               return false;
            }
         }

         Matcher m = NUMBERS.matcher(host);

         for (int from = 0; m.find(from); from = m.start() + 1) {
            boolean ip = true;

            for (int i = 1; i <= 4; i++) {
               ip &= Integer.parseInt(m.group(i)) <= 255;
            }

            if (ip) {
               return false;
            }
         }

         return true;
      }
   }

   public static boolean isPrivate(InetAddress ip) {
      byte[] b = ip.getAddress();
      return ip.isLoopbackAddress()
         || ip.isAnyLocalAddress()
         || ip.isLinkLocalAddress()
         || ip.isSiteLocalAddress()
         || ip instanceof Inet6Address && (b[0] & 254) == 252
         || b.length == 4 && (b[0] & 255) == 100 && (b[1] & 192) == 64;
   }
}
