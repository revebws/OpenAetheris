package dev.aetheris.mc189.skin3d;

import net.minecraft.unmapped.C_67186370;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_96603444;

public final class Plates extends C_67186370 {
   private final float[] faces;

   Plates(C_94760802 part, float[] faces) {
      super(part, 0, 0, 0.0F, 0.0F, 0.0F, 0, 0, 0, 0.0F);
      this.faces = faces;
   }

   public int quads() {
      return this.faces.length / 20;
   }

   public void corners(Plates.Corner to) {
      for (int f = 0; f < this.faces.length; f += 20) {
         float ax = this.faces[f + 10] - this.faces[f + 5];
         float ay = this.faces[f + 11] - this.faces[f + 6];
         float az = this.faces[f + 12] - this.faces[f + 7];
         float bx = this.faces[f] - this.faces[f + 5];
         float by = this.faces[f + 1] - this.faces[f + 6];
         float bz = this.faces[f + 2] - this.faces[f + 7];
         float nx = ay * bz - az * by;
         float ny = az * bx - ax * bz;
         float nz = ax * by - ay * bx;
         float length = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);

         for (int c = f; c < f + 20; c += 5) {
            to.add(this.faces[c], this.faces[c + 1], this.faces[c + 2], this.faces[c + 3], this.faces[c + 4], nx / length, ny / length, nz / length);
         }
      }
   }

   @Override
   public void m_03447835(C_93396801 renderer, float scale) {
      renderer.m_90389466(7, C_90362304.f_56603916);
      this.corners((x, y, z, u, v, nx, ny, nz) -> renderer.m_07150154(x * scale, y * scale, z * scale).m_37170459(u, v).m_53550389(nx, ny, nz).m_27858740());
      C_96603444.m_23865043().m_70070273();
   }

   public interface Corner {
      void add(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8);
   }
}
