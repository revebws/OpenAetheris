package dev.aetheris.mc189.skin3d;

import dev.aetheris.mc189.arc.PartModels;
import dev.aetheris.render.SkinPlates;
import java.util.Arrays;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_94760802;

public final class SolidSkin {
   private final C_94760802 hat = new C_94760802(new C_36076665() {});
   private final int quads;
   private boolean freed;

   SolidSkin(float[][] faces) {
      Plates plates = new Plates(this.hat, faces[0]);
      this.hat.f_14203554.add(plates);
      this.quads = plates.quads();
   }

   static float[][] faces(long[] visible, boolean slim) {
      return new float[][]{SkinPlates.faces(visible, SkinPlates.Part.HAT, slim)};
   }

   static long[] visible(int[] argb, int width, int height) {
      return height * 2 == width ? SkinPlates.visible(Arrays.copyOf(argb, width * width), width, width) : SkinPlates.visible(argb, width, height);
   }

   public int quads() {
      return this.quads;
   }

   public boolean freed() {
      return this.freed;
   }

   public C_94760802 into(C_82280655 model) {
      C_94760802 own = model.f_30250628;
      this.hat.f_44206281 = own.f_44206281;
      this.hat.f_98170859 = own.f_98170859;
      this.hat.m_01183734(own.f_79022849, own.f_84162593, own.f_99846060);
      model.f_30250628 = this.hat;
      return own;
   }

   void free() {
      this.freed = true;
      PartModels.free(this.hat);
   }

   public interface Wearer {
      SolidSkin aetheris$solid();

      void aetheris$solid(SolidSkin var1);
   }
}
