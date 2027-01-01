package dev.aetheris.mc189.perf.mixin.terrainwalk;

import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.chunk.ChunkSched;
import dev.aetheris.mc189.perf.walk.TerrainWalk;
import dev.aetheris.mc189.perf.walk.WideWalk;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_26019040;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalTerrainWalkMixin {
   @Shadow
   private boolean f_25652939;
   @Shadow
   private List<?> f_68578288;
   @Shadow
   private C_61390454 f_46495713;
   @Shadow
   private C_26019040 f_12667316;
   @Shadow
   @Final
   private Minecraft f_73590604;
   @Shadow
   private int f_56565878;
   @Shadow
   private Set<C_68333747> f_84097449;
   @Shadow
   @Final
   private C_17334338 f_43838812;
   @Shadow
   private C_34399650 f_61719522;
   @Unique
   private static final int aetheris$BUILDERS = Opt.enabled("chunksched") ? ChunkSched.BUILDERS : 5;
   @Unique
   private List<?> aetheris$wide;

   @Inject(
      method = {"setupTerrain"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;lastViewEntityYaw:D",
         opcode = 181,
         shift = Shift.AFTER
      )}
   )
   private void aetheris$maybeSkipWalk(C_42232651 viewEntity, double partialTicks, C_93187338 camera, int frameCount, boolean playerSpectator, CallbackInfo ci) {
      if (this.f_12667316 == null) {
         if (this.f_25652939 || !TerrainWalk.skipUnasked()) {
            long checkStart = TerrainWalk.COUNT ? System.nanoTime() : 0L;
            if (TerrainWalk.PARTS) {
               TerrainWalk.partStart(checkStart);
            }

            double x = viewEntity.f_09368719 + (viewEntity.f_78826675 - viewEntity.f_09368719) * partialTicks;
            double y = viewEntity.f_93723721 + (viewEntity.f_31030949 - viewEntity.f_93723721) * partialTicks;
            double z = viewEntity.f_84066837 + (viewEntity.f_97691941 - viewEntity.f_84066837) * partialTicks;
            double eyeY = y + viewEntity.m_75246573();
            float pitch = (float)(viewEntity.f_45219594 + (viewEntity.f_03549461 - viewEntity.f_45219594) * partialTicks);
            float yaw = (float)(viewEntity.f_74900774 + (viewEntity.f_80130373 - viewEntity.f_74900774) * partialTicks);
            if (TerrainWalk.PARTS) {
               TerrainWalk.part(0);
            }

            C_68333747 cameraChunk = ((ViewFrustumTerrainWalkInvoker)this.f_46495713).aetheris$walkRenderChunk(new C_32594356(x, eyeY, z));
            if (TerrainWalk.PARTS) {
               TerrainWalk.part(1);
            }

            double[] k = TerrainWalk.KEY;
            k[0] = x;
            k[1] = y;
            k[2] = z;
            k[3] = eyeY;
            k[4] = pitch;
            k[5] = yaw;
            k[6] = viewEntity.f_78826675;
            k[7] = viewEntity.f_31030949;
            k[8] = viewEntity.f_97691941;
            k[9] = viewEntity.f_03549461;
            k[10] = viewEntity.f_80130373;
            k[11] = viewEntity.m_27036738();
            k[12] = this.f_73590604.f_58088711.f_33865429;
            k[13] = this.f_73590604.f_68953759 ? 1.0 : 0.0;
            k[14] = this.f_56565878;
            C_26019040 planes = null;
            if (camera instanceof C_60973827) {
               FrustumTerrainWalkAccessor f = (FrustumTerrainWalkAccessor)camera;
               planes = f.aetheris$walkClipping();
               k[15] = f.aetheris$walkX();
               k[16] = f.aetheris$walkY();
               k[17] = f.aetheris$walkZ();
            }

            if (TerrainWalk.PARTS) {
               TerrainWalk.part(2);
            }

            boolean walk = TerrainWalk.mustWalk(
               this.f_25652939, this.f_68578288, cameraChunk, planes, playerSpectator, TerrainWalk.refilling() && this.aetheris$nothingToBuild()
            );
            if (WideWalk.ON) {
               WideWalk.frame(camera);
               if (walk && TerrainWalk.moving()) {
                  List<?> wide = WideWalk.walk(this.f_46495713, cameraChunk, this.f_56565878, this.f_68578288, planes, k, playerSpectator);
                  if (wide != null) {
                     this.f_68578288 = wide;
                     walk = false;
                  }
               }

               if (!walk && WideWalk.checks(this.f_68578288)) {
                  this.aetheris$wide = this.f_68578288;
                  walk = true;
               }
            }

            this.f_25652939 = walk;
            if (TerrainWalk.COUNT) {
               TerrainWalk.checked(checkStart);
            }

            if (TerrainWalk.PARTS) {
               TerrainWalk.part(5);
               this.aetheris$warmReads(viewEntity, partialTicks, planes);
            }
         }
      }
   }

   @Unique
   private boolean aetheris$nothingToBuild() {
      ChunkRenderDispatcherWalkAccessor d = (ChunkRenderDispatcherWalkAccessor)this.f_43838812;
      return this.f_84097449.isEmpty() && d.aetheris$walkUpdates().isEmpty() && d.aetheris$walkFree().size() >= aetheris$BUILDERS;
   }

   @Unique
   private void aetheris$warmReads(C_42232651 viewEntity, double partialTicks, C_26019040 planes) {
      double x = viewEntity.f_09368719 + (viewEntity.f_78826675 - viewEntity.f_09368719) * partialTicks;
      double y = viewEntity.f_93723721 + (viewEntity.f_31030949 - viewEntity.f_93723721) * partialTicks;
      double z = viewEntity.f_84066837 + (viewEntity.f_97691941 - viewEntity.f_84066837) * partialTicks;
      double eyeY = y + viewEntity.m_75246573();
      double read = x
         + eyeY
         + viewEntity.f_45219594
         + viewEntity.f_03549461
         + viewEntity.f_74900774
         + viewEntity.f_80130373
         + viewEntity.m_27036738()
         + this.f_73590604.f_58088711.f_33865429
         + (this.f_73590604.f_68953759 ? 1 : 0)
         + this.f_56565878;
      C_68333747 cameraChunk = ((ViewFrustumTerrainWalkInvoker)this.f_46495713).aetheris$walkRenderChunk(new C_32594356(x, eyeY, z));
      TerrainWalk.probe(cameraChunk, planes, read);
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ViewFrustum;updateChunkPositions(DD)V"
      )}
   )
   private void aetheris$gridMoved(C_42232651 viewEntity, double partialTicks, C_93187338 camera, int frameCount, boolean playerSpectator, CallbackInfo ci) {
      TerrainWalk.force();
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkRenderDispatcher;clearChunkUpdates()V"
      )}
   )
   private void aetheris$afterWalk(C_42232651 viewEntity, double partialTicks, C_93187338 camera, int frameCount, boolean playerSpectator, CallbackInfo ci) {
      if (this.aetheris$wide != null) {
         WideWalk.compare(this.f_68578288, this.aetheris$wide);
         this.f_68578288 = this.aetheris$wide;
         this.aetheris$wide = null;
      }

      TerrainWalk.walked(this.f_68578288);
   }

   @Inject(
      method = {"loadRenderers"},
      at = {@At("HEAD")}
   )
   private void aetheris$reload(CallbackInfo ci) {
      TerrainWalk.reloaded(this.f_61719522);
   }

   @Inject(
      method = {"setDisplayListEntitiesDirty"},
      at = {@At("HEAD")}
   )
   private void aetheris$dirty(CallbackInfo ci) {
      TerrainWalk.force();
   }
}
