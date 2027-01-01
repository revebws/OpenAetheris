package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.mixin.itemdirect.ItemRendererItemDirectAccessor;
import dev.aetheris.mc189.perf.mixin.itemdirect.RenderItemItemDirectAccessor;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.unmapped.C_03832013;
import net.minecraft.unmapped.C_22889076;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_83604618;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_83604618.C_68196853;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class ItemDirect {
   public static final boolean ON = CaptureFast.ON && Opt.enabled("itemdirect");
   public static final boolean CHECK = ON && Boolean.getBoolean("aetheris.diag.itemDirectCheck");
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.CustomGlintMixin",
      "dev.aetheris.mc189.mixin.DynamicLightsHandMixin",
      "dev.aetheris.mc189.mixin.GlintAnimationsMixin",
      "dev.aetheris.mc189.mixin.GlintDetailsMixin",
      "dev.aetheris.mc189.mixin.HandAnimationsMixin",
      "dev.aetheris.mc189.mixin.HandSwayMixin",
      "dev.aetheris.mc189.mixin.ItemSizeMixin",
      "dev.aetheris.mc189.mixin.LowFireMixin",
      "dev.aetheris.mc189.mixin.ReplayItemMixin",
      "dev.aetheris.mc189.mixin.ShadersOverlayMixin",
      "dev.aetheris.mc189.mixin.pvp.HudGlintMixin",
      "dev.aetheris.mc189.perf.mixin.arcentity.RenderItemArcEntityInvoker",
      "dev.aetheris.mc189.perf.mixin.arcentity.RenderItemArcEntityMixin",
      "dev.aetheris.mc189.perf.mixin.capfast.RenderItemCapFastMixin",
      "dev.aetheris.mc189.perf.mixin.entlimits.RenderItemGlintMixin",
      "dev.aetheris.mc189.perf.mixin.itemlists.RenderItemItemListsMixin",
      "dev.aetheris.mc189.perf.mixin.itemdirect.ItemRendererItemDirectAccessor",
      "dev.aetheris.mc189.perf.mixin.itemdirect.RenderItemItemDirectAccessor"
   );
   private static int gate;
   private static boolean on = ON && !CHECK;
   private static boolean abOn = true;
   private static boolean pairOn = true;
   private static long checked;
   private static long numDiff;
   private static long bitDiff;
   private static long unreached;
   private static int logs;
   private static boolean expect;
   private static final double[] EXPECTED = new double[12];
   private static final double[] SEEN = new double[12];

   private ItemDirect() {
   }

   private static void update() {
      on = ON && !CHECK && abOn && pairOn;
   }

   static void ab(boolean want) {
      abOn = want;
      update();
   }

   public static void pair(boolean want) {
      pairOn = want;
      update();
   }

   public static boolean held(C_35412243 renderer, C_74425583 entity, C_88708284 stack, C_68196853 type) {
      EntityCapture c = EntityCapture.recording();
      if ((on || CHECK) && c != null && !c.isHelper() && stack != null && entity != null && open()) {
         C_98888256 item = stack.m_23235460();
         if (item != null && (!(entity instanceof C_40996800) || item != C_97448347.f_52156681 && item != C_97448347.f_09748618)) {
            C_84615110 ri = ((ItemRendererItemDirectAccessor)renderer).aetheris$itemDirectRenderItem();
            C_41102159 model = model(ri.m_08567970(), stack);
            if (model == null) {
               return false;
            } else if (CHECK) {
               expected(model, type);
               renderer.m_36303312(entity, stack, type);
               if (expect) {
                  expect = false;
                  unreached++;
               }

               return true;
            } else {
               render(ri, stack, item, model, type);
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void render(C_84615110 ri, C_88708284 stack, C_98888256 item, C_41102159 model, C_68196853 type) {
      C_81592558 block = C_81592558.m_39854697(item);
      EntityCapture.MAIN.push();
      if (model.m_39719062()) {
         EntityCapture.MAIN.scale(2.0, 2.0, 2.0);
         if (translucent(block)) {
            C_37925375.m_94091499(false);
         }
      }

      C_82920792 textures = ((RenderItemItemDirectAccessor)ri).aetheris$itemDirectTextures();
      bindAtlas(textures);
      atlas(textures).m_18572334(false, false);
      if (!model.m_39719062()) {
         EntityCapture.MAIN.scale(2.0, 2.0, 2.0);
      }

      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_64123799();
      C_37925375.m_65380947(516, 0.1F);
      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 1, 0);
      EntityCapture.MAIN.push();
      C_83604618 transforms = model.m_61455214();
      transform(transforms.m_94436588(type));
      if (negativeScale(transforms.m_94436588(type))) {
         C_37925375.m_87800947(1028);
      }

      if (EntityCapture.MAIN.capturing && !model.m_77851320()) {
         EntityCapture.MAIN.item(ri, stack, model);
      } else {
         ri.m_86893883(stack, model);
      }

      C_37925375.m_87800947(1029);
      popMatrix();
      C_37925375.m_73776498();
      C_37925375.m_72824863();
      bindAtlas(textures);
      atlas(textures).m_10117816();
      if (translucent(block)) {
         C_37925375.m_94091499(true);
      }

      C_37925375.m_23590488();
   }

   private static void popMatrix() {
      if (EntityCapture.MAIN.capturing) {
         EntityCapture.MAIN.pop();
      } else {
         C_37925375.m_23590488();
      }
   }

   private static C_41102159 model(C_03832013 mesher, C_88708284 stack) {
      if (stack == CaptureFast.memoStack && CaptureFast.memoSerial == EntityCapture.MAIN.serial) {
         return CaptureFast.memoModel;
      } else {
         C_41102159 m = mesher.m_24478184(stack);
         CaptureFast.memoStack = stack;
         CaptureFast.memoModel = m;
         CaptureFast.memoSerial = EntityCapture.MAIN.serial;
         return m;
      }
   }

   private static void bindAtlas(C_82920792 textures) {
      if (!CaptureFast.bind(textures, C_83717615.f_81085627)) {
         textures.m_69671809(C_83717615.f_81085627);
      }
   }

   private static C_65241354 atlas(C_82920792 textures) {
      if (EntityCapture.MAIN.capturing) {
         C_65241354 t = CaptureFast.texture(C_83717615.f_81085627, ((CapFastTextures)textures).aetheris$capTextures());
         if (t != null) {
            return t;
         }
      }

      return textures.m_17123242(C_83717615.f_81085627);
   }

   private static boolean translucent(C_81592558 block) {
      return block != null && block.m_52943252() == C_77523700.f_89803079;
   }

   private static boolean negativeScale(C_22889076 t) {
      return t.f_92987942.x < 0.0F ^ t.f_92987942.y < 0.0F ^ t.f_92987942.z < 0.0F;
   }

   private static void transform(C_22889076 t) {
      if (t != C_22889076.f_95801712) {
         float x = t.f_94004795.x + C_83604618.f_58049246;
         float y = t.f_94004795.y + C_83604618.f_09568456;
         float z = t.f_94004795.z + C_83604618.f_58438506;
         if (x != 0.0F || y != 0.0F || z != 0.0F) {
            EntityCapture.MAIN.translate(x, y, z);
         }

         rotate(t.f_69665316.y + C_83604618.f_24364687, 1);
         rotate(t.f_69665316.x + C_83604618.f_51495090, 0);
         rotate(t.f_69665316.z + C_83604618.f_27908045, 2);
         x = t.f_92987942.x + C_83604618.f_97239003;
         y = t.f_92987942.y + C_83604618.f_74433395;
         z = t.f_92987942.z + C_83604618.f_29547349;
         if (x != 1.0F || y != 1.0F || z != 1.0F) {
            EntityCapture.MAIN.scale(x, y, z);
         }
      }
   }

   private static void rotate(float degrees, int axis) {
      if (degrees != 0.0F) {
         int t = CaptureFast.trig(degrees);
         EntityCapture.MAIN.rotateAxis(axis, CaptureFast.cos(t), CaptureFast.sin(t));
      }
   }

   private static void expected(C_41102159 model, C_68196853 type) {
      EntityCapture.MAIN.push();
      if (model.m_39719062()) {
         EntityCapture.MAIN.scale(2.0, 2.0, 2.0);
      }

      if (!model.m_39719062()) {
         EntityCapture.MAIN.scale(2.0, 2.0, 2.0);
      }

      transform(model.m_61455214().m_94436588(type));
      EntityCapture.MAIN.matrixTo(EXPECTED);
      EntityCapture.MAIN.pop();
      expect = true;
   }

   static void atItem() {
      if (expect) {
         expect = false;
         EntityCapture.MAIN.matrixTo(SEEN);
         checked++;
         boolean num = false;
         boolean bits = false;

         for (int i = 0; i < 12; i++) {
            num |= EXPECTED[i] != SEEN[i];
            bits |= Float.floatToRawIntBits((float)EXPECTED[i]) != Float.floatToRawIntBits((float)SEEN[i]);
         }

         if (num) {
            numDiff++;
            if (logs < 10) {
               logs++;
               AetherisClient.LOGGER.warn("[itemdirect] check: direct {} vanilla {}", Arrays.toString(EXPECTED), Arrays.toString(SEEN));
            }
         } else if (bits) {
            bitDiff++;
         }
      }
   }

   private static boolean open() {
      if (gate == 0) {
         String other = otherMixin();
         gate = other == null ? 1 : 2;
         if (other == null) {
            AetherisClient.LOGGER.info("[itemdirect] on: only Aetheris mixins on the item render classes");
         } else {
            AetherisClient.LOGGER.info("[itemdirect] off: {}", other);
         }
      }

      return gate == 1;
   }

   private static String otherMixin() {
      try {
         for (Class<?> c : new Class[]{C_84615110.class, C_35412243.class, C_83604618.class, C_22889076.class, C_37925375.class}) {
            for (IMixinInfo mixin : MixinTargets.on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               boolean ok = c == C_37925375.class ? name.startsWith("dev.aetheris.mc189.") : KNOWN.contains(name);
               if (!ok && !MixinTargets.onlySits(mixin, c)) {
                  return "mixin " + name + " is applied to " + c.getName();
               }
            }
         }

         return null;
      } catch (Throwable var8) {
         return "mixin class info not readable (" + var8 + ")";
      }
   }

   public static String finishRow() {
      String f = "," + checked + "," + numDiff + "," + bitDiff + "," + unreached;
      checked = 0L;
      numDiff = 0L;
      bitDiff = 0L;
      unreached = 0L;
      return f;
   }
}
