package dev.aetheris.replay;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class RecBuf {
   private static final int KEEP = 1048576;
   private byte[] data;
   private int size;

   public RecBuf(int capacity) {
      this.data = new byte[Math.max(64, capacity)];
   }

   public int size() {
      return this.size;
   }

   public byte[] array() {
      return this.data;
   }

   public void truncate(int size) {
      if (size >= 0 && size <= this.size) {
         this.size = size;
      }
   }

   public void reset() {
      this.size = 0;
      if (this.data.length > 1048576) {
         this.data = new byte[65536];
      }
   }

   public byte[] copy() {
      return Arrays.copyOf(this.data, this.size);
   }

   private void ensure(int more) {
      if (this.size + more > this.data.length) {
         this.data = Arrays.copyOf(this.data, Math.max(this.data.length * 2, this.size + more));
      }
   }

   public RecBuf u8(int v) {
      this.ensure(1);
      this.data[this.size++] = (byte)v;
      return this;
   }

   public RecBuf bool(boolean v) {
      return this.u8(v ? 1 : 0);
   }

   public RecBuf i16(int v) {
      this.ensure(2);
      this.data[this.size++] = (byte)(v >> 8);
      this.data[this.size++] = (byte)v;
      return this;
   }

   public RecBuf i32(int v) {
      this.ensure(4);
      this.data[this.size++] = (byte)(v >> 24);
      this.data[this.size++] = (byte)(v >> 16);
      this.data[this.size++] = (byte)(v >> 8);
      this.data[this.size++] = (byte)v;
      return this;
   }

   public RecBuf i64(long v) {
      this.i32((int)(v >> 32));
      return this.i32((int)v);
   }

   public RecBuf f32(float v) {
      return this.i32(Float.floatToRawIntBits(v));
   }

   public RecBuf f64(double v) {
      return this.i64(Double.doubleToRawLongBits(v));
   }

   public RecBuf var(int v) {
      this.ensure(5);

      while ((v & -128) != 0) {
         this.data[this.size++] = (byte)(v & 127 | 128);
         v >>>= 7;
      }

      this.data[this.size++] = (byte)v;
      return this;
   }

   public RecBuf varLong(long v) {
      this.ensure(10);

      while ((v & -128L) != 0L) {
         this.data[this.size++] = (byte)(v & 127L | 128L);
         v >>>= 7;
      }

      this.data[this.size++] = (byte)v;
      return this;
   }

   public RecBuf svar(int v) {
      return this.var(v << 1 ^ v >> 31);
   }

   public RecBuf bytes(byte[] b, int off, int len) {
      this.ensure(len);
      System.arraycopy(b, off, this.data, this.size, len);
      this.size += len;
      return this;
   }

   public RecBuf blob(byte[] b) {
      this.var(b.length);
      return this.bytes(b, 0, b.length);
   }

   public RecBuf str(String s) {
      return this.blob(s.getBytes(StandardCharsets.UTF_8));
   }
}
