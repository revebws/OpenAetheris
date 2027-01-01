package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.ArcEntityBridge;
import dev.aetheris.mc189.diag.GpuProf;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalArcEntityMixin {
   @Inject(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
         args = {"ldc=entities"}
      )}
   )
   private void aetheris$arcEntitiesBegin(C_42232651 view, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      ArcEntityBridge.beginLoop();
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
         args = {"ldc=blockentities"}
      )}
   )
   private void aetheris$arcEntitiesFlush(C_42232651 view, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      ArcEntityBridge.flush();
      ArcEntityBridge.beginTiles();
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;preRenderDamagedBlocks()V"
      )}
   )
   private void aetheris$arcTilesFlush(C_42232651 view, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      if (GpuProf.ON) {
         Minecraft.m_20213497().f_40149437.m_31706472("tileskulls");
      }

      ArcEntityBridge.endTiles();
      if (GpuProf.ON) {
         Minecraft.m_20213497().f_40149437.m_05582507();
      }
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$arcEntitiesEnd(C_42232651 view, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      ArcEntityBridge.endLoop();
   }
}
