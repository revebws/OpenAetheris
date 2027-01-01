package dev.aetheris.mc189.perf.mixin.shadowfast;

import dev.aetheris.mc189.perf.shadow.ShadowFast;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_93396801.class})
public abstract class WorldRendererShadowFastMixin implements ShadowFast.Sink {
   @Shadow
   private ByteBuffer f_70189976;
   @Shadow
   private IntBuffer f_50469851;
   @Shadow
   private int f_15363365;
   @Shadow
   private int f_98982606;
   @Shadow
   private boolean f_19464101;
   @Shadow
   private boolean f_34953432;
   @Shadow
   private double f_64816697;
   @Shadow
   private double f_73645810;
   @Shadow
   private double f_83028655;
   @Shadow
   private int f_76172122;
   @Shadow
   private C_26773790 f_47856750;

   @Override
   public int aetheris$shadowQuadAt() {
      if (this.f_76172122 == 7
         && this.f_34953432
         && !this.f_19464101
         && this.f_15363365 == 0
         && this.f_47856750 == C_90362304.f_70949019
         && this.f_47856750.m_87337626() == 24
         && Double.doubleToRawLongBits(this.f_64816697) == 0L
         && Double.doubleToRawLongBits(this.f_73645810) == 0L
         && Double.doubleToRawLongBits(this.f_83028655) == 0L
         && ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
         && this.f_70189976.order() == ByteOrder.LITTLE_ENDIAN) {
         IntBuffer ints = this.f_50469851;
         return ints.remaining() >= 6 && (this.f_98982606 + 4) * 6 <= ints.limit() ? this.f_98982606 : -1;
      } else {
         return -1;
      }
   }

   @Override
   public void aetheris$shadowQuadPut(int vertex, int[] words) {
      this.f_50469851.put(vertex * 6, words, 0, 24);
      this.f_98982606 = vertex + 4;
   }
}
