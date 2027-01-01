package dev.aetheris.mc189.perf.mixin.assetsahead;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.boot.AssetsAhead;
import net.minecraft.unmapped.C_00611943;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_54503303;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_00611943.class, C_54503303.class})
public abstract class ColorsAheadMixin {
   @WrapOperation(
      method = {"onResourceManagerReload"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureUtil;readImageData(Lnet/minecraft/client/resources/IResourceManager;Lnet/minecraft/util/ResourceLocation;)[I"
      )}
   )
   private int[] aetheris$colors(C_52500310 manager, C_22168528 file, Operation<int[]> original) {
      int[] ready = AssetsAhead.take(manager, AssetsAhead.Kind.COLORS, file, int[].class);
      return ready != null ? ready : original.call(manager, file);
   }
}
