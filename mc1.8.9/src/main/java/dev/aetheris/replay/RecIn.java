package dev.aetheris.replay;

import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class RecIn {
   private static final int MOST_TEXT = 1048576;
   private final InputStream in;
   private long position;
   private boolean cut;

   public RecIn(InputStream in) {
      this.in = in;
   }

   public long position() {
      return this.position;
   }

   public int peekType() throws IOException {
      int b;
      try {
         b = this.in.read();
      } catch (EOFException var3) {
         this.cut = true;
         return -1;
      }

      if (b >= 0) {
         this.position++;
      }

      return b;
   }

   public boolean cut() {
      return this.cut;
   }

   public int u8() throws IOException {
      int b = this.in.read();
      if (b < 0) {
         throw new EOFException();
      } else {
         this.position++;
         return b;
      }
   }

   public boolean bool() throws IOException {
      return this.u8() != 0;
   }

   public int i16() throws IOException {
      return (short)(this.u8() << 8 | this.u8());
   }

   public int i32() throws IOException {
      return this.u8() << 24 | this.u8() << 16 | this.u8() << 8 | this.u8();
   }

   public long i64() throws IOException {
      return (long)this.i32() << 32 | this.i32() & 4294967295L;
   }

   public float f32() throws IOException {
      return Float.intBitsToFloat(this.i32());
   }

   public double f64() throws IOException {
      return Double.longBitsToDouble(this.i64());
   }

   public int var() throws IOException {
      int v = 0;

      for (int shift = 0; shift < 35; shift += 7) {
         int b = this.u8();
         v |= (b & 127) << shift;
         if ((b & 128) == 0) {
            return v;
         }
      }

      throw new IOException("varint too long");
   }

   public long varLong() throws IOException {
      long v = 0L;

      for (int shift = 0; shift < 70; shift += 7) {
         int b = this.u8();
         v |= (long)(b & 127) << shift;
         if ((b & 128) == 0) {
            return v;
         }
      }

      throw new IOException("varlong too long");
   }

   public int svar() throws IOException {
      int v = this.var();
      return v >>> 1 ^ -(v & 1);
   }

   public byte[] blob() throws IOException {
      return this.blob(67108864);
   }

   private byte[] blob(int most) throws IOException {
      int n = this.var();
      if (n >= 0 && n <= most) {
         byte[] b = this.in.readNBytes(n);
         if (b.length < n) {
            throw new EOFException();
         } else {
            this.position += n;
            return b;
         }
      } else {
         throw new IOException("record of " + n + " bytes");
      }
   }

   boolean more() throws IOException {
      return this.in.available() > 0;
   }

   public int count(int most) throws IOException {
      int n = this.var();
      if (n >= 0 && n <= most && (!(this.in instanceof ByteArrayInputStream) || n <= this.in.available())) {
         return n;
      } else {
         throw new IOException("a list of " + n + " is too long");
      }
   }

   public void skip(int n) throws IOException {
      for (int i = 0; i < n; i++) {
         this.u8();
      }
   }

   public String str() throws IOException {
      return new String(this.blob(1048576), StandardCharsets.UTF_8);
   }
}
