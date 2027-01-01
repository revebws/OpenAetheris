package dev.aetheris.mc189.arc;

public interface CapFastPart {
   CapFastPart.PartMemo aetheris$capMemo();

   public static final class PartMemo {
      float az = Float.NaN;
      float ay = Float.NaN;
      float ax = Float.NaN;
      double q00;
      double q01;
      double q02;
      double q10;
      double q11;
      double q12;
      double q20;
      double q21;
      double q22;
      int gModel;
      int gTexture = -1;
      int gFlags;
      int gEpoch = -1;
      InstanceGroups.Group group;
      int pairedModel;
      int pairedGen = -1;
      int pairedFor;
      int pairCall;
      InstanceGroups.Group pairBase;

      void product(double cz, double sz, double cy, double sy, double cx, double sx) {
         double syx = sy * sx;
         double syc = sy * cx;
         this.q00 = cz * cy;
         this.q01 = -sz * cx + cz * syx;
         this.q02 = sz * sx + cz * syc;
         this.q10 = sz * cy;
         this.q11 = cz * cx + sz * syx;
         this.q12 = -cz * sx + sz * syc;
         this.q20 = -sy;
         this.q21 = cy * sx;
         this.q22 = cy * cx;
      }
   }
}
