package dev.aetheris.mc189.mixin.fixes;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_61390454;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class LastGridMixin {
   @Shadow
   private C_61390454 f_46495713;
   @Shadow
   private List<?> f_68578288;
   @Shadow
   @Final
   private Set<C_40735137> f_00648327;

   @Shadow
   protected abstract void m_89291833();

   @Inject(
      method = {"setWorldAndLoadRenderers"},
      at = {@At("RETURN")},
      require = 0
   )
   private void aetheris$noWorldNoGrid(C_34399650 world, CallbackInfo ci) {
      if (world == null && this.f_46495713 != null) {
         this.f_46495713.m_60634394();
         this.m_89291833();
         synchronized (this.f_00648327) {
            this.f_00648327.clear();
         }

         this.f_68578288 = new ArrayList();
         this.f_46495713 = null;
      }
   }
}
