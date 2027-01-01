package dev.aetheris.mc189.perf.mixin.tebake;

import dev.aetheris.mc189.arc.TileBake;
import java.util.List;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalTebakeMixin {
   @Redirect(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/CompiledChunk;getTileEntities()Ljava/util/List;"
      )}
   )
   private List<C_40735137> aetheris$tebakeRemainder(C_78125257 cc) {
      return TileBake.tileEntities(cc, cc.m_84877672());
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$tebakeEnd(C_42232651 renderViewEntity, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      TileBake.endEntities();
   }
}
