package dev.aetheris.mc189.perf.mixin.wholequads;

import dev.aetheris.mc189.perf.mesh.WholeQuads;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_68333747.class},
   priority = 1100
)
public abstract class RenderChunkWholeQuadsMixin {
   @Shadow
   private C_32594356 f_93931534;

   @Shadow
   private void m_59381534(C_93396801 worldRendererIn, C_32594356 pos) {
      throw new AssertionError();
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/EnumWorldBlockLayer;values()[Lnet/minecraft/util/EnumWorldBlockLayer;",
         ordinal = 1
      )}
   )
   private void aetheris$wholeQuads(float x, float y, float z, C_10443251 task, CallbackInfo ci) {
      C_78125257 compiled = task.m_05527801();
      if (compiled.m_52089444(C_77523700.f_85080407)) {
         WholeQuads.Scratch whole = WholeQuads.take(task.m_78717050().m_49391834(C_77523700.f_85080407));
         if (whole != null) {
            C_93396801 solid = task.m_78717050().m_49391834(C_77523700.f_21649834);
            if (!compiled.m_52089444(C_77523700.f_21649834)) {
               compiled.m_87241056(C_77523700.f_21649834);
               this.m_59381534(solid, this.f_93931534);
            }

            whole.into(solid);
            CompiledChunkWholeQuadsInvoker layers = (CompiledChunkWholeQuadsInvoker)compiled;
            layers.aetheris$wholeQuadsUse(C_77523700.f_21649834);
            if (whole.all()) {
               layers.aetheris$wholeQuadsLayersUsed()[C_77523700.f_85080407.ordinal()] = false;
            }
         }
      }
   }
}
