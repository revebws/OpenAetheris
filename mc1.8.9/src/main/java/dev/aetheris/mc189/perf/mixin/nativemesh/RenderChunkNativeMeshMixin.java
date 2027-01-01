package dev.aetheris.mc189.perf.mixin.nativemesh;

import dev.aetheris.mc189.perf.mesh.NativeMesh;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_17262725;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_72061165;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_32594356.C_55814880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkNativeMeshMixin {
   @Shadow
   private C_32594356 f_93931534;

   @Shadow
   private void m_59381534(C_93396801 worldRendererIn, C_32594356 pos) {
      throw new AssertionError();
   }

   @Redirect(
      method = {"rebuildChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/IBlockAccess;extendedLevelsInChunkCache()Z"
      )}
   )
   private boolean aetheris$nativeMeshPrepare(C_46108969 access, float x, float y, float z, C_10443251 task) {
      boolean empty = access.m_58307127();
      if (!empty) {
         int start = NativeMesh.prepare((C_68333747)(Object)this, task, access);
         if (start != 0) {
            C_78125257 cc = task.m_05527801();

            for (C_77523700 layer : C_77523700.values()) {
               if ((start >> layer.ordinal() & 1) != 0 && !cc.m_52089444(layer)) {
                  cc.m_87241056(layer);
                  this.m_59381534(task.m_78717050().m_49391834(layer), this.f_93931534);
               }
            }
         }
      }

      return empty;
   }

   @Redirect(
      method = {"rebuildChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/BlockPos;getAllInBoxMutable(Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/BlockPos;)Ljava/lang/Iterable;"
      )}
   )
   private Iterable<C_55814880> aetheris$nativeMeshBlocks(C_32594356 from, C_32594356 to, float x, float y, float z, C_10443251 task) {
      return NativeMesh.blocks(task, from, to);
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/EnumWorldBlockLayer;values()[Lnet/minecraft/util/EnumWorldBlockLayer;",
         ordinal = 1
      )}
   )
   private void aetheris$nativeMeshAfterLoop(float x, float y, float z, C_10443251 task, CallbackInfo ci) {
      NativeMesh.afterLoop(task);
   }

   @Redirect(
      method = {"rebuildChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/VisGraph;computeVisibility()Lnet/minecraft/client/renderer/chunk/SetVisibility;"
      )}
   )
   private C_72061165 aetheris$nativeMeshVisibility(C_17262725 graph, float x, float y, float z, C_10443251 task) {
      return NativeMesh.visibility(task, graph);
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At("RETURN")}
   )
   private void aetheris$nativeMeshFinish(float x, float y, float z, C_10443251 task, CallbackInfo ci) {
      NativeMesh.finish(task);
   }
}
