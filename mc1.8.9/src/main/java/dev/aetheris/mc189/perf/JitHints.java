package dev.aetheris.mc189.perf;

import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.management.MBeanServer;
import javax.management.ObjectName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class JitHints {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final String[] INLINE = new String[]{
      "+org/spongepowered/asm/mixin/injection/callback/CallbackInfo.cancel",
      "+org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable.setReturnValue",
      "-java/lang/String.format"
   };
   private static final String[] UNITS = new String[]{
      "-dev/aetheris/module/*.update",
      "-dev/aetheris/module/*.draw",
      "-dev/aetheris/mc189/perf/text/LivingLabel.player",
      "-dev/aetheris/mc189/perf/text/LivingLabel.stand"
   };

   private JitHints() {
   }

   public static void start() {
      boolean inline = asked("cbinline");
      boolean units = asked("jitunits");
      if (inline || units) {
         String names = (inline ? "cbinline" : "") + (inline && units ? ", " : "") + (units ? "jitunits" : "");
         String directive = directive(inline, units);
         Thread t = new Thread(() -> add(names, directive), "Aetheris JIT hints");
         t.setDaemon(true);
         t.start();
      }
   }

   private static boolean asked(String opt) {
      return Opt.enabled(opt) && Boolean.getBoolean("aetheris.opt." + opt);
   }

   static String directive(boolean inline, boolean units) {
      List<String> patterns = new ArrayList<>();
      if (inline) {
         patterns.addAll(List.of(INLINE));
      }

      if (units) {
         patterns.addAll(List.of(UNITS));
      }

      return "[{ match: \"*.*\", c2: { inline: [\"" + String.join("\", \"", patterns) + "\"] } }]";
   }

   private static void add(String names, String directive) {
      long t0 = System.nanoTime();
      Path f = null;

      try {
         f = Files.createTempFile("aetheris-jit", ".json");
         Files.write(f, directive.getBytes(StandardCharsets.US_ASCII));
         MBeanServer s = ManagementFactory.getPlatformMBeanServer();
         Object r = s.invoke(
            new ObjectName("com.sun.management:type=DiagnosticCommand"),
            "compilerDirectivesAdd",
            new Object[]{new String[]{f.toString()}},
            new String[]{String[].class.getName()}
         );
         String out = r == null ? "" : r.toString().trim().replace('\n', ' ');
         LOGGER.info("[perf] {}: compiler directive added in {} ms{}", names, (System.nanoTime() - t0) / 1000000L, out.isEmpty() ? "" : " (" + out + ")");
      } catch (Throwable var16) {
         LOGGER.info("[perf] {}: no compiler directive ({})", names, var16.toString());
      } finally {
         if (f != null) {
            try {
               Files.deleteIfExists(f);
            } catch (Exception var15) {
            }
         }
      }
   }
}
