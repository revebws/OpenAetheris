package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_22889076;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_81523983;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_81523983.class})
public abstract class ItemPhysicsMixin {
   @Shadow
   private int m_03196414(C_88708284 stack) {
      throw new AssertionError();
   }

   @Inject(
      method = {"m_34765557"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$itemPhysics(C_06774341 item, double x, double y, double z, float partialTicks, C_41102159 model, CallbackInfoReturnable<Integer> cir) {
      if (Features.ITEM_PHYSICS.isEnabled()) {
         C_88708284 stack = item.m_93160078();
         if (stack != null && stack.m_23235460() != null) {
            int count = this.m_03196414(stack);
            C_22889076 ground = model.m_61455214().f_26589134;
            Features.ITEM_PHYSICS
               .transform(item, x, y, z, partialTicks, model.m_39719062(), ground.f_92987942.y, ground.f_94004795.x, ground.f_94004795.y, ground.f_94004795.z);
            cir.setReturnValue(count);
         } else {
            cir.setReturnValue(0);
         }
      }
   }
}
