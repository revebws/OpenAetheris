package dev.aetheris.core;

public final class SessionLog {
   private static final String SESSION_LINE = "(Session ID is ";

   private SessionLog() {
   }

   public static String withoutToken(String message) {
      return message != null && message.startsWith("(Session ID is ") ? "(Session ID is hidden)" : message;
   }
}
