package dev.aetheris.mc1710.perf.mixin.viscull;

import dev.aetheris.mc1710.perf.vis.SectionVisibility;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_24384787.class})
public abstract class WorldRendererVisMixin {
   @Shadow
   private C_68333747[] f_07759509;
   @Shadow
   private int f_21067281;
   @Shadow
   private int f_51094526;
   @Shadow
   private int f_06010561;
   @Shadow
   private Minecraft f_73590604;

   @Inject(
      method = {"cullChunks"},
      at = {@At("HEAD")}
   )
   private void aetheris$walk(C_93187338 culler, float tickDelta, CallbackInfo ci) {
      C_42232651 camera = this.f_73590604.f_63700667;
      if (camera != null) {
         SectionVisibility.update(
            this.f_07759509, this.f_21067281, this.f_51094526, this.f_06010561, camera.f_78826675, camera.f_31030949, camera.f_97691941, culler
         );
      }
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;renderChunks(IIID)I"
      )}
   )
   private void aetheris$walkBeforeDraw(C_74425583 camera, int layer, double tickDelta, CallbackInfoReturnable<Integer> cir) {
      SectionVisibility.update(
         this.f_07759509, this.f_21067281, this.f_51094526, this.f_06010561, camera.f_78826675, camera.f_31030949, camera.f_97691941, null
      );
   }

   @Inject(
      method = {"loadRenderers"},
      at = {@At("RETURN")}
   )
   private void aetheris$reloaded(CallbackInfo ci) {
      SectionVisibility.changed();
   }
}
