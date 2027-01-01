package dev.aetheris.mc189.diag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class GlCount {
   private static final Map<String, long[]> COUNTS = new HashMap<>();
   private static final String FILE = System.getProperty("aetheris.diag.glcount", "");
   private static long total;

   private GlCount() {
   }

   public static synchronized void hit(String id) {
      COUNTS.computeIfAbsent(id, k -> new long[1])[0]++;
      if (++total % 4000000L == 0L) {
         dump();
      }
   }

   private static synchronized void dump() {
      List<Entry<String, long[]>> list = new ArrayList<>(COUNTS.entrySet());
      list.sort((a, b) -> Long.compare(b.getValue()[0], a.getValue()[0]));
      StringBuilder sb = new StringBuilder("calls ").append(total).append(" unix_ms ").append(System.currentTimeMillis()).append('\n');

      for (Entry<String, long[]> e : list) {
         sb.append(e.getKey()).append(' ').append(e.getValue()[0]).append('\n');
      }

      try {
         Files.write(Path.of(FILE), sb.toString().getBytes(StandardCharsets.UTF_8));
      } catch (IOException var4) {
      }
   }

   static {
      Runtime.getRuntime().addShutdownHook(new Thread(GlCount::dump, "aetheris-glcount"));
   }
}
