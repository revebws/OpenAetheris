package dev.aetheris.mc189.perf.mesh;

final class SineTable {
   static final int SIZE = 65536;

   private SineTable() {
   }

   static float[] of(float[] game, SineTable.Sine sin) {
      if (game != null) {
         if (game.length != 65536) {
            throw new IllegalStateException("MathHelper's sine table has " + game.length + " entries");
         } else {
            return game;
         }
      } else {
         float[] table = new float[65536];

         for (int i = 0; i < 65536; i++) {
            table[i] = (float)Math.sin(i * Math.PI * 2.0 / 65536.0);
            float there = sin.of((i + 0.5F) / 10430.378F);
            if (Float.floatToRawIntBits(there) != Float.floatToRawIntBits(table[i])) {
               throw new IllegalStateException("MathHelper's sine table is gone and its sine differs from the game's at step " + i);
            }
         }

         return table;
      }
   }

   interface Sine {
      float of(float var1);
   }
}
