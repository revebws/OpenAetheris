package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.replay.ExportSize;
import dev.aetheris.mc189.video.BorderlessWindow;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class FullscreenModeMixin {
   @Shadow
   private boolean f_96101654;
   @Shadow
   public int f_31800787;
   @Shadow
   public int f_74192110;
   @Shadow
   private int f_34177036;
   @Shadow
   private int f_35066023;
   @Shadow
   public C_76792751 f_58088711;
   @Shadow
   public C_85740840 f_70816363;
   @Shadow
   @Final
   public File f_25803373;
   @Unique
   private int[] aetheris$startSize;

   @Shadow
   private void m_60801884(int width, int height) {
      throw new AssertionError();
   }

   @Shadow
   private void m_66884086() {
      throw new AssertionError();
   }

   @WrapOperation(
      method = {"startGame"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/Display;setFullscreen(Z)V",
         remap = false
      )}
   )
   private void aetheris$borderlessAtStart(boolean on, Operation<Void> original) throws LWJGLException {
      if (!BorderlessWindow.arcAtStart() && BorderlessWindow.wantedAtStart(this.f_25803373)) {
         this.aetheris$startSize = BorderlessWindow.atStart(this.f_34177036, this.f_35066023);
      } else {
         original.call(on);
      }
   }

   @WrapOperation(
      method = {"startGame"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/DisplayMode;getWidth()I",
         remap = false
      )}
   )
   private int aetheris$startWidth(DisplayMode mode, Operation<Integer> original) {
      return this.aetheris$startSize != null ? this.aetheris$startSize[0] : original.call(mode);
   }

   @WrapOperation(
      method = {"startGame"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/DisplayMode;getHeight()I",
         remap = false
      )}
   )
   private int aetheris$startHeight(DisplayMode mode, Operation<Integer> original) {
      return this.aetheris$startSize != null ? this.aetheris$startSize[1] : original.call(mode);
   }

   @ModifyArg(
      method = {"startGame"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/Display;setResizable(Z)V",
         remap = false
      )}
   )
   private boolean aetheris$borderlessFixedSize(boolean resizable) {
      return resizable && !BorderlessWindow.active();
   }

   @Inject(
      method = {"toggleFullscreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$borderlessToggle(CallbackInfo ci) {
      if (ExportSize.applied()) {
         ci.cancel();
      } else {
         boolean on = !this.f_96101654;
         if (!BorderlessWindow.arcNow() && (on ? BorderlessWindow.wanted() : BorderlessWindow.active())) {
            ci.cancel();

            try {
               int[] size = BorderlessWindow.set(on, this.f_31800787, this.f_74192110);
               this.f_96101654 = on;
               this.f_58088711.f_68731069 = on;
               this.f_31800787 = Math.max(1, size[0]);
               this.f_74192110 = Math.max(1, size[1]);
               if (this.f_70816363 != null) {
                  this.m_60801884(this.f_31800787, this.f_74192110);
               } else {
                  this.m_66884086();
               }

               Display.setVSyncEnabled(this.f_58088711.f_70387569);
               ((Minecraft)(Object)this).m_14973631();
            } catch (Exception var4) {
               AetherisClient.LOGGER.error("Couldn't toggle borderless fullscreen", var4);
            }
         }
      }
   }
}
