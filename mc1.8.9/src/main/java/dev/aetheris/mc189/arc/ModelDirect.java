package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Skins3D;
import java.util.Arrays;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42875126;
import net.minecraft.unmapped.C_82280655;

public final class ModelDirect {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.modelDirectAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.modelDirectCheck");
   public static final boolean COUNT = AB || CHECK;
   private static final int BIPED = 0;
   private static final int PLAYER = 1;
   private static final int STAND = 2;
   private static boolean on = !AB;
   private static boolean pairOff;
   private static int row;
   private static long models;
   private static long generic;
   private static long checked;
   private static long records;
   private static long mismatches;
   private static int logged;
   private static boolean checking;
   private static int nested;
   private static int checkFrom;
   private static int checkKind;
   private static String directAbort;
   private static final ModelDirect.Snapshot SNAP = new ModelDirect.Snapshot();
   private static final double[] MATRIX_BEFORE = new double[13];
   private static final double[] MATRIX_DIRECT = new double[13];
   private static final double[] MATRIX_VANILLA = new double[13];

   private ModelDirect() {
   }

   public static boolean biped(C_82280655 m, C_42232651 e, float a, float b, float c, float d, float f, float scale) {
      return render(0, m, e, a, b, c, d, f, scale);
   }

   public static boolean player(C_06682593 m, C_42232651 e, float a, float b, float c, float d, float f, float scale) {
      return render(1, m, e, a, b, c, d, f, scale);
   }

   public static boolean stand(C_42875126 m, C_42232651 e, float a, float b, float c, float d, float f, float scale) {
      return render(2, m, e, a, b, c, d, f, scale);
   }

   public static void renderReturn() {
      if (checking) {
         if (nested > 0) {
            nested--;
         } else {
            checking = false;
            compare();
         }
      }
   }

   private static boolean render(int kind, C_82280655 m, C_42232651 e, float a, float b, float c, float d, float f, float scale) {
      if (!ModelMixins.open()) {
         return false;
      } else if (CHECK) {
         if (checking) {
            nested++;
            return false;
         } else if (EntityCapture.MAIN.aborted()) {
            return false;
         } else {
            EntityCapture.MAIN.matrixState(MATRIX_BEFORE);
            EntityCapture.MAIN.saveGlint();
            int from = EntityCapture.MAIN.stagedCount();
            m.m_42818616(a, b, c, d, f, scale, e);
            countMode(EntityCapture.MAIN.directBegin(), kind, m);
            body(kind, m, e, scale);
            EntityCapture.MAIN.matrixState(MATRIX_DIRECT);
            directAbort = EntityCapture.MAIN.clearAbort();
            SNAP.count = EntityCapture.MAIN.takeBack(from, SNAP);
            EntityCapture.MAIN.restoreGlint();
            checking = true;
            nested = 0;
            checkFrom = from;
            checkKind = kind;
            return false;
         }
      } else if (on && !pairOff) {
         if (PoseMemo.ON) {
            PoseMemo.pose(m, e, a, b, c, d, f, scale);
         } else {
            m.m_42818616(a, b, c, d, f, scale, e);
         }

         boolean fast = EntityCapture.MAIN.directBegin();
         if (COUNT) {
            countMode(fast, kind, m);
         }

         if (fast && NativeBiped.Native.ON) {
            if (NativeBiped.CHECK) {
               boolean built = NativeBiped.checkBuild(kind, m, e, scale);
               body(kind, m, e, scale);
               if (built) {
                  NativeBiped.checkCompare();
               }

               return true;
            }

            if (NativeBiped.record(kind, m, e, scale)) {
               return true;
            }
         }

         body(kind, m, e, scale);
         return true;
      } else {
         return false;
      }
   }

   private static void countMode(boolean fast, int kind, C_82280655 m) {
      if (fast) {
         models++;
      } else {
         generic++;
      }
   }

   private static void body(int kind, C_82280655 m, C_42232651 e, float scale) {
      if (OverlayDraw.live && !m.f_34563511 && kind != 2 && !Skins3D.solid(m)) {
         pairedBody(kind, m, e, scale);
      } else {
         EntityCapture.MAIN.push();
         if (m.f_34563511) {
            float h = 2.0F;
            EntityCapture.MAIN.scale(1.5F / h, 1.5F / h, 1.5F / h);
            EntityCapture.MAIN.translate(0.0, 16.0F * scale, 0.0);
            EntityCapture.MAIN.directPart(m.f_82157217, scale);
            EntityCapture.MAIN.pop();
            EntityCapture.MAIN.push();
            EntityCapture.MAIN.scale(1.0F / h, 1.0F / h, 1.0F / h);
            EntityCapture.MAIN.translate(0.0, 24.0F * scale, 0.0);
         } else if (e.m_40164672()) {
            EntityCapture.MAIN.translate(0.0, 0.2F, 0.0);
         }

         if (!m.f_34563511) {
            EntityCapture.MAIN.directPart(m.f_82157217, scale);
         }

         EntityCapture.MAIN.directPart(m.f_07735729, scale);
         EntityCapture.MAIN.directPart(m.f_05228680, scale);
         EntityCapture.MAIN.directPart(m.f_24290848, scale);
         EntityCapture.MAIN.directPart(m.f_61082756, scale);
         EntityCapture.MAIN.directPart(m.f_06162269, scale);
         EntityCapture.MAIN.directPart(m.f_30250628, scale);
         EntityCapture.MAIN.pop();
         if (kind != 0) {
            EntityCapture.MAIN.push();
            if (m.f_34563511) {
               float h = 2.0F;
               EntityCapture.MAIN.scale(1.0F / h, 1.0F / h, 1.0F / h);
               EntityCapture.MAIN.translate(0.0, 24.0F * scale, 0.0);
            } else if (e.m_40164672()) {
               EntityCapture.MAIN.translate(0.0, 0.2F, 0.0);
            }

            if (kind == 1) {
               C_06682593 p = (C_06682593)m;
               EntityCapture.MAIN.directPart(p.f_35872832, scale);
               EntityCapture.MAIN.directPart(p.f_41496863, scale);
               EntityCapture.MAIN.directPart(p.f_22594474, scale);
               EntityCapture.MAIN.directPart(p.f_44236273, scale);
               EntityCapture.MAIN.directPart(p.f_08571954, scale);
            } else {
               C_42875126 s = (C_42875126)m;
               EntityCapture.MAIN.directPart(s.f_38815735, scale);
               EntityCapture.MAIN.directPart(s.f_57286129, scale);
               EntityCapture.MAIN.directPart(s.f_62358443, scale);
               EntityCapture.MAIN.directPart(s.f_54682234, scale);
            }

            EntityCapture.MAIN.pop();
         }
      }
   }

   private static void pairedBody(int kind, C_82280655 m, C_42232651 e, float scale) {
      boolean player = kind == 1;
      C_06682593 p = player ? (C_06682593)m : null;
      EntityCapture.MAIN.push();
      if (e.m_40164672()) {
         EntityCapture.MAIN.translate(0.0, 0.2F, 0.0);
      }

      EntityCapture.MAIN.directPair(m.f_82157217, m.f_30250628, scale);
      if (player) {
         EntityCapture.MAIN.directPair(m.f_07735729, p.f_08571954, scale);
         EntityCapture.MAIN.directPair(m.f_05228680, p.f_44236273, scale);
         EntityCapture.MAIN.directPair(m.f_24290848, p.f_22594474, scale);
         EntityCapture.MAIN.directPair(m.f_61082756, p.f_41496863, scale);
         EntityCapture.MAIN.directPair(m.f_06162269, p.f_35872832, scale);
      } else {
         EntityCapture.MAIN.directPart(m.f_07735729, scale);
         EntityCapture.MAIN.directPart(m.f_05228680, scale);
         EntityCapture.MAIN.directPart(m.f_24290848, scale);
         EntityCapture.MAIN.directPart(m.f_61082756, scale);
         EntityCapture.MAIN.directPart(m.f_06162269, scale);
      }

      EntityCapture.MAIN.directOverlay(m.f_30250628, scale);
      EntityCapture.MAIN.pop();
      if (player) {
         EntityCapture.MAIN.push();
         if (e.m_40164672()) {
            EntityCapture.MAIN.translate(0.0, 0.2F, 0.0);
         }

         EntityCapture.MAIN.directOverlay(p.f_35872832, scale);
         EntityCapture.MAIN.directOverlay(p.f_41496863, scale);
         EntityCapture.MAIN.directOverlay(p.f_22594474, scale);
         EntityCapture.MAIN.directOverlay(p.f_44236273, scale);
         EntityCapture.MAIN.directOverlay(p.f_08571954, scale);
         EntityCapture.MAIN.pop();
      }
   }

   static void resetCheck() {
      checking = false;
      nested = 0;
   }

   private static void compare() {
      EntityCapture.MAIN.matrixState(MATRIX_VANILLA);
      int n = EntityCapture.MAIN.stagedCount() - checkFrom;
      String vanillaAbort = EntityCapture.MAIN.aborted() ? "aborted" : null;
      checked++;
      records += n;
      String bad = null;
      if (directAbort != null != (vanillaAbort != null)) {
         bad = "abort: direct " + directAbort + ", vanilla " + vanillaAbort;
      } else if (directAbort == null) {
         if (n != SNAP.count) {
            bad = "records: direct " + SNAP.count + ", vanilla " + n;
         } else {
            for (int i = 0; i < n && bad == null; i++) {
               if (EntityCapture.MAIN.stagedGroup(checkFrom + i) != SNAP.groups[i]) {
                  bad = "group of record " + i;
               } else if (!EntityCapture.MAIN.stagedEquals(checkFrom + i, SNAP.records, i * 16)) {
                  bad = "fields of record " + i;
               }
            }
         }

         for (int ix = 0; ix < 13 && bad == null; ix++) {
            if (Double.doubleToRawLongBits(MATRIX_DIRECT[ix]) != Double.doubleToRawLongBits(MATRIX_VANILLA[ix])
               || Double.doubleToRawLongBits(MATRIX_BEFORE[ix]) != Double.doubleToRawLongBits(MATRIX_VANILLA[ix])) {
               bad = "matrix after the model, value " + ix;
            }
         }
      }

      Arrays.fill(SNAP.groups, 0, SNAP.count, null);
      if (bad != null) {
         mismatches++;
         if (logged < 20) {
            logged++;
            AetherisClient.LOGGER.warn("[modeldirect] check: model kind {} differs: {}", checkKind, bad);
         }
      }
   }

   public static void pair(boolean on) {
      pairOff = !on;
   }

   public static String finishRow() {
      String f = "," + (on ? 1 : 0) + "," + models + "," + generic + "," + checked + "," + records + "," + mismatches;
      models = 0L;
      generic = 0L;
      checked = 0L;
      records = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         on = (150 >>> row & 1) != 0;
      }

      return f;
   }

   static final class Snapshot {
      InstanceGroups.Group[] groups = new InstanceGroups.Group[64];
      int[] records = new int[1024];
      int count;
   }
}
