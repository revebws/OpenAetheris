package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_03832013;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_12714726;
import net.minecraft.unmapped.C_19986834;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_26019040;
import net.minecraft.unmapped.C_27290461;
import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32120254;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34533977;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37269997;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42537896;
import net.minecraft.unmapped.C_42875126;
import net.minecraft.unmapped.C_50148095;
import net.minecraft.unmapped.C_50927867;
import net.minecraft.unmapped.C_52013671;
import net.minecraft.unmapped.C_53169103;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_59676445;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_67186370;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_72624737;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_76184537;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_83604618;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_86719536;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_98888256;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class SceneClasses {
   public static final Class<?>[] ENTITIES = new Class[]{C_54810664.class, C_32974152.class};
   public static final Class<?>[] DRAWING = new Class[]{
      C_34859172.class,
      C_27290461.class,
      C_19986834.class,
      C_42537896.class,
      C_52013671.class,
      C_12714726.class,
      C_86719536.class,
      C_50148095.class,
      C_06682593.class,
      C_82280655.class,
      C_42875126.class,
      C_53169103.class
   };
   public static final Class<?>[] SHARED = new Class[]{
      C_32232284.class,
      C_53593123.class,
      C_71252617.class,
      C_02954055.class,
      C_36076665.class,
      C_94760802.class,
      C_67186370.class,
      C_37269997.class,
      C_32120254.class,
      C_35412243.class,
      C_84615110.class,
      C_03832013.class,
      C_29751036.class,
      C_76184537.class,
      C_42232651.class,
      C_74425583.class,
      C_40996800.class,
      C_23527099.class,
      C_97147141.class,
      C_83604618.class,
      C_60973827.class,
      C_26019040.class,
      C_59676445.class
   };
   static final Class<?>[] NAMES = new Class[]{
      C_54810664.class,
      C_23527099.class,
      C_40996800.class,
      C_32974152.class,
      C_74425583.class,
      C_42232651.class,
      C_34859172.class,
      C_27290461.class,
      C_71252617.class,
      C_53593123.class,
      C_32232284.class,
      C_97147141.class,
      C_73166169.class,
      C_25287165.class,
      C_30593188.class,
      C_72624737.class,
      C_97595263.class,
      C_34533977.class,
      C_69136080.class,
      C_50927867.class,
      C_23014920.class
   };
   static final String[] NEEDS = new String[]{"arcentity", "capfast", "holoskip", "lightmemo", "sectionskip"};
   static final boolean REPORT = Boolean.getBoolean("aetheris.diag.sceneGate");
   private static boolean reported;
   private static int gate;
   private static final Map<Class<?>, Boolean> VANILLA = new IdentityHashMap<>();

   private SceneClasses() {
   }

   static String missing() {
      for (String opt : NEEDS) {
         if (!Opt.enabled(opt)) {
            return opt;
         }
      }

      return null;
   }

   static boolean draws(Class<?> entity) {
      for (Class<?> c : ENTITIES) {
         if (c == entity) {
            return true;
         }
      }

      return false;
   }

   static boolean counts(IMixinInfo mixin, Class<?> c) {
      return C_36076665.class.isAssignableFrom(c) || c == C_94760802.class || c == C_67186370.class || EntityCode.codeIn(mixin, c);
   }

   static String foreignMixin() {
      if (gate == 1) {
         return null;
      } else {
         String why = foreignMixin(ENTITIES);
         why = why != null ? why : foreignMixin(DRAWING);
         why = why != null ? why : foreignMixin(SHARED);
         if (why == null) {
            gate = 1;
         }

         return why;
      }
   }

   static void report() {
      if (REPORT && !reported && EntityCode.ready()) {
         reported = true;
         report(ENTITIES);
         report(DRAWING);
         report(SHARED);
      }
   }

   private static void report(Class<?>[] classes) {
      for (Class<?> c : classes) {
         AetherisClient.LOGGER.info("[tickscene] gate: {}: {}", c.getSimpleName(), foreignMixin(c));
      }
   }

   static String foreignMixin(Class<?>... classes) {
      try {
         for (Class<?> c : classes) {
            for (IMixinInfo mixin : MixinTargets.on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               if (!name.startsWith("dev.aetheris.mc189.") && counts(mixin, c)) {
                  return "mixin " + name + " on " + c.getSimpleName();
               }
            }
         }

         return null;
      } catch (Throwable var8) {
         return "mixin class info not readable (" + var8 + ")";
      }
   }

   static boolean vanilla(C_98888256 item) {
      return vanilla(item.getClass()) && (!(item instanceof C_71827890) || vanilla(((C_71827890)item).m_96251309().getClass()));
   }

   private static boolean vanilla(Class<?> c) {
      Boolean known = VANILLA.get(c);
      if (known == null) {
         known = chain(c);
         VANILLA.put(c, known);
      }

      return known;
   }

   private static boolean chain(Class<?> first) {
      for (Class<?> c = first; c != Object.class; c = c.getSuperclass()) {
         if (!c.getName().startsWith("net.minecraft.") || foreignMixin(c) != null) {
            return false;
         }

         if (c == C_98888256.class || c == C_81592558.class) {
            break;
         }
      }

      return true;
   }
}
