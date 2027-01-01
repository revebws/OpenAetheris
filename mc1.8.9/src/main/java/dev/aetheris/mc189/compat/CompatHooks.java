package dev.aetheris.mc189.compat;

import dev.aetheris.mc189.perf.alloc.CutAlloc;
import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class CompatHooks {
   private static final boolean SCRATCH = CutAlloc.COMPAT_SCRATCH;
   private static final float[] F4 = new float[4];
   private static final float[] F16 = new float[16];
   private static final double[] D16 = new double[16];

   private CompatHooks() {
   }

   public static void off(CallbackInfo ci) {
      if (CompatGl.glOff) {
         ci.cancel();
      }
   }

   private static boolean scratch() {
      return SCRATCH && Minecraft.m_20213497().m_33616981();
   }

   private static float[] floatArray(int n) {
      if (scratch()) {
         if (n == 4) {
            return F4;
         }

         if (n == 16) {
            return F16;
         }
      }

      return new float[n];
   }

   public static float[] floats(FloatBuffer b, int n) {
      float[] v = floatArray(n);
      int p = b.position();
      int m = Math.min(n, b.limit() - p);

      for (int i = 0; i < m; i++) {
         v[i] = b.get(p + i);
      }

      for (int i = Math.max(m, 0); i < n; i++) {
         v[i] = 0.0F;
      }

      return v;
   }

   public static float[] floats(DoubleBuffer b, int n) {
      float[] v = floatArray(n);
      int p = b.position();
      int m = Math.min(n, b.limit() - p);

      for (int i = 0; i < m; i++) {
         v[i] = (float)b.get(p + i);
      }

      for (int i = Math.max(m, 0); i < n; i++) {
         v[i] = 0.0F;
      }

      return v;
   }

   public static float[] floats(IntBuffer b, int n, boolean color) {
      float[] v = floatArray(n);
      int p = b.position();
      int m = Math.min(n, b.limit() - p);

      for (int i = 0; i < m; i++) {
         v[i] = color ? (float)((2.0 * b.get(p + i) + 1.0) / 4.294967295E9) : b.get(p + i);
      }

      for (int i = Math.max(m, 0); i < n; i++) {
         v[i] = 0.0F;
      }

      return v;
   }

   public static double[] doubles(FloatBuffer b) {
      double[] v = scratch() ? D16 : new double[16];
      int p = b.position();

      for (int i = 0; i < 16; i++) {
         v[i] = b.get(p + i);
      }

      return v;
   }

   public static double[] doubles(DoubleBuffer b) {
      double[] v = scratch() ? D16 : new double[16];
      int p = b.position();

      for (int i = 0; i < 16; i++) {
         v[i] = b.get(p + i);
      }

      return v;
   }

   public static float ub(byte c) {
      return (c & 255) / 255.0F;
   }

   public static float sb(byte c) {
      return (2 * c + 1) / 255.0F;
   }

   public static void deleteTextures(IntBuffer b) {
      for (int i = b.position(); i < b.limit(); i++) {
         CompatRecorder.deleteTexture(b.get(i));
      }
   }

   public static void callLists(ByteBuffer b) {
      IntBuffer ids = IntBuffer.allocate(b.remaining());

      for (int i = b.position(); i < b.limit(); i++) {
         ids.put(b.get(i) & 255);
      }

      ids.flip();
      CompatRecorder.callLists(ids);
   }

   public static void callLists(ShortBuffer b) {
      IntBuffer ids = IntBuffer.allocate(b.remaining());

      for (int i = b.position(); i < b.limit(); i++) {
         ids.put(b.get(i) & '\uffff');
      }

      ids.flip();
      CompatRecorder.callLists(ids);
   }
}
