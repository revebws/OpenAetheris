package dev.aetheris.mc189.perf.mixin.wholequads;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.aetheris.mc189.perf.mesh.WholeAtlas;
import java.util.List;
import net.minecraft.unmapped.C_68412326;
import net.minecraft.unmapped.C_74688326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_68412326.class})
public abstract class StitcherWholeQuadsMixin {
   @Shadow
   private int f_40534796;
   @Shadow
   private int f_77407286;

   @ModifyReturnValue(
      method = {"getStichSlots"},
      at = {@At("RETURN")}
   )
   private List<C_74688326> aetheris$wholeTogether(List<C_74688326> sprites) {
      WholeAtlas.placed(sprites, this.f_40534796, this.f_77407286);
      return sprites;
   }
}
