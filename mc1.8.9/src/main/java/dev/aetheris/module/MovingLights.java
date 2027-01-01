package dev.aetheris.module;

public final class MovingLights {
   public static final int MAX = 16;
   private final double[] lights = new double[64];
   private final double[] distance = new double[16];
   private int count;

   public void clear() {
      this.count = 0;
   }

   public int count() {
      return this.count;
   }

   public void add(double x, double y, double z, double level, double fromCamera) {
      if (level > 0.0) {
         int at = this.count;

         while (at > 0 && this.distance[at - 1] > fromCamera) {
            at--;
         }

         if (at != 16) {
            int moved = Math.min(this.count, 15) - at;
            System.arraycopy(this.lights, at * 4, this.lights, at * 4 + 4, moved * 4);
            System.arraycopy(this.distance, at, this.distance, at + 1, moved);
            this.lights[at * 4] = x;
            this.lights[at * 4 + 1] = y;
            this.lights[at * 4 + 2] = z;
            this.lights[at * 4 + 3] = level;
            this.distance[at] = fromCamera;
            this.count = Math.min(this.count + 1, 16);
         }
      }
   }

   public void relative(double cameraX, double cameraY, double cameraZ, float[] out) {
      for (int i = 0; i < this.count * 4; i += 4) {
         out[i] = (float)(this.lights[i] - cameraX);
         out[i + 1] = (float)(this.lights[i + 1] - cameraY);
         out[i + 2] = (float)(this.lights[i + 2] - cameraZ);
         out[i + 3] = (float)this.lights[i + 3];
      }
   }

   public int raise(int light, double x, double y, double z) {
      int block = light & 65535;
      int most = block;

      for (int i = 0; i < this.count * 4; i += 4) {
         double dx = this.lights[i] - x;
         double dy = this.lights[i + 1] - y;
         double dz = this.lights[i + 2] - z;
         double far = dx * dx + dy * dy + dz * dz;
         if (far < this.lights[i + 3] * this.lights[i + 3]) {
            most = Math.max(most, (int)(16.0 * (this.lights[i + 3] - Math.sqrt(far))));
         }
      }

      return most == block ? light : light & -65536 | Math.min(most, 240);
   }

   public boolean reach(double x, double y, double z) {
      for (int i = 0; i < this.count * 4; i += 4) {
         double dx = this.lights[i] - x;
         double dy = this.lights[i + 1] - y;
         double dz = this.lights[i + 2] - z;
         if (dx * dx + dy * dy + dz * dz < this.lights[i + 3] * this.lights[i + 3]) {
            return true;
         }
      }

      return false;
   }

   public static float towards(float level, float wanted) {
      return level < wanted ? Math.min(level + 4.0F, wanted) : Math.max(level - 4.0F, wanted);
   }
}
