package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.perf.mixin.arcentity.RenderItemArcEntityInvoker;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.List;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_62577213;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94760802;

public final class EntityCapture {
   public static final EntityCapture MAIN = new EntityCapture(false);
   static EntityCapture HELPER;
   public final boolean helper;
   public boolean capturing;
   public static boolean glOff;
   public static boolean noVanilla;
   boolean aborted;
   String abortReason;
   public static final boolean BUILTIN_AB = Boolean.getBoolean("aetheris.diag.builtinAB");
   public static final boolean MOBS_AB = Boolean.getBoolean("aetheris.diag.mobsAB");
   public static final boolean TILE_SKULLS_AB = Boolean.getBoolean("aetheris.diag.tileSkullsAB");
   public static final boolean GLINT_AB = Boolean.getBoolean("aetheris.diag.glintAB");
   public static final boolean AB = BUILTIN_AB || MOBS_AB || TILE_SKULLS_AB || GLINT_AB;
   private static final boolean BUILTIN = !"false".equalsIgnoreCase(System.getProperty("aetheris.arcentity.builtin"));
   static boolean abOn;
   private static boolean builtinOn = BUILTIN && !BUILTIN_AB;
   private static int abRow;
   private int builtinDepth;
   private static long builtinItems;
   private static long rowCaptured;
   private static long rowAborts;
   private static long rowVanilla;
   private boolean suspended;
   public boolean blend;
   public boolean depthMask = true;
   public boolean lighting;
   public boolean alphaTest;
   public boolean cull;
   public int activeTexture = 33984;
   public int blendSrc = 1;
   public int blendDst;
   public int blendAlpha = 65536;
   public int depthFunc = 513;
   public float lightS = 240.0F;
   public float lightT = 240.0F;
   static boolean glintOn;
   private static final float[] GLINT_A = new float[16];
   private static final double[] GLINT_W = new double[8];
   private static int glintKinds;
   private double glintS;
   private boolean glint;
   private int glintMesh;
   private int glintRgba;
   private final int[] GLINT_SEEN = new int[512];
   private int glintSeen;
   private boolean texMode;
   private double u00;
   private double u01;
   private double u02;
   private double u10;
   private double u11;
   private double u12;
   private final double[] TSTACK = new double[24];
   private int tdepth;
   private int colRgba = -1;
   private int texture = -1;
   private int lod0Texture;
   private boolean overlay;
   private int overlayRgba;
   private double m00;
   private double m01;
   private double m02;
   private double m03;
   private double m10;
   private double m11;
   private double m12;
   private double m13;
   private double m20;
   private double m21;
   private double m22;
   private double m23;
   private static final int MAX_DEPTH = 64;
   private final double[] STACK = new double[768];
   private int depth;
   private int[] stage = new int[4096];
   private InstanceGroups.Group[] stageGroup = new InstanceGroups.Group[256];
   private int staged;
   int budget;
   public int serial;
   float alphaRef = 0.1F;
   private final int[] stageKey;
   private boolean dFast;
   private int dFlags;
   private int dColour;
   private int dOver;
   private int dLight;
   private int dIflags;
   private int pairCall;
   private InstanceGroups.Group[] shadowGroups = new InstanceGroups.Group[16];
   private int shadowed;
   private final ModelDirect.Snapshot pairSnap = new ModelDirect.Snapshot();
   private static final int[] EQUALS_RECORD = new int[16];
   private int savedGlintKinds;
   private int savedGlintSeen;
   private final float[] SAVED_GLINT_A = new float[16];
   private final double[] SAVED_GLINT_W = new double[8];
   private final int[] SAVED_GLINT_SEEN = new int[512];
   private GroupMemo.Groups memo;
   private int memoAt;

   public static EntityCapture ctx() {
      return ParallelEntities.ON && ParallelEntities.window && Thread.currentThread() == ParallelEntities.helperThread ? HELPER : MAIN;
   }

   public boolean isHelper() {
      return ParallelEntities.ON && this.helper;
   }

   public static EntityCapture recording() {
      if (ParallelEntities.ON && ParallelEntities.window) {
         return windowRecording();
      } else {
         return MAIN.capturing ? MAIN : null;
      }
   }

   public static boolean clientRecording() {
      EntityCapture c = recording();
      return c != null && !c.isHelper();
   }

   private static EntityCapture windowRecording() {
      if (Thread.currentThread() != ParallelEntities.helperThread) {
         return MAIN.capturing ? MAIN : null;
      } else {
         EntityCapture c = HELPER;
         if (!c.capturing) {
            c.abort("hooked call outside the recording");
         }

         return c;
      }
   }

   void forceStop() {
      this.capturing = false;
   }

   static void createHelper() {
      HELPER = new EntityCapture(true);
   }

   private EntityCapture(boolean helper) {
      this.helper = helper;
      this.stageKey = helper ? new int[768] : null;
   }

   boolean run(C_53593123<C_42232651> render, C_42232651 entity, double x, double y, double z, float yaw, float partialTicks) {
      this.begin();
      this.memo = GroupMemo.on && !this.isHelper() ? ((GroupMemo.Holder)entity).aetheris$groupMemo() : null;
      this.memoAt = 0;

      try {
         render.m_58971924(entity, x, y, z, yaw, partialTicks);
      } finally {
         this.stop();
      }

      return this.finish();
   }

   boolean runApart(C_53593123<C_42232651> render, C_42232651 entity, double x, double y, double z, float partialTicks, ModelDirect.Snapshot out) {
      this.begin();
      this.memo = null;

      try {
         render.m_58971924(entity, x, y, z, entity.f_80130373, partialTicks);
      } finally {
         this.stop();
      }

      if (!this.aborted && this.depth != 0) {
         this.abort("unbalanced matrix stack");
      }

      out.count = this.takeBack(0, out);
      return !this.aborted;
   }

   boolean runTile(C_62577213<C_40735137> renderer, C_40735137 te, double x, double y, double z, float partialTicks) {
      this.begin();
      this.builtinDepth = 1;

      try {
         renderer.m_72070956(te, x, y, z, partialTicks, -1);
      } finally {
         this.stop();
      }

      return this.finish();
   }

   private void begin() {
      this.capturing = true;
      this.aborted = false;
      this.depth = 0;
      this.m00 = 1.0;
      this.m01 = 0.0;
      this.m02 = 0.0;
      this.m03 = 0.0;
      this.m10 = 0.0;
      this.m11 = 1.0;
      this.m12 = 0.0;
      this.m13 = 0.0;
      this.m20 = 0.0;
      this.m21 = 0.0;
      this.m22 = 1.0;
      this.m23 = 0.0;
      this.colRgba = -1;
      this.texture = -1;
      this.lod0Texture = 0;
      this.overlay = false;
      this.staged = 0;
      this.builtinDepth = 0;
      this.glint = false;
      this.glintSeen = 0;
      this.texMode = false;
      this.serial++;
      if (ModelDirect.CHECK) {
         ModelDirect.resetCheck();
      }
   }

   private void stop() {
      this.capturing = false;
      this.suspended = false;
      this.memo = null;
      if (CaptureFast.ON && !this.isHelper()) {
         CaptureFast.clearMemo();
      }
   }

   private boolean finish() {
      if (!this.aborted && this.depth != 0) {
         this.abort("unbalanced matrix stack");
      }

      if (this.isHelper()) {
         return !this.aborted;
      } else if (CaptureFast.ON) {
         InstanceGroups.Group[] sg = this.stageGroup;
         if (ParallelEntities.CHECK && ParallelEntities.sinkOn && !this.aborted) {
            ParallelEntities.sink(sg, this.staged);
         }

         if (!this.aborted) {
            if (OverlayDraw.CHECK) {
               this.shadowed = 0;
            }

            if (EntitySort.live()) {
               EntitySort.join(sg, this.staged);
            }

            this.budget = this.budget - this.staged;
            this.staged = 0;
            return true;
         } else {
            for (int i = this.staged - 1; i >= 0; i--) {
               sg[i].count--;
            }

            this.staged = 0;
            if (OverlayDraw.CHECK) {
               this.dropShadows();
            }

            return false;
         }
      } else if (this.aborted) {
         this.staged = 0;
         return false;
      } else {
         int[] s = this.stage;

         for (int i = 0; i < this.staged; i++) {
            this.stageGroup[i].add(s, i * 16);
         }

         if (EntitySort.live()) {
            EntitySort.join(this.stageGroup, this.staged);
         }

         Arrays.fill(this.stageGroup, 0, this.staged, null);
         this.budget = this.budget - this.staged;
         this.staged = 0;
         return true;
      }
   }

   public void blendFactors(int src, int dst, int alpha) {
      this.blendSrc = src;
      this.blendDst = dst;
      this.blendAlpha = alpha;
      if (LeftState.recording) {
         LeftState.called(src << 16 | dst, alpha);
      }
   }

   public void blendFactors(int src, int dst) {
      this.blendSrc = src;
      this.blendDst = dst;
      if (LeftState.recording) {
         LeftState.called(src << 16 | dst, -1);
      }
   }

   public void end() {
      this.capturing = false;
      if (HoloSkip.CHECK && HoloSkip.pending && !this.isHelper()) {
         HoloSkip.atName();
      }
   }

   public boolean aborted() {
      return this.aborted;
   }

   public void suspend() {
      if (this.capturing) {
         this.capturing = false;
         this.suspended = true;
      }
   }

   public void resume() {
      if (this.suspended) {
         this.suspended = false;
         this.capturing = true;
      }
   }

   public void abort(String why) {
      if (!this.aborted) {
         this.aborted = true;
         this.abortReason = why;
      }
   }

   public void push() {
      if (this.texMode) {
         this.texPush();
      } else if (this.depth == 64) {
         this.abort("matrix stack overflow");
      } else {
         int o = this.depth * 12;
         double[] st = this.STACK;
         st[o] = this.m00;
         st[o + 1] = this.m01;
         st[o + 2] = this.m02;
         st[o + 3] = this.m03;
         st[o + 4] = this.m10;
         st[o + 5] = this.m11;
         st[o + 6] = this.m12;
         st[o + 7] = this.m13;
         st[o + 8] = this.m20;
         st[o + 9] = this.m21;
         st[o + 10] = this.m22;
         st[o + 11] = this.m23;
         this.depth++;
      }
   }

   public void pop() {
      if (this.texMode) {
         this.texPop();
      } else if (this.depth == 0) {
         this.abort("matrix stack underflow");
      } else {
         this.depth--;
         int o = this.depth * 12;
         double[] st = this.STACK;
         this.m00 = st[o];
         this.m01 = st[o + 1];
         this.m02 = st[o + 2];
         this.m03 = st[o + 3];
         this.m10 = st[o + 4];
         this.m11 = st[o + 5];
         this.m12 = st[o + 6];
         this.m13 = st[o + 7];
         this.m20 = st[o + 8];
         this.m21 = st[o + 9];
         this.m22 = st[o + 10];
         this.m23 = st[o + 11];
      }
   }

   public void translate(double x, double y, double z) {
      if (this.texMode) {
         this.u02 = this.u02 + (this.u00 * x + this.u01 * y);
         this.u12 = this.u12 + (this.u10 * x + this.u11 * y);
      } else {
         this.m03 = this.m03 + (this.m00 * x + this.m01 * y + this.m02 * z);
         this.m13 = this.m13 + (this.m10 * x + this.m11 * y + this.m12 * z);
         this.m23 = this.m23 + (this.m20 * x + this.m21 * y + this.m22 * z);
      }
   }

   public void scale(double x, double y, double z) {
      if (this.texMode) {
         this.u00 *= x;
         this.u10 *= x;
         this.u01 *= y;
         this.u11 *= y;
      } else {
         this.m00 *= x;
         this.m10 *= x;
         this.m20 *= x;
         this.m01 *= y;
         this.m11 *= y;
         this.m21 *= y;
         this.m02 *= z;
         this.m12 *= z;
         this.m22 *= z;
      }
   }

   public void rotate(float angle, float x, float y, float z) {
      double c;
      double s;
      if (CaptureFast.ON && !this.isHelper()) {
         int t = CaptureFast.trig(angle);
         c = CaptureFast.cos(t);
         s = CaptureFast.sin(t);
      } else {
         double a = Math.toRadians(angle);
         c = Math.cos(a);
         s = Math.sin(a);
      }

      if (this.texMode) {
         if (x == 0.0F && y == 0.0F && z == 1.0F) {
            double a0 = this.u00;
            double a1 = this.u01;
            this.u00 = a0 * c + a1 * s;
            this.u01 = -a0 * s + a1 * c;
            a0 = this.u10;
            a1 = this.u11;
            this.u10 = a0 * c + a1 * s;
            this.u11 = -a0 * s + a1 * c;
         } else {
            this.abort("texture matrix rotation");
         }
      } else {
         if (x == 0.0F && y == 0.0F && z == 1.0F) {
            this.rotateAxis(2, c, s);
         } else if (x == 0.0F && y == 1.0F && z == 0.0F) {
            this.rotateAxis(1, c, s);
         } else if (x == 1.0F && y == 0.0F && z == 0.0F) {
            this.rotateAxis(0, c, s);
         } else {
            double len = Math.sqrt((double)x * x + (double)y * y + (double)z * z);
            if (len == 0.0) {
               return;
            }

            double ux = x / len;
            double uy = y / len;
            double uz = z / len;
            double t = 1.0 - c;
            this.mulRot(
               ux * ux * t + c,
               ux * uy * t - uz * s,
               ux * uz * t + uy * s,
               uy * ux * t + uz * s,
               uy * uy * t + c,
               uy * uz * t - ux * s,
               uz * ux * t - uy * s,
               uz * uy * t + ux * s,
               uz * uz * t + c
            );
         }
      }
   }

   void rotateAxis(int axis, double c, double s) {
      if (RotAxis.CHECK) {
         RotAxis.check(axis, c, s, this.m00, this.m01, this.m02, this.m10, this.m11, this.m12, this.m20, this.m21, this.m22);
      }

      if (!RotAxis.on) {
         if (axis == 2) {
            this.mulRot(c, -s, 0.0, s, c, 0.0, 0.0, 0.0, 1.0);
         } else if (axis == 1) {
            this.mulRot(c, 0.0, s, 0.0, 1.0, 0.0, -s, 0.0, c);
         } else {
            this.mulRot(1.0, 0.0, 0.0, 0.0, c, -s, 0.0, s, c);
         }
      } else {
         if (axis == 2) {
            double a0 = this.m00;
            double a1 = this.m01;
            this.m00 = a0 * c + a1 * s;
            this.m01 = a0 * -s + a1 * c;
            a0 = this.m10;
            a1 = this.m11;
            this.m10 = a0 * c + a1 * s;
            this.m11 = a0 * -s + a1 * c;
            a0 = this.m20;
            a1 = this.m21;
            this.m20 = a0 * c + a1 * s;
            this.m21 = a0 * -s + a1 * c;
         } else if (axis == 1) {
            double a0 = this.m00;
            double a2 = this.m02;
            this.m00 = a0 * c + a2 * -s;
            this.m02 = a0 * s + a2 * c;
            a0 = this.m10;
            a2 = this.m12;
            this.m10 = a0 * c + a2 * -s;
            this.m12 = a0 * s + a2 * c;
            a0 = this.m20;
            a2 = this.m22;
            this.m20 = a0 * c + a2 * -s;
            this.m22 = a0 * s + a2 * c;
         } else {
            double a1 = this.m01;
            double a2 = this.m02;
            this.m01 = a1 * c + a2 * s;
            this.m02 = a1 * -s + a2 * c;
            a1 = this.m11;
            a2 = this.m12;
            this.m11 = a1 * c + a2 * s;
            this.m12 = a1 * -s + a2 * c;
            a1 = this.m21;
            a2 = this.m22;
            this.m21 = a1 * c + a2 * s;
            this.m22 = a1 * -s + a2 * c;
         }
      }
   }

   void matrixTo(double[] out) {
      out[0] = this.m00;
      out[1] = this.m01;
      out[2] = this.m02;
      out[3] = this.m03;
      out[4] = this.m10;
      out[5] = this.m11;
      out[6] = this.m12;
      out[7] = this.m13;
      out[8] = this.m20;
      out[9] = this.m21;
      out[10] = this.m22;
      out[11] = this.m23;
   }

   private void mulRot(double r00, double r01, double r02, double r10, double r11, double r12, double r20, double r21, double r22) {
      double a0 = this.m00;
      double a1 = this.m01;
      double a2 = this.m02;
      this.m00 = a0 * r00 + a1 * r10 + a2 * r20;
      this.m01 = a0 * r01 + a1 * r11 + a2 * r21;
      this.m02 = a0 * r02 + a1 * r12 + a2 * r22;
      a0 = this.m10;
      a1 = this.m11;
      a2 = this.m12;
      this.m10 = a0 * r00 + a1 * r10 + a2 * r20;
      this.m11 = a0 * r01 + a1 * r11 + a2 * r21;
      this.m12 = a0 * r02 + a1 * r12 + a2 * r22;
      a0 = this.m20;
      a1 = this.m21;
      a2 = this.m22;
      this.m20 = a0 * r00 + a1 * r10 + a2 * r20;
      this.m21 = a0 * r01 + a1 * r11 + a2 * r21;
      this.m22 = a0 * r02 + a1 * r12 + a2 * r22;
   }

   private void rotateZYX(CapFastPart.PartMemo q) {
      this.mulRot(q.q00, q.q01, q.q02, q.q10, q.q11, q.q12, q.q20, q.q21, q.q22);
   }

   private void partRotation(CapFastPart.PartMemo q, float az, float ay, float ax) {
      if (q.az != az || q.ay != ay || q.ax != ax) {
         q.az = az;
         q.ay = ay;
         q.ax = ax;
         if (this.isHelper()) {
            helperRotation(q, az, ay, ax);
         } else {
            float k = 180.0F / (float)Math.PI;
            double cz = 1.0;
            double sz = 0.0;
            double cy = 1.0;
            double sy = 0.0;
            double cx = 1.0;
            double sx = 0.0;
            if (az != 0.0F) {
               int t = CaptureFast.trig(az * (180.0F / (float)Math.PI));
               cz = CaptureFast.cos(t);
               sz = CaptureFast.sin(t);
            }

            if (ay != 0.0F) {
               int t = CaptureFast.trig(ay * (180.0F / (float)Math.PI));
               cy = CaptureFast.cos(t);
               sy = CaptureFast.sin(t);
            }

            if (ax != 0.0F) {
               int t = CaptureFast.trig(ax * (180.0F / (float)Math.PI));
               cx = CaptureFast.cos(t);
               sx = CaptureFast.sin(t);
            }

            q.product(cz, sz, cy, sy, cx, sx);
         }
      }
   }

   private static void helperRotation(CapFastPart.PartMemo q, float az, float ay, float ax) {
      float k = 180.0F / (float)Math.PI;
      double z = az != 0.0F ? Math.toRadians(az * (180.0F / (float)Math.PI)) : 0.0;
      double y = ay != 0.0F ? Math.toRadians(ay * (180.0F / (float)Math.PI)) : 0.0;
      double x = ax != 0.0F ? Math.toRadians(ax * (180.0F / (float)Math.PI)) : 0.0;
      q.product(Math.cos(z), Math.sin(z), Math.cos(y), Math.sin(y), Math.cos(x), Math.sin(x));
   }

   public void multMatrix(FloatBuffer b) {
      if (this.texMode) {
         this.abort("texture multMatrix");
      } else {
         int p = b.position();
         if (b.get(p + 3) == 0.0F && b.get(p + 7) == 0.0F && b.get(p + 11) == 0.0F && b.get(p + 15) == 1.0F) {
            double r00 = b.get(p);
            double r10 = b.get(p + 1);
            double r20 = b.get(p + 2);
            double r01 = b.get(p + 4);
            double r11 = b.get(p + 5);
            double r21 = b.get(p + 6);
            double r02 = b.get(p + 8);
            double r12 = b.get(p + 9);
            double r22 = b.get(p + 10);
            double tx = b.get(p + 12);
            double ty = b.get(p + 13);
            double tz = b.get(p + 14);
            this.translate(tx, ty, tz);
            this.mulRot(r00, r01, r02, r10, r11, r12, r20, r21, r22);
         } else {
            this.abort("projective multMatrix");
         }
      }
   }

   public void matrixMode(int mode) {
      if (mode == 5888) {
         this.texMode = false;
      } else if (mode == 5890 && this.glint) {
         this.texMode = true;
      } else {
         this.abort("texture or projection matrix");
      }
   }

   public void loadIdentity() {
      if (this.texMode) {
         this.texIdentity();
      } else {
         this.abort("loadIdentity");
      }
   }

   private void texIdentity() {
      this.u00 = 1.0;
      this.u01 = 0.0;
      this.u02 = 0.0;
      this.u10 = 0.0;
      this.u11 = 1.0;
      this.u12 = 0.0;
   }

   private void texPush() {
      if (this.tdepth == this.TSTACK.length / 6) {
         this.abort("texture matrix stack overflow");
      } else {
         int o = this.tdepth * 6;
         this.TSTACK[o] = this.u00;
         this.TSTACK[o + 1] = this.u01;
         this.TSTACK[o + 2] = this.u02;
         this.TSTACK[o + 3] = this.u10;
         this.TSTACK[o + 4] = this.u11;
         this.TSTACK[o + 5] = this.u12;
         this.tdepth++;
      }
   }

   private void texPop() {
      if (this.tdepth == 0) {
         this.abort("texture matrix stack underflow");
      } else {
         this.tdepth--;
         int o = this.tdepth * 6;
         this.u00 = this.TSTACK[o];
         this.u01 = this.TSTACK[o + 1];
         this.u02 = this.TSTACK[o + 2];
         this.u10 = this.TSTACK[o + 3];
         this.u11 = this.TSTACK[o + 4];
         this.u12 = this.TSTACK[o + 5];
      }
   }

   public void color(float r, float g, float b, float a) {
      this.colRgba = rgba(r, g, b, a);
   }

   public void bindTexture(int glName) {
      this.texture = glName;
   }

   public void glBound(int glName) {
      if (this.capturing && this.activeTexture == 33984) {
         this.texture = glName;
      }
   }

   public void immediateDraw() {
      if (this.isHelper()) {
         ParallelEntities.refuseShared("immediate-mode draw");
      }

      this.abort("immediate-mode draw");
   }

   public void boundWithoutGl(int glName) {
      if (this.capturing && this.activeTexture == 33984) {
         this.texture = glName;
      }
   }

   public void blurMipmap(int glName, boolean blur, boolean mipmap) {
      if (!blur && !mipmap) {
         this.lod0Texture = glName;
      } else {
         this.abort("setBlurMipmap other than (false, false)");
      }
   }

   public void restoreBlurMipmap() {
      this.lod0Texture = 0;
   }

   public void overlay(float r, float g, float b, float a) {
      this.overlay = true;
      this.overlayRgba = rgba(r, g, b, a);
   }

   public void clearOverlay() {
      this.overlay = false;
   }

   public void part(C_94760802 m, float scale) {
      if (!m.f_98170859 && m.f_44206281) {
         int model = this.isHelper() ? ModelBake.baked(m) : ModelBake.part(m, scale);
         if (model < 0) {
            this.abort("part not baked");
         } else if (CaptureFast.ON) {
            this.partFast(m, model, scale);
         } else {
            this.translate(m.f_45650245, m.f_31509258, m.f_92520601);
            List<C_94760802> children = m.f_81293605;
            if (m.f_15806199 != 0.0F || m.f_79014262 != 0.0F || m.f_52640217 != 0.0F) {
               this.push();
               this.translate(m.f_79022849 * scale, m.f_84162593 * scale, m.f_99846060 * scale);
               if (m.f_52640217 != 0.0F) {
                  this.rotate(m.f_52640217 * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
               }

               if (m.f_79014262 != 0.0F) {
                  this.rotate(m.f_79014262 * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
               }

               if (m.f_15806199 != 0.0F) {
                  this.rotate(m.f_15806199 * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
               }

               this.record(model, false);
               if (children != null) {
                  for (int i = 0; i < children.size(); i++) {
                     children.get(i).m_71968273(scale);
                  }
               }

               this.pop();
            } else if (m.f_79022849 == 0.0F && m.f_84162593 == 0.0F && m.f_99846060 == 0.0F) {
               this.record(model, false);
               if (children != null) {
                  for (int i = 0; i < children.size(); i++) {
                     children.get(i).m_71968273(scale);
                  }
               }
            } else {
               this.translate(m.f_79022849 * scale, m.f_84162593 * scale, m.f_99846060 * scale);
               this.record(model, false);
               if (children != null) {
                  for (int i = 0; i < children.size(); i++) {
                     children.get(i).m_71968273(scale);
                  }
               }

               this.translate(-m.f_79022849 * scale, -m.f_84162593 * scale, -m.f_99846060 * scale);
            }

            this.translate(-m.f_45650245, -m.f_31509258, -m.f_92520601);
         }
      }
   }

   private void partFast(C_94760802 m, int model, float scale) {
      float ox = m.f_45650245;
      float oy = m.f_31509258;
      float oz = m.f_92520601;
      boolean offset = ox != 0.0F || oy != 0.0F || oz != 0.0F;
      if (offset) {
         this.translate(ox, oy, oz);
      }

      float az = m.f_52640217;
      float ay = m.f_79014262;
      float ax = m.f_15806199;
      boolean rotated = ax != 0.0F || ay != 0.0F || az != 0.0F;
      float px = m.f_79022849;
      float py = m.f_84162593;
      float pz = m.f_99846060;
      List<C_94760802> children = m.f_81293605;
      CapFastPart.PartMemo q = ((CapFastPart)m).aetheris$capMemo();
      if (children != null && !children.isEmpty()) {
         if (rotated) {
            this.push();
            this.translate(px * scale, py * scale, pz * scale);
            this.partRotation(q, az, ay, ax);
            this.rotateZYX(q);
            this.put(q, model, false, this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23);

            for (int i = 0; i < children.size(); i++) {
               children.get(i).m_71968273(scale);
            }

            this.pop();
         } else if (px == 0.0F && py == 0.0F && pz == 0.0F) {
            this.put(q, model, false, this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23);

            for (int i = 0; i < children.size(); i++) {
               children.get(i).m_71968273(scale);
            }
         } else {
            this.translate(px * scale, py * scale, pz * scale);
            this.put(q, model, false, this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23);

            for (int i = 0; i < children.size(); i++) {
               children.get(i).m_71968273(scale);
            }

            this.translate(-px * scale, -py * scale, -pz * scale);
         }
      } else if (model != 0) {
         if (!rotated && px == 0.0F && py == 0.0F && pz == 0.0F) {
            this.put(q, model, false, this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23);
         } else {
            double tx = px * scale;
            double ty = py * scale;
            double tz = pz * scale;
            double t03 = this.m03 + (this.m00 * tx + this.m01 * ty + this.m02 * tz);
            double t13 = this.m13 + (this.m10 * tx + this.m11 * ty + this.m12 * tz);
            double t23 = this.m23 + (this.m20 * tx + this.m21 * ty + this.m22 * tz);
            if (rotated) {
               this.partRotation(q, az, ay, ax);
               double a0 = this.m00;
               double a1 = this.m01;
               double a2 = this.m02;
               double b0 = this.m10;
               double b1 = this.m11;
               double b2 = this.m12;
               double c0 = this.m20;
               double c1 = this.m21;
               double c2 = this.m22;
               double q00 = q.q00;
               double q01 = q.q01;
               double q02 = q.q02;
               double q10 = q.q10;
               double q11 = q.q11;
               double q12 = q.q12;
               double q20 = q.q20;
               double q21 = q.q21;
               double q22 = q.q22;
               this.put(
                  q,
                  model,
                  false,
                  a0 * q00 + a1 * q10 + a2 * q20,
                  a0 * q01 + a1 * q11 + a2 * q21,
                  a0 * q02 + a1 * q12 + a2 * q22,
                  t03,
                  b0 * q00 + b1 * q10 + b2 * q20,
                  b0 * q01 + b1 * q11 + b2 * q21,
                  b0 * q02 + b1 * q12 + b2 * q22,
                  t13,
                  c0 * q00 + c1 * q10 + c2 * q20,
                  c0 * q01 + c1 * q11 + c2 * q21,
                  c0 * q02 + c1 * q12 + c2 * q22,
                  t23
               );
            } else {
               this.put(q, model, false, this.m00, this.m01, this.m02, t03, this.m10, this.m11, this.m12, t13, this.m20, this.m21, this.m22, t23);
            }
         }
      }

      if (offset) {
         this.translate(-ox, -oy, -oz);
      }
   }

   boolean directBegin() {
      boolean fast = !this.aborted
         && !this.glint
         && this.texture >= 0
         && this.depthMask
         && (!this.blend || this.builtinDepth > 0 && this.blendSrc == 770 && this.blendDst == 771)
         && this.alphaTest
         && ArcTerrainBridge.alphaRef == 0.1F
         && this.depthFunc == 515;
      this.dFast = fast;
      this.pairCall++;
      if (fast) {
         this.dFlags = (this.blend ? 1 : 0) | (this.texture == this.lod0Texture ? 2 : 0) | (this.cull ? 4 : 0);
         this.dColour = this.colRgba;
         this.dOver = this.overlay ? this.overlayRgba : 0;
         int ls = Math.max(0, Math.min(65535, (int)this.lightS));
         int lt = Math.max(0, Math.min(65535, (int)this.lightT));
         this.dLight = ls | lt << 16;
         this.dIflags = (this.overlay ? 1 : 0) | (this.lighting ? 0 : 2);
      }

      return fast;
   }

   void directPart(C_94760802 m, float scale) {
      if (!m.f_98170859 && m.f_44206281) {
         List<C_94760802> children = m.f_81293605;
         if (children != null && !children.isEmpty()) {
            this.part(m, scale);
         } else {
            int model = ModelBake.part(m, scale);
            if (model < 0) {
               this.abort("part not baked");
            } else {
               float ox = m.f_45650245;
               float oy = m.f_31509258;
               float oz = m.f_92520601;
               boolean offset = ox != 0.0F || oy != 0.0F || oz != 0.0F;
               if (offset) {
                  this.translate(ox, oy, oz);
               }

               if (model != 0) {
                  float az = m.f_52640217;
                  float ay = m.f_79014262;
                  float ax = m.f_15806199;
                  boolean rotated = ax != 0.0F || ay != 0.0F || az != 0.0F;
                  float px = m.f_79022849;
                  float py = m.f_84162593;
                  float pz = m.f_99846060;
                  CapFastPart.PartMemo q = ((CapFastPart)m).aetheris$capMemo();
                  if (rotated || px != 0.0F || py != 0.0F || pz != 0.0F) {
                     double tx = px * scale;
                     double ty = py * scale;
                     double tz = pz * scale;
                     double t03 = this.m03 + (this.m00 * tx + this.m01 * ty + this.m02 * tz);
                     double t13 = this.m13 + (this.m10 * tx + this.m11 * ty + this.m12 * tz);
                     double t23 = this.m23 + (this.m20 * tx + this.m21 * ty + this.m22 * tz);
                     if (rotated) {
                        this.partRotation(q, az, ay, ax);
                        double a0 = this.m00;
                        double a1 = this.m01;
                        double a2 = this.m02;
                        double b0 = this.m10;
                        double b1 = this.m11;
                        double b2 = this.m12;
                        double c0 = this.m20;
                        double c1 = this.m21;
                        double c2 = this.m22;
                        double q00 = q.q00;
                        double q01 = q.q01;
                        double q02 = q.q02;
                        double q10 = q.q10;
                        double q11 = q.q11;
                        double q12 = q.q12;
                        double q20 = q.q20;
                        double q21 = q.q21;
                        double q22 = q.q22;
                        double r00 = a0 * q00 + a1 * q10 + a2 * q20;
                        double r01 = a0 * q01 + a1 * q11 + a2 * q21;
                        double r02 = a0 * q02 + a1 * q12 + a2 * q22;
                        double r10 = b0 * q00 + b1 * q10 + b2 * q20;
                        double r11 = b0 * q01 + b1 * q11 + b2 * q21;
                        double r12 = b0 * q02 + b1 * q12 + b2 * q22;
                        double r20 = c0 * q00 + c1 * q10 + c2 * q20;
                        double r21 = c0 * q01 + c1 * q11 + c2 * q21;
                        double r22 = c0 * q02 + c1 * q12 + c2 * q22;
                        if (this.dFast) {
                           this.directPut(q, model, r00, r01, r02, t03, r10, r11, r12, t13, r20, r21, r22, t23);
                        } else {
                           this.put(q, model, false, r00, r01, r02, t03, r10, r11, r12, t13, r20, r21, r22, t23);
                        }
                     } else if (this.dFast) {
                        this.directPut(q, model, this.m00, this.m01, this.m02, t03, this.m10, this.m11, this.m12, t13, this.m20, this.m21, this.m22, t23);
                     } else {
                        this.put(q, model, false, this.m00, this.m01, this.m02, t03, this.m10, this.m11, this.m12, t13, this.m20, this.m21, this.m22, t23);
                     }
                  } else if (this.dFast) {
                     this.directPut(
                        q, model, this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23
                     );
                  } else {
                     this.put(
                        q, model, false, this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23
                     );
                  }
               }

               if (offset) {
                  this.translate(-ox, -oy, -oz);
               }
            }
         }
      }
   }

   void directPair(C_94760802 b, C_94760802 o, float scale) {
      if (OverlayDraw.live && this.dFast && !this.aborted && !o.f_98170859 && o.f_44206281) {
         CapFastPart.PartMemo oq = ((CapFastPart)o).aetheris$capMemo();
         List<C_94760802> bc = b.f_81293605;
         List<C_94760802> oc = o.f_81293605;
         String why = !b.f_98170859 && b.f_44206281
            ? (
               (bc == null || bc.isEmpty()) && (oc == null || oc.isEmpty())
                  ? (!samePlace(b, o) ? "angles, pivot or offset differ" : null)
                  : "a part with children"
            )
            : "base part hidden";
         int pm = 0;
         if (why == null) {
            int own = ModelBake.part(o, scale);
            pm = own <= 0 ? own : ModelBake.pairedPart(o, scale, oq, own);
            if (pm == 0) {
               this.directPart(b, scale);
               return;
            }

            if (pm < 0) {
               why = "overlay not baked";
            }
         }

         if (why == null) {
            int from = this.staged;
            int keep = this.dIflags;
            this.dIflags = keep | 4;
            this.directPart(b, scale);
            this.dIflags = keep;
            if (this.aborted) {
               return;
            }

            if (this.staged == from + 1) {
               oq.pairCall = this.pairCall;
               oq.pairBase = this.stageGroup[from];
               if (OverlayDraw.COUNT) {
                  OverlayDraw.paired++;
               }

               return;
            }

            why = "base part recorded " + (this.staged - from) + " instances";
         }

         OverlayDraw.unpaired(why);
         this.abort("overlay pair: " + why);
      } else {
         this.directPart(b, scale);
      }
   }

   void directOverlay(C_94760802 o, float scale) {
      CapFastPart.PartMemo oq = ((CapFastPart)o).aetheris$capMemo();
      InstanceGroups.Group base = oq.pairBase;
      if (base != null && oq.pairCall == this.pairCall && !this.aborted) {
         oq.pairBase = null;
         if (!o.f_98170859 && o.f_44206281 && this.texture == base.texture && this.dFlags == base.flags) {
            InstanceGroups.Group g = this.partGroup(oq, oq.pairedModel, base.texture, base.flags);
            g.base = base;
            if (OverlayDraw.COUNT && g.frame != InstanceGroups.frame) {
               OverlayDraw.derived++;
            }

            g.join();
            if (OverlayDraw.CHECK) {
               this.shadowOverlay(o, scale, g, base);
            }
         } else {
            OverlayDraw.unpaired("the overlay's visibility, texture or flags changed after its base part");
            this.abort("overlay pair: changed");
         }
      } else {
         oq.pairBase = null;
         this.directPart(o, scale);
      }
   }

   private static boolean samePlace(C_94760802 b, C_94760802 o) {
      return Float.floatToRawIntBits(b.f_15806199) == Float.floatToRawIntBits(o.f_15806199)
         && Float.floatToRawIntBits(b.f_79014262) == Float.floatToRawIntBits(o.f_79014262)
         && Float.floatToRawIntBits(b.f_52640217) == Float.floatToRawIntBits(o.f_52640217)
         && Float.floatToRawIntBits(b.f_79022849) == Float.floatToRawIntBits(o.f_79022849)
         && Float.floatToRawIntBits(b.f_84162593) == Float.floatToRawIntBits(o.f_84162593)
         && Float.floatToRawIntBits(b.f_99846060) == Float.floatToRawIntBits(o.f_99846060)
         && Float.floatToRawIntBits(b.f_45650245) == Float.floatToRawIntBits(o.f_45650245)
         && Float.floatToRawIntBits(b.f_31509258) == Float.floatToRawIntBits(o.f_31509258)
         && Float.floatToRawIntBits(b.f_92520601) == Float.floatToRawIntBits(o.f_92520601);
   }

   private void shadowOverlay(C_94760802 o, float scale, InstanceGroups.Group g, InstanceGroups.Group base) {
      int from = this.staged;
      this.directPart(o, scale);
      if (!this.aborted) {
         int n = this.takeBack(from, this.pairSnap);
         if (n != 1) {
            OverlayDraw.mismatch("the overlay recorded " + n + " instances");
         } else {
            InstanceGroups.Group own = this.pairSnap.groups[0];
            this.pairSnap.groups[0] = null;
            if (own.model != ModelBake.part(o, scale) || own.texture != base.texture || own.flags != base.flags) {
               OverlayDraw.mismatch(
                  "overlay group ("
                     + own.model
                     + ", "
                     + own.texture
                     + ", "
                     + own.flags
                     + ") for base ("
                     + base.model
                     + ", "
                     + base.texture
                     + ", "
                     + base.flags
                     + ")"
               );
            }

            int ints = 16;
            if (g.shadow == null || (g.shadowCount + 1) * ints > g.shadow.length) {
               g.shadow = Arrays.copyOf(g.shadow == null ? new int[0] : g.shadow, Math.max(16 * ints, (g.shadowCount + 1) * ints * 2));
            }

            System.arraycopy(this.pairSnap.records, 0, g.shadow, g.shadowCount * ints, ints);
            g.shadowCount++;
            if (this.shadowed == this.shadowGroups.length) {
               this.shadowGroups = Arrays.copyOf(this.shadowGroups, this.shadowed * 2);
            }

            this.shadowGroups[this.shadowed++] = g;
         }
      }
   }

   private void dropShadows() {
      for (int i = this.shadowed - 1; i >= 0; i--) {
         this.shadowGroups[i].shadowCount--;
         this.shadowGroups[i] = null;
      }

      this.shadowed = 0;
   }

   private void directPut(
      CapFastPart.PartMemo pm,
      int model,
      double r00,
      double r01,
      double r02,
      double r03,
      double r10,
      double r11,
      double r12,
      double r13,
      double r20,
      double r21,
      double r22,
      double r23
   ) {
      if (!this.aborted) {
         if (this.staged >= this.budget) {
            this.abort("instance budget");
         } else {
            int flags = this.dFlags;
            int tex = this.texture;
            InstanceGroups.Group g = this.memo != null ? this.memoGroup(pm, model, tex, flags) : this.partGroup(pm, model, tex, flags);
            int n = this.staged;
            if (n == this.stageGroup.length) {
               this.stageGroup = Arrays.copyOf(this.stageGroup, n * 2);
            }

            int k = g.count;
            if (k < g.ringCap) {
               g.join();
               RingDirect.put(
                  g,
                  k,
                  Float.floatToRawIntBits((float)r00),
                  Float.floatToRawIntBits((float)r01),
                  Float.floatToRawIntBits((float)r02),
                  Float.floatToRawIntBits((float)r03),
                  Float.floatToRawIntBits((float)r10),
                  Float.floatToRawIntBits((float)r11),
                  Float.floatToRawIntBits((float)r12),
                  Float.floatToRawIntBits((float)r13),
                  Float.floatToRawIntBits((float)r20),
                  Float.floatToRawIntBits((float)r21),
                  Float.floatToRawIntBits((float)r22),
                  Float.floatToRawIntBits((float)r23),
                  this.dColour,
                  this.dOver,
                  this.dLight,
                  this.dIflags
               );
               g.count = k + 1;
            } else {
               int o = (k - g.arrayBase) * 16;
               int[] s = g.reserve();
               g.count = k + 1;
               s[o] = Float.floatToRawIntBits((float)r00);
               s[o + 1] = Float.floatToRawIntBits((float)r01);
               s[o + 2] = Float.floatToRawIntBits((float)r02);
               s[o + 3] = Float.floatToRawIntBits((float)r03);
               s[o + 4] = Float.floatToRawIntBits((float)r10);
               s[o + 5] = Float.floatToRawIntBits((float)r11);
               s[o + 6] = Float.floatToRawIntBits((float)r12);
               s[o + 7] = Float.floatToRawIntBits((float)r13);
               s[o + 8] = Float.floatToRawIntBits((float)r20);
               s[o + 9] = Float.floatToRawIntBits((float)r21);
               s[o + 10] = Float.floatToRawIntBits((float)r22);
               s[o + 11] = Float.floatToRawIntBits((float)r23);
               s[o + 12] = this.dColour;
               s[o + 13] = this.dOver;
               s[o + 14] = this.dLight;
               s[o + 15] = this.dIflags;
            }

            this.stageGroup[n] = g;
            this.staged = n + 1;
         }
      }
   }

   boolean directReady() {
      return !this.aborted && !this.texMode && this.depth < 64;
   }

   void matrixInto(double[] out) {
      out[0] = this.m00;
      out[1] = this.m01;
      out[2] = this.m02;
      out[3] = this.m03;
      out[4] = this.m10;
      out[5] = this.m11;
      out[6] = this.m12;
      out[7] = this.m13;
      out[8] = this.m20;
      out[9] = this.m21;
      out[10] = this.m22;
      out[11] = this.m23;
   }

   void directTail(int[] b, int at) {
      b[at] = this.dColour;
      b[at + 1] = this.dOver;
      b[at + 2] = this.dLight;
      b[at + 3] = this.dIflags;
   }

   void partRotationInto(C_94760802 m, float az, float ay, float ax, double[] out, int at) {
      CapFastPart.PartMemo q = ((CapFastPart)m).aetheris$capMemo();
      this.partRotation(q, az, ay, ax);
      out[at] = q.q00;
      out[at + 1] = q.q01;
      out[at + 2] = q.q02;
      out[at + 3] = q.q10;
      out[at + 4] = q.q11;
      out[at + 5] = q.q12;
      out[at + 6] = q.q20;
      out[at + 7] = q.q21;
      out[at + 8] = q.q22;
   }

   void directPlace(C_94760802 part, int model, int[] src, int at) {
      if (!this.aborted) {
         if (this.staged >= this.budget) {
            this.abort("instance budget");
         } else {
            CapFastPart.PartMemo pm = ((CapFastPart)part).aetheris$capMemo();
            int flags = this.dFlags;
            int tex = this.texture;
            InstanceGroups.Group g = this.memo != null ? this.memoGroup(pm, model, tex, flags) : this.partGroup(pm, model, tex, flags);
            int n = this.staged;
            if (n == this.stageGroup.length) {
               this.stageGroup = Arrays.copyOf(this.stageGroup, n * 2);
            }

            int k = g.count;
            if (k < g.ringCap) {
               g.join();
               RingDirect.put(
                  g,
                  k,
                  src[at],
                  src[at + 1],
                  src[at + 2],
                  src[at + 3],
                  src[at + 4],
                  src[at + 5],
                  src[at + 6],
                  src[at + 7],
                  src[at + 8],
                  src[at + 9],
                  src[at + 10],
                  src[at + 11],
                  src[at + 12],
                  src[at + 13],
                  src[at + 14],
                  src[at + 15]
               );
               g.count = k + 1;
            } else {
               int o = (k - g.arrayBase) * 16;
               int[] s = g.reserve();
               g.count = k + 1;
               System.arraycopy(src, at, s, o, 16);
            }

            this.stageGroup[n] = g;
            this.staged = n + 1;
         }
      }
   }

   void stagedRecord(int i, int[] dst, int at) {
      InstanceGroups.Group g = this.stageGroup[i];
      int later = 0;

      for (int j = i + 1; j < this.staged; j++) {
         if (this.stageGroup[j] == g) {
            later++;
         }
      }

      InstanceGroups.read(g, g.count - 1 - later, dst, at);
   }

   int stagedCount() {
      return this.staged;
   }

   void copyStage(int[] recs, int at, int[] keys, int keyAt) {
      System.arraycopy(this.stage, 0, recs, at, this.staged * 16);
      System.arraycopy(this.stageKey, 0, keys, keyAt, this.staged * 3);
   }

   void commit(int model, int texture, int flags, int[] src, int at) {
      InstanceGroups.Group g = InstanceGroups.lookup(model, texture, flags);
      int k = g.count;
      if (k < g.ringCap) {
         g.join();
         RingDirect.put(
            g,
            k,
            src[at],
            src[at + 1],
            src[at + 2],
            src[at + 3],
            src[at + 4],
            src[at + 5],
            src[at + 6],
            src[at + 7],
            src[at + 8],
            src[at + 9],
            src[at + 10],
            src[at + 11],
            src[at + 12],
            src[at + 13],
            src[at + 14],
            src[at + 15]
         );
      } else {
         int[] d = g.reserve();
         System.arraycopy(src, at, d, (k - g.arrayBase) * 16, 16);
      }

      g.count = k + 1;
      this.budget--;
   }

   void matrixState(double[] out) {
      out[0] = this.m00;
      out[1] = this.m01;
      out[2] = this.m02;
      out[3] = this.m03;
      out[4] = this.m10;
      out[5] = this.m11;
      out[6] = this.m12;
      out[7] = this.m13;
      out[8] = this.m20;
      out[9] = this.m21;
      out[10] = this.m22;
      out[11] = this.m23;
      out[12] = this.depth;
   }

   int takeBack(int from, ModelDirect.Snapshot holder) {
      int n = this.staged - from;
      if (holder.groups.length < n) {
         holder.groups = new InstanceGroups.Group[Math.max(n, holder.groups.length * 2)];
         holder.records = new int[holder.groups.length * 16];
      }

      for (int i = this.staged - 1; i >= from; i--) {
         InstanceGroups.Group g = this.stageGroup[i];
         g.count--;
         InstanceGroups.read(g, g.count, holder.records, (i - from) * 16);
         holder.groups[i - from] = g;
         this.stageGroup[i] = null;
      }

      this.staged = from;
      return n;
   }

   InstanceGroups.Group stagedGroup(int i) {
      return this.stageGroup[i];
   }

   boolean stagedEquals(int i, int[] records, int at) {
      InstanceGroups.Group g = this.stageGroup[i];
      int later = 0;

      for (int j = i + 1; j < this.staged; j++) {
         if (this.stageGroup[j] == g) {
            later++;
         }
      }

      int[] d = EQUALS_RECORD;
      InstanceGroups.read(g, g.count - 1 - later, d, 0);

      for (int k = 0; k < 16; k++) {
         if (d[k] != records[at + k]) {
            return false;
         }
      }

      return true;
   }

   void saveGlint() {
      this.savedGlintKinds = glintKinds;
      this.savedGlintSeen = this.glintSeen;
      System.arraycopy(GLINT_A, 0, this.SAVED_GLINT_A, 0, GLINT_A.length);
      System.arraycopy(GLINT_W, 0, this.SAVED_GLINT_W, 0, GLINT_W.length);
      System.arraycopy(this.GLINT_SEEN, 0, this.SAVED_GLINT_SEEN, 0, this.glintSeen * 16);
   }

   void restoreGlint() {
      glintKinds = this.savedGlintKinds;
      this.glintSeen = this.savedGlintSeen;
      System.arraycopy(this.SAVED_GLINT_A, 0, GLINT_A, 0, GLINT_A.length);
      System.arraycopy(this.SAVED_GLINT_W, 0, GLINT_W, 0, GLINT_W.length);
      System.arraycopy(this.SAVED_GLINT_SEEN, 0, this.GLINT_SEEN, 0, this.glintSeen * 16);
   }

   String clearAbort() {
      String why = this.aborted ? this.abortReason : null;
      this.aborted = false;
      this.abortReason = null;
      return why;
   }

   public void partWithRotation(C_94760802 m, float scale) {
      if (!m.f_98170859 && m.f_44206281) {
         int model = this.isHelper() ? ModelBake.baked(m) : ModelBake.part(m, scale);
         if (model < 0) {
            this.abort("part not baked");
         } else {
            this.push();
            this.translate(m.f_79022849 * scale, m.f_84162593 * scale, m.f_99846060 * scale);
            if (m.f_79014262 != 0.0F) {
               this.rotate(m.f_79014262 * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            if (m.f_15806199 != 0.0F) {
               this.rotate(m.f_15806199 * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            }

            if (m.f_52640217 != 0.0F) {
               this.rotate(m.f_52640217 * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
            }

            this.record(model, false);
            this.pop();
         }
      }
   }

   public static boolean recordItem(C_84615110 renderer, C_88708284 stack, C_41102159 model) {
      EntityCapture c = recording();
      if (c != null && !model.m_77851320()) {
         c.item(renderer, stack, model);
         return true;
      } else {
         return false;
      }
   }

   public boolean item(C_84615110 renderer, C_88708284 stack, C_41102159 model) {
      if (ItemDirect.CHECK && !this.helper) {
         ItemDirect.atItem();
      }

      if (stack == null) {
         return true;
      } else if (model.m_77851320()) {
         if (builtinOn && !C_03140863.f_07096010 && !this.helper) {
            builtinItems++;
            this.builtinDepth++;
            return false;
         } else {
            this.abort("built-in item renderer");
            return true;
         }
      } else if (EntityMods.ITEMS) {
         this.abort("another mod changes how items are drawn");
         return true;
      } else {
         boolean effect = stack.m_37020759();
         if (!effect || glintOn && !this.helper) {
            if (C_03140863.f_07096010) {
               this.abort("anaglyph");
               return true;
            } else {
               int mesh = this.isHelper() ? ModelBake.helperItem(model, stack) : ModelBake.item(model, stack);
               if (mesh < 0) {
                  this.abort("item not baked");
                  return true;
               } else {
                  this.push();
                  this.scale(0.5, 0.5, 0.5);
                  this.translate(-0.5, -0.5, -0.5);
                  this.record(mesh, true);
                  if (effect) {
                     this.glintMesh = mesh;
                     this.glintBegin();

                     try {
                        ((RenderItemArcEntityInvoker)renderer).aetheris$arcRenderEffect(model);
                     } finally {
                        this.glintEnd();
                     }
                  }

                  this.pop();
                  return true;
               }
            }
         } else {
            this.abort("item glint");
            return true;
         }
      }
   }

   public void glintItem(int argb) {
      if (!this.glint) {
         this.abort("item model drawn outside the recording");
      } else {
         this.glintRgba = argb >> 16 & 0xFF | (argb >> 8 & 0xFF) << 8 | (argb & 0xFF) << 16 | argb >>> 24 << 24;
         this.put(
            null, this.glintMesh, true, this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23
         );
      }
   }

   public static boolean glintAllowed() {
      return glintOn;
   }

   public void glintBegin() {
      if (this.isHelper()) {
         this.abort("glint");
      }

      this.glint = true;
      this.texMode = false;
      this.tdepth = 0;
      this.texIdentity();
   }

   public void glintEnd() {
      this.glint = false;
      if (this.texMode || this.tdepth != 0) {
         this.abort("texture matrix left selected or pushed");
      }

      this.texMode = false;
   }

   private int glintKind() {
      float a00 = (float)this.u00;
      float a01 = (float)this.u01;
      float a10 = (float)this.u10;
      float a11 = (float)this.u11;
      double t0 = this.u02;
      double t1 = this.u12;
      double tt = t0 * t0 + t1 * t1;
      float[] ga = GLINT_A;
      double[] gw = GLINT_W;

      for (int k = 0; k < glintKinds; k++) {
         int o = k * 4;
         if (ga[o] == a00 && ga[o + 1] == a01 && ga[o + 2] == a10 && ga[o + 3] == a11) {
            double w0 = gw[k * 2];
            double w1 = gw[k * 2 + 1];
            double ww = w0 * w0 + w1 * w1;
            if (ww == 0.0) {
               gw[k * 2] = t0;
               gw[k * 2 + 1] = t1;
               this.glintS = tt == 0.0 ? 0.0 : 1.0;
               return k;
            }

            double s = (t0 * w0 + t1 * w1) / ww;
            double e0 = t0 - s * w0;
            double e1 = t1 - s * w1;
            if (e0 * e0 + e1 * e1 <= 1.0E-12 * tt) {
               this.glintS = s;
               return k;
            }
         }
      }

      if (glintKinds == 4) {
         this.abort("glint texture matrices");
         return -1;
      } else {
         int kx = glintKinds++;
         ga[kx * 4] = a00;
         ga[kx * 4 + 1] = a01;
         ga[kx * 4 + 2] = a10;
         ga[kx * 4 + 3] = a11;
         gw[kx * 2] = t0;
         gw[kx * 2 + 1] = t1;
         this.glintS = tt == 0.0 ? 0.0 : 1.0;
         return kx;
      }
   }

   private boolean glintRepeat(
      int model,
      int kind,
      int colour,
      double r00,
      double r01,
      double r02,
      double r03,
      double r10,
      double r11,
      double r12,
      double r13,
      double r20,
      double r21,
      double r22,
      double r23
   ) {
      int[] k = this.GLINT_SEEN;
      int s = Float.floatToRawIntBits((float)this.glintS);
      int b00 = Float.floatToRawIntBits((float)r00);
      int b01 = Float.floatToRawIntBits((float)r01);
      int b02 = Float.floatToRawIntBits((float)r02);
      int b03 = Float.floatToRawIntBits((float)r03);
      int b10 = Float.floatToRawIntBits((float)r10);
      int b11 = Float.floatToRawIntBits((float)r11);
      int b12 = Float.floatToRawIntBits((float)r12);
      int b13 = Float.floatToRawIntBits((float)r13);
      int b20 = Float.floatToRawIntBits((float)r20);
      int b21 = Float.floatToRawIntBits((float)r21);
      int b22 = Float.floatToRawIntBits((float)r22);
      int b23 = Float.floatToRawIntBits((float)r23);
      int i = 0;

      for (int o = 0; i < this.glintSeen; o += 16) {
         if (k[o] == model
            && k[o + 1] == kind
            && k[o + 2] == colour
            && k[o + 3] == s
            && k[o + 4] == b00
            && k[o + 5] == b01
            && k[o + 6] == b02
            && k[o + 7] == b03
            && k[o + 8] == b10
            && k[o + 9] == b11
            && k[o + 10] == b12
            && k[o + 11] == b13
            && k[o + 12] == b20
            && k[o + 13] == b21
            && k[o + 14] == b22
            && k[o + 15] == b23) {
            return true;
         }

         i++;
      }

      if (this.glintSeen < 32) {
         i = this.glintSeen++ * 16;
         k[i] = model;
         k[i + 1] = kind;
         k[i + 2] = colour;
         k[i + 3] = s;
         k[i + 4] = b00;
         k[i + 5] = b01;
         k[i + 6] = b02;
         k[i + 7] = b03;
         k[i + 8] = b10;
         k[i + 9] = b11;
         k[i + 10] = b12;
         k[i + 11] = b13;
         k[i + 12] = b20;
         k[i + 13] = b21;
         k[i + 14] = b22;
         k[i + 15] = b23;
      }

      return false;
   }

   static void resetGlint() {
      glintKinds = 0;
   }

   static void glintMatrix(int kind, float s, double[] out) {
      for (int i = 0; i < 4; i++) {
         out[i] = GLINT_A[kind * 4 + i];
      }

      out[4] = s * GLINT_W[kind * 2];
      out[5] = s * GLINT_W[kind * 2 + 1];
   }

   static void sendGlint(ArcEntity e) {
      for (int k = 0; k < glintKinds; k++) {
         int o = k * 4;
         e.entityTexmat(k, GLINT_A[o], GLINT_A[o + 1], GLINT_A[o + 2], GLINT_A[o + 3], (float)GLINT_W[k * 2], (float)GLINT_W[k * 2 + 1]);
      }
   }

   public void itemDone() {
      if (this.builtinDepth > 0) {
         this.builtinDepth--;
      }
   }

   static void countEntity(boolean supported, boolean ok) {
      if (!supported) {
         rowVanilla++;
      } else if (ok) {
         rowCaptured++;
      } else {
         rowAborts++;
      }
   }

   public static String finishBuiltinRow() {
      String f = "," + (abOn ? 1 : 0) + "," + builtinItems + "," + rowCaptured + "," + rowAborts + "," + rowVanilla;
      builtinItems = 0L;
      rowCaptured = 0L;
      rowAborts = 0L;
      rowVanilla = 0L;
      abRow = abRow + 1 & 7;
      abOn = (150 >>> abRow & 1) != 0;
      builtinOn = BUILTIN && (!BUILTIN_AB || abOn);
      return f;
   }

   private void record(int model, boolean item) {
      this.put(null, model, item, this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23);
   }

   private void put(
      CapFastPart.PartMemo pm,
      int model,
      boolean item,
      double r00,
      double r01,
      double r02,
      double r03,
      double r10,
      double r11,
      double r12,
      double r13,
      double r20,
      double r21,
      double r22,
      double r23
   ) {
      if (model != 0 && !this.aborted) {
         if (this.texture < 0) {
            this.abort("no texture bound");
         } else {
            int flags;
            int colour;
            int over;
            int iflags;
            if (this.glint) {
               if (!this.blend || this.blendSrc != 768 || this.blendDst != 1 || this.depthMask || this.depthFunc != 514 || this.overlay) {
                  this.abort("glint state");
                  return;
               }

               if (!this.alphaTest || (this.isHelper() ? this.alphaRef : ArcTerrainBridge.alphaRef) != 0.1F) {
                  this.abort("alpha test state");
                  return;
               }

               if (this.staged >= this.budget) {
                  this.abort("instance budget");
                  return;
               }

               int kind = this.glintKind();
               if (kind < 0) {
                  return;
               }

               if (this.glintRepeat(model, kind, item ? this.glintRgba : this.colRgba, r00, r01, r02, r03, r10, r11, r12, r13, r20, r21, r22, r23)) {
                  return;
               }

               flags = 8 | kind << 4 | (this.texture == this.lod0Texture ? 2 : 0) | (this.cull ? 4 : 0);
               colour = item ? this.glintRgba : this.colRgba;
               over = Float.floatToRawIntBits((float)this.glintS);
               iflags = 2;
            } else {
               if (!this.depthMask) {
                  this.abort("depth writes off");
                  return;
               }

               boolean itemLike = item || this.builtinDepth > 0;
               if (this.blend && (!itemLike || this.blendSrc != 770 || this.blendDst != 771)) {
                  this.abort(itemLike ? "blend function" : "blended model part");
                  return;
               }

               if (!this.alphaTest || (this.isHelper() ? this.alphaRef : ArcTerrainBridge.alphaRef) != 0.1F) {
                  this.abort("alpha test state");
                  return;
               }

               if (this.depthFunc != 515) {
                  this.abort("depth function");
                  return;
               }

               if (this.staged >= this.budget) {
                  this.abort("instance budget");
                  return;
               }

               flags = (this.blend ? 1 : 0) | (this.texture == this.lod0Texture ? 2 : 0) | (this.cull ? 4 : 0);
               colour = item ? -1 : this.colRgba;
               over = this.overlay ? this.overlayRgba : 0;
               iflags = (this.overlay ? 1 : 0) | (this.lighting ? 0 : 2);
            }

            if (this.isHelper()) {
               this.stageHelper(model, this.texture, flags, colour, over, iflags, r00, r01, r02, r03, r10, r11, r12, r13, r20, r21, r22, r23);
            } else {
               InstanceGroups.Group g = this.memo != null ? this.memoGroup(pm, model, this.texture, flags) : this.partGroup(pm, model, this.texture, flags);
               int n = this.staged;
               int o;
               int[] s;
               if (CaptureFast.ON) {
                  if (n == this.stageGroup.length) {
                     this.stageGroup = Arrays.copyOf(this.stageGroup, n * 2);
                  }

                  int k = g.count;
                  if (k < g.ringCap) {
                     g.join();
                     RingDirect.put(
                        g,
                        k,
                        Float.floatToRawIntBits((float)r00),
                        Float.floatToRawIntBits((float)r01),
                        Float.floatToRawIntBits((float)r02),
                        Float.floatToRawIntBits((float)r03),
                        Float.floatToRawIntBits((float)r10),
                        Float.floatToRawIntBits((float)r11),
                        Float.floatToRawIntBits((float)r12),
                        Float.floatToRawIntBits((float)r13),
                        Float.floatToRawIntBits((float)r20),
                        Float.floatToRawIntBits((float)r21),
                        Float.floatToRawIntBits((float)r22),
                        Float.floatToRawIntBits((float)r23),
                        colour,
                        over,
                        Math.max(0, Math.min(65535, (int)this.lightS)) | Math.max(0, Math.min(65535, (int)this.lightT)) << 16,
                        iflags
                     );
                     g.count = k + 1;
                     this.stageGroup[n] = g;
                     this.staged = n + 1;
                     return;
                  }

                  o = (k - g.arrayBase) * 16;
                  s = g.reserve();
                  g.count = k + 1;
               } else {
                  o = n * 16;
                  s = this.stage;
                  if (o + 16 > s.length) {
                     s = Arrays.copyOf(s, s.length * 2);
                     this.stage = s;
                     this.stageGroup = Arrays.copyOf(this.stageGroup, this.stageGroup.length * 2);
                  }
               }

               s[o] = Float.floatToRawIntBits((float)r00);
               s[o + 1] = Float.floatToRawIntBits((float)r01);
               s[o + 2] = Float.floatToRawIntBits((float)r02);
               s[o + 3] = Float.floatToRawIntBits((float)r03);
               s[o + 4] = Float.floatToRawIntBits((float)r10);
               s[o + 5] = Float.floatToRawIntBits((float)r11);
               s[o + 6] = Float.floatToRawIntBits((float)r12);
               s[o + 7] = Float.floatToRawIntBits((float)r13);
               s[o + 8] = Float.floatToRawIntBits((float)r20);
               s[o + 9] = Float.floatToRawIntBits((float)r21);
               s[o + 10] = Float.floatToRawIntBits((float)r22);
               s[o + 11] = Float.floatToRawIntBits((float)r23);
               s[o + 12] = colour;
               s[o + 13] = over;
               int ls = Math.max(0, Math.min(65535, (int)this.lightS));
               int lt = Math.max(0, Math.min(65535, (int)this.lightT));
               s[o + 14] = ls | lt << 16;
               s[o + 15] = iflags;
               this.stageGroup[n] = g;
               this.staged = n + 1;
            }
         }
      }
   }

   private void stageHelper(
      int model,
      int texture,
      int flags,
      int colour,
      int over,
      int iflags,
      double r00,
      double r01,
      double r02,
      double r03,
      double r10,
      double r11,
      double r12,
      double r13,
      double r20,
      double r21,
      double r22,
      double r23
   ) {
      int n = this.staged;
      int o = n * 16;
      int[] s = this.stage;
      if (o + 16 <= s.length && n * 3 + 3 <= this.stageKey.length) {
         s[o] = Float.floatToRawIntBits((float)r00);
         s[o + 1] = Float.floatToRawIntBits((float)r01);
         s[o + 2] = Float.floatToRawIntBits((float)r02);
         s[o + 3] = Float.floatToRawIntBits((float)r03);
         s[o + 4] = Float.floatToRawIntBits((float)r10);
         s[o + 5] = Float.floatToRawIntBits((float)r11);
         s[o + 6] = Float.floatToRawIntBits((float)r12);
         s[o + 7] = Float.floatToRawIntBits((float)r13);
         s[o + 8] = Float.floatToRawIntBits((float)r20);
         s[o + 9] = Float.floatToRawIntBits((float)r21);
         s[o + 10] = Float.floatToRawIntBits((float)r22);
         s[o + 11] = Float.floatToRawIntBits((float)r23);
         s[o + 12] = colour;
         s[o + 13] = over;
         int ls = Math.max(0, Math.min(65535, (int)this.lightS));
         int lt = Math.max(0, Math.min(65535, (int)this.lightT));
         s[o + 14] = ls | lt << 16;
         s[o + 15] = iflags;
         int[] k = this.stageKey;
         k[n * 3] = model;
         k[n * 3 + 1] = texture;
         k[n * 3 + 2] = flags;
         this.staged = n + 1;
      } else {
         this.abort("helper stage");
      }
   }

   private InstanceGroups.Group partGroup(CapFastPart.PartMemo pm, int model, int texture, int flags) {
      if (pm == null) {
         return InstanceGroups.lookup(model, texture, flags);
      } else if (pm.gModel == model && pm.gTexture == texture && pm.gFlags == flags && pm.gEpoch == InstanceGroups.epoch) {
         return pm.group;
      } else {
         InstanceGroups.Group g = InstanceGroups.lookup(model, texture, flags);
         pm.gModel = model;
         pm.gTexture = texture;
         pm.gFlags = flags;
         pm.gEpoch = InstanceGroups.epoch;
         pm.group = g;
         return g;
      }
   }

   private InstanceGroups.Group memoGroup(CapFastPart.PartMemo pm, int model, int texture, int flags) {
      GroupMemo.Groups em = this.memo;
      int k = this.memoAt++;
      InstanceGroups.Group[] a = em.groups;
      int epoch = InstanceGroups.epoch;
      if (em.epoch == epoch) {
         if (k < a.length) {
            InstanceGroups.Group g = a[k];
            if (g != null && g.model == model && g.texture == texture && g.flags == (flags & 63)) {
               if (GroupMemo.COUNT) {
                  GroupMemo.hits++;
                  if (GroupMemo.CHECK) {
                     GroupMemo.check(g, model, texture, flags);
                  }
               }

               return g;
            }
         }
      } else {
         Arrays.fill(a, null);
         em.epoch = epoch;
      }

      InstanceGroups.Group g = this.partGroup(pm, model, texture, flags);
      if (k >= a.length) {
         a = Arrays.copyOf(a, Math.max(a.length * 2, k + 1));
         em.groups = a;
      }

      a[k] = g;
      if (GroupMemo.COUNT) {
         GroupMemo.misses++;
      }

      return g;
   }

   static int rgba(float r, float g, float b, float a) {
      return unorm8(r) | unorm8(g) << 8 | unorm8(b) << 16 | unorm8(a) << 24;
   }

   private static int unorm8(float f) {
      if (!(f > 0.0F)) {
         return 0;
      } else {
         return f >= 1.0F ? 255 : (int)(f * 255.0F + 0.5F);
      }
   }
}
