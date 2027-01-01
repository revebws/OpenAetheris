package dev.aetheris.mc189.perf.mixin.d3d11frame;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.perf.Opt;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftD3d11FrameMixin {
   @Inject(
      method = {"startGame"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/OpenGlHelper;initializeTextures()V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$d3d11FrameArc(CallbackInfo ci) {
      if (Opt.texMirrorRequested()) {
         ArcFrame.initArc((Minecraft)(Object)this);
      }
   }

   @Inject(
      method = {"startGame"},
      at = {@At("TAIL")}
   )
   private void aetheris$d3d11FrameInit(CallbackInfo ci) {
      ArcFrame.init((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
         args = {"ldc=preRenderErrors"}
      )}
   )
   private void aetheris$d3d11FrameBegin(CallbackInfo ci) {
      ArcFrame.preRender();
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;updateDisplay()V"
      )}
   )
   private void aetheris$d3d11FrameEnd(CallbackInfo ci) {
      ArcFrame.endFrame();
   }

   @Inject(
      method = {"checkGLError"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11FrameGlError(String message, CallbackInfo ci) {
      if (ArcFrame.owned) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"runTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$d3d11FrameTick(CallbackInfo ci) {
      ArcFrame.tick();
   }

   @Inject(
      method = {"shutdownMinecraftApplet"},
      at = {@At("HEAD")}
   )
   private void aetheris$d3d11FrameShutdown(CallbackInfo ci) {
      ArcFrame.shutdown();
   }

   @Inject(
      method = {"updateDisplay"},
      at = {@At("HEAD")}
   )
   private void aetheris$d3d11DisplayUpdate(CallbackInfo ci) {
      ArcFrame.displayUpdate();
   }

   @Inject(
      method = {"toggleFullscreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11Fullscreen(CallbackInfo ci) {
      if (ArcFrame.toggleFullscreen()) {
         ci.cancel();
      }
   }

   @WrapWithCondition(
      method = {"setInitialDisplayMode"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/Display;setFullscreen(Z)V",
         remap = false
      )},
      require = 0
   )
   private boolean aetheris$d3d11InitialFullscreen(boolean fullscreen) {
      if (fullscreen && ArcFrame.FULL) {
         ArcFrame.startFullscreen((Minecraft)(Object)this);
         return false;
      } else {
         return true;
      }
   }
}
