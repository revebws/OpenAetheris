package dev.aetheris.mc189.perf.mixin.signcache;

import dev.aetheris.mc189.perf.text.SignTextCache;
import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_62577213;
import net.minecraft.unmapped.C_64763561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_64763561.class})
public abstract class TileEntitySignRendererMixin extends C_62577213<C_22460678> {
   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntitySign;DDDFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;depthMask(Z)V",
         ordinal = 0
      )},
      cancellable = true
   )
   private void aetheris$cachedText(C_22460678 te, double x, double y, double z, float partialTicks, int destroyStage, CallbackInfo ci) {
      C_37925375.m_94091499(false);
      if (destroyStage < 0) {
         C_23014920 font = this.m_78216628();
         SignTextCache.draw(te, font, ((FontRendererAccessor)font).aetheris$getFontTexture());
      }

      C_37925375.m_94091499(true);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_23590488();
      if (destroyStage >= 0) {
         C_37925375.m_76931806(5890);
         C_37925375.m_23590488();
         C_37925375.m_76931806(5888);
      }

      ci.cancel();
   }
}
