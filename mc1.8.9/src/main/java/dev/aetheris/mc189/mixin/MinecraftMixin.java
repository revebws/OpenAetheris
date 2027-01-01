package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.VisualSwing;
import dev.aetheris.mc189.gui.ShaderNotice;
import dev.aetheris.mc189.input.ModernKeys;
import dev.aetheris.mc189.replay.Closing;
import dev.aetheris.mc189.screenshot.Screenshots;
import dev.aetheris.mc189.screenshot.ShotChat;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_95231345;
import org.lwjgl.input.Keyboard;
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
   private void aetheris$frame(CallbackInfo ci) {
      AetherisClient.onFrame();
   }

   @Inject(
      method = {"updateDisplay"},
      at = {@At("HEAD")}
   )
   private void aetheris$frameEnd(CallbackInfo ci) {
      AetherisClient.onFrameEnd();
      ShotChat.frameDrawn((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$tick(CallbackInfo ci) {
      AetherisClient.onTick((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityPlayerSP;isUsingItem()Z",
         ordinal = 0
      )}
   )
   private void aetheris$swingTick(CallbackInfo ci) {
      VisualSwing.tick((Minecraft)(Object)this);
   }

   @ModifyExpressionValue(
      method = {"clickMouse"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=10"}
      )}
   )
   private int aetheris$noHitDelay(int pause) {
      return 0;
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

   @Inject(
      method = {"dispatchKeypresses"},
      at = {@At("HEAD")}
   )
   private void aetheris$reloadShaders(CallbackInfo ci) {
      if (Keyboard.getEventKey() == 19
         && Keyboard.getEventKeyState()
         && !Keyboard.isRepeatEvent()
         && Keyboard.isKeyDown(61)
         && ((Minecraft)(Object)this).f_70816363 == null) {
         ShaderNotice.reload();
      }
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
      method = {"shutdown"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$finishVideo(CallbackInfo ci) {
      if (Closing.hold((Minecraft)(Object)this)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"shutdownMinecraftApplet"},
      at = {@At("HEAD")}
   )
   private void aetheris$shutdown(CallbackInfo ci) {
      AetherisClient.onShutdown();
   }
}
