package dev.aetheris.mc189.perf;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class PerfMixinPlugin implements IMixinConfigPlugin {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   static final Map<String, Boolean> DECIDED = new ConcurrentHashMap<>();

   public static boolean perfEnabled() {
      return !"false".equalsIgnoreCase(System.getProperty("aetheris.perf"));
   }

   @Override
   public void onLoad(String mixinPackage) {
      RendererCheck.begin();
   }

   @Override
   public String getRefMapperConfig() {
      return null;
   }

   @Override
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      boolean wanted = wanted(mixinClassName);
      DECIDED.put(mixinClassName, wanted);
      if (wanted && targetClassName.replace('/', '.').startsWith("org.lwjgl.") && LwjglCheck.foreign() != null) {
         LOGGER.warn("[perf] {} is left out, the picture may be wrong: {}", Opt.nameOf(mixinClassName), LwjglCheck.foreign());
         return false;
      } else {
         return wanted;
      }
   }

   static boolean wanted(String mixinClassName) {
      String opt = Opt.nameOf(mixinClassName);
      if (opt == null) {
         throw new IllegalStateException("perf mixin outside an opt subpackage: " + mixinClassName);
      } else {
         return (
                  mixinClassName.endsWith(".arcentity.GlStateManagerArcEntityMatrixMixin")
                     || mixinClassName.endsWith(".matrices.GlStateManagerMatrixMixin")
                     || mixinClassName.endsWith(".d3d11frame.GlStateManagerD3d11FrameMatrixMixin")
               )
               && Opt.enabled("gldirect")
               && !Opt.inert("gldirect")
               && !GlDirect.AB
            ? false
            : Opt.enabled(opt) && !Opt.inert(opt) && !ForeignCalls.leftOut(mixinClassName);
      }
   }

   @Override
   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   @Override
   public List<String> getMixins() {
      try {
         List var2;
         try (InputStream in = PerfMixinPlugin.class.getResourceAsStream("/aetheris.perf.off.txt")) {
            var2 = in == null ? null : askedFor(new String(in.readAllBytes(), StandardCharsets.UTF_8));
         }

         return var2;
      } catch (IOException var6) {
         LOGGER.warn("[perf] diagnosis mixins unreadable: {}", var6.toString());
         return null;
      }
   }

   static List<String> askedFor(String mixins) {
      return mixins.lines().filter(m -> {
         String opt = m.substring(0, m.indexOf(46));
         return Opt.enabled(opt) && !Opt.inert(opt);
      }).toList();
   }

   @Override
   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   @Override
   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      MixinTargets.remember();
      CallbackFree.postApply(targetClassName, targetClass);
      String opt = Opt.nameOf(mixinClassName);
      if (opt != null) {
         Opt.markApplied(opt);
      }

      if (mixinClassName.endsWith(".gldirect.GlStateManagerDirectMixin")) {
         GlDirectCheck.run(targetClass, mixinClassName, mixinInfo.getClassNode(0));
      }

      if (mixinClassName.endsWith(".sidebarmemo.GuiIngameSidebarMemoMixin")) {
         ForeignHooks.checkSidebar(targetClass);
      }

      if (mixinClassName.endsWith(".tickscene.RenderGlobalSceneMixin")) {
         ForeignHooks.checkEntityLoop(targetClass);
      }

      if (mixinClassName.contains(".perf.mixin.lighthooks.")) {
         ForeignHooks.watch(mixinClassName, targetClass, mixinInfo.getClassNode(0));
      }

      if ("chunkindex".equals(opt) || "livinglabel".equals(opt) || "particlecollide".equals(opt)) {
         ForeignHooks.checkSteppedBack(targetClass, mixinClassName, mixinInfo.getClassNode(0));
      }
   }
}
