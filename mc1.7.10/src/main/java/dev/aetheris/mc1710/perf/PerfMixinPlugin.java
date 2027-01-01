package dev.aetheris.mc1710.perf;

import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class PerfMixinPlugin implements IMixinConfigPlugin {
   private static final Set<String> OPENGL = Set.of("presentdefer", "matrices", "flatlists");
   private boolean said;

   @Override
   public void onLoad(String mixinPackage) {
   }

   @Override
   public String getRefMapperConfig() {
      return null;
   }

   @Override
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      String opt = Opt.nameOf(mixinClassName);
      if (opt == null) {
         throw new IllegalStateException("perf mixin outside an opt subpackage: " + mixinClassName);
      } else if ("glcount".equals(opt)) {
         return Boolean.getBoolean("aetheris.diag.glCount");
      } else if ("matrices".equals(opt) && Opt.enabled(opt) && LwjglCheck.foreign() != null) {
         if (!this.said) {
            this.said = true;
            LogManager.getLogger("aetheris").warn("[perf] matrices: off, {}", LwjglCheck.foreign());
         }

         return false;
      } else {
         return OPENGL.contains(opt) && dev.aetheris.mc189.perf.Opt.arcFullRequested() ? false : Opt.enabled(opt);
      }
   }

   @Override
   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   @Override
   public List<String> getMixins() {
      return null;
   }

   @Override
   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   @Override
   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      String opt = Opt.nameOf(mixinClassName);
      if (opt != null) {
         Opt.markApplied(opt);
      }
   }
}
