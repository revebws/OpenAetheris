package dev.aetheris.shaders;

import java.util.Locale;

public final class RawTexture {
   public final String sampler;
   public final int dims;
   public final int width;
   public final int height;
   public final int depth;
   public final int dxgiFormat;
   public final int texelBytes;
   public final byte[] texels;
   private static final int MAX_3D = 2048;
   private static final int MAX_2D = 16384;
   private static final long MAX_BYTES = 268435456L;

   private RawTexture(String sampler, int dims, int width, int height, int depth, RawTexture.Format f, byte[] texels) {
      this.sampler = sampler;
      this.dims = dims;
      this.width = width;
      this.height = height;
      this.depth = depth;
      this.dxgiFormat = f.dxgi;
      this.texelBytes = f.components * f.kind.bytes;
      this.texels = texels;
   }

   private static RawTexture.Format format(String name) {
      switch (name) {
         case "R8":
            return new RawTexture.Format(61, 1, RawTexture.Kind.UNORM8);
         case "RG8":
            return new RawTexture.Format(49, 2, RawTexture.Kind.UNORM8);
         case "RGB8":
         case "RGBA8":
         case "R3_G3_B2":
         case "RGB5_A1":
            return new RawTexture.Format(28, 4, RawTexture.Kind.UNORM8);
         case "R8_SNORM":
            return new RawTexture.Format(63, 1, RawTexture.Kind.SNORM8);
         case "RG8_SNORM":
            return new RawTexture.Format(51, 2, RawTexture.Kind.SNORM8);
         case "RGB8_SNORM":
         case "RGBA8_SNORM":
            return new RawTexture.Format(31, 4, RawTexture.Kind.SNORM8);
         case "R8I":
            return new RawTexture.Format(64, 1, RawTexture.Kind.SINT8);
         case "RG8I":
            return new RawTexture.Format(52, 2, RawTexture.Kind.SINT8);
         case "RGB8I":
         case "RGBA8I":
            return new RawTexture.Format(32, 4, RawTexture.Kind.SINT8);
         case "R8UI":
            return new RawTexture.Format(62, 1, RawTexture.Kind.UINT8);
         case "RG8UI":
            return new RawTexture.Format(50, 2, RawTexture.Kind.UINT8);
         case "RGB8UI":
         case "RGBA8UI":
            return new RawTexture.Format(30, 4, RawTexture.Kind.UINT8);
         case "R16":
            return new RawTexture.Format(56, 1, RawTexture.Kind.UNORM16);
         case "RG16":
            return new RawTexture.Format(35, 2, RawTexture.Kind.UNORM16);
         case "RGB16":
         case "RGBA16":
         case "RGB10_A2":
            return new RawTexture.Format(11, 4, RawTexture.Kind.UNORM16);
         case "R16_SNORM":
            return new RawTexture.Format(58, 1, RawTexture.Kind.SNORM16);
         case "RG16_SNORM":
            return new RawTexture.Format(37, 2, RawTexture.Kind.SNORM16);
         case "RGB16_SNORM":
         case "RGBA16_SNORM":
            return new RawTexture.Format(13, 4, RawTexture.Kind.SNORM16);
         case "R16F":
            return new RawTexture.Format(54, 1, RawTexture.Kind.FLOAT16);
         case "RG16F":
            return new RawTexture.Format(34, 2, RawTexture.Kind.FLOAT16);
         case "RGB16F":
         case "RGBA16F":
         case "R11F_G11F_B10F":
         case "RGB9_E5":
            return new RawTexture.Format(10, 4, RawTexture.Kind.FLOAT16);
         case "R16I":
            return new RawTexture.Format(59, 1, RawTexture.Kind.SINT16);
         case "RG16I":
            return new RawTexture.Format(38, 2, RawTexture.Kind.SINT16);
         case "RGB16I":
         case "RGBA16I":
            return new RawTexture.Format(14, 4, RawTexture.Kind.SINT16);
         case "R16UI":
            return new RawTexture.Format(57, 1, RawTexture.Kind.UINT16);
         case "RG16UI":
            return new RawTexture.Format(36, 2, RawTexture.Kind.UINT16);
         case "RGB16UI":
         case "RGBA16UI":
            return new RawTexture.Format(12, 4, RawTexture.Kind.UINT16);
         case "R32F":
            return new RawTexture.Format(41, 1, RawTexture.Kind.FLOAT32);
         case "RG32F":
            return new RawTexture.Format(16, 2, RawTexture.Kind.FLOAT32);
         case "RGB32F":
         case "RGBA32F":
            return new RawTexture.Format(2, 4, RawTexture.Kind.FLOAT32);
         case "R32I":
            return new RawTexture.Format(43, 1, RawTexture.Kind.SINT32);
         case "RG32I":
            return new RawTexture.Format(18, 2, RawTexture.Kind.SINT32);
         case "RGB32I":
         case "RGBA32I":
            return new RawTexture.Format(4, 4, RawTexture.Kind.SINT32);
         case "R32UI":
            return new RawTexture.Format(42, 1, RawTexture.Kind.UINT32);
         case "RG32UI":
            return new RawTexture.Format(17, 2, RawTexture.Kind.UINT32);
         case "RGB32UI":
         case "RGBA32UI":
            return new RawTexture.Format(3, 4, RawTexture.Kind.UINT32);
         default:
            return null;
      }
   }

   public static RawTexture read(String[] spec, byte[] data) {
      if (spec.length < 4) {
         throw new IllegalArgumentException("too few words for a raw texture");
      } else {
         String type = spec[0].toUpperCase(Locale.ROOT);
         int dims;
         String sampler;
         switch (type) {
            case "TEXTURE_1D":
               dims = 1;
               sampler = "1d";
               break;
            case "TEXTURE_2D":
               dims = 2;
               sampler = "2d";
               break;
            case "TEXTURE_RECTANGLE":
               dims = 2;
               sampler = "rect";
               break;
            case "TEXTURE_3D":
               dims = 3;
               sampler = "3d";
               break;
            default:
               throw new IllegalArgumentException("unknown texture type " + spec[0]);
         }

         if (spec.length != 4 + dims) {
            throw new IllegalArgumentException(type + " takes " + dims + " dimension" + (dims > 1 ? "s" : ""));
         } else {
            RawTexture.Format f = format(spec[1].toUpperCase(Locale.ROOT));
            if (f == null) {
               throw new IllegalArgumentException("unknown texture format " + spec[1]);
            } else {
               int[] size = new int[]{1, 1, 1};

               for (int i = 0; i < dims; i++) {
                  try {
                     size[i] = Integer.parseInt(spec[2 + i]);
                  } catch (NumberFormatException var36) {
                     throw new IllegalArgumentException("not a size: " + spec[2 + i]);
                  }

                  int max = dims == 3 ? 2048 : 16384;
                  if (size[i] < 1 || size[i] > max) {
                     throw new IllegalArgumentException("size " + size[i] + " out of 1.." + max);
                  }
               }

               String pixelFormat = spec[2 + dims].toUpperCase(Locale.ROOT);
               String pixelType = spec[3 + dims].toUpperCase(Locale.ROOT);
               boolean integerPixels = pixelFormat.endsWith("_INTEGER");
               if (integerPixels != f.kind.integer()) {
                  throw new IllegalArgumentException(spec[1] + " needs " + (f.kind.integer() ? "an" : "a non-") + "_INTEGER pixel format");
               } else {
                  String order = integerPixels ? pixelFormat.substring(0, pixelFormat.length() - 8) : pixelFormat;

                  int srcComponents = switch (order) {
                     case "RED" -> 1;
                     case "RG" -> 2;
                     case "RGB", "BGR" -> 3;
                     case "RGBA", "BGRA" -> 4;
                     default -> throw new IllegalArgumentException("unknown pixel format " + spec[2 + dims]);
                  };
                  boolean bgr = order.startsWith("BGR");
                  RawTexture.Source src = RawTexture.Source.of(pixelType, srcComponents);
                  long texelCount = (long)size[0] * size[1] * size[2];
                  long outBytes = texelCount * f.components * f.kind.bytes;
                  if (outBytes > 268435456L) {
                     throw new IllegalArgumentException("larger than 256 MB");
                  } else {
                     long rowBytes = (long)size[0] * src.texelBytes;
                     long aligned = rowBytes + 3L & -4L;
                     long rows = (long)size[1] * size[2];
                     long pitch;
                     if (data.length != rows * rowBytes && aligned != rowBytes && data.length >= (rows - 1L) * aligned + rowBytes) {
                        pitch = aligned;
                     } else {
                        if (data.length < rows * rowBytes) {
                           throw new IllegalArgumentException("the file has " + data.length + " bytes, " + rows * rowBytes + " needed");
                        }

                        pitch = rowBytes;
                     }

                     byte[] out = new byte[(int)outBytes];
                     double[] v = new double[4];
                     long[] n = new long[4];
                     int o = 0;

                     for (long row = 0L; row < rows; row++) {
                        int at = (int)(row * pitch);

                        for (int x = 0; x < size[0]; at += src.texelBytes) {
                           if (integerPixels) {
                              src.readIntegers(data, at, n);
                              if (bgr) {
                                 long t = n[0];
                                 n[0] = n[2];
                                 n[2] = t;
                              }

                              for (int c = 0; c < f.components; c++) {
                                 o = putInteger(out, o, f.kind, n[c]);
                              }
                           } else {
                              src.readNormalised(data, at, v);
                              if (bgr) {
                                 double t = v[0];
                                 v[0] = v[2];
                                 v[2] = t;
                              }

                              for (int c = 0; c < f.components; c++) {
                                 o = putValue(out, o, f.kind, v[c]);
                              }
                           }

                           x++;
                        }
                     }

                     return new RawTexture(sampler, dims, size[0], size[1], size[2], f, out);
                  }
               }
            }
         }
      }
   }

   private static int le16(byte[] d, int p) {
      return d[p] & 0xFF | (d[p + 1] & 0xFF) << 8;
   }

   private static int le32(byte[] d, int p) {
      return d[p] & 0xFF | (d[p + 1] & 0xFF) << 8 | (d[p + 2] & 0xFF) << 16 | (d[p + 3] & 0xFF) << 24;
   }

   private static int putValue(byte[] out, int o, RawTexture.Kind k, double x) {
      switch (k) {
         case UNORM8:
            out[o] = (byte)Math.round(clamp(x, 0.0, 1.0) * 255.0);
            return o + 1;
         case SNORM8:
            out[o] = (byte)Math.round(clamp(x, -1.0, 1.0) * 127.0);
            return o + 1;
         case UINT8:
         case SINT8:
         case UINT16:
         case SINT16:
         default:
            throw new IllegalStateException(k.name());
         case UNORM16:
            return put16(out, o, (int)Math.round(clamp(x, 0.0, 1.0) * 65535.0));
         case SNORM16:
            return put16(out, o, (int)Math.round(clamp(x, -1.0, 1.0) * 32767.0));
         case FLOAT16:
            return put16(out, o, Float.floatToFloat16((float)x));
         case FLOAT32:
            return put32(out, o, Float.floatToRawIntBits((float)x));
      }
   }

   private static int putInteger(byte[] out, int o, RawTexture.Kind k, long x) {
      switch (k) {
         case UINT8:
            out[o] = (byte)clamp(x, 0L, 255L);
            return o + 1;
         case SINT8:
            out[o] = (byte)clamp(x, -128L, 127L);
            return o + 1;
         case UNORM16:
         case SNORM16:
         case FLOAT16:
         case FLOAT32:
         default:
            throw new IllegalStateException(k.name());
         case UINT16:
            return put16(out, o, (int)clamp(x, 0L, 65535L));
         case SINT16:
            return put16(out, o, (int)clamp(x, -32768L, 32767L));
         case UINT32:
            return put32(out, o, (int)clamp(x, 0L, 4294967295L));
         case SINT32:
            return put32(out, o, (int)clamp(x, -2147483648L, 2147483647L));
      }
   }

   private static double clamp(double x, double lo, double hi) {
      return x < lo ? lo : (x > hi ? hi : x);
   }

   private static long clamp(long x, long lo, long hi) {
      return x < lo ? lo : (x > hi ? hi : x);
   }

   private static int put16(byte[] out, int o, int v) {
      out[o] = (byte)v;
      out[o + 1] = (byte)(v >> 8);
      return o + 2;
   }

   private static int put32(byte[] out, int o, int v) {
      out[o] = (byte)v;
      out[o + 1] = (byte)(v >> 8);
      out[o + 2] = (byte)(v >> 16);
      out[o + 3] = (byte)(v >> 24);
      return o + 4;
   }

   private static final class Format {
      final int dxgi;
      final int components;
      final RawTexture.Kind kind;

      Format(int dxgi, int components, RawTexture.Kind kind) {
         this.dxgi = dxgi;
         this.components = components;
         this.kind = kind;
      }
   }

   private static enum Kind {
      UNORM8(1),
      SNORM8(1),
      UINT8(1),
      SINT8(1),
      UNORM16(2),
      SNORM16(2),
      FLOAT16(2),
      UINT16(2),
      SINT16(2),
      FLOAT32(4),
      UINT32(4),
      SINT32(4);

      final int bytes;

      private Kind(int bytes) {
         this.bytes = bytes;
      }

      boolean integer() {
         return this == UINT8 || this == SINT8 || this == UINT16 || this == SINT16 || this == UINT32 || this == SINT32;
      }
   }

   private static final class Source {
      final String type;
      final int components;
      final int componentBytes;
      final int texelBytes;
      final boolean packed8888;
      final boolean packedRev;

      private Source(String type, int components, int componentBytes, boolean packed8888, boolean packedRev) {
         this.type = type;
         this.components = components;
         this.componentBytes = componentBytes;
         this.texelBytes = packed8888 ? 4 : components * componentBytes;
         this.packed8888 = packed8888;
         this.packedRev = packedRev;
      }

      static RawTexture.Source of(String type, int components) {
         switch (type) {
            case "BYTE":
            case "UNSIGNED_BYTE":
               return new RawTexture.Source(type, components, 1, false, false);
            case "SHORT":
            case "UNSIGNED_SHORT":
            case "HALF_FLOAT":
               return new RawTexture.Source(type, components, 2, false, false);
            case "INT":
            case "UNSIGNED_INT":
            case "FLOAT":
               return new RawTexture.Source(type, components, 4, false, false);
            case "UNSIGNED_INT_8_8_8_8":
            case "UNSIGNED_INT_8_8_8_8_REV":
               if (components != 4) {
                  throw new IllegalArgumentException(type + " needs four components");
               }

               return new RawTexture.Source("UNSIGNED_BYTE", 4, 1, true, type.endsWith("_REV"));
            default:
               throw new IllegalArgumentException("pixel type " + type + " is not supported");
         }
      }

      private double raw(byte[] d, int at, int c) {
         if (this.packed8888) {
            int shift = this.packedRev ? 8 * c : 24 - 8 * c;
            return d[at + shift / 8] & 255;
         } else {
            int p = at + c * this.componentBytes;
            String var5 = this.type;
            switch (var5) {
               case "BYTE":
                  return d[p];
               case "UNSIGNED_BYTE":
                  return d[p] & 255;
               case "SHORT":
                  return (short)RawTexture.le16(d, p);
               case "UNSIGNED_SHORT":
                  return RawTexture.le16(d, p);
               case "HALF_FLOAT":
                  return Float.float16ToFloat((short)RawTexture.le16(d, p));
               case "INT":
                  return RawTexture.le32(d, p);
               case "UNSIGNED_INT":
                  return RawTexture.le32(d, p) & 4294967295L;
               case "FLOAT":
                  return Float.intBitsToFloat(RawTexture.le32(d, p));
               default:
                  throw new IllegalStateException(this.type);
            }
         }
      }

      void readNormalised(byte[] d, int at, double[] v) {
         v[0] = v[1] = v[2] = 0.0;
         v[3] = 1.0;

         for (int c = 0; c < this.components; c++) {
            double x = this.raw(d, at, c);
            String var7 = this.type;
            switch (var7) {
               case "BYTE":
                  x = Math.max(x / 127.0, -1.0);
                  break;
               case "UNSIGNED_BYTE":
                  x /= 255.0;
                  break;
               case "SHORT":
                  x = Math.max(x / 32767.0, -1.0);
                  break;
               case "UNSIGNED_SHORT":
                  x /= 65535.0;
                  break;
               case "INT":
                  x = Math.max(x / 2.147483647E9, -1.0);
                  break;
               case "UNSIGNED_INT":
                  x /= 4.294967295E9;
            }

            v[c] = x;
         }
      }

      void readIntegers(byte[] d, int at, long[] n) {
         if (!this.type.equals("HALF_FLOAT") && !this.type.equals("FLOAT")) {
            n[0] = n[1] = n[2] = 0L;
            n[3] = 1L;

            for (int c = 0; c < this.components; c++) {
               n[c] = (long)this.raw(d, at, c);
            }
         } else {
            throw new IllegalArgumentException("an _INTEGER pixel format needs an integer pixel type");
         }
      }
   }
}
