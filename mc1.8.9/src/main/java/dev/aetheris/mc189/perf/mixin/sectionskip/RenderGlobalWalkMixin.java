package dev.aetheris.mc189.perf.mixin.sectionskip;

import dev.aetheris.mc189.perf.walk.SectionWalk;
import java.util.Iterator;
import java.util.List;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_61390454;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_24384787.class})
public abstract class RenderGlobalWalkMixin {
   @Shadow
   private C_34399650 f_61719522;
   @Shadow
   private C_61390454 f_46495713;

   @Redirect(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;iterator()Ljava/util/Iterator;",
         ordinal = 0
      )}
   )
   private Iterator<?> aetheris$entitySections(List<?> renderInfos) {
      return SectionWalk.entitySections(renderInfos, this.f_61719522, this.f_46495713);
   }

   @Redirect(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;iterator()Ljava/util/Iterator;",
         ordinal = 1
      )}
   )
   private Iterator<?> aetheris$tileEntitySections(List<?> renderInfos) {
      return SectionWalk.tileEntitySections(renderInfos);
   }
}
