package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcBiped;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42875126;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_94760802;

public final class NativeBiped {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.nativeBipedAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.nativeBipedCheck");
   public static final boolean COUNT = AB || CHECK;
   static final int[] BLOCK = new int[136];
   static final double[] DOUBLES = new double[120];
   static final int[] OUT = new int[192];
   private static final C_94760802[] PARTS = new C_94760802[12];
   private static boolean on = !AB;
   private static boolean pairOff;
   private static int row;
   private static long models;
   private static long fallbacks;
   private static long records;
   private static long checked;
   private static long countMismatches;
   private static long fieldMismatches;
   private static long checkedTotal;
   private static final long[] FIELD = new long[16];
   private static int logged;
   private static int checkFrom;
   private static int checkCount;
   private static int checkKind;
   private static final int[] REC = new int[16];

   private NativeBiped() {
   }

   static boolean record(int kind, C_82280655 m, C_42232651 e, float scale) {
      if (on && !pairOff) {
         int n = gather(kind, m, e, scale);
         int count = n < 0 ? -1 : NativeBiped.Native.API.build();
         if (count < 0) {
            if (COUNT) {
               fallbacks++;
            }

            return false;
         } else {
            int[] b = BLOCK;
            C_94760802[] parts = PARTS;
            int i = 0;

            for (int j = 0; i < n; i++) {
               int model = b[16 + i * 10];
               if (model > 0) {
                  EntityCapture.MAIN.directPlace(parts[i], model, OUT, j * 16);
                  j++;
               }
            }

            if (COUNT) {
               models++;
               records += count;
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static int gather(int kind, C_82280655 m, C_42232651 e, float scale) {
      if (!EntityCapture.MAIN.directReady()) {
         return -1;
      } else {
         C_94760802[] parts = PARTS;
         parts[0] = m.f_82157217;
         parts[1] = m.f_07735729;
         parts[2] = m.f_05228680;
         parts[3] = m.f_24290848;
         parts[4] = m.f_61082756;
         parts[5] = m.f_06162269;
         parts[6] = m.f_30250628;
         int n = 7;
         if (kind == 1) {
            C_06682593 p = (C_06682593)m;
            parts[7] = p.f_35872832;
            parts[8] = p.f_41496863;
            parts[9] = p.f_22594474;
            parts[10] = p.f_44236273;
            parts[11] = p.f_08571954;
            n = 12;
         } else if (kind == 2) {
            C_42875126 s = (C_42875126)m;
            parts[7] = s.f_38815735;
            parts[8] = s.f_57286129;
            parts[9] = s.f_62358443;
            parts[10] = s.f_54682234;
            n = 11;
         }

         int[] b = BLOCK;

         for (int i = 0; i < n; i++) {
            C_94760802 r = parts[i];
            int o = 16 + i * 10;
            if (r == null) {
               return -1;
            }

            if (!r.f_98170859 && r.f_44206281) {
               List<C_94760802> children = r.f_81293605;
               if (children != null && !children.isEmpty()) {
                  return -1;
               }

               int model = ModelBake.part(r, scale);
               if (model < 0) {
                  return -1;
               }

               float az = r.f_52640217;
               float ay = r.f_79014262;
               float ax = r.f_15806199;
               if (model != 0 && (ax != 0.0F || ay != 0.0F || az != 0.0F)) {
                  EntityCapture.MAIN.partRotationInto(r, az, ay, ax, DOUBLES, 12 + i * 9);
               }

               b[o] = model;
               b[o + 1] = Float.floatToRawIntBits(az);
               b[o + 2] = Float.floatToRawIntBits(ay);
               b[o + 3] = Float.floatToRawIntBits(ax);
               b[o + 4] = Float.floatToRawIntBits(r.f_79022849);
               b[o + 5] = Float.floatToRawIntBits(r.f_84162593);
               b[o + 6] = Float.floatToRawIntBits(r.f_99846060);
               b[o + 7] = Float.floatToRawIntBits(r.f_45650245);
               b[o + 8] = Float.floatToRawIntBits(r.f_31509258);
               b[o + 9] = Float.floatToRawIntBits(r.f_92520601);
            } else {
               b[o] = -1;
            }
         }

         b[0] = kind;
         b[1] = m.f_34563511 ? 1 : (e.m_40164672() ? 2 : 0);
         b[2] = Float.floatToRawIntBits(scale);
         EntityCapture.MAIN.directTail(b, 4);
         EntityCapture.MAIN.matrixInto(DOUBLES);
         return n;
      }
   }

   static boolean checkBuild(int kind, C_82280655 m, C_42232651 e, float scale) {
      int n = gather(kind, m, e, scale);
      int count = n < 0 ? -1 : NativeBiped.Native.API.build();
      if (count < 0) {
         fallbacks++;
         return false;
      } else {
         checkFrom = EntityCapture.MAIN.stagedCount();
         checkCount = count;
         checkKind = kind;
         return true;
      }
   }

   static void checkCompare() {
      if (!EntityCapture.MAIN.aborted()) {
         checked++;
         int n = EntityCapture.MAIN.stagedCount() - checkFrom;
         String bad = null;
         if (n != checkCount) {
            countMismatches++;
            bad = "records: native " + checkCount + ", Java " + n;
         } else {
            records += n;

            for (int i = 0; i < n; i++) {
               EntityCapture.MAIN.stagedRecord(checkFrom + i, REC, 0);

               for (int k = 0; k < 16; k++) {
                  if (REC[k] != OUT[i * 16 + k]) {
                     FIELD[k]++;
                     fieldMismatches++;
                     if (bad == null) {
                        bad = "record " + i + " word " + k + ": native " + Integer.toHexString(OUT[i * 16 + k]) + ", Java " + Integer.toHexString(REC[k]);
                     }
                  }
               }
            }
         }

         if (bad != null && logged < 20) {
            logged++;
            AetherisClient.LOGGER.warn("[nativebiped] check: model kind {} differs: {}", checkKind, bad);
         }

         if (++checkedTotal % 500000L == 0L) {
            StringBuilder words = new StringBuilder();

            for (int kx = 0; kx < FIELD.length; kx++) {
               words.append(kx == 0 ? "" : " ").append(FIELD[kx]);
            }

            AetherisClient.LOGGER.info("[nativebiped] check: {} models, differing words by index: {}", checkedTotal, words);
         }
      }
   }

   public static void pair(boolean on) {
      pairOff = !on;
   }

   public static String finishRow() {
      String f = "," + (on ? 1 : 0) + "," + models + "," + fallbacks + "," + records + "," + checked + "," + countMismatches + "," + fieldMismatches;
      models = 0L;
      fallbacks = 0L;
      records = 0L;
      checked = 0L;
      countMismatches = 0L;
      fieldMismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         on = (150 >>> row & 1) != 0;
      }

      return f;
   }

   static final class Native {
      static final ArcBiped API = open();
      static final boolean ON = API != null;

      private Native() {
      }

      private static boolean requested() {
         return Boolean.getBoolean("aetheris.opt.nativebiped")
            || NativeBiped.AB
            || NativeBiped.CHECK
            || "nativebiped".equals(System.getProperty("aetheris.abshot.opt"));
      }

      private static ArcBiped open() {
         if (CaptureFast.ON && Opt.enabled("nativebiped") && requested() && Opt.isApplied("modeldirect")) {
            String dll = System.getProperty("aetheris.arc.dll");

            String failure;
            try {
               Class<?> f = Class.forName("dev.aetheris.arc.ArcBipedFactory", true, NativeBiped.class.getClassLoader());
               ArcBiped a = (ArcBiped)f.getMethod("open", Path.class).invoke(null, dll != null && !dll.isEmpty() ? Path.of(dll) : null);
               if (a.version() == 1) {
                  a.bind(NativeBiped.BLOCK, NativeBiped.DOUBLES, NativeBiped.OUT);
                  Opt.markUsed("nativebiped");
                  AetherisClient.LOGGER.info("[nativebiped] on");
                  return a;
               }

               failure = "native version " + a.version() + ", expected 1";
            } catch (Throwable var4) {
               Throwable cause = var4 instanceof InvocationTargetException && var4.getCause() != null ? var4.getCause() : var4;
               failure = "unavailable: " + cause;
            }

            AetherisClient.LOGGER.warn("[nativebiped] off: {}", failure);
            return null;
         } else {
            return null;
         }
      }
   }
}
