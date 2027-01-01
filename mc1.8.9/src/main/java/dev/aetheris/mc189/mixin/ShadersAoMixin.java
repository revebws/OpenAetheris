package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.shaders.ShadersAoTarget;
import java.util.BitSet;
import java.util.List;
import net.minecraft.unmapped.C_03946929;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_85259637;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin({C_03946929.class})
public abstract class ShadersAoMixin {
   @WrapWithCondition(
      method = {"renderModelAmbientOcclusionQuads"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/WorldRenderer;putColorMultiplier(FFFI)V"
      )}
   )
   private boolean aetheris$separateAo(
      C_93396801 wr,
      float r,
      float g,
      float b,
      int vertex,
      C_46108969 world,
      C_81592558 block,
      C_32594356 pos,
      C_93396801 target,
      List<C_85259637> quads,
      float[] bounds,
      BitSet flags,
      @Coerce Object face
   ) {
      ShadersAoTarget t = (ShadersAoTarget)wr;
      if (!t.aetheris$aoChanged()) {
         return true;
      } else {
         float ao = ((ShadersAoFaceAccessor)face).aetheris$ao()[4 - vertex];
         float kept = 1.0F - t.aetheris$aoLevel() * (1.0F - ao);
         float s = ao > 0.0F ? 1.0F / ao : 1.0F;
         if (!t.aetheris$aoInAlpha()) {
            s *= kept;
            wr.m_92003190(r * s, g * s, b * s, vertex);
            return false;
         } else {
            wr.m_92003190(r * s, g * s, b * s, vertex);
            int at = (wr.m_34710145() - vertex) * 28 + 15;
            wr.m_95686520().put(at, (byte)Math.min(255, Math.round(kept * 255.0F)));
            return false;
         }
      }
   }
}
