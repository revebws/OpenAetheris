package net.minecraft.util;

import net.minecraft.unmapped.C_45510667;

public class Vec3i implements Comparable<Vec3i> {
   public static final Vec3i NULL_VECTOR = new Vec3i(0, 0, 0);
   private final int x;
   private final int y;
   private final int z;

   public Vec3i(int x, int y, int z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public Vec3i(double x, double y, double z) {
      this(C_45510667.m_80489169(x), C_45510667.m_80489169(y), C_45510667.m_80489169(z));
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public double distanceSq(double toX, double toY, double toZ) {
      double dx = this.getX() - toX;
      double dy = this.getY() - toY;
      double dz = this.getZ() - toZ;
      return dx * dx + dy * dy + dz * dz;
   }

   public double distanceSqToCenter(double toX, double toY, double toZ) {
      return this.distanceSq(toX - 0.5, toY - 0.5, toZ - 0.5);
   }

   public double distanceSq(Vec3i to) {
      return this.distanceSq(to.getX(), to.getY(), to.getZ());
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof Vec3i v && this.getX() == v.getX() && this.getY() == v.getY() && this.getZ() == v.getZ();
   }

   @Override
   public int hashCode() {
      return (this.getY() + this.getZ() * 31) * 31 + this.getX();
   }

   public int compareTo(Vec3i o) {
      int c = Integer.compare(this.getY(), o.getY());
      if (c == 0) {
         c = Integer.compare(this.getZ(), o.getZ());
      }

      return c != 0 ? c : Integer.compare(this.getX(), o.getX());
   }

   @Override
   public String toString() {
      return "(" + this.getX() + ", " + this.getY() + ", " + this.getZ() + ")";
   }
}
