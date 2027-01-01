package dev.aetheris.module;

public final class MapView {
   public static final float NORTH = 180.0F;
   private double rightX;
   private double rightZ;
   private double upX;
   private double upZ;

   public MapView(float yaw) {
      this.turn(yaw);
   }

   public void turn(float yaw) {
      double a = Math.toRadians(yaw);
      this.upX = -Math.sin(a);
      this.upZ = Math.cos(a);
      this.rightX = -this.upZ;
      this.rightZ = this.upX;
   }

   public double worldX(double x, double y) {
      return x * this.rightX - y * this.upX;
   }

   public double worldZ(double x, double y) {
      return x * this.rightZ - y * this.upZ;
   }

   public double pictureX(double dx, double dz) {
      return dx * this.rightX + dz * this.rightZ;
   }

   public double pictureY(double dx, double dz) {
      return -(dx * this.upX + dz * this.upZ);
   }

   public static double toEdge(double x, double y, double half, boolean round) {
      double away = round ? Math.sqrt(x * x + y * y) : Math.max(Math.abs(x), Math.abs(y));
      return away == 0.0 ? Double.MAX_VALUE : half / away;
   }
}
