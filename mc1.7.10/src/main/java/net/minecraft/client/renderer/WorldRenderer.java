package net.minecraft.client.renderer;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class WorldRenderer {
   private ByteBuffer data;
   private FloatBuffer floats;
   private ShortBuffer shorts;
   private VertexFormat format;
   private int mode;
   private int count;
   private int at;
   private double dx;
   private double dy;
   private double dz;
   private boolean drawing;

   WorldRenderer(int bytes) {
      this.hold(bytes);
   }

   private void hold(int bytes) {
      ByteBuffer more = BufferUtils.createByteBuffer(bytes);
      if (this.data != null) {
         this.data.position(0).limit(this.at);
         more.put(this.data);
      }

      this.data = more;
      this.data.clear();
      this.floats = this.data.asFloatBuffer();
      this.shorts = this.data.asShortBuffer();
   }

   public void begin(int mode, VertexFormat format) {
      if (this.drawing) {
         throw new IllegalStateException("Already building!");
      } else {
         this.drawing = true;
         this.mode = mode;
         this.format = format;
         this.count = this.at = 0;
         this.data.clear();
      }
   }

   public WorldRenderer pos(double x, double y, double z) {
      if (this.at + this.format.getNextOffset() > this.data.capacity()) {
         this.hold(this.data.capacity() * 2);
      }

      this.data.putFloat(this.at, (float)(x + this.dx)).putFloat(this.at + 4, (float)(y + this.dy)).putFloat(this.at + 8, (float)(z + this.dz));
      return this;
   }

   public WorldRenderer tex(double u, double v) {
      this.data.putFloat(this.at + this.format.uv, (float)u).putFloat(this.at + this.format.uv + 4, (float)v);
      return this;
   }

   public WorldRenderer color(float r, float g, float b, float a) {
      return this.color((int)(r * 255.0F), (int)(g * 255.0F), (int)(b * 255.0F), (int)(a * 255.0F));
   }

   public WorldRenderer color(int r, int g, int b, int a) {
      int i = this.at + this.format.color;
      this.data.put(i, (byte)r).put(i + 1, (byte)g).put(i + 2, (byte)b).put(i + 3, (byte)a);
      return this;
   }

   public WorldRenderer lightmap(int sky, int block) {
      this.data.putShort(this.at + this.format.light, (short)sky).putShort(this.at + this.format.light + 2, (short)block);
      return this;
   }

   public WorldRenderer normal(float x, float y, float z) {
      int i = this.at + this.format.normal;
      this.data.put(i, (byte)(x * 127.0F)).put(i + 1, (byte)(y * 127.0F)).put(i + 2, (byte)(z * 127.0F));
      return this;
   }

   public void endVertex() {
      this.at = this.at + this.format.getNextOffset();
      this.count++;
   }

   public void addVertexData(int[] made) {
      int bytes = made.length * 4;
      if (this.at + bytes > this.data.capacity()) {
         this.hold(Math.max(this.data.capacity() * 2, this.at + bytes));
      }

      this.data.position(this.at);
      this.data.asIntBuffer().put(made);
      this.data.clear();
      this.at += bytes;
      this.count = this.count + bytes / this.format.getNextOffset();
   }

   public void finishDrawing() {
      if (!this.drawing) {
         throw new IllegalStateException("Not building!");
      } else {
         this.drawing = false;
      }
   }

   public void reset() {
      this.count = this.at = 0;
   }

   public void setTranslation(double x, double y, double z) {
      this.dx = x;
      this.dy = y;
      this.dz = z;
   }

   public VertexFormat getVertexFormat() {
      return this.format;
   }

   public int getVertexCount() {
      return this.count;
   }

   public int getDrawMode() {
      return this.mode;
   }

   public ByteBuffer getByteBuffer() {
      return this.data;
   }

   void draw() {
      if (!this.drawing) {
         throw new IllegalStateException("Not building!");
      } else {
         this.drawing = false;
         if (this.count != 0) {
            int stride = this.format.getNextOffset();
            this.data.clear();
            this.floats.clear();
            GL11.glVertexPointer(3, stride, this.floats);
            GL11.glEnableClientState(32884);
            if (this.format.uv >= 0) {
               GL11.glTexCoordPointer(2, stride, this.floats.position(this.format.uv / 4));
               GL11.glEnableClientState(32888);
            }

            if (this.format.color >= 0) {
               GL11.glColorPointer(4, true, stride, this.data.position(this.format.color));
               GL11.glEnableClientState(32886);
            }

            if (this.format.light >= 0) {
               C_16155876.m_13601716(C_16155876.f_37399854);
               GL11.glTexCoordPointer(2, stride, this.shorts.position(this.format.light / 2));
               GL11.glEnableClientState(32888);
               C_16155876.m_13601716(C_16155876.f_46745136);
            }

            if (this.format.normal >= 0) {
               GL11.glNormalPointer(stride, this.data.position(this.format.normal));
               GL11.glEnableClientState(32885);
            }

            GL11.glDrawArrays(this.mode, 0, this.count);
            GL11.glDisableClientState(32884);
            if (this.format.uv >= 0) {
               GL11.glDisableClientState(32888);
            }

            if (this.format.color >= 0) {
               GL11.glDisableClientState(32886);
            }

            if (this.format.light >= 0) {
               C_16155876.m_13601716(C_16155876.f_37399854);
               GL11.glDisableClientState(32888);
               C_16155876.m_13601716(C_16155876.f_46745136);
            }

            if (this.format.normal >= 0) {
               GL11.glDisableClientState(32885);
            }
         }
      }
   }
}
