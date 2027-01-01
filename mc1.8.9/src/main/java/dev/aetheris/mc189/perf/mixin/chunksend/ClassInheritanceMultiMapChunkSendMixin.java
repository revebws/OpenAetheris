package dev.aetheris.mc189.perf.mixin.chunksend;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.unmapped.C_24410359;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24410359.class})
public abstract class ClassInheritanceMultiMapChunkSendMixin {
   @Shadow
   @Final
   @Mutable
   private static Set<Class<?>> f_20091142;

   @Inject(
      method = {"<clinit>"},
      at = {@At("RETURN")}
   )
   private static void aetheris$concurrentClassSet(CallbackInfo ci) {
      Set<Class<?>> set = ConcurrentHashMap.newKeySet();
      set.addAll(f_20091142);
      f_20091142 = set;
   }
}
