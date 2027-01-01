package dev.aetheris.mc189.perf.mixin.particlepack;

import dev.aetheris.mc189.perf.particle.ParticlePack;
import dev.aetheris.mc189.perf.vertex.QuadData;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_74688326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_47540058.class})
public abstract class EntityFXPackMixin extends C_42232651 implements ParticlePack.Source {
   @Shadow
   protected int f_43693292;
   @Shadow
   protected int f_75173843;
   @Shadow
   protected int f_79870834;
   @Shadow
   protected int f_89727493;
   @Shadow
   protected float f_11203543;
   @Shadow
   protected float f_45507822;
   @Shadow
   protected float f_10605225;
   @Shadow
   protected float f_07440167;
   @Shadow
   protected float f_74699285;
   @Shadow
   protected C_74688326 f_58170221;
   @Shadow
   protected float f_76706888;
   @Shadow
   protected float f_34520038;

   private EntityFXPackMixin(C_64041439 world) {
      super(world);
   }

   @Override
   public boolean aetheris$pack(double[] pos, int[] look, int[] age, int[] cell, int i) {
      int x = this.f_43693292;
      int y = this.f_75173843;
      if (x >= -1 && x <= 15 && (y & -16) == 0 && this.f_58170221 == null) {
         look[i * 4] = x + 1 | y << 5;
         this.aetheris$rest(this.f_74699285, pos, look, age, cell, i);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean aetheris$packIcon(double[] pos, int[] look, int[] age, int[] cell, float[] uv, int i, boolean whole) {
      C_74688326 icon = this.f_58170221;
      int o = i * 4;
      if (whole) {
         if (icon == null) {
            return false;
         }

         uv[o] = icon.m_53884276();
         uv[o + 1] = icon.m_69911196();
         uv[o + 2] = icon.m_77620165();
         uv[o + 3] = icon.m_50184343();
      } else if (icon == null) {
         uv[o] = (this.f_43693292 + this.f_76706888 / 4.0F) / 16.0F;
         uv[o + 1] = uv[o] + 0.015609375F;
         uv[o + 2] = (this.f_75173843 + this.f_34520038 / 4.0F) / 16.0F;
         uv[o + 3] = uv[o + 2] + 0.015609375F;
      } else {
         uv[o] = icon.m_13391027(this.f_76706888 / 4.0F * 16.0F);
         uv[o + 1] = icon.m_13391027((this.f_76706888 + 1.0F) / 4.0F * 16.0F);
         uv[o + 2] = icon.m_56635705(this.f_34520038 / 4.0F * 16.0F);
         uv[o + 3] = icon.m_56635705((this.f_34520038 + 1.0F) / 4.0F * 16.0F);
      }

      look[i * 4] = 0;
      this.aetheris$rest(1.0F, pos, look, age, cell, i);
      if (whole) {
         look[i * 4 + 3] = Float.floatToRawIntBits(5.0F);
      }

      return true;
   }

   @Unique
   private void aetheris$rest(float alpha, double[] pos, int[] look, int[] age, int[] cell, int i) {
      int l = i * 4;
      look[l + 1] = QuadData.color(this.f_45507822, this.f_10605225, this.f_07440167, alpha);
      look[l + 3] = Float.floatToRawIntBits(this.f_11203543);
      age[i * 2] = this.f_79870834;
      age[i * 2 + 1] = this.f_89727493;
      int d = i * 6;
      pos[d] = this.f_59999765;
      pos[d + 1] = this.f_78826675;
      pos[d + 2] = this.f_90348373;
      pos[d + 3] = this.f_31030949;
      pos[d + 4] = this.f_88346412;
      pos[d + 5] = this.f_97691941;
      int c = i * 3;
      cell[c] = C_45510667.m_80489169(this.f_78826675);
      cell[c + 1] = C_45510667.m_80489169(this.f_31030949 + this.m_75246573());
      cell[c + 2] = C_45510667.m_80489169(this.f_97691941);
   }
}
