package dev.aetheris.mc189.perf.mixin.tebake;

import dev.aetheris.mc189.arc.TileBake;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_81669619;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkTebakeMixin {
   @Shadow
   public abstract C_78125257 m_06437328();

   @Inject(
      method = {"rebuildChunk"},
      at = {@At("HEAD")}
   )
   private void aetheris$tebakeStart(float x, float y, float z, C_10443251 generator, CallbackInfo ci) {
      TileBake.clearCache();
   }

   @Redirect(
      method = {"rebuildChunk"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/client/renderer/RegionRenderCache"
      )}
   )
   private C_81669619 aetheris$tebakeCache(C_64041439 world, C_32594356 from, C_32594356 to, int subtract) {
      C_81669619 cache = new C_81669619(world, from, to, subtract);
      TileBake.captureCache(cache);
      return cache;
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At("RETURN")}
   )
   private void aetheris$tebakeBake(float x, float y, float z, C_10443251 generator, CallbackInfo ci) {
      TileBake.bakeSection((C_68333747)(Object)this, generator);
   }

   @Inject(
      method = {"setCompiledChunk"},
      at = {@At("HEAD")}
   )
   private void aetheris$tebakeReplace(C_78125257 next, CallbackInfo ci) {
      TileBake.onReplace(this.m_06437328(), next);
   }

   @Inject(
      method = {"stopCompileTask"},
      at = {@At("HEAD")}
   )
   private void aetheris$tebakeStop(CallbackInfo ci) {
      TileBake.onReplace(this.m_06437328(), C_78125257.f_72200739);
   }
}
