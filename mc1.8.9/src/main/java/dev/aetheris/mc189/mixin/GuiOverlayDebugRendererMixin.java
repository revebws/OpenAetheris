package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.RendererStatus;
import java.util.List;
import net.minecraft.unmapped.C_53551716;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_53551716.class})
public abstract class GuiOverlayDebugRendererMixin {
   @Inject(
      method = {"call"},
      at = {@At("RETURN")}
   )
   private void aetheris$renderedFrames(CallbackInfoReturnable<List<String>> cir) {
      if (ArcFrame.full()) {
         List<String> lines = cir.getReturnValue();
         lines.add(Math.min(2, lines.size()), RendererStatus.frameLine());
      }
   }

   @WrapOperation(
      method = {"getDebugInfoRight"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glGetString(I)Ljava/lang/String;",
         remap = false
      )},
      require = 3
   )
   private String aetheris$displayProperty(int property, Operation<String> original) {
      return ArcFrame.full() ? RendererStatus.displayProperty(property) : original.call(property);
   }
}
