package dev.aetheris.mc189.perf;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class PerfMixinPlugin implements IMixinConfigPlugin {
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
   public boolean shouldApplyMixin(String target, String mixin) {
      String opt = Opt.nameOf(mixin);
      if (opt == null) {
         throw new IllegalStateException("perf mixin outside an opt subpackage: " + mixin);
      } else {
         return Opt.enabled(opt) && !Opt.inert(opt);
      }
   }

   @Override
   public void acceptTargets(Set<String> mine, Set<String> others) {
   }

   @Override
   public List<String> getMixins() {
      return null;
   }

   @Override
   public void preApply(String target, ClassNode type, String mixin, IMixinInfo info) {
   }

   @Override
   public void postApply(String target, ClassNode type, String mixin, IMixinInfo info) {
      Opt.markApplied(Opt.nameOf(mixin));
   }
}
