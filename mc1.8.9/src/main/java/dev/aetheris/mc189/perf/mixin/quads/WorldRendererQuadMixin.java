package dev.aetheris.mc189.perf.mixin.quads;

import dev.aetheris.mc189.perf.vertex.QuadWriter;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_93396801.class})
public abstract class WorldRendererQuadMixin implements QuadWriter.Sink {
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
   @Unique
   private int[] aetheris$particle;
   @Unique
   private int[] aetheris$background;

   @Override
   public int[] aetheris$quad(boolean particle) {
      if (this.f_76172122 != 7
         || !this.f_34953432
         || this.f_19464101
         || this.f_15363365 != 0
         || this.f_64816697 != 0.0
         || this.f_73645810 != 0.0
         || this.f_83028655 != 0.0
         || this.f_70189976.order() != ByteOrder.LITTLE_ENDIAN) {
         return null;
      } else if ((this.f_98982606 + 5) * (particle ? 7 : 4) > this.f_50469851.limit()) {
         return null;
      } else if (particle) {
         if (this.f_47856750 == C_90362304.f_53443463 && this.f_47856750.m_87337626() == 28) {
            if (this.aetheris$particle == null) {
               this.aetheris$particle = new int[28];
            }

            return this.aetheris$particle;
         } else {
            return null;
         }
      } else if (this.f_47856750 == C_90362304.f_58409821 && this.f_47856750.m_87337626() == 16) {
         if (this.aetheris$background == null) {
            this.aetheris$background = new int[16];
         }

         return this.aetheris$background;
      } else {
         return null;
      }
   }

   @Override
   public void aetheris$append(int[] data) {
      this.f_50469851.put(this.f_98982606 * (data.length / 4), data);
      this.f_98982606 += 4;
   }
}
