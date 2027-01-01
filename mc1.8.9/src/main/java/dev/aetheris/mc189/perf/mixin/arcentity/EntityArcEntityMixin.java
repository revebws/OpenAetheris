package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.ArcEntityFlags;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_61027059;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_42232651.class})
public abstract class EntityArcEntityMixin implements ArcEntityFlags {
   @Shadow
   private int f_56993461;
   @Shadow
   protected C_61027059 f_88296653;
   @Unique
   private int aetheris$arcMask = 256;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void aetheris$arcKeepMask(C_64041439 world, CallbackInfo ci) {
      this.aetheris$arcMask = ArcEntityFlags.mask((Class<? extends C_42232651>)((C_42232651)(Object)this).getClass());
   }

   @Override
   public int aetheris$arcFlags() {
      return this.f_88296653.m_26990188(0) & 0xFF;
   }

   @Override
   public int aetheris$arcFire() {
      return this.f_56993461;
   }

   @Override
   public int aetheris$arcArrows() {
      return this.f_88296653.m_26990188(9);
   }

   @Override
   public int aetheris$arcMask() {
      return this.aetheris$arcMask;
   }
}
