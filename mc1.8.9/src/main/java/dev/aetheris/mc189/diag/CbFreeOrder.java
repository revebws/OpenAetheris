package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.perf.CallbackFree;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_37925375;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class CbFreeOrder {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final int DEPTH_MASK = 0;
   public static final int RESCALE = 1;
   private static final String[] NAME = new String[]{"depthMask", "disableRescaleNormal"};
   private static final boolean[] DONE = new boolean[2];
   private static boolean running;
   private static boolean tracing;
   private static boolean cancelFirst;
   private static int which;
   private static final StringBuilder TRACE = new StringBuilder();

   private CbFreeOrder() {
   }

   public static boolean before(int method, boolean value) {
      if (tracing) {
         TRACE.append(TRACE.length() == 0 ? "" : ", ").append("B");
         if (which == 0) {
            TRACE.append(EntityCapture.MAIN.depthMask ? " (ours already ran)" : "");
         }

         return cancelFirst;
      } else {
         if (!running && !DONE[method] && value) {
            DONE[method] = true;
            running = true;

            try {
               run(method);
            } catch (RuntimeException var6) {
               LOGGER.error("[perf] cbfree order test: {} failed", NAME[method], var6);
            } finally {
               running = false;
            }
         }

         return false;
      }
   }

   public static void after() {
      if (tracing) {
         if (which == 0) {
            TRACE.append(EntityCapture.MAIN.depthMask ? ", ours" : ", (ours did not run)");
         }

         TRACE.append(", A");
      }
   }

   private static void run(int method) {
      boolean ab = CallbackFree.AB;
      boolean abOld = CallbackFree.abOld;
      List<String> forms = new ArrayList<>();
      if (ab) {
         forms.add("mixin");
         forms.add("cbfree");
      } else {
         forms.add(CallbackFree.ON ? "cbfree (no A/B)" : "mixin");
      }

      List<List<String>> results = new ArrayList<>();
      boolean savedOff = EntityCapture.glOff;
      boolean savedMask = EntityCapture.MAIN.depthMask;
      which = method;

      try {
         for (String form : forms) {
            if (ab) {
               CallbackFree.abOld = "mixin".equals(form);
            }

            List<String> r = new ArrayList<>();

            for (int k = 0; k < 4; k++) {
               boolean off = (k & 1) != 0;
               cancelFirst = (k & 2) != 0;
               TRACE.setLength(0);
               EntityCapture.MAIN.depthMask = false;
               EntityCapture.glOff = off;
               tracing = true;

               try {
                  if (method == 0) {
                     C_37925375.m_94091499(true);
                  } else {
                     C_37925375.m_73776498();
                  }
               } finally {
                  tracing = false;
                  EntityCapture.glOff = savedOff;
               }

               if (method == 0 && TRACE.indexOf("ours") < 0 && EntityCapture.MAIN.depthMask) {
                  TRACE.append(", ours");
               }

               String line = "glOff " + off + ", B cancels " + cancelFirst + ": " + TRACE;
               r.add(line);
               LOGGER.info("[perf] cbfree order test: {} {}: {}", NAME[method], form, line);
            }

            results.add(r);
         }
      } finally {
         cancelFirst = false;
         EntityCapture.MAIN.depthMask = savedMask;
         CallbackFree.abOld = abOld;
      }

      if (results.size() == 2) {
         LOGGER.info(
            "[perf] cbfree order test: {}: Mixin's callbacks and cbfree's {}", NAME[method], results.get(0).equals(results.get(1)) ? "ran the same" : "DIFFER"
         );
      }
   }
}
