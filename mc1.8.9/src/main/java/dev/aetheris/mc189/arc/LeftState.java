package dev.aetheris.mc189.arc;

import java.util.Arrays;

final class LeftState {
   static final int PLAIN = -1;
   private static final int[] NONE = new int[0];
   static boolean recording;
   private static int[] calls = new int[16];
   private static int callN;
   int factors;
   int alpha;
   int glAlpha;
   float red;
   float green;
   float blue;
   float opacity;

   static void record() {
      callN = 0;
      recording = true;
   }

   static void called(int factors, int alpha) {
      if (callN <= 0 || calls[callN - 2] != factors || calls[callN - 1] != alpha) {
         if (callN == calls.length) {
            calls = Arrays.copyOf(calls, callN * 2);
         }

         calls[callN++] = factors;
         calls[callN++] = alpha;
      }
   }

   void copy(LeftState o) {
      this.factors = o.factors;
      this.alpha = o.alpha;
      this.glAlpha = o.glAlpha;
      this.red = o.red;
      this.green = o.green;
      this.blue = o.blue;
      this.opacity = o.opacity;
   }

   void white() {
      this.red = 1.0F;
      this.green = 1.0F;
      this.blue = 1.0F;
      this.opacity = 1.0F;
   }

   void body(LeftState.Body b) {
      int[] c = b.blend;

      for (int i = 0; i < c.length; i += 2) {
         this.call(c[i], c[i + 1]);
      }

      this.red = b.red;
      this.green = b.green;
      this.blue = b.blue;
      this.opacity = b.opacity;
   }

   private void call(int f, int a) {
      if (f != this.factors || a != -1 && a != this.alpha) {
         this.factors = f;
         if (a != -1) {
            this.alpha = a;
         }

         this.glAlpha = a == -1 ? f : a;
      }
   }

   void set(LeftState.Target t) {
      t.blend(this.factors, this.alpha);
      if (t.alpha() != this.glAlpha) {
         t.alpha(this.glAlpha);
      }

      t.color(this.red, this.green, this.blue, this.opacity);
   }

   static final class Body {
      private int[] blend = LeftState.NONE;
      private float red = 1.0F;
      private float green = 1.0F;
      private float blue = 1.0F;
      private float opacity = 1.0F;

      void recorded(float r, float g, float b, float a) {
         LeftState.recording = false;
         this.blend = LeftState.callN == 0 ? LeftState.NONE : Arrays.copyOf(LeftState.calls, LeftState.callN);
         this.red = r;
         this.green = g;
         this.blue = b;
         this.opacity = a;
      }

      boolean same(LeftState.Body o) {
         return Arrays.equals(this.blend, o.blend) && this.red == o.red && this.green == o.green && this.blue == o.blue && this.opacity == o.opacity;
      }
   }

   interface Target {
      void read(LeftState var1);

      void blend(int var1, int var2);

      int alpha();

      void alpha(int var1);

      void color(float var1, float var2, float var3, float var4);
   }
}
