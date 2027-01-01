package dev.aetheris.mc189.perf.mixin.shadowpos;

import dev.aetheris.mc189.perf.shadow.ShadowPos;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_32594356.C_55814880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_53593123.class})
public abstract class RenderShadowPosMixin {
   @Redirect(
      method = {"renderShadow"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/util/BlockPos",
         ordinal = 0
      )}
   )
   private C_32594356 aetheris$shadowFrom(int x, int y, int z) {
      return ShadowPos.from(x, y, z);
   }

   @Redirect(
      method = {"renderShadow"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/util/BlockPos",
         ordinal = 1
      )}
   )
   private C_32594356 aetheris$shadowTo(int x, int y, int z) {
      return ShadowPos.to(x, y, z);
   }

   @Redirect(
      method = {"renderShadow"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/BlockPos;getAllInBoxMutable(Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/BlockPos;)Ljava/lang/Iterable;"
      )}
   )
   private Iterable<C_55814880> aetheris$shadowBox(C_32594356 from, C_32594356 to) {
      return ShadowPos.box(from, to);
   }

   @Redirect(
      method = {"renderShadow"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/BlockPos;down()Lnet/minecraft/util/BlockPos;"
      )}
   )
   private C_32594356 aetheris$shadowDown(C_32594356 pos) {
      return ShadowPos.down(pos);
   }
}
