package dev.aetheris.mc189.skin3d;

import dev.aetheris.mc189.arc.PartModels;
import dev.aetheris.render.SkinPlates;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_94760802;

public final class SolidSkin {
   private static final SkinPlates.Part[] PARTS = SkinPlates.Part.values();
   private final C_94760802[] parts = new C_94760802[PARTS.length];
   private final int quads;
   int used;
   private boolean freed;

   SolidSkin(float[][] faces) {
      int sum = 0;

      for (int i = 0; i < this.parts.length; i++) {
         C_94760802 part = new C_94760802(new C_36076665() {});
         if (faces[i].length > 0) {
            Plates plates = new Plates(part, faces[i]);
            part.f_14203554.add(plates);
            sum += plates.quads();
         }

         this.parts[i] = part;
      }

      this.quads = sum;
   }

   static long[] visible(int[] argb, int width, int height) {
      return SkinPlates.visible(argb, width, height);
   }

   static float[][] faces(long[] visible, boolean slim) {
      float[][] faces = new float[PARTS.length][];

      for (int i = 0; i < faces.length; i++) {
         faces[i] = SkinPlates.faces(visible, PARTS[i], slim);
      }

      return faces;
   }

   public int quads() {
      return this.quads;
   }

   public C_94760802 part(int i) {
      return this.parts[i];
   }

   public boolean freed() {
      return this.freed;
   }

   public void into(C_06682593 model, C_94760802[] before) {
      before[0] = model.f_30250628;
      before[1] = model.f_08571954;
      before[2] = model.f_22594474;
      before[3] = model.f_44236273;
      before[4] = model.f_35872832;
      before[5] = model.f_41496863;

      for (int i = 0; i < this.parts.length; i++) {
         C_94760802 from = before[i];
         C_94760802 to = this.parts[i];
         to.f_44206281 = from.f_44206281;
         to.f_98170859 = from.f_98170859;
         to.m_01183734(from.f_79022849, from.f_84162593, from.f_99846060);
      }

      put(model, this.parts);
   }

   public static void put(C_06682593 model, C_94760802[] parts) {
      model.f_30250628 = parts[0];
      model.f_08571954 = parts[1];
      model.f_22594474 = parts[2];
      model.f_44236273 = parts[3];
      model.f_35872832 = parts[4];
      model.f_41496863 = parts[5];
   }

   void free() {
      this.freed = true;

      for (C_94760802 part : this.parts) {
         PartModels.free(part);
      }
   }

   public interface Wearer {
      SolidSkin aetheris$solid();

      void aetheris$solid(SolidSkin var1);
   }
}
