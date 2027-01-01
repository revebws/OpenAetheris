package dev.aetheris.mc189.perf.mixin.d3d11frame;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.arc.ArcEntityLoop;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.ArcWorld;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.diag.SlowFrames;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererD3d11FrameMixin {
   @WrapOperation(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;renderWorld(FJ)V"
      )}
   )
   private void aetheris$d3d11FrameWorld(C_03140863 self, float partialTicks, long finishNanos, Operation<Void> original) {
      if (SlowFrames.ON) {
         SlowFrames.worldStart(Minecraft.m_20213497().f_40149437);
      }

      if (!ArcFrame.replaced) {
         original.call(self, partialTicks, finishNanos);
         if (SlowFrames.ON) {
            SlowFrames.worldEnd();
         }
      } else {
         EntityRendererD3d11FrameAccessor fog = (EntityRendererD3d11FrameAccessor)self;
         if (TextureMirror.active) {
            fog.aetheris$d3d11UpdateLightmap(partialTicks);
         }

         Minecraft mc = Minecraft.m_20213497();
         if (mc.m_67314413() == null) {
            mc.m_07664876(mc.f_28396371);
         }

         self.m_09175101(partialTicks);
         fog.aetheris$d3d11UpdateFogColor(partialTicks);
         ArcFrame.fogColour(fog.aetheris$d3d11FogRed(), fog.aetheris$d3d11FogGreen(), fog.aetheris$d3d11FogBlue());
         ArcFrame.scene();
         ArcWorld.render(self, partialTicks, finishNanos);
         ArcEntityLoop.d3d11(self, partialTicks);
         if (SlowFrames.ON) {
            SlowFrames.worldEnd();
         }
      }
   }

   @WrapOperation(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderGameOverlay(F)V"
      )}
   )
   private void aetheris$d3d11FrameHud(C_97866173 gui, float partialTicks, Operation<Void> original) {
      if (SlowFrames.ON) {
         SlowFrames.hudStart();
      }

      if (ArcFrame.replaced) {
         ArcFrame.hud();
      } else {
         original.call(gui, partialTicks);
      }

      if (SlowFrames.ON) {
         SlowFrames.hudEnd();
      }
   }

   @WrapWithCondition(
      method = {"updateFogColor"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;clearColor(FFFF)V"
      )}
   )
   private boolean aetheris$d3d11FrameFogClear(float r, float g, float b, float a) {
      return !ArcFrame.replaced;
   }

   @Inject(
      method = {"renderStreamIndicator"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$d3d11FrameStream(float partialTicks, CallbackInfo ci) {
      if (ArcFrame.replaced) {
         ci.cancel();
      }
   }
}
