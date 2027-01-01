package dev.aetheris.mc189.perf.armor;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.MixinTargets;
import java.util.Set;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class LeatherMemo {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.leatherMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.leatherMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.ArmorGlintDetailsMixin",
      "dev.aetheris.mc189.mixin.CustomArmorGlintMixin",
      "dev.aetheris.mc189.perf.mixin.arcentity.LayerArmorBaseArcEntityMixin",
      "dev.aetheris.mc189.perf.mixin.capfast.LayerArmorBaseCapFastMixin",
      "dev.aetheris.mc189.perf.mixin.entlimits.LayerArmorBaseMixin",
      "dev.aetheris.mc189.perf.mixin.headprofile.NBTTagCompoundHeadProfileMixin",
      "dev.aetheris.mc189.perf.mixin.leathermemo.LayerArmorBaseLeatherMemoMixin",
      "dev.aetheris.mc189.perf.mixin.tickscene.LayerArmorBaseSceneAccessor",
      "dev.aetheris.mc189.perf.mixin.leathermemo.NBTTagCompoundLeatherMemoMixin"
   );
   private static final int BUCKETS = 512;
   private static final LeatherMemo.Entry[] TABLE = new LeatherMemo.Entry[1024];
   private static boolean on;
   private static boolean pairOff;
   private static int gate;
   private static int row;
   private static long hits;
   private static long misses;
   private static long mismatches;
   private static int logs;

   private LeatherMemo() {
   }

   public static int color(C_97645581 armor, C_88708284 stack) {
      C_74087615 tag = stack.m_26390291();
      if (on && !pairOff && tag != null && armor.getClass() == C_97645581.class && open()) {
         int h = (System.identityHashCode(stack) & 511) << 1;
         LeatherMemo.Entry[] t = TABLE;
         LeatherMemo.Entry e = t[h];
         if (e.stack != stack) {
            LeatherMemo.Entry other = t[h + 1];
            t[h] = other;
            t[h + 1] = e;
            e = other;
         }

         if (e.stack == stack
            && e.item == armor
            && e.tag == tag
            && e.tagVersion == ((LeatherMemo.Versioned)tag).aetheris$version()
            && e.displayVersion == ((LeatherMemo.Versioned)e.display).aetheris$version()) {
            if (COUNT) {
               hits++;
               if (CHECK) {
                  check(armor, stack, e.colour);
               }
            }

            return e.colour;
         } else {
            if (COUNT) {
               misses++;
            }

            int c = armor.m_48883782(stack);
            C_74087615 d = tag.m_81819352("display");
            e.stack = stack;
            e.item = armor;
            e.tag = tag;
            e.display = d;
            e.tagVersion = ((LeatherMemo.Versioned)tag).aetheris$version();
            e.displayVersion = ((LeatherMemo.Versioned)d).aetheris$version();
            e.colour = c;
            return c;
         }
      } else {
         return armor.m_48883782(stack);
      }
   }

   private static void check(C_97645581 armor, C_88708284 stack, int kept) {
      int c = armor.m_48883782(stack);
      if (c != kept) {
         mismatches++;
         if (logs < 20) {
            logs++;
            AetherisClient.LOGGER
               .warn("[leathermemo] check: kept colour {} but getColor gives {} for {}", Integer.toHexString(kept), Integer.toHexString(c), stack);
         }
      }
   }

   private static boolean open() {
      if (gate == 0) {
         String other = otherMixin();
         gate = other == null ? 1 : 2;
         if (other == null) {
            AetherisClient.LOGGER.info("[leathermemo] on: only Aetheris mixins on ItemArmor, LayerArmorBase and NBTTagCompound");
         } else {
            AetherisClient.LOGGER.info("[leathermemo] off: {}", other);
         }
      }

      return gate == 1;
   }

   private static String otherMixin() {
      try {
         for (Class<?> c : new Class[]{C_97645581.class, C_02954055.class, C_74087615.class}) {
            for (IMixinInfo mixin : MixinTargets.on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               if (!KNOWN.contains(name)) {
                  return "mixin " + name + " is applied to " + c.getName();
               }
            }
         }

         return null;
      } catch (Throwable var7) {
         return "mixin class info not readable (" + var7 + ")";
      }
   }

   public static void pair(boolean on) {
      pairOff = !on;
   }

   public static String finishRow() {
      String f = "," + (on ? 1 : 0) + "," + hits + "," + misses + "," + mismatches;
      hits = 0L;
      misses = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         on = (150 >>> row & 1) != 0;
      }

      return f;
   }

   static {
      for (int i = 0; i < TABLE.length; i++) {
         TABLE[i] = new LeatherMemo.Entry();
      }

      on = !AB;
   }

   private static final class Entry {
      C_88708284 stack;
      C_98888256 item;
      C_74087615 tag;
      C_74087615 display;
      int tagVersion;
      int displayVersion;
      int colour;
   }

   public interface Versioned {
      int aetheris$version();
   }
}
