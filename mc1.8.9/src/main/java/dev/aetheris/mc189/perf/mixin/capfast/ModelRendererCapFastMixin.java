package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.CapFastPart;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_94760802.class})
public abstract class ModelRendererCapFastMixin implements CapFastPart {
   @Unique
   private CapFastPart.PartMemo aetheris$capMemo;

   @Override
   public CapFastPart.PartMemo aetheris$capMemo() {
      CapFastPart.PartMemo m = this.aetheris$capMemo;
      if (m == null) {
         m = new CapFastPart.PartMemo();
         this.aetheris$capMemo = m;
      }

      return m;
   }
}
