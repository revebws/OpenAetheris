package dev.aetheris.mc189.perf.mixin.noalloc;

import dev.aetheris.mc189.perf.ForeignCalls;
import dev.aetheris.mc189.perf.alloc.FrameScratch;
import dev.aetheris.mc189.perf.alloc.VisibleFacings;
import java.util.Set;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_24384787.class})
public abstract class RenderGlobalNoAllocMixin {
   @Shadow
   private C_34399650 f_61719522;
   private static final boolean AETHERIS_THEIR_FACINGS = ForeignCalls.without(
      "noalloc", "RenderGlobal.getVisibleFacings", ForeignCalls.in("dev.aetheris.mc189.perf.mixin.noalloc.RenderGlobalNoAllocMixin", "aetheris$visibleFacings")
   );

   @Redirect(
      method = {"renderBlockLayer(Lnet/minecraft/util/EnumWorldBlockLayer;DILnet/minecraft/entity/Entity;)I"},
      at = {@At(
         value = "NEW",
         target = "java/lang/StringBuilder"
      )}
   )
   private StringBuilder aetheris$sectionNameBuilder() {
      return FrameScratch.builder();
   }

   @Redirect(
      method = {"renderBlockLayer(Lnet/minecraft/util/EnumWorldBlockLayer;DILnet/minecraft/entity/Entity;)I"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/StringBuilder;toString()Ljava/lang/String;"
      )}
   )
   private String aetheris$sectionName(StringBuilder sb) {
      return FrameScratch.string(sb);
   }

   @Inject(
      method = {"getVisibleFacings"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$visibleFacings(C_32594356 pos, CallbackInfoReturnable<Set<C_28786548>> cir) {
      if (!AETHERIS_THEIR_FACINGS) {
         cir.setReturnValue(VisibleFacings.compute(this.f_61719522, pos));
      }
   }

   @Redirect(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/EnumFacing;values()[Lnet/minecraft/util/EnumFacing;"
      )}
   )
   private C_28786548[] aetheris$facings() {
      return FrameScratch.FACINGS;
   }
}
