package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.replay.ExportSize;
import dev.aetheris.mc189.video.BorderlessWindow;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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

   @Shadow
   protected abstract void m_60801884(int var1, int var2);

   @Shadow
   protected abstract void m_66884086();

   @Shadow
   public abstract void m_66101954();

   @Inject(
      method = {"setInitialDisplayMode"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$borderlessAtStart(CallbackInfo ci) throws LWJGLException {
      if (this.f_96101654 && !BorderlessWindow.arcAtStart() && BorderlessWindow.wantedAtStart(this.f_25803373)) {
         int[] size = BorderlessWindow.atStart(this.f_34177036, this.f_35066023);
         this.f_31800787 = Math.max(1, size[0]);
         this.f_74192110 = Math.max(1, size[1]);
         ci.cancel();
      }
   }

   @ModifyArg(
      method = {"createDisplay"},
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
               this.m_66101954();
            } catch (Exception var4) {
               AetherisClient.LOGGER.error("Couldn't toggle borderless fullscreen", var4);
            }
         }
      }
   }
}
