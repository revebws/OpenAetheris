package dev.aetheris.shaders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public final class ProgramInfo {
   public final List<String> config = new ArrayList<>();
   public final List<ProgramInfo.CBuffer> cbuffers = new ArrayList<>();
   public final List<ProgramInfo.Texture> textures = new ArrayList<>();
   public final TreeSet<Integer> outputs = new TreeSet<>();
   public final TreeSet<Integer> inputs = new TreeSet<>();
   public final Map<String, String> defaults = new HashMap<>();
   public boolean flatColor;

   public static ProgramInfo parse(String info) {
      ProgramInfo p = new ProgramInfo();
      if (info == null) {
         return p;
      } else {
         ProgramInfo.CBuffer cb = null;

         for (String line : info.split("\n")) {
            line = line.trim();
            if (!line.isEmpty()) {
               if (line.startsWith("config ")) {
                  p.config.add(line.substring(7).trim());
               } else if (line.equals("flatcolor")) {
                  p.flatColor = true;
               } else if (line.startsWith("default ")) {
                  String rest = line.substring(8).trim();
                  int sp = rest.indexOf(32);
                  if (sp > 0) {
                     String init = rest.substring(sp + 1).trim();
                     if (init.endsWith(";")) {
                        init = init.substring(0, init.length() - 1).trim();
                     }

                     p.defaults.put(rest.substring(0, sp), init);
                  }
               } else {
                  String[] w = line.split("\\s+");

                  try {
                     String var14 = w[0];
                     switch (var14) {
                        case "input":
                           p.inputs.add(Integer.parseInt(w[2]));
                           break;
                        case "output":
                           p.outputs.add(Integer.parseInt(w[1]));
                           break;
                        case "cbuffer":
                           cb = new ProgramInfo.CBuffer(w[1].charAt(0), Integer.parseInt(w[2]), Integer.parseInt(w[3]));
                           p.cbuffers.add(cb);
                           break;
                        case "uniform":
                           char stage = w[1].charAt(0);
                           if (cb != null && cb.stage == stage) {
                              cb.uniforms.add(new ProgramInfo.Uniform(w[2], w[3], Integer.parseInt(w[4]), Integer.parseInt(w[5]), Integer.parseInt(w[6])));
                           }
                           break;
                        case "texture":
                           p.textures
                              .add(
                                 new ProgramInfo.Texture(
                                    w[1].charAt(0), w[2], Integer.parseInt(w[3]), Integer.parseInt(w[4]), Integer.parseInt(w[5]), w[6], "1".equals(w[7])
                                 )
                              );
                     }
                  } catch (RuntimeException var11) {
                  }
               }
            }
         }

         return p;
      }
   }

   public int[] drawBuffers() {
      int[] out = null;

      for (String c : this.config) {
         if (c.startsWith("DRAWBUFFERS:")) {
            String d = c.substring(12).trim();
            int[] b = new int[d.length()];
            int n = 0;

            for (int i = 0; i < d.length(); i++) {
               char ch = d.charAt(i);
               if (!Character.isWhitespace(ch)) {
                  b[n++] = ch >= '0' && ch <= '9' ? ch - '0' : -1;
               }
            }

            out = Arrays.copyOf(b, n);
         } else if (c.startsWith("RENDERTARGETS:")) {
            String[] parts = c.substring(14).split(",");
            int[] b = new int[parts.length];
            int n = 0;

            for (String s : parts) {
               s = s.trim();
               if (!s.isEmpty()) {
                  try {
                     b[n++] = Integer.parseInt(s);
                  } catch (NumberFormatException var12) {
                  }
               }
            }

            out = Arrays.copyOf(b, n);
         }
      }

      return out;
   }

   public static final class CBuffer {
      public final char stage;
      public final int register;
      public final int bytes;
      public final List<ProgramInfo.Uniform> uniforms = new ArrayList<>();

      CBuffer(char stage, int register, int bytes) {
         this.stage = stage;
         this.register = register;
         this.bytes = bytes;
      }
   }

   public static final class Texture {
      public final char stage;
      public final String name;
      public final int unit;
      public final int t;
      public final int s;
      public final String dimension;
      public final boolean comparison;

      Texture(char stage, String name, int unit, int t, int s, String dimension, boolean comparison) {
         this.stage = stage;
         this.name = name;
         this.unit = unit;
         this.t = t;
         this.s = s;
         this.dimension = dimension;
         this.comparison = comparison;
      }
   }

   public static final class Uniform {
      public final String name;
      public final String type;
      public final int offset;
      public final int count;
      public final int stride;

      Uniform(String name, String type, int offset, int count, int stride) {
         this.name = name;
         this.type = type;
         this.offset = offset;
         this.count = count;
         this.stride = stride;
      }
   }
}
