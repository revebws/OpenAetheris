package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkMoveMixin {
   @Inject(
      method = {"setPosition"},
      at = {@At("TAIL")}
   )
   private void aetheris$buildMoved(C_32594356 pos, CallbackInfo ci) {
      if (!Boolean.getBoolean("aetheris.movedsections.off")) {
         ((C_68333747)(Object)this).m_53687520(true);
      }
   }
}
