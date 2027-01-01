package dev.aetheris.core;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.function.Consumer;

public final class SessionArgs {
   public static final String ON_STDIN = "aetheris-stdin";
   static final String NONE = "0";
   private static final int MAX_LENGTH = 16384;

   private SessionArgs() {
   }

   public static String[] resolve(String[] args, InputStream stdin, long timeoutMs, Consumer<String> warn) {
      int at = indexOfPlaceholder(args);
      if (at < 0) {
         return args;
      } else {
         String token = readLine(stdin, timeoutMs);
         if (token == null) {
            warn.accept(
               "The launcher did not hand over a session. Singleplayer works; servers that check accounts will refuse this player until you switch the account or start the game from the launcher."
            );
            token = "0";
         }

         String[] out = (String[])args.clone();
         out[at] = token;
         return out;
      }
   }

   private static int indexOfPlaceholder(String[] args) {
      for (int i = 1; i < args.length; i++) {
         if ("aetheris-stdin".equals(args[i]) && "--accessToken".equals(args[i - 1])) {
            return i;
         }
      }

      return -1;
   }

   static String readLine(InputStream in, long timeoutMs) {
      byte[] buffer = new byte[16384];
      int length = 0;

      try {
         long until = System.nanoTime() + timeoutMs * 1000000L;

         while (length < buffer.length) {
            int ready = in.available();
            if (ready <= 0) {
               if (System.nanoTime() >= until) {
                  return null;
               }

               Thread.sleep(5L);
            } else {
               int n = in.read(buffer, length, Math.min(ready, buffer.length - length));
               if (n < 0) {
                  return null;
               }

               for (int end = length + n; length < end; length++) {
                  if (buffer[length] == 10) {
                     return token(buffer, length);
                  }
               }
            }
         }

         return null;
      } catch (IOException var15) {
         return null;
      } catch (InterruptedException var16) {
         Thread.currentThread().interrupt();
         return null;
      } finally {
         Arrays.fill(buffer, (byte)0);
      }
   }

   private static String token(byte[] line, int length) {
      if (length > 0 && line[length - 1] == 13) {
         length--;
      }

      for (int i = 0; i < length; i++) {
         if (line[i] <= 32 || line[i] > 126) {
            return null;
         }
      }

      return length == 0 ? null : new String(line, 0, length, StandardCharsets.US_ASCII);
   }
}
