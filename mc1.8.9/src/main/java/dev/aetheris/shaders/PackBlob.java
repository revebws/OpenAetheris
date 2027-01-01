package dev.aetheris.shaders;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;

public final class PackBlob {
   public final ByteBuffer blob;
   public final FrameLayout frame;
   public final String text;
   public final TreeSet<Integer> buffers;
   private static final Map<String, Integer> BUILTINS = new HashMap<>();

   private PackBlob(ByteBuffer blob, FrameLayout frame, String text, TreeSet<Integer> buffers) {
      this.blob = blob;
      this.frame = frame;
      this.text = text;
      this.buffers = buffers;
   }

   public static boolean builtin(String name) {
      return BUILTINS.containsKey(name);
   }

   static int unitBuffer(int kind, int unit) {
      if (kind == 2 && unit >= 0 && unit <= 3) {
         return unit;
      } else if (unit >= 7 && unit <= 10) {
         return unit - 3;
      } else {
         return unit >= 16 && unit <= 23 ? unit - 8 : -1;
      }
   }

   static int[] targets(ProgramInfo info) {
      if (info.outputs.isEmpty()) {
         return new int[0];
      } else {
         int[] dir = info.drawBuffers();
         int n = info.outputs.last() + 1;
         if (dir != null) {
            n = Math.min(n, dir.length);
         }

         n = Math.min(n, 8);
         int[] t = new int[Math.max(n, 0)];

         for (int i = 0; i < t.length; i++) {
            int b = dir != null ? dir[i] : i;
            t[i] = info.outputs.contains(i) && b >= 0 && b < 16 ? b : -1;
         }

         return t;
      }
   }

   public static Map<String, String> properties(List<String> lines) {
      Map<String, String> m = new LinkedHashMap<>();

      for (String l : lines) {
         int eq = l.indexOf(61);
         if (eq > 0) {
            m.put(l.substring(0, eq).trim(), l.substring(eq + 1).trim());
         }
      }

      return m;
   }

   private static void overrides(StringBuilder text, PackCompiler.Compiled c, Map<String, String> props) {
      String b = props.get("blend." + c.name);
      if (b != null) {
         int[] v = ProgramState.blend(b);
         if (ProgramState.off(b)) {
            text.append("blend ").append(c.id).append(" off\n");
         } else if (v != null) {
            text.append("blend ").append(c.id).append(' ').append(v[0]).append(' ').append(v[1]).append(' ').append(v[2]).append(' ').append(v[3]).append('\n');
         }
      }

      String a = props.get("alphaTest." + c.name);
      if (a != null) {
         float[] v = ProgramState.alphaTest(a);
         if (ProgramState.off(a)) {
            text.append("alpha ").append(c.id).append(" off\n");
         } else if (v != null) {
            text.append("alpha ").append(c.id).append(' ').append((int)v[0]).append(' ').append(num(v[1])).append('\n');
         }
      }
   }

   static void flipOverrides(Map<String, String> props, String program, Set<Integer> flips) {
      String prefix = "flip." + program + ".";

      for (Entry<String, String> e : props.entrySet()) {
         String k = e.getKey();
         if (k.startsWith(prefix)) {
            int b = PackConfig.bufferIndex(k.substring(prefix.length()).trim());
            String v = e.getValue().trim();
            if (b >= 0) {
               if (v.equals("true")) {
                  flips.add(b);
               } else if (v.equals("false")) {
                  flips.remove(b);
               }
            }
         }
      }
   }

   static int backFaceLayers(Map<String, String> props) {
      String[] layers = new String[]{"solid", "cutoutMipped", "cutout", "translucent"};
      int mask = 0;

      for (int i = 0; i < layers.length; i++) {
         String v = props.get("backFace." + layers[i]);
         if (v != null && v.trim().equals("true")) {
            mask |= 1 << i;
         }
      }

      return mask;
   }

   static float[] scale(String value) {
      if (value == null) {
         return null;
      } else {
         String[] w = value.trim().split("\\s+");
         if (w.length != 1 && w.length != 3) {
            return null;
         } else {
            try {
               float s = Float.parseFloat(w[0]);
               float x = w.length == 3 ? Float.parseFloat(w[1]) : 0.0F;
               float y = w.length == 3 ? Float.parseFloat(w[2]) : 0.0F;
               return s > 0.0F && s <= 1.0F && x >= 0.0F && x <= 1.0F && y >= 0.0F && y <= 1.0F && (s != 1.0F || x != 0.0F || y != 0.0F)
                  ? new float[]{s, x, y}
                  : null;
            } catch (NumberFormatException var5) {
               return null;
            }
         }
      }
   }

   static String bufferSize(Map<String, String> props, int b) {
      for (Entry<String, String> e : props.entrySet()) {
         String k = e.getKey();
         if (k.startsWith("size.buffer.") && PackConfig.bufferIndex(k.substring(12).trim()) == b) {
            String[] v = e.getValue().trim().split("\\s+");
            if (v.length != 2) {
               return null;
            }

            try {
               boolean relative = v[0].contains(".") || v[1].contains(".");
               float w = Float.parseFloat(v[0]);
               float h = Float.parseFloat(v[1]);
               if (relative ? w > 0.0F && h > 0.0F && w <= 16.0F && h <= 16.0F : w >= 1.0F && h >= 1.0F && w <= 16384.0F && h <= 16384.0F) {
                  return relative ? "1 " + num(w) + " " + num(h) : "0 " + (int)w + " " + (int)h;
               }

               return null;
            } catch (NumberFormatException var9) {
               return null;
            }
         }
      }

      return null;
   }

   public static PackBlob build(PackCompiler.Result r, Map<String, String> props) {
      return build(r, props, Collections.emptyList());
   }

   public static PackBlob build(PackCompiler.Result r, Map<String, String> props, List<PackTextures.Texture> textures) {
      return build(r, props, textures, null);
   }

   public static PackBlob build(PackCompiler.Result r, Map<String, String> props, List<PackTextures.Texture> textures, ShaderSettings settings) {
      ShaderSettings set = settings != null ? settings : new ShaderSettings();
      FrameLayout frame = new FrameLayout();
      StringBuilder text = new StringBuilder(65536);
      ByteArrayOutputStream bin = new ByteArrayOutputStream(1048576);
      PackConfig cfg = r.config;
      TreeSet<Integer> used = new TreeSet<>();
      used.add(0);
      boolean gdepth = false;
      Map<PackCompiler.Compiled, int[]> targets = new HashMap<>();
      boolean waterShadow = false;

      for (PackCompiler.Compiled c : r.programs) {
         int[] t = targets(c.info);
         if (c.kind != 1) {
            for (int b : t) {
               if (b >= 0) {
                  used.add(b);
               }
            }
         } else {
            for (int i = 0; i < t.length; i++) {
               t[i] = t[i] != 0 && t[i] != 1 ? -1 : t[i];
            }
         }

         targets.put(c, t);

         for (ProgramInfo.Texture tx : c.info.textures) {
            int bx = unitBuffer(c.kind, tx.unit);
            if (bx >= 0) {
               used.add(bx);
            }

            gdepth |= tx.name.equals("gdepth");
            waterShadow |= tx.name.equals("watershadow");
         }
      }

      for (int bx : used) {
         int format = cfg.format[bx];
         if (bx == 1 && gdepth && !cfg.formatSet[1]) {
            format = 2;
         }

         float[] c = cfg.clearColor[bx];
         int mode;
         if (!cfg.clear[bx]) {
            mode = 0;
         } else if (c != null) {
            mode = 1;
         } else if (bx == 0) {
            mode = 2;
            c = new float[4];
         } else {
            mode = 1;
            c = bx == 1 ? new float[]{1.0F, 1.0F, 1.0F, 1.0F} : new float[4];
         }

         if (c == null) {
            c = new float[4];
         }

         text.append("colortex ").append(bx).append(' ').append(format).append(' ').append(mode);

         for (float v : c) {
            text.append(' ').append(num(v));
         }

         text.append(' ').append(cfg.mipmap[bx] ? 1 : 0).append('\n');
         String size = bufferSize(props, bx);
         if (size != null) {
            text.append("size ").append(bx).append(' ').append(size).append('\n');
         }
      }

      text.append("noise ").append(Math.max(1, Math.min(4096, cfg.noiseTextureResolution))).append('\n');
      if (set.renderQuality != 1.0F) {
         text.append("quality ").append(num(set.renderQuality)).append('\n');
      }

      if (set.antialiasing > 0) {
         text.append("fxaa ").append(set.antialiasing).append('\n');
      }

      if (cfg.countInstances > 1) {
         text.append("instances ").append(Math.min(cfg.countInstances, 64)).append('\n');
      }

      if (!set.normalMap || !set.specularMap) {
         text.append("maps ").append(set.normalMap ? 1 : 0).append(' ').append(set.specularMap ? 1 : 0).append('\n');
      }

      if (r.slot("shadow") != null) {
         int res = Math.round(cfg.shadowMapResolution * set.shadowQuality);
         text.append("shadow ").append(Math.max(16, Math.min(16384, res)));
         text.append(' ').append(cfg.shadowFormat[0]).append(' ').append(cfg.shadowFormat[1]);

         for (int k = 0; k < 2; k++) {
            text.append(' ').append(cfg.shadowClear[k] ? 1 : 0);

            for (float v : cfg.shadowClearColor[k]) {
               text.append(' ').append(num(v));
            }
         }

         text.append(' ').append(cfg.shadowNearest[0] ? 1 : 0).append(' ').append(cfg.shadowNearest[1] ? 1 : 0);

         for (boolean[] flags : new boolean[][]{cfg.shadowMipmap, cfg.shadowColorNearest, cfg.shadowColorMipmap}) {
            text.append(' ').append(flags[0] ? 1 : 0).append(' ').append(flags[1] ? 1 : 0);
         }

         text.append('\n');
      }

      List<PackTextures.Texture> bound = new ArrayList<>();

      for (PackTextures.Texture tx : textures) {
         tx.line = tx.raw == null && tx.handle <= 0 && !tx.resource() ? -1 : bound.size();
         if (tx.raw != null) {
            RawTexture raw = tx.raw;
            long[] o = put(bin, raw.texels);
            text.append("rawtexture ")
               .append(raw.dims)
               .append(' ')
               .append(raw.width)
               .append(' ')
               .append(raw.height)
               .append(' ')
               .append(raw.depth)
               .append(' ')
               .append(raw.dxgiFormat)
               .append(' ')
               .append(raw.texelBytes)
               .append(' ')
               .append(o[0])
               .append(' ')
               .append(o[1])
               .append(' ')
               .append(tx.blur ? 1 : 0)
               .append(' ')
               .append(tx.clamp ? 1 : 0)
               .append('\n');
            bound.add(tx);
         } else if (tx.line >= 0) {
            text.append("texture ").append(Math.max(tx.handle, 0)).append(' ').append(tx.blur ? 1 : 0).append(' ').append(tx.clamp ? 1 : 0).append('\n');
            bound.add(tx);
         }
      }

      for (PackCompiler.Compiled cx : r.programs) {
         PackBlob.CustomUnits custom = new PackBlob.CustomUnits();
         String stage = PackTextures.stageOf(cx);

         for (int i = 0; i < bound.size(); i++) {
            PackTextures.Texture txx = bound.get(i);
            if (txx.stage == null || txx.stage.equals(stage)) {
               int unit = PackTextures.unit(txx.unitName, cx.kind);
               if (unit >= 0) {
                  custom.put(unit, txx.raw != null ? txx.raw.sampler : null, 100 + i);
               }
            }
         }

         long[] vs = put(bin, cx.result.vertex);
         long[] gs = put(bin, cx.result.geometry);
         long[] ps = put(bin, cx.result.fragment);
         long[] tvs = put(bin, cx.terrain == null ? null : cx.terrain.vertex);
         text.append("program ").append(cx.id).append(' ').append(cx.kind).append(' ').append(cx.name);

         for (long[] o : new long[][]{vs, gs, ps, tvs}) {
            text.append(' ').append(o[0]).append(' ').append(o[1]);
         }

         text.append('\n');
         if (cx.result.lineGeometry != null && cx.result.geometry == null) {
            long[] lgs = put(bin, cx.result.lineGeometry);
            text.append("lines ").append(cx.id).append(' ').append(lgs[0]).append(' ').append(lgs[1]).append('\n');
         }

         if (cx.flat != null) {
            long[] fgs = put(bin, cx.flat.geometry);
            long[] fps = put(bin, cx.flat.fragment);
            text.append("flat ")
               .append(cx.id)
               .append(' ')
               .append(fgs[0])
               .append(' ')
               .append(fgs[1])
               .append(' ')
               .append(fps[0])
               .append(' ')
               .append(fps[1])
               .append('\n');
         }

         int[] t = targets.get(cx);
         text.append("targets ").append(cx.id).append(' ').append(t.length);

         for (int bx : t) {
            text.append(' ').append(bx);
         }

         text.append('\n');
         overrides(text, cx, props);
         uniforms(text, frame, cx.id, cx.info, false, custom, waterShadow);
         if (cx.terrainInfo != null) {
            uniforms(text, frame, cx.id, cx.terrainInfo, true, custom, waterShadow);
         }

         if (cx.kind == 2) {
            TreeSet<Integer> f = new TreeSet<>();

            for (int bx : t) {
               if (bx >= 0) {
                  f.add(bx);
               }
            }

            flipOverrides(props, cx.name, f);
            if (!f.isEmpty()) {
               text.append("flip ").append(cx.id);

               for (int bxx : f) {
                  text.append(' ').append(bxx);
               }

               text.append('\n');
            }

            float[] s = cx == r.finalProgram ? null : scale(props.get("scale." + cx.name));
            if (s != null) {
               text.append("scale ").append(cx.id).append(' ').append(num(s[0])).append(' ').append(num(s[1])).append(' ').append(num(s[2])).append('\n');
            }
         }
      }

      for (String pre : new String[]{"deferred", "composite"}) {
         TreeSet<Integer> f = new TreeSet<>();
         flipOverrides(props, pre + "_pre", f);
         if (!f.isEmpty()) {
            text.append("preflip ").append(pre);

            for (int bxx : f) {
               text.append(' ').append(bxx);
            }

            text.append('\n');
         }
      }

      int backFace = backFaceLayers(props);
      if (backFace != 0) {
         text.append("backface ").append(backFace).append('\n');
      }

      seq(text, "prepare", r.prepare);
      seq(text, "deferred", r.deferred);
      seq(text, "composite", r.composite);
      List<PackCompiler.Compiled> fin = new ArrayList<>();
      if (r.finalProgram != null) {
         fin.add(r.finalProgram);
      }

      seq(text, "final", fin);
      byte[] t = text.toString().getBytes(StandardCharsets.US_ASCII);
      byte[] bxx = bin.toByteArray();
      ByteBuffer blob = ByteBuffer.allocateDirect(4 + t.length + bxx.length).order(ByteOrder.LITTLE_ENDIAN);
      blob.putInt(t.length).put(t).put(bxx).flip();
      return new PackBlob(blob, frame, text.toString(), used);
   }

   private static void uniforms(
      StringBuilder text, FrameLayout frame, int id, ProgramInfo info, boolean terrain, PackBlob.CustomUnits custom, boolean waterShadow
   ) {
      for (ProgramInfo.CBuffer cb : info.cbuffers) {
         char stage = terrain ? 116 : cb.stage;
         if (!terrain || cb.stage == 'v') {
            int size = cb.bytes + 15 & -16;
            text.append("cb ").append(id).append(' ').append(stage).append(' ').append(cb.register).append(' ').append(size).append('\n');

            for (ProgramInfo.Uniform u : cb.uniforms) {
               Integer b = BUILTINS.get(u.name);
               String head = "u " + id + " " + stage + " " + cb.register + " " + u.offset + " " + u.count + " " + u.stride;
               if (b != null) {
                  int bytes = FrameLayout.bytes(u.type);
                  text.append(head).append(" B ").append(b).append(' ').append(bytes < 0 ? 16 : bytes).append('\n');
               } else {
                  FrameLayout.Entry e = frame.entry(u.name, u.type, u.count);
                  if (e != null) {
                     String init = info.defaults.get(u.name);
                     if (init != null && e.fallback == null && u.count == 1 && !e.matrix()) {
                        e.fallback = FrameLayout.parseInitializer(init, e.components());
                     }

                     text.append(head).append(" F ").append(e.offset).append(' ').append(e.stride).append(' ').append(e.bytes).append('\n');
                  }
               }
            }
         }
      }

      for (ProgramInfo.Texture tx : info.textures) {
         if ((!terrain || tx.stage == 'v') && tx.t < 60 && tx.unit >= 0) {
            int unit = custom.resolve(tx.unit, tx.dimension);
            int own = waterShadow && tx.unit == 4 && tx.name.equals("shadow") ? 5 : tx.unit;
            if (unit == tx.unit) {
               unit = own;
            }

            text.append("tex ")
               .append(id)
               .append(' ')
               .append(terrain ? 't' : tx.stage)
               .append(' ')
               .append(tx.t)
               .append(' ')
               .append(tx.s)
               .append(' ')
               .append(unit)
               .append(' ')
               .append(tx.comparison ? 1 : 0);
            if (unit >= 100) {
               text.append(' ').append(own);
            }

            text.append('\n');
         }
      }
   }

   private static void seq(StringBuilder text, String name, List<PackCompiler.Compiled> programs) {
      if (!programs.isEmpty()) {
         text.append("seq ").append(name);

         for (PackCompiler.Compiled c : programs) {
            text.append(' ').append(c.id);
         }

         text.append('\n');
      }
   }

   private static long[] put(ByteArrayOutputStream bin, byte[] code) {
      if (code != null && code.length != 0) {
         long off = bin.size();
         bin.write(code, 0, code.length);
         return new long[]{off, code.length};
      } else {
         return new long[]{0L, 0L};
      }
   }

   static String num(float v) {
      if (Float.isNaN(v)) {
         v = 0.0F;
      } else if (Float.isInfinite(v)) {
         v = Math.copySign(Float.MAX_VALUE, v);
      }

      return String.format(Locale.ROOT, "%.6g", v);
   }

   static {
      String[] names = new String[]{
         "aet_ProjectionMatrix",
         "aet_ProjectionMatrixInverse",
         "aet_CameraModelView",
         "aet_CameraModelViewInverse",
         "aet_ModelViewMatrix",
         "aet_ModelViewMatrixInverse",
         "aet_ModelViewProjectionMatrix",
         "aet_NormalMatrix",
         "aet_TextureMatrix",
         "aet_InputMask",
         "aet_CurrentColor",
         "aet_CurrentTexCoord0",
         "aet_CurrentTexCoord1",
         "aet_CurrentNormal",
         "aet_AlphaTest",
         "aet_CamBlock",
         "aet_CamFrac",
         "aet_Fog.color",
         "aet_Fog.density",
         "aet_Fog.start",
         "aet_Fog.end",
         "aet_Fog.scale",
         "fogMode",
         "entityColor",
         "entityId",
         "blockEntityId",
         "renderStage",
         "alphaTestRef",
         "blendFunc",
         "instanceId",
         "aet_PrimitiveShift"
      };

      for (int i = 0; i < names.length; i++) {
         BUILTINS.put(names[i], i);
      }

      BUILTINS.put("fogDensity", 18);
      BUILTINS.put("fogStart", 19);
      BUILTINS.put("fogEnd", 20);
   }

   static final class CustomUnits {
      private final Map<Integer, Integer> images = new HashMap<>();
      private final Map<String, Integer> raw = new HashMap<>();

      void put(int unit, String sampler, int line) {
         if (sampler == null) {
            this.images.put(unit, line);
         } else {
            this.raw.put(unit + "/" + sampler, line);
         }
      }

      int resolve(int unit, String sampler) {
         Integer r = this.raw.get(unit + "/" + sampler);
         return r != null ? r : this.images.getOrDefault(unit, unit);
      }
   }
}
