package dev.aetheris.mc189.perf.mixin.widewalk;

import dev.aetheris.mc189.perf.walk.WideSection;
import dev.aetheris.mc189.perf.walk.WideWalk;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_68333747.class})
public abstract class RenderChunkWideWalkMixin implements WideSection {
   @Shadow
   public C_78125257 f_58593050;
   @Unique
   private C_78125257 aetheris$seesOf;
   @Unique
   private long aetheris$sees;
   @Unique
   private Object aetheris$entry;

   @Override
   public long aetheris$sees() {
      C_78125257 now = this.f_58593050;
      if (now != this.aetheris$seesOf) {
         this.aetheris$sees = WideWalk.sees(now);
         this.aetheris$seesOf = now;
      }

      return this.aetheris$sees;
   }

   @Override
   public Object aetheris$entry() {
      return this.aetheris$entry;
   }

   @Override
   public void aetheris$entry(Object entry) {
      this.aetheris$entry = entry;
   }
}
