package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc1710.bench.AbShot;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.input.ModernKeys;
import dev.aetheris.mc189.screenshot.Screenshots;
import dev.aetheris.mc189.screenshot.ShotChat;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftMixin {
   @Inject(
      method = {"startGame"},
      at = {@At("TAIL")}
   )
   private void aetheris$init(CallbackInfo ci) {
      AetherisClient.init((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At("HEAD")}
   )
   private void aetheris$loopStart(CallbackInfo ci) {
      AetherisClient.onLoopStart();
      AbShot.onLoopStart((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;updateCameraAndRender(F)V"
      )}
   )
   private void aetheris$frame(CallbackInfo ci) {
      AetherisClient.onFrame();
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;checkWindowResize()V"
      )}
   )
   private void aetheris$frameEnd(CallbackInfo ci) {
      if (AetherisClient.renderedThisLoop()) {
         ShotChat.frameDrawn((Minecraft)(Object)this);
      }
   }

   @Inject(
      method = {"runTick"},
      at = {@At("TAIL")}
   )
   private void aetheris$tickEnd(CallbackInfo ci) {
      AetherisClient.onTickEnd((Minecraft)(Object)this);
   }

   @Inject(
      method = {"setIngameFocus"},
      at = {@At("TAIL")}
   )
   private void aetheris$focus(CallbackInfo ci) {
      ModernKeys.onFocus();
   }

   @WrapOperation(
      method = {"dispatchKeypresses"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/ScreenShotHelper;saveScreenshot(Ljava/io/File;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;"
      )}
   )
   private C_95231345 aetheris$screenshot(File dir, int width, int height, C_06196994 framebuffer, Operation<C_95231345> original) {
      return ShotChat.take((Minecraft)(Object)this, () -> {
         Screenshots.background = true;

         C_95231345 var5;
         try {
            var5 = Screenshots.decorate(original.call(dir, width, height, framebuffer));
         } finally {
            Screenshots.background = false;
         }

         return var5;
      });
   }

   @WrapOperation(
      method = {"dispatchKeypresses"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;printChatMessage(Lnet/minecraft/util/IChatComponent;)V"
      )},
      slice = {@Slice(
         from = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/ScreenShotHelper;saveScreenshot(Ljava/io/File;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;"
         )
      )}
   )
   private void aetheris$screenshotMessage(C_51094326 chat, C_95231345 message, Operation<Void> original) {
      ShotChat.print(message, () -> original.call(chat, message));
   }

   @Inject(
      method = {"shutdownMinecraftApplet"},
      at = {@At("HEAD")}
   )
   private void aetheris$shutdown(CallbackInfo ci) {
      AetherisClient.onShutdown();
   }
}
