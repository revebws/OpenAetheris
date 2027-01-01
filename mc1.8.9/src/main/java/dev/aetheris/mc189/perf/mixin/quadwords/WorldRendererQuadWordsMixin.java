package dev.aetheris.mc189.perf.mixin.quadwords;

import dev.aetheris.mc189.perf.vertex.QuadWords;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_93396801.class})
public abstract class WorldRendererQuadWordsMixin implements QuadWords.Sink {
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
   public boolean aetheris$takesWords(C_26773790 format, int vertices) {
      if (this.f_47856750 == format
         && this.f_76172122 == 7
         && this.f_34953432
         && !this.f_19464101
         && this.f_15363365 == 0
         && Double.doubleToRawLongBits(this.f_64816697) == 0L
         && Double.doubleToRawLongBits(this.f_73645810) == 0L
         && Double.doubleToRawLongBits(this.f_83028655) == 0L
         && ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
         && this.f_70189976.order() == ByteOrder.LITTLE_ENDIAN) {
         int bytes = format.m_87337626();
         return this.f_50469851.remaining() >= bytes && (this.f_98982606 + vertices + 1) * (bytes >> 2) <= this.f_50469851.limit();
      } else {
         return false;
      }
   }

   @Override
   public void aetheris$putWords(int[] words, int count, int vertices) {
      this.f_50469851.put(this.f_98982606 * (this.f_47856750.m_87337626() >> 2), words, 0, count);
      this.f_98982606 += vertices;
   }
}
