package dev.aetheris.mc189.startup;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class ClassNames {
   private ClassNames() {
   }

   public static List<String> in(String resource) throws IOException {
      List<String> out = new ArrayList<>(4096);

      try (InputStream in = ClassNames.class.getResourceAsStream(resource)) {
         if (in == null) {
            return out;
         }

         BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

         String line;
         while ((line = r.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty() && line.charAt(0) != '#') {
               out.add(line);
            }
         }
      }

      return out;
   }
}
