package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import java.io.File;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_51413985.class})
public abstract class ScreenShotHelperD3d11FrameMixin {
   @Inject(
      method = {"saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11FrameScreenshot(
      File gameDirectory, String name, int width, int height, C_06196994 framebuffer, CallbackInfoReturnable<C_95231345> cir
   ) {
      if (ArcFrame.claimed) {
         cir.setReturnValue(ArcFrame.screenshot(gameDirectory, name));
      }
   }
}
