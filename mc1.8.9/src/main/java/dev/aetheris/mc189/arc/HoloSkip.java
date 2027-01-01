package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityLayersAccessor;
import dev.aetheris.mc189.perf.mixin.holoskip.RenderHoloSkipInvoker;
import dev.aetheris.mc189.perf.mixin.holoskip.RendererLivingEntityHoloSkipAccessor;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_19986834;
import net.minecraft.unmapped.C_27290461;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42537896;
import net.minecraft.unmapped.C_42875126;
import net.minecraft.unmapped.C_50148095;
import net.minecraft.unmapped.C_53169103;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class HoloSkip {
   public static final boolean ON = Opt.enabled("holoskip");
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.holoSkipAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.holoSkipCheck");
   public static final boolean COUNT = AB || CHECK;
   private static final boolean ASKED = Boolean.getBoolean("aetheris.opt.holoskip");
   private static boolean gpuOn;
   static int route;
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.ArmorGlintDetailsMixin",
      "dev.aetheris.mc189.mixin.CustomArmorGlintMixin",
      "dev.aetheris.mc189.mixin.HitColorMixin",
      "dev.aetheris.mc189.mixin.LayerHeldItemAnimationsMixin",
      "dev.aetheris.mc189.mixin.ModelBipedAnimationsMixin",
      "dev.aetheris.mc189.mixin.NametagsMixin",
      "dev.aetheris.mc189.mixin.RenderLabelLookMixin",
      "dev.aetheris.mc189.mixin.RendererLivingEntityAnimationsMixin",
      "dev.aetheris.mc189.mixin.ShadersShadowRenderMixin",
      "dev.aetheris.mc189.mixin.UserLogoTagMixin",
      "dev.aetheris.mc189.perf.mixin.arcentity.LayerArmorBaseArcEntityMixin",
      "dev.aetheris.mc189.perf.mixin.arcentity.RenderArcEntityInvoker",
      "dev.aetheris.mc189.perf.mixin.arcentity.RenderArcEntityMixin",
      "dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityArcEntityMixin",
      "dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityLayersAccessor",
      "dev.aetheris.mc189.perf.mixin.boxmemo.RenderBoxMemoMixin",
      "dev.aetheris.mc189.perf.mixin.capfast.LayerArmorBaseCapFastMixin",
      "dev.aetheris.mc189.perf.mixin.capfast.RenderCapFastMixin",
      "dev.aetheris.mc189.perf.mixin.diagcompat.RenderDiagCompatMixin",
      "dev.aetheris.mc189.perf.mixin.entcull.RenderInvoker",
      "dev.aetheris.mc189.perf.mixin.entlimits.LayerArmorBaseMixin",
      "dev.aetheris.mc189.perf.mixin.entlimits.LayerHeldItemMixin",
      "dev.aetheris.mc189.perf.mixin.entlimits.RenderLimitsMixin",
      "dev.aetheris.mc189.mixin.fixes.HeadWornNameMixin",
      "dev.aetheris.mc189.perf.mixin.headprofile.LayerCustomHeadProfileMixin",
      "dev.aetheris.mc189.perf.mixin.holoskip.RenderHoloSkipInvoker",
      "dev.aetheris.mc189.perf.mixin.holoskip.RendererLivingEntityHoloSkipAccessor",
      "dev.aetheris.mc189.perf.mixin.leathermemo.LayerArmorBaseLeatherMemoMixin",
      "dev.aetheris.mc189.perf.mixin.livinglabel.RenderNameMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirect.ModelArmorStandModelDirectMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirect.ModelBipedModelDirectMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirectcheck.ModelArmorStandModelDirectCheckMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirectcheck.ModelBipedModelDirectCheckMixin",
      "dev.aetheris.mc189.perf.mixin.nametags.RenderLabelMixin",
      "dev.aetheris.mc189.perf.mixin.parallel.LayerCustomHeadParallelMixin",
      "dev.aetheris.mc189.perf.mixin.parallel.RendererLivingEntityParallelMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelArmorStandArmorPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelArmorStandPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelBipedPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.shadowbatch.RenderShadowBatchMixin",
      "dev.aetheris.mc189.perf.mixin.shadowfast.RenderShadowFastMixin",
      "dev.aetheris.mc189.perf.mixin.tickscene.LayerArmorBaseSceneAccessor",
      "dev.aetheris.mc189.perf.mixin.tickscene.LayerCustomHeadSceneMixin",
      "dev.aetheris.mc189.perf.mixin.tickscene.LayerHeldItemSceneMixin",
      "dev.aetheris.mc189.perf.mixin.shadowpos.RenderShadowPosMixin"
   );
   private static int gate;
   private static C_53593123<?> layersOf;
   private static Class<?> layer0;
   private static Class<?> layer1;
   private static Class<?> layer2;
   private static boolean rowOn = !AB;
   private static boolean pairOn = true;
   private static int row;
   private static long skipped;
   private static long checked;
   private static long mismatches;
   private static boolean beforeFirst;
   static boolean pending;
   private static long[] snapA;

   private HoloSkip() {
   }

   public static boolean start(boolean integrated) {
      gpuOn = ON && (!integrated || ASKED || AB || CHECK);
      apply();
      return gpuOn;
   }

   public static boolean drawsNameOnly(C_53593123<?> render, C_42232651 e) {
      if (render.getClass() == C_27290461.class
         && e.getClass() == C_32974152.class
         && ArcEntityBridge.inLoop()
         && !ArcEntityBridge.spectator()
         && !EntityCapture.noVanilla) {
         C_32974152 s = (C_32974152)e;
         if (s.m_69151229() && s.f_51635995 <= 0 && s.f_74213954 <= 0) {
            C_88708284[] inv = s.m_37114138();
            return inv.length == 5 && inv[0] == null && inv[1] == null && inv[2] == null && inv[3] == null && inv[4] == null
               ? !((RendererLivingEntityHoloSkipAccessor)render).aetheris$holoOutlines() && vanillaLayers(render) && open()
               : false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean vanillaLayers(C_53593123<?> render) {
      List<?> l = ((RendererLivingEntityLayersAccessor)render).aetheris$arcLayers();
      if (l.size() != 3) {
         return false;
      } else {
         Object a = l.get(0);
         Object b = l.get(1);
         Object c = l.get(2);
         if (render != layersOf) {
            Class<?> ca = a.getClass();
            boolean standArmour = ca.getSuperclass() == C_19986834.class
               && (ca.getEnclosingClass() == C_27290461.class || ca.getName().startsWith(C_27290461.class.getName() + "$"));
            if (!standArmour || b.getClass() != C_42537896.class || c.getClass() != C_50148095.class) {
               if (gate != 2) {
                  gate = 2;
                  AetherisClient.LOGGER
                     .info(
                        "[holoskip] off: the armour stand renderer's layers are not vanilla's ({}, {}, {})",
                        ca.getName(),
                        b.getClass().getName(),
                        c.getClass().getName()
                     );
               }

               return false;
            }

            layer0 = ca;
            layer1 = b.getClass();
            layer2 = c.getClass();
            layersOf = render;
         }

         return a.getClass() == layer0 && b.getClass() == layer1 && c.getClass() == layer2;
      }
   }

   private static boolean open() {
      if (gate == 0) {
         if (!EntityCode.ready()) {
            return false;
         }

         String other = otherMixin();
         gate = other == null ? 1 : 2;
         if (other == null) {
            AetherisClient.LOGGER.info("[holoskip] on: only known mixins' code in what an armour stand's drawing asks");
         } else {
            AetherisClient.LOGGER.info("[holoskip] off: {}", other);
         }
      }

      return gate == 1 && EntityCode.quiet();
   }

   private static String otherMixin() {
      try {
         List<Class<?>> classes = new ArrayList<>(
            List.of(
               C_53593123.class,
               C_71252617.class,
               C_27290461.class,
               C_02954055.class,
               C_19986834.class,
               C_42537896.class,
               C_50148095.class,
               C_36076665.class,
               C_82280655.class,
               C_53169103.class,
               C_42875126.class
            )
         );
         if (layer0 != null) {
            classes.add(layer0);
         }

         for (Class<?> c : classes) {
            for (IMixinInfo mixin : MixinTargets.on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               if (!KNOWN.contains(name) && EntityCode.touches(mixin, c)) {
                  return "mixin " + name + " is applied to " + c.getName();
               }
            }
         }

         return null;
      } catch (Throwable var6) {
         return "mixin class info not readable (" + var6 + ")";
      }
   }

   static void skip(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z) {
      endState();
      ((RenderHoloSkipInvoker)render).aetheris$holoName(e, x, y, z);
      if (COUNT) {
         skipped++;
      }
   }

   static void endState() {
      C_37925375.m_65692258();
      C_37925375.m_94091499(true);
      C_37925375.m_73776498();
      C_37925375.m_79158255(C_16155876.f_37399854);
      C_37925375.m_33736929();
      C_37925375.m_79158255(C_16155876.f_46745136);
      C_37925375.m_15324905();
   }

   static boolean checked(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z, float yaw, float partialTicks) {
      EntityCapture c = EntityCapture.MAIN;
      int budget = c.budget;
      beforeFirst = !beforeFirst;
      if (beforeFirst) {
         endState();
         snapA = HoloSkip.Snap.take();
      }

      pending = true;
      boolean ok = c.run(render, e, x, y, z, yaw, partialTicks);
      boolean reached = !pending;
      pending = false;
      checked++;
      if (!ok) {
         mismatch("recording aborted (" + c.abortReason + ")");
      } else if (c.budget != budget) {
         mismatch(budget - c.budget + " instances recorded");
      } else if (!reached) {
         mismatch("Render.doRender not reached");
      }

      return ok;
   }

   static void atName() {
      pending = false;
      long[] a;
      long[] b;
      if (beforeFirst) {
         a = snapA;
         b = HoloSkip.Snap.take();
      } else {
         a = HoloSkip.Snap.take();
         endState();
         b = HoloSkip.Snap.take();
      }

      snapA = null;
      String diff = HoloSkip.Snap.diff(a, b);
      if (diff != null) {
         mismatch((beforeFirst ? "replicated calls first: " : "full way first: ") + diff);
      }
   }

   private static void mismatch(String what) {
      mismatches++;
      if (mismatches <= 8L) {
         AetherisClient.LOGGER.warn("[holoskip] check: {}", what);
      }
   }

   public static void pair(boolean on) {
      pairOn = on;
      apply();
   }

   private static void apply() {
      route = gpuOn && rowOn && pairOn ? 32 : 0;
   }

   public static String finishRow() {
      String s = "," + (route != 0 ? 1 : 0) + "," + skipped + "," + checked + "," + mismatches;
      skipped = 0L;
      checked = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 >>> row & 1) != 0;
         apply();
      }

      return s;
   }

   static final class Snap {
      private static final Set<String> CAPTURE_FIELDS = Set.of(
         "blend", "depthMask", "lighting", "alphaTest", "cull", "activeTexture", "blendSrc", "blendDst", "depthFunc", "lightS", "lightT", "capturing", "glOff"
      );
      private static final Set<String> COMPAT_SKIP = Set.of("dirty", "unsupportedCalls", "R", "stacks");
      private static final String[] MATRICES = new String[]{"CompatGl.modelview", "CompatGl.projection", "CompatGl.texture0", "CompatGl.texture1"};
      private static final float[] M = new float[64];
      private static final List<Field> ROOTS = new ArrayList<>();
      private static final List<String> ROOT_NAMES = new ArrayList<>();
      private static long[] buf = new long[1024];
      private static int n;
      private static List<String> names;

      private static void add(Class<?> c, Set<String> skip, boolean objects) {
         for (Field f : c.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && !f.isSynthetic() && (skip == null || !skip.contains(f.getName()))) {
               Class<?> t = f.getType();

               while (t.isArray() && (c == CompatGl.class || !t.getComponentType().isArray())) {
                  t = t.getComponentType();
               }

               boolean prim = t.isPrimitive();
               if (prim || objects) {
                  f.setAccessible(true);
                  ROOTS.add(f);
                  ROOT_NAMES.add(c.getSimpleName() + "." + f.getName());
               }
            }
         }
      }

      static long[] take() {
         n = 0;

         try {
            for (int i = 0; i < ROOTS.size(); i++) {
               value(ROOTS.get(i).get(EntityCapture.MAIN), ROOT_NAMES.get(i), 0);
            }
         } catch (IllegalAccessException var1) {
            throw new IllegalStateException(var1);
         }

         CompatGl.matrices(M);

         for (int i = 0; i < 64; i++) {
            put(Float.floatToRawIntBits(M[i]), MATRICES[i >> 4]);
         }

         return Arrays.copyOf(buf, n);
      }

      private static void put(long v, String name) {
         if (n == buf.length) {
            buf = Arrays.copyOf(buf, n * 2);
         }

         buf[n++] = v;
         if (names != null) {
            names.add(name);
         }
      }

      private static void value(Object v, String name, int depth) throws IllegalAccessException {
         if (v == null) {
            put(-1L, name + "=null");
         } else if (v instanceof Boolean) {
            put((Boolean)v ? 1L : 0L, name);
         } else if (v instanceof Integer || v instanceof Short || v instanceof Byte || v instanceof Long) {
            put(((Number)v).longValue(), name);
         } else if (v instanceof Character) {
            put(((Character)v).charValue(), name);
         } else if (v instanceof Float) {
            put(Float.floatToRawIntBits((Float)v), name);
         } else if (v instanceof Double) {
            put(Double.doubleToRawLongBits((Double)v), name);
         } else if (v.getClass().isArray()) {
            int len = Array.getLength(v);
            put(len, name + ".length");

            for (int i = 0; i < len; i++) {
               value(Array.get(v, i), name + "[" + i + "]", depth + 1);
            }
         } else if (depth < 4 && v.getClass().getName().startsWith(C_37925375.class.getName())) {
            for (Class<?> c = v.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
               for (Field f : c.getDeclaredFields()) {
                  if (!Modifier.isStatic(f.getModifiers())) {
                     f.setAccessible(true);
                     value(f.get(v), name + "." + f.getName(), depth + 1);
                  }
               }
            }
         }
      }

      static Set<String> differing(long[] a, long[] b) {
         Set<String> d = new TreeSet<>();
         if (Arrays.equals(a, b)) {
            return d;
         } else {
            names = new ArrayList<>();
            take();
            List<String> nm = names;
            names = null;
            if (a.length != b.length) {
               d.add("length");
            }

            for (int i = 0; i < Math.min(a.length, b.length); i++) {
               if (a[i] != b[i]) {
                  d.add(i < nm.size() ? nm.get(i) : "#" + i);
               }
            }

            return d;
         }
      }

      static String diff(long[] a, long[] b) {
         if (Arrays.equals(a, b)) {
            return null;
         } else {
            names = new ArrayList<>();
            take();
            List<String> nm = names;
            names = null;
            StringBuilder sb = new StringBuilder();
            if (a.length != b.length) {
               sb.append("snapshot length ").append(a.length).append(" / ").append(b.length).append("; ");
            }

            int shown = 0;

            for (int i = 0; i < Math.min(a.length, b.length) && shown < 6; i++) {
               if (a[i] != b[i]) {
                  sb.append(i < nm.size() ? nm.get(i) : "#" + i).append(' ').append(a[i]).append(" -> ").append(b[i]).append("; ");
                  shown++;
               }
            }

            return sb.toString();
         }
      }

      static {
         try {
            add(C_37925375.class, null, true);
            add(CompatGl.class, COMPAT_SKIP, false);
            add(MatrixMirror.class, null, false);

            for (Field f : EntityCapture.class.getDeclaredFields()) {
               if (CAPTURE_FIELDS.contains(f.getName())) {
                  f.setAccessible(true);
                  ROOTS.add(f);
                  ROOT_NAMES.add("EntityCapture." + f.getName());
               }
            }
         } catch (Throwable var4) {
            AetherisClient.LOGGER.warn("[holoskip] check: state snapshot setup failed", var4);
         }
      }
   }
}
