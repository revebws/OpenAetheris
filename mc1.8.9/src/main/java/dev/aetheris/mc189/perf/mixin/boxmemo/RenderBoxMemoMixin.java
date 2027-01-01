package dev.aetheris.mc189.perf.mixin.boxmemo;

import dev.aetheris.mc189.perf.render.BoxMemo;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_53593123.class})
public abstract class RenderBoxMemoMixin {
   @Redirect(
      method = {"shouldRender"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/util/AxisAlignedBB"
      )}
   )
   private C_82690114 aetheris$keptBox(
      double x1, double y1, double z1, double x2, double y2, double z2, C_42232651 entity, C_93187338 camera, double camX, double camY, double camZ
   ) {
      return BoxMemo.box(entity, x1, y1, z1, x2, y2, z2);
   }
}
