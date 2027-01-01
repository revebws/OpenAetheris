package dev.aetheris.mc189.perf.mixin.nametags;

import dev.aetheris.mc189.arc.JoinTrace;
import dev.aetheris.mc189.diag.FrameProf;
import dev.aetheris.mc189.diag.GpuProf;
import dev.aetheris.mc189.perf.limits.NameTagBatch;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalNameTagMixin {
   @Shadow
   private Minecraft f_73590604;
   @Shadow
   private C_32232284 f_55826321;

   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginLabels(C_42232651 viewEntity, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      NameTagBatch.begin();
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;preRenderDamagedBlocks()V",
         ordinal = 0
      )}
   )
   private void aetheris$flushLabels(C_42232651 viewEntity, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      if (NameTagBatch.isActive()) {
         if (FrameProf.ON) {
            FrameProf.start("arc.labels");
         }

         if (JoinTrace.Config.ON) {
            JoinTrace.begin(JoinTrace.Phase.LABELS);
         }

         if (GpuProf.ON) {
            this.f_73590604.f_40149437.m_31706472("labels");
         }

         NameTagBatch.flush(this.f_55826321, this.f_73590604.f_21497584);
         if (GpuProf.ON) {
            this.f_73590604.f_40149437.m_05582507();
         }

         if (JoinTrace.Config.ON) {
            JoinTrace.end(JoinTrace.Phase.LABELS);
         }

         if (FrameProf.ON) {
            FrameProf.end();
         }
      }
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$endLabels(C_42232651 viewEntity, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      NameTagBatch.end();
   }
}
