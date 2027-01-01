package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_75568734;
import net.minecraft.unmapped.C_80745364;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;

public final class CaptureFast {
   public static final boolean ON = Opt.capFastRequested() && Runtime.version().feature() >= 22;
   public static Thread clientThread;
   public static long dataWrites = 1L;
   public static boolean flagMemo = !"false".equalsIgnoreCase(System.getProperty("aetheris.capfast.flagMemo"));
   private static C_22168528[] armour = new C_22168528[32];
   private static final int TEX_MIN = 256;
   private static final int TEX_MAX = 8192;
   private static C_22168528[] texKeys = new C_22168528[256];
   private static C_65241354[] texObjs = new C_65241354[256];
   private static int[] texNames = noNames(256);
   private static int texShift = 32 - Integer.numberOfTrailingZeros(256);
   private static int texCount;
   public static final boolean TEX_AB = Boolean.getBoolean("aetheris.diag.texTableAB");
   private static final int OLD_BITS = 6;
   private static final C_22168528[] OLD_KEY = TEX_AB ? new C_22168528[64] : null;
   private static final C_65241354[] OLD_OBJ = TEX_AB ? new C_65241354[64] : null;
   private static boolean oldRows = TEX_AB;
   private static int texRow;
   private static final LongAdder TEX_CALLS = new LongAdder();
   private static final LongAdder TEX_LOOKUPS = new LongAdder();
   public static final boolean NAME_ON = ON && Opt.enabled("texname");
   public static final boolean NAME_AB = Boolean.getBoolean("aetheris.diag.texNameAB");
   public static final boolean NAME_CHECK = Boolean.getBoolean("aetheris.diag.texNameCheck");
   public static final boolean NAME_COUNT = NAME_AB || NAME_CHECK;
   private static boolean names = NAME_ON && !NAME_AB && !TEX_AB;
   private static boolean namesStale;
   private static boolean nameRowOn = !NAME_AB;
   private static boolean namePairOn = true;
   private static int nameRow;
   private static long namesKept;
   private static long namesAsked;
   private static long nameMismatches;
   private static int nameLogs;
   public static int memoSerial = -1;
   public static C_88708284 memoStack;
   public static C_41102159 memoModel;
   private static final int SHAPE_BITS = 6;
   private static final C_98888256[] SHAPE_ITEM = new C_98888256[64];
   private static final int[] SHAPE_META = new int[64];
   private static final C_41102159[] SHAPE_MODEL = new C_41102159[64];
   private static final int TRIG_BITS = 10;
   private static final long[] TRIG_KEY = new long[1024];
   private static final double[] TRIG_COS = new double[1024];
   private static final double[] TRIG_SIN = new double[1024];

   public static boolean reader(Thread t) {
      return t == clientThread || ParallelEntities.isHelper(t);
   }

   private CaptureFast() {
   }

   static void start() {
      if (ON) {
         clientThread = Thread.currentThread();
      }
   }

   private static int suffixIndex(String suffix) {
      if (suffix == null) {
         return 0;
      } else {
         return "overlay".equals(suffix) ? 1 : -1;
      }
   }

   public static C_22168528 armorTexture(C_97645581 item, boolean legs, String suffix) {
      int s = suffixIndex(suffix);
      if (s < 0) {
         return null;
      } else {
         int i = item.m_71370362().ordinal() * 4 + (legs ? 2 : 0) + s;
         C_22168528[] a = armour;
         return i < a.length ? a[i] : null;
      }
   }

   public static void rememberArmorTexture(C_97645581 item, boolean legs, String suffix, C_22168528 r) {
      int s = suffixIndex(suffix);
      if (s >= 0 && r != null) {
         int i = item.m_71370362().ordinal() * 4 + (legs ? 2 : 0) + s;
         if (i >= armour.length) {
            armour = Arrays.copyOf(armour, i + 4);
         }

         armour[i] = r;
      }
   }

   public static C_65241354 texture(C_22168528 location, Map<C_22168528, C_65241354> map) {
      if (TEX_AB) {
         TEX_CALLS.increment();
         if (oldRows) {
            return oldTexture(location, map);
         }
      }

      int i = slot(location);
      if (i >= 0) {
         return texObjs[i];
      } else {
         if (TEX_AB) {
            TEX_LOOKUPS.increment();
         }

         C_65241354 t = map.get(location);
         if (t != null) {
            keepTexture(location, t);
         }

         return t;
      }
   }

   private static int slot(C_22168528 location) {
      C_22168528[] keys = texKeys;
      int mask = keys.length - 1;
      int i = System.identityHashCode(location) * -1640531527 >>> texShift;

      while (true) {
         C_22168528 k = keys[i];
         if (k == location) {
            return i;
         }

         if (k == null) {
            return -1;
         }

         i = i + 1 & mask;
      }
   }

   private static int[] noNames(int size) {
      int[] a = new int[size];
      Arrays.fill(a, -1);
      return a;
   }

   private static void keepTexture(C_22168528 location, C_65241354 t) {
      if (texCount + 1 > texKeys.length >> 1) {
         int size = texKeys.length << 1;
         C_22168528[] oldKeys = texKeys;
         C_65241354[] oldObjs = texObjs;
         texKeys = new C_22168528[size > 8192 ? 256 : size];
         texObjs = new C_65241354[texKeys.length];
         texNames = noNames(texKeys.length);
         texShift = 32 - Integer.numberOfTrailingZeros(texKeys.length);
         texCount = 0;
         if (size <= 8192) {
            for (int i = 0; i < oldKeys.length; i++) {
               if (oldKeys[i] != null) {
                  insertTexture(oldKeys[i], oldObjs[i]);
               }
            }
         }
      }

      insertTexture(location, t);
   }

   private static void insertTexture(C_22168528 location, C_65241354 t) {
      C_22168528[] keys = texKeys;
      int mask = keys.length - 1;
      int i = System.identityHashCode(location) * -1640531527 >>> texShift;

      while (keys[i] != null) {
         i = i + 1 & mask;
      }

      keys[i] = location;
      texObjs[i] = t;
      texCount++;
   }

   private static C_65241354 oldTexture(C_22168528 location, Map<C_22168528, C_65241354> map) {
      int h = System.identityHashCode(location) * -1640531527 >>> 26;
      if (OLD_KEY[h] == location) {
         return OLD_OBJ[h];
      } else {
         TEX_LOOKUPS.increment();
         C_65241354 t = map.get(location);
         if (t != null) {
            OLD_KEY[h] = location;
            OLD_OBJ[h] = t;
         }

         return t;
      }
   }

   public static String finishTexRow() {
      String fields = "," + (oldRows ? 0 : 1) + "," + TEX_CALLS.sumThenReset() + "," + TEX_LOOKUPS.sumThenReset();
      texRow = texRow + 1 & 7;
      oldRows = (150 & 1 << texRow) == 0;
      return fields;
   }

   public static boolean bind(C_82920792 textures, C_22168528 location) {
      EntityCapture c = EntityCapture.recording();
      if (c != null && !c.isHelper() && c.activeTexture == 33984) {
         if (names) {
            int i = slot(location);
            if (i >= 0) {
               bindName(c, i);
               return true;
            }
         }

         C_65241354 t = texture(location, ((CapFastTextures)textures).aetheris$capTextures());
         if (t == null) {
            return false;
         } else {
            c.bindTexture(t.m_94041999());
            return true;
         }
      } else {
         return false;
      }
   }

   private static void bindName(EntityCapture c, int i) {
      if (namesStale) {
         Arrays.fill(texNames, -1);
         namesStale = false;
      }

      int name = texNames[i];
      if (name != -1) {
         if (NAME_COUNT) {
            namesKept++;
            if (NAME_CHECK) {
               checkName(texObjs[i], name);
            }
         }

         c.bindTexture(name);
      } else {
         C_65241354 t = texObjs[i];
         name = t.m_94041999();
         if (settled(t)) {
            texNames[i] = name;
         }

         if (NAME_COUNT) {
            namesAsked++;
         }

         c.bindTexture(name);
      }
   }

   private static boolean settled(C_65241354 t) {
      Class<?> c = t.getClass();
      return c == C_63022874.class
         ? ((TexNameUploaded)t).aetheris$texNameUploaded()
         : c == C_45915694.class || c == C_66554568.class || c == C_75568734.class || c == C_80745364.class || c == C_83717615.class;
   }

   private static void checkName(C_65241354 t, int kept) {
      int name = t.m_94041999();
      if (name != kept) {
         nameMismatches++;
         if (nameLogs < 20) {
            nameLogs++;
            AetherisClient.LOGGER.warn("[texname] check: kept name {} but {} returns {}", kept, t.getClass().getSimpleName(), name);
         }
      }
   }

   public static void forgetNames() {
      namesStale = true;
   }

   public static void namePair(boolean on) {
      namePairOn = on;
      names = NAME_ON && nameRowOn && namePairOn && !TEX_AB;
   }

   public static String finishNameRow() {
      String f = "," + (names ? 1 : 0) + "," + namesKept + "," + namesAsked + "," + nameMismatches;
      namesKept = 0L;
      namesAsked = 0L;
      nameMismatches = 0L;
      if (NAME_AB) {
         nameRow = nameRow + 1 & 7;
         nameRowOn = (150 >>> nameRow & 1) != 0;
         names = NAME_ON && nameRowOn && namePairOn && !TEX_AB;
      }

      return f;
   }

   public static void forgetTextures() {
      texKeys = new C_22168528[256];
      texObjs = new C_65241354[256];
      texNames = noNames(256);
      texShift = 32 - Integer.numberOfTrailingZeros(256);
      texCount = 0;
      if (TEX_AB) {
         Arrays.fill(OLD_KEY, null);
         Arrays.fill(OLD_OBJ, null);
      }
   }

   static void clearMemo() {
      memoStack = null;
      memoModel = null;
   }

   private static int shapeSlot(C_98888256 item, int meta) {
      return (System.identityHashCode(item) + meta * 31) * -1640531527 >>> 26;
   }

   public static C_41102159 itemModel(C_98888256 item, int meta) {
      int h = shapeSlot(item, meta);
      return SHAPE_ITEM[h] == item && SHAPE_META[h] == meta ? SHAPE_MODEL[h] : null;
   }

   public static void rememberItemModel(C_98888256 item, int meta, C_41102159 model) {
      if (model != null) {
         int h = shapeSlot(item, meta);
         SHAPE_ITEM[h] = item;
         SHAPE_META[h] = meta;
         SHAPE_MODEL[h] = model;
      }
   }

   public static void forgetItemModels() {
      Arrays.fill(SHAPE_ITEM, null);
      Arrays.fill(SHAPE_MODEL, null);
   }

   static int trig(float degrees) {
      int bits = Float.floatToRawIntBits(degrees);
      int h = bits * -1640531527 >>> 22;
      long key = bits & 4294967295L | 4294967296L;
      if (TRIG_KEY[h] != key) {
         double a = Math.toRadians(degrees);
         TRIG_COS[h] = Math.cos(a);
         TRIG_SIN[h] = Math.sin(a);
         TRIG_KEY[h] = key;
      }

      return h;
   }

   static double cos(int slot) {
      return TRIG_COS[slot];
   }

   static double sin(int slot) {
      return TRIG_SIN[slot];
   }
}
