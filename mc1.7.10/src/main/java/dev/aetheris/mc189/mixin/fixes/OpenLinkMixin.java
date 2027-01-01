package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.Outside;
import java.lang.reflect.Method;
import java.util.concurrent.Callable;
import net.minecraft.unmapped.C_63704535;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {C_63704535.class},
   priority = 10000
)
public abstract class OpenLinkMixin {
   @Shadow
   @Final
   private static Logger f_51106526;

   @WrapOperation(
      method = {"openLink"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Ljava/lang/reflect/Method;invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;"
      )},
      require = 0
   )
   private Object aetheris$awayFromTheFrame(Method method, Object on, Object[] args, Operation<Object> original) {
      if (method.getName().equals("getDesktop")) {
         return (Callable<Object>)() -> original.call(method, on, args);
      } else if (on instanceof Callable<?> desktop) {
         Outside.run(() -> {
            try {
               original.call(method, desktop.call(), args);
            } catch (Throwable var5x) {
               f_51106526.error("Couldn't open link", var5x);
            }
         });
         return null;
      } else {
         return original.call(method, on, args);
      }
   }
}
