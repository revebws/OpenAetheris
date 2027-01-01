package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_23149190;
import net.minecraft.unmapped.C_77523700;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_23149190.class})
public abstract class ListedRenderChunkMixin {
   @Shadow
   @Final
   @Mutable
   private int f_48373262;

   @Redirect(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GLAllocation;generateDisplayLists(I)I"
      )}
   )
   private int aetheris$deferLists(int count) {
      return ArcFrame.full() ? 0 : C_02041937.m_20884853(count);
   }

   @Redirect(
      method = {"getDisplayList"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/renderer/chunk/ListedRenderChunk;baseDisplayList:I"
      )}
   )
   private int aetheris$ensureLists(C_23149190 chunk) {
      if (this.f_48373262 == 0) {
         this.f_48373262 = C_02041937.m_20884853(C_77523700.values().length);
      }

      return this.f_48373262;
   }

   @Redirect(
      method = {"deleteGlResources"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GLAllocation;deleteDisplayLists(II)V"
      )}
   )
   private void aetheris$releaseLists(int base, int count) {
      if (base != 0) {
         C_02041937.m_85760970(base, count);
         this.f_48373262 = 0;
      }
   }
}
