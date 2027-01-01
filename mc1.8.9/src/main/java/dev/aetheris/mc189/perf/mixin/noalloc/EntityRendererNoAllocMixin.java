package dev.aetheris.mc189.perf.mixin.noalloc;

import dev.aetheris.mc189.perf.ForeignCalls;
import dev.aetheris.mc189.perf.alloc.ScaledResolutions;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_60973827;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_03140863.class})
public abstract class EntityRendererNoAllocMixin {
   private static final boolean AETHERIS_NEW_SIZE = ForeignCalls.without(
      "noalloc",
      "the kept ScaledResolution",
      ForeignCalls.called("dev.aetheris.mc189.perf.mixin.noalloc.EntityRendererNoAllocMixin", "aetheris$scaledResolution")
   );

   @Redirect(
      method = {"renderWorldPass"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/client/renderer/culling/Frustum"
      )}
   )
   private C_60973827 aetheris$frustum() {
      return ScaledResolutions.worldFrustum();
   }

   @Redirect(
      method = {"updateCameraAndRender", "setupOverlayRendering", "renderStreamIndicator"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/client/gui/ScaledResolution"
      )}
   )
   private C_43718703 aetheris$scaledResolution(Minecraft mc) {
      return AETHERIS_NEW_SIZE ? new C_43718703(mc) : ScaledResolutions.get(mc);
   }
}
