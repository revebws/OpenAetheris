package dev.aetheris.core;

import java.util.Locale;

public final class ServerAddress {
   private static final String DEFAULT_PORT = "25565";

   private ServerAddress() {
   }

   public static String host(String typed) {
      return split(typed)[0];
   }

   public static String key(String typed) {
      String[] a = split(typed);
      return !a[0].isEmpty() && !a[1].isEmpty() && !a[1].equals("25565") ? (a[0].indexOf(58) >= 0 ? "[" + a[0] + "]" : a[0]) + ":" + a[1] : a[0];
   }

   public static boolean listed(String list, String typed) {
      String key = key(typed);
      String host = host(typed);
      if (host.isEmpty()) {
         return false;
      } else {
         for (String one : list.split("[,;\\s]+")) {
            if (!one.isEmpty() && (key(one).equals(key) || split(one)[1].isEmpty() && host(one).equals(host))) {
               return true;
            }
         }

         return false;
      }
   }

   private static String[] split(String typed) {
      String host = typed == null ? "" : typed.trim().toLowerCase(Locale.ROOT);
      String port = "";
      int colon = host.lastIndexOf(58);
      if (host.startsWith("[")) {
         int end = host.indexOf(93);
         if (end > 0) {
            port = colon == end + 1 ? host.substring(colon + 1) : "";
            host = host.substring(1, end);
         }
      } else if (colon >= 0 && host.indexOf(58) == colon) {
         port = host.substring(colon + 1);
         host = host.substring(0, colon);
      }

      return new String[]{host.endsWith(".") ? host.substring(0, host.length() - 1) : host, port};
   }
}
