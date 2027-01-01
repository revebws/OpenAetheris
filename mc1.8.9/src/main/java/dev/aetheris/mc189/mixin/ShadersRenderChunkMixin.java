package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.aetheris.mc189.perf.mesh.NativeMesh;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_57103744;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_68333747.class})
public abstract class ShadersRenderChunkMixin {
   @WrapOperation(
      method = {"rebuildChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/BlockRendererDispatcher;renderBlock(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/BlockPos;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/client/renderer/WorldRenderer;)Z"
      )}
   )
   private boolean aetheris$shadersRenderBlock(
      C_57103744 d, C_15815210 state, C_32594356 pos, C_46108969 access, C_93396801 wr, Operation<Boolean> original, float x, float y, float z, C_10443251 task
   ) {
      if (NativeMesh.ON) {
         int taken = NativeMesh.take(task, d, state, pos, access, wr);
         if (taken >= 0) {
            return taken != 0;
         }
      }

      return Shaders.tagsChunkBlocks()
         ? Shaders.renderChunkBlock(() -> original.call(d, state, pos, access, wr), state, pos, wr)
         : original.call(d, state, pos, access, wr);
   }

   @ModifyExpressionValue(
      method = {"rebuildChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/block/Block;getBlockLayer()Lnet/minecraft/util/EnumWorldBlockLayer;"
      )}
   )
   private C_77523700 aetheris$shadersBlockLayer(C_77523700 layer, @Local C_81592558 block) {
      return Shaders.chunkLayer(block, layer);
   }
}
