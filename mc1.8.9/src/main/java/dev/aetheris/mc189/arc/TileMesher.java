package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcTerrain;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

final class TileMesher {
   static final int VERTEX_BYTES = 28;
   private static final double SCALE = 0.0625;
   private static final String FORMAT_CODES = "0123456789abcdefklmnor";
   private static final double L0X;
   private static final double L0Y;
   private static final double L0Z;
   private static final double L1X;
   private static final double L1Y;
   private static final double L1Z;
   private ByteBuffer buf = ByteBuffer.allocateDirect(14336).order(ByteOrder.nativeOrder());
   private int vertices;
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
   private final double[] stack = new double[48];
   private int depth;
   private TileAtlas atlas;
   private short lightS;
   private short lightT;

   void begin(TileAtlas atlas, int combinedLight) {
      this.atlas = atlas;
      this.lightS = (short)(combinedLight & 65535);
      this.lightT = (short)(combinedLight >>> 16);
      this.buf.clear();
      this.vertices = 0;
      this.depth = 0;
      this.identity();
   }

   void restart() {
      this.buf.clear();
      this.vertices = 0;
   }

   int vertices() {
      return this.vertices;
   }

   int build(ArcTerrain terrain, int ox, int oy, int oz) {
      if (this.vertices == 0) {
         return 0;
      } else {
         this.buf.flip();
         return terrain.buildFineMesh(this.buf, this.vertices, ox, oy, oz);
      }
   }

   void identity() {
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
   }

   void translate(double x, double y, double z) {
      this.m03 = this.m03 + (this.m00 * x + this.m01 * y + this.m02 * z);
      this.m13 = this.m13 + (this.m10 * x + this.m11 * y + this.m12 * z);
      this.m23 = this.m23 + (this.m20 * x + this.m21 * y + this.m22 * z);
   }

   void scale(double x, double y, double z) {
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

   void rotateY(float degrees) {
      double a = Math.toRadians(degrees);
      double c = Math.cos(a);
      double s = Math.sin(a);
      double t0 = this.m00 * c - this.m02 * s;
      double t2 = this.m00 * s + this.m02 * c;
      this.m00 = t0;
      this.m02 = t2;
      t0 = this.m10 * c - this.m12 * s;
      t2 = this.m10 * s + this.m12 * c;
      this.m10 = t0;
      this.m12 = t2;
      t0 = this.m20 * c - this.m22 * s;
      t2 = this.m20 * s + this.m22 * c;
      this.m20 = t0;
      this.m22 = t2;
   }

   void push() {
      double[] s = this.stack;
      int o = this.depth++ * 12;
      s[o] = this.m00;
      s[o + 1] = this.m01;
      s[o + 2] = this.m02;
      s[o + 3] = this.m03;
      s[o + 4] = this.m10;
      s[o + 5] = this.m11;
      s[o + 6] = this.m12;
      s[o + 7] = this.m13;
      s[o + 8] = this.m20;
      s[o + 9] = this.m21;
      s[o + 10] = this.m22;
      s[o + 11] = this.m23;
   }

   void pop() {
      double[] s = this.stack;
      int o = --this.depth * 12;
      this.m00 = s[o];
      this.m01 = s[o + 1];
      this.m02 = s[o + 2];
      this.m03 = s[o + 3];
      this.m10 = s[o + 4];
      this.m11 = s[o + 5];
      this.m12 = s[o + 6];
      this.m13 = s[o + 7];
      this.m20 = s[o + 8];
      this.m21 = s[o + 9];
      this.m22 = s[o + 10];
      this.m23 = s[o + 11];
   }

   private static float lit(double nx, double ny, double nz) {
      double d0 = nx * L0X + ny * L0Y + nz * L0Z;
      double d1 = nx * L1X + ny * L1Y + nz * L1Z;
      return (float)(0.4 + 0.6 * Math.max(0.0, d0) + 0.6 * Math.max(0.0, d1));
   }

   private float litModel(double nx, double ny, double nz) {
      double x = this.m00 * nx + this.m01 * ny + this.m02 * nz;
      double y = this.m10 * nx + this.m11 * ny + this.m12 * nz;
      double z = this.m20 * nx + this.m21 * ny + this.m22 * nz;
      double len = Math.sqrt(x * x + y * y + z * z);
      return len > 0.0 ? lit(x / len, y / len, z / len) : lit(0.0, 0.0, 0.0);
   }

   private static int rgba(float r, float g, float b) {
      int ri = (int)(Math.min(1.0F, r) * 255.0F + 0.5F);
      int gi = (int)(Math.min(1.0F, g) * 255.0F + 0.5F);
      int bi = (int)(Math.min(1.0F, b) * 255.0F + 0.5F);
      return ri | gi << 8 | bi << 16 | 0xFF000000;
   }

   private void ensure(int moreVertices) {
      int need = (this.vertices + moreVertices) * 28;
      if (need > this.buf.capacity()) {
         ByteBuffer b = ByteBuffer.allocateDirect(Math.max(need, this.buf.capacity() * 2)).order(ByteOrder.nativeOrder());
         this.buf.flip();
         b.put(this.buf);
         this.buf = b;
      }
   }

   private void vertex(double x, double y, double z, int color, float u, float v) {
      ByteBuffer b = this.buf;
      b.putFloat((float)(this.m00 * x + this.m01 * y + this.m02 * z + this.m03));
      b.putFloat((float)(this.m10 * x + this.m11 * y + this.m12 * z + this.m13));
      b.putFloat((float)(this.m20 * x + this.m21 * y + this.m22 * z + this.m23));
      b.putInt(color);
      b.putFloat(u);
      b.putFloat(v);
      b.putShort(this.lightS);
      b.putShort(this.lightT);
      this.vertices++;
   }

   void part(
      double px,
      double py,
      double pz,
      int region,
      float texW,
      float texH,
      int tu,
      int tv,
      float x0,
      float y0,
      float z0,
      int dx,
      int dy,
      int dz,
      float inflate,
      boolean twoSided
   ) {
      this.push();
      this.translate(px * 0.0625, py * 0.0625, pz * 0.0625);
      this.box(region, texW, texH, tu, tv, x0, y0, z0, dx, dy, dz, inflate, twoSided);
      this.pop();
   }

   void box(int region, float texW, float texH, int tu, int tv, float x0, float y0, float z0, int dx, int dy, int dz, float inflate, boolean twoSided) {
      this.ensure(twoSided ? 48 : 24);
      float xa = x0 - inflate;
      float ya = y0 - inflate;
      float za = z0 - inflate;
      float xb = x0 + dx + inflate;
      float yb = y0 + dy + inflate;
      float zb = z0 + dz + inflate;
      this.face(region, texW, texH, twoSided, xb, ya, zb, xb, ya, za, xb, yb, za, xb, yb, zb, tu + dz + dx, tv + dz, tu + dz + dx + dz, tv + dz + dy);
      this.face(region, texW, texH, twoSided, xa, ya, za, xa, ya, zb, xa, yb, zb, xa, yb, za, tu, tv + dz, tu + dz, tv + dz + dy);
      this.face(region, texW, texH, twoSided, xb, ya, zb, xa, ya, zb, xa, ya, za, xb, ya, za, tu + dz, tv, tu + dz + dx, tv + dz);
      this.face(region, texW, texH, twoSided, xb, yb, za, xa, yb, za, xa, yb, zb, xb, yb, zb, tu + dz + dx, tv + dz, tu + dz + dx + dx, tv);
      this.face(region, texW, texH, twoSided, xb, ya, za, xa, ya, za, xa, yb, za, xb, yb, za, tu + dz, tv + dz, tu + dz + dx, tv + dz + dy);
      this.face(region, texW, texH, twoSided, xa, ya, zb, xb, ya, zb, xb, yb, zb, xa, yb, zb, tu + dz + dx + dz, tv + dz, tu + dz + dx + dz + dx, tv + dz + dy);
   }

   private void face(
      int region,
      float texW,
      float texH,
      boolean twoSided,
      float ax,
      float ay,
      float az,
      float bx,
      float by,
      float bz,
      float cx,
      float cy,
      float cz,
      float dx,
      float dy,
      float dz,
      int u1,
      int v1,
      int u2,
      int v2
   ) {
      double ex = cx - bx;
      double ey = cy - by;
      double ez = cz - bz;
      double fx = ax - bx;
      double fy = ay - by;
      double fz = az - bz;
      double nx = ey * fz - ez * fy;
      double ny = ez * fx - ex * fz;
      double nz = ex * fy - ey * fx;
      double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
      if (len > 0.0) {
         nx /= len;
         ny /= len;
         nz /= len;
      }

      float l = this.litModel(nx, ny, nz);
      int color = rgba(l, l, l);
      TileAtlas t = this.atlas;
      float uA = t.u(region, u2 / texW);
      float uB = t.u(region, u1 / texW);
      float vA = t.v(region, v1 / texH);
      float vB = t.v(region, v2 / texH);
      this.vertex(ax * 0.0625, ay * 0.0625, az * 0.0625, color, uA, vA);
      this.vertex(bx * 0.0625, by * 0.0625, bz * 0.0625, color, uB, vA);
      this.vertex(cx * 0.0625, cy * 0.0625, cz * 0.0625, color, uB, vB);
      this.vertex(dx * 0.0625, dy * 0.0625, dz * 0.0625, color, uA, vB);
      if (twoSided) {
         this.vertex(dx * 0.0625, dy * 0.0625, dz * 0.0625, color, uA, vB);
         this.vertex(cx * 0.0625, cy * 0.0625, cz * 0.0625, color, uB, vB);
         this.vertex(bx * 0.0625, by * 0.0625, bz * 0.0625, color, uB, vA);
         this.vertex(ax * 0.0625, ay * 0.0625, az * 0.0625, color, uA, vA);
      }
   }

   float textLight(double h) {
      double x = -this.m02;
      double y = -this.m12;
      double z = -this.m22;
      double len = Math.sqrt(x * x + y * y + z * z);
      return len > 0.0 ? lit(x / len * h, y / len * h, z / len * h) : lit(0.0, 0.0, 0.0);
   }

   boolean text(String s, float x, float y, int rgb, float lit, int[] charWidth, int[] colorCode, int fontHeight) {
      float posX = x;
      float r = (rgb >> 16 & 0xFF) / 255.0F;
      float g = (rgb >> 8 & 0xFF) / 255.0F;
      float b = (rgb & 0xFF) / 255.0F;
      int color = rgba(r * lit, g * lit, b * lit);
      boolean bold = false;
      boolean italic = false;
      boolean underline = false;
      boolean strike = false;
      TileAtlas t = this.atlas;
      float wu = t.u(13, 0.5F);
      float wv = t.v(13, 0.5F);
      int i = 0;

      for (int n = s.length(); i < n; i++) {
         char c = s.charAt(i);
         if (c == 167 && i + 1 < n) {
            int j = "0123456789abcdefklmnor".indexOf(Character.toLowerCase(s.charAt(i + 1)));
            if (j < 16) {
               bold = false;
               italic = false;
               underline = false;
               strike = false;
               if (j < 0) {
                  j = 15;
               }

               int k = colorCode[j];
               color = rgba((k >> 16) / 255.0F * lit, (k >> 8 & 0xFF) / 255.0F * lit, (k & 0xFF) / 255.0F * lit);
            } else {
               if (j == 16) {
                  return false;
               }

               if (j == 17) {
                  bold = true;
               } else if (j == 18) {
                  strike = true;
               } else if (j == 19) {
                  underline = true;
               } else if (j == 20) {
                  italic = true;
               } else {
                  bold = false;
                  italic = false;
                  underline = false;
                  strike = false;
                  color = rgba(r * lit, g * lit, b * lit);
               }
            }

            i++;
         } else {
            if (c < ' ' || c > '~') {
               return false;
            }

            float adv;
            if (c == ' ') {
               adv = 4.0F;
            } else {
               this.ensure(4);
               adv = this.glyph(c, posX, y, italic, color, charWidth);
            }

            if (bold) {
               if (c != ' ') {
                  this.ensure(4);
                  this.glyph(c, posX + 1.0F, y, italic, color, charWidth);
               }

               adv++;
            }

            if (strike) {
               this.ensure(4);
               float sy = y + fontHeight / 2;
               this.vertex(posX, sy, 0.0, color, wu, wv);
               this.vertex(posX + adv, sy, 0.0, color, wu, wv);
               this.vertex(posX + adv, sy - 1.0F, 0.0, color, wu, wv);
               this.vertex(posX, sy - 1.0F, 0.0, color, wu, wv);
            }

            if (underline) {
               this.ensure(4);
               float uy = y + fontHeight;
               this.vertex(posX - 1.0F, uy, 0.0, color, wu, wv);
               this.vertex(posX + adv, uy, 0.0, color, wu, wv);
               this.vertex(posX + adv, uy - 1.0F, 0.0, color, wu, wv);
               this.vertex(posX - 1.0F, uy - 1.0F, 0.0, color, wu, wv);
            }

            posX += (int)adv;
         }
      }

      return true;
   }

   private float glyph(char c, float posX, float posY, boolean italic, int color, int[] charWidth) {
      int cellU = c % 16 * 8;
      int cellV = c / 16 * 8;
      float k = italic ? 1.0F : 0.0F;
      int width = charWidth[c];
      float f = width - 0.01F;
      TileAtlas t = this.atlas;
      float u0 = t.u(8, cellU / 128.0F);
      float u1 = t.u(8, (cellU + f - 1.0F) / 128.0F);
      float v0 = t.v(8, cellV / 128.0F);
      float v1 = t.v(8, (cellV + 7.99F) / 128.0F);
      this.vertex(posX + k, posY, 0.0, color, u0, v0);
      this.vertex(posX - k, posY + 7.99F, 0.0, color, u0, v1);
      this.vertex(posX + f - 1.0F - k, posY + 7.99F, 0.0, color, u1, v1);
      this.vertex(posX + f - 1.0F + k, posY, 0.0, color, u1, v0);
      return width;
   }

   static {
      double x = 0.2F;
      double y = 1.0;
      double z = -0.7F;
      double n = Math.sqrt(x * x + y * y + z * z);
      L0X = x / n;
      L0Y = y / n;
      L0Z = z / n;
      L1X = -L0X;
      L1Y = L0Y;
      L1Z = -L0Z;
   }
}
