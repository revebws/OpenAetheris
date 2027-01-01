package dev.aetheris.mc189.perf.mixin.tessellate;

import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.compat.OldDraws;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_96603444.class})
public abstract class OldTessellatorDrawMixin {
   @Shadow
   private int[] f_96386002;
   @Shadow
   private int f_15150430;
   @Shadow
   private int f_42570949;
   @Shadow
   private int f_03390100;
   @Shadow
   private boolean f_73575362;
   @Shadow
   private boolean f_63381300;
   @Shadow
   private boolean f_62659225;
   @Shadow
   private boolean f_72895455;
   @Shadow
   private boolean f_77691455;

   @Shadow
   private void m_04179944() {
   }

   @Inject(
      method = {"draw"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$directx(CallbackInfoReturnable<Integer> cir) {
      if (this.f_77691455) {
         if (ArcTerrainBridge.building()) {
            ArcTerrainBridge.vertices(this.f_96386002, this.f_15150430, this.f_73575362, this.f_62659225);
         } else if (!OldDraws.draw(this.f_96386002, this.f_15150430, this.f_03390100, this.f_63381300, this.f_73575362, this.f_62659225, this.f_72895455)) {
            return;
         }

         int bytes = 4 * this.f_42570949;
         this.f_77691455 = false;
         this.m_04179944();
         cir.setReturnValue(bytes);
      }
   }
}
