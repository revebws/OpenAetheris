package dev.aetheris.mc189.perf.mixin.packlist;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.packs.PackList;
import java.util.List;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_02398648.C_53553981;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_02398648.class})
public abstract class PackRepositoryMixin {
   @Shadow
   private List<C_53553981> f_12187650;

   @WrapMethod(
      method = {"updateRepositoryEntriesAll"}
   )
   private void aetheris$list(Operation<Void> original) {
      if (!PackList.begin()) {
         original.call();
      } else {
         List<?> bad;
         try {
            original.call();
         } finally {
            bad = PackList.end();
         }

         for (Object pack : bad) {
            this.f_12187650.removeIf(e -> e == pack);
         }
      }
   }

   @WrapOperation(
      method = {"updateRepositoryEntriesAll"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/ResourcePackRepository$Entry;updateResourcePack()V"
      )}
   )
   private void aetheris$read(C_53553981 pack, Operation<Void> original) {
      if (!PackList.later(pack, () -> original.call(pack))) {
         original.call(pack);
      }
   }
}
