package dev.aetheris.shaders;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class PackConfig {
   public static final int BUFFERS = 16;
   public final int[] format = new int[16];
   public final boolean[] formatSet = new boolean[16];
   public final boolean[] clear = new boolean[16];
   public final float[][] clearColor = new float[16][];
   public final boolean[] mipmap = new boolean[16];
   public int shadowMapResolution = 1024;
   public final int[] shadowFormat = new int[]{28, 28};
   public final boolean[] shadowClear = new boolean[]{true, true};
   public final float[][] shadowClearColor = new float[][]{{1.0F, 1.0F, 1.0F, 1.0F}, {1.0F, 1.0F, 1.0F, 1.0F}};
   public final boolean[] shadowNearest = new boolean[2];
   public final boolean[] shadowMipmap = new boolean[2];
   public final boolean[] shadowColorMipmap = new boolean[2];
   public final boolean[] shadowColorNearest = new boolean[2];
   public float shadowDistance = 160.0F;
   public float shadowMapFov = -1.0F;
   public float shadowDistanceRenderMul = -1.0F;
   public float shadowIntervalSize = 2.0F;
   public float sunPathRotation = 0.0F;
   public float eyeBrightnessHalflife = 10.0F;
   public float centerDepthHalflife = 1.0F;
   public float wetnessHalflife = 600.0F;
   public float drynessHalflife = 200.0F;
   public float ambientOcclusionLevel = 1.0F;
   public int countInstances = 1;
   public int noiseTextureResolution = 256;
   public final Set<String> errors = new LinkedHashSet<>();
   public static final int DXGI_RGBA32F = 2;
   public static final int DXGI_RGBA32UI = 3;
   public static final int DXGI_RGBA32I = 4;
   public static final int DXGI_RGBA16F = 10;
   public static final int DXGI_RGBA16 = 11;
   public static final int DXGI_RGBA16UI = 12;
   public static final int DXGI_RGBA16_SNORM = 13;
   public static final int DXGI_RGBA16I = 14;
   public static final int DXGI_RG32F = 16;
   public static final int DXGI_RG32UI = 17;
   public static final int DXGI_RG32I = 18;
   public static final int DXGI_RGB10_A2 = 24;
   public static final int DXGI_R11G11B10F = 26;
   public static final int DXGI_RGBA8 = 28;
   public static final int DXGI_RGBA8UI = 30;
   public static final int DXGI_RGBA8_SNORM = 31;
   public static final int DXGI_RGBA8I = 32;
   public static final int DXGI_RG16F = 34;
   public static final int DXGI_RG16 = 35;
   public static final int DXGI_RG16UI = 36;
   public static final int DXGI_RG16_SNORM = 37;
   public static final int DXGI_RG16I = 38;
   public static final int DXGI_R32F = 41;
   public static final int DXGI_R32UI = 42;
   public static final int DXGI_R32I = 43;
   public static final int DXGI_RG8 = 49;
   public static final int DXGI_RG8UI = 50;
   public static final int DXGI_RG8_SNORM = 51;
   public static final int DXGI_RG8I = 52;
   public static final int DXGI_R16F = 54;
   public static final int DXGI_R16 = 56;
   public static final int DXGI_R16UI = 57;
   public static final int DXGI_R16_SNORM = 58;
   public static final int DXGI_R16I = 59;
   public static final int DXGI_R8 = 61;
   public static final int DXGI_R8UI = 62;
   public static final int DXGI_R8_SNORM = 63;
   public static final int DXGI_R8I = 64;
   private static final Map<String, Integer> FORMATS = new HashMap<>();

   public PackConfig() {
      Arrays.fill(this.format, 28);
      Arrays.fill(this.clear, true);
   }

   private static void f(int dxgi, String... names) {
      for (String n : names) {
         FORMATS.put(n, dxgi);
      }
   }

   public static int dxgi(String name) {
      Integer v = FORMATS.get(name.trim().toUpperCase(Locale.ROOT));
      return v == null ? -1 : v;
   }

   public static int bufferIndex(String prefix) {
      switch (prefix) {
         case "gcolor":
            return 0;
         case "gdepth":
            return 1;
         case "gnormal":
            return 2;
         case "composite":
            return 3;
         case "gaux1":
            return 4;
         case "gaux2":
            return 5;
         case "gaux3":
            return 6;
         case "gaux4":
            return 7;
         default:
            if (!prefix.startsWith("colortex")) {
               return -1;
            } else {
               try {
                  int i = Integer.parseInt(prefix.substring(8));
                  return i >= 0 && i < 16 ? i : -1;
               } catch (NumberFormatException var4) {
                  return -1;
               }
            }
      }
   }

   public static PackConfig read(Collection<ProgramInfo> programs) {
      PackConfig c = new PackConfig();

      for (ProgramInfo p : programs) {
         for (String line : p.config) {
            c.line(line);
         }
      }

      return c;
   }

   void line(String line) {
      if (line.startsWith("SHADOWRES:")) {
         this.shadowMapResolution = (int)this.num(line.substring(10), this.shadowMapResolution);
      } else if (line.startsWith("SHADOWFOV:")) {
         this.shadowMapFov = this.num(line.substring(10), this.shadowMapFov);
      } else if (line.startsWith("SHADOWHPL:")) {
         this.shadowDistance = this.num(line.substring(10), this.shadowDistance);
      } else if (line.startsWith("WETNESSHL:")) {
         this.wetnessHalflife = this.num(line.substring(10), this.wetnessHalflife);
      } else if (line.startsWith("DRYNESSHL:")) {
         this.drynessHalflife = this.num(line.substring(10), this.drynessHalflife);
      } else if (line.startsWith("GAUX4FORMAT:")) {
         this.setFormat(7, line.substring(12));
      } else if (line.startsWith("const ")) {
         this.constLine(line);
      }
   }

   private void constLine(String line) {
      String body = line.substring(6).trim();
      int eq = body.indexOf(61);
      int semi = body.lastIndexOf(59);
      if (eq >= 0) {
         String[] decl = body.substring(0, eq).trim().split("\\s+");
         if (decl.length == 2) {
            String type = decl[0];
            String name = decl[1];
            String value = body.substring(eq + 1, semi > eq ? semi : body.length()).trim();
            switch (name) {
               case "shadowMapResolution":
                  this.shadowMapResolution = (int)this.num(value, this.shadowMapResolution);
                  return;
               case "shadowDistance":
                  this.shadowDistance = this.num(value, this.shadowDistance);
                  return;
               case "shadowMapFov":
                  this.shadowMapFov = this.num(value, this.shadowMapFov);
                  return;
               case "shadowIntervalSize":
                  this.shadowIntervalSize = this.num(value, this.shadowIntervalSize);
                  return;
               case "sunPathRotation":
                  this.sunPathRotation = this.num(value, this.sunPathRotation);
                  return;
               case "eyeBrightnessHalflife":
                  this.eyeBrightnessHalflife = this.num(value, this.eyeBrightnessHalflife);
                  return;
               case "centerDepthHalflife":
                  this.centerDepthHalflife = this.num(value, this.centerDepthHalflife);
                  return;
               case "wetnessHalflife":
                  this.wetnessHalflife = this.num(value, this.wetnessHalflife);
                  return;
               case "drynessHalflife":
                  this.drynessHalflife = this.num(value, this.drynessHalflife);
                  return;
               case "ambientOcclusionLevel":
                  this.ambientOcclusionLevel = this.num(value, this.ambientOcclusionLevel);
                  return;
               case "shadowDistanceRenderMul":
                  this.shadowDistanceRenderMul = this.num(value, this.shadowDistanceRenderMul);
                  return;
               case "countInstances":
                  this.countInstances = (int)this.num(value, this.countInstances);
                  return;
               case "noiseTextureResolution":
                  this.noiseTextureResolution = (int)this.num(value, this.noiseTextureResolution);
                  return;
               case "shadowtexNearest":
               case "shadowtex0Nearest":
               case "shadow0MinMagNearest":
                  this.shadowNearest[0] = value.startsWith("true");
                  return;
               case "shadowtex1Nearest":
               case "shadow1MinMagNearest":
                  this.shadowNearest[1] = value.startsWith("true");
                  return;
               case "generateShadowMipmap":
                  this.shadowMipmap[0] = this.shadowMipmap[1] = value.startsWith("true");
                  return;
               case "generateShadowColorMipmap":
                  this.shadowColorMipmap[0] = this.shadowColorMipmap[1] = value.startsWith("true");
                  return;
               case "shadowtexMipmap":
               case "shadowtex0Mipmap":
                  this.shadowMipmap[0] = value.startsWith("true");
                  return;
               case "shadowtex1Mipmap":
                  this.shadowMipmap[1] = value.startsWith("true");
                  return;
               default:
                  if (!name.startsWith("shadowcolor") && !name.startsWith("shadowColor")) {
                     for (String suffix : new String[]{"Format", "ClearColor", "Clear", "MipmapEnabled"}) {
                        if (name.endsWith(suffix)) {
                           int b = bufferIndex(name.substring(0, name.length() - suffix.length()));
                           if (b < 0) {
                              return;
                           }

                           switch (suffix) {
                              case "Format":
                                 if (type.equals("int")) {
                                    this.setFormat(b, value);
                                 }

                                 return;
                              case "ClearColor":
                                 float[] v = vec4(value);
                                 if (v != null) {
                                    this.clearColor[b] = v;
                                 } else {
                                    this.errors.add(name + " = " + value);
                                 }

                                 return;
                              case "Clear":
                                 this.clear[b] = !value.startsWith("false");
                                 return;
                              default:
                                 this.mipmap[b] = value.startsWith("true");
                                 return;
                           }
                        }
                     }
                  } else {
                     String rest = name.substring(11);
                     int k = rest.startsWith("0") ? 0 : (rest.startsWith("1") ? 1 : -1);
                     if (k >= 0) {
                        String var11 = rest.substring(1);
                        switch (var11) {
                           case "Format":
                              int f = dxgi(value);
                              if (f >= 0) {
                                 this.shadowFormat[k] = f;
                              } else {
                                 this.errors.add(name + " = " + value);
                              }

                              return;
                           case "Clear":
                              this.shadowClear[k] = !value.startsWith("false");
                              return;
                           case "ClearColor":
                              float[] v = vec4(value);
                              if (v != null) {
                                 this.shadowClearColor[k] = v;
                              } else {
                                 this.errors.add(name + " = " + value);
                              }

                              return;
                           case "Mipmap":
                              this.shadowColorMipmap[k] = value.startsWith("true");
                              return;
                           case "Nearest":
                              this.shadowColorNearest[k] = value.startsWith("true");
                              return;
                           case "MinMagNearest":
                              if (name.startsWith("shadowColor")) {
                                 this.shadowColorNearest[k] = value.startsWith("true");
                              }

                              return;
                        }
                     }
                  }
            }
         }
      }
   }

   private void setFormat(int b, String name) {
      int f = dxgi(name);
      if (f >= 0) {
         this.format[b] = f;
         this.formatSet[b] = true;
      } else {
         this.errors.add("format " + name + " of colour buffer " + b);
      }
   }

   private float num(String s, float def) {
      s = s.trim();
      if (s.endsWith("f") || s.endsWith("F")) {
         s = s.substring(0, s.length() - 1);
      }

      try {
         return Float.parseFloat(s);
      } catch (NumberFormatException var4) {
         this.errors.add("the number " + s);
         return def;
      }
   }

   static float[] vec4(String s) {
      s = s.trim();
      if (s.startsWith("vec4(") && s.endsWith(")")) {
         String[] parts = s.substring(5, s.length() - 1).split(",");
         float[] v = new float[4];

         try {
            if (parts.length == 1) {
               Arrays.fill(v, Float.parseFloat(trimF(parts[0])));
               return v;
            } else if (parts.length != 4) {
               return null;
            } else {
               for (int i = 0; i < 4; i++) {
                  v[i] = Float.parseFloat(trimF(parts[i]));
               }

               return v;
            }
         } catch (NumberFormatException var4) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static String trimF(String s) {
      s = s.trim();
      return !s.endsWith("f") && !s.endsWith("F") ? s : s.substring(0, s.length() - 1);
   }

   static {
      f(61, "R8", "RED");
      f(49, "RG8", "RG");
      f(28, "RGB8", "RGBA8", "RGBA", "RGB", "BGRA", "BGR", "R3_G3_B2", "RGB5_A1", "RGBA2", "RGBA4", "RGB4", "RGB5");
      f(63, "R8_SNORM");
      f(51, "RG8_SNORM");
      f(31, "RGB8_SNORM", "RGBA8_SNORM");
      f(64, "R8I");
      f(52, "RG8I");
      f(32, "RGB8I", "RGBA8I");
      f(62, "R8UI");
      f(50, "RG8UI");
      f(30, "RGB8UI", "RGBA8UI");
      f(56, "R16");
      f(35, "RG16");
      f(11, "RGB16", "RGBA16");
      f(58, "R16_SNORM");
      f(37, "RG16_SNORM");
      f(13, "RGB16_SNORM", "RGBA16_SNORM");
      f(54, "R16F");
      f(34, "RG16F");
      f(10, "RGB16F", "RGBA16F", "RGB9_E5");
      f(59, "R16I");
      f(38, "RG16I");
      f(14, "RGB16I", "RGBA16I");
      f(57, "R16UI");
      f(36, "RG16UI");
      f(12, "RGB16UI", "RGBA16UI");
      f(41, "R32F");
      f(16, "RG32F");
      f(2, "RGB32F", "RGBA32F");
      f(43, "R32I");
      f(18, "RG32I");
      f(4, "RGB32I", "RGBA32I");
      f(42, "R32UI");
      f(17, "RG32UI");
      f(3, "RGB32UI", "RGBA32UI");
      f(24, "RGB10_A2");
      f(26, "R11F_G11F_B10F");
   }
}
