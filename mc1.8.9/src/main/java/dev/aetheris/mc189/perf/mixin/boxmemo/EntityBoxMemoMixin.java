package dev.aetheris.mc189.perf.mixin.boxmemo;

import dev.aetheris.mc189.perf.render.BoxMemo;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_42232651.class})
public abstract class EntityBoxMemoMixin implements BoxMemo.Holder {
   @Unique
   private C_82690114 aetheris$box;

   @Override
   public C_82690114 aetheris$keptBox() {
      return this.aetheris$box;
   }

   @Override
   public void aetheris$keepBox(C_82690114 box) {
      this.aetheris$box = box;
   }
}
