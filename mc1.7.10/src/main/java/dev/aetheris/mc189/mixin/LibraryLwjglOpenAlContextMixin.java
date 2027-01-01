package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.sound.OpenAlContext;
import org.lwjgl.LWJGLException;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   targets = {"paulscode.sound.libraries.LibraryLWJGLOpenAL"},
   remap = false
)
public abstract class LibraryLwjglOpenAlContextMixin {
   @WrapOperation(
      method = {"init"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/openal/AL;create()V"
      )}
   )
   private void aetheris$createContext(Operation<Void> original) throws LWJGLException {
      OpenAlContext.create();
   }

   @WrapOperation(
      method = {"libraryCompatible"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/openal/AL;create()V"
      )}
   )
   private static void aetheris$createContextForCheck(Operation<Void> original) throws LWJGLException {
      OpenAlContext.create();
   }
}
