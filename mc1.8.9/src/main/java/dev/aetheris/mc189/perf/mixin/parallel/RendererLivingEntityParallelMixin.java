package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import net.minecraft.unmapped.C_71252617;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_71252617.class})
public abstract class RendererLivingEntityParallelMixin {
   @Redirect(
      method = {"doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/apache/logging/log4j/Logger;error(Ljava/lang/String;Ljava/lang/Throwable;)V",
         remap = false
      )}
   )
   private void aetheris$parCaught(Logger logger, String message, Throwable t) {
      if (ParallelEntities.window && ParallelEntities.onHelper()) {
         ParallelEntities.caught(t);
      } else {
         logger.error(message, t);
      }
   }
}
