package dev.aetheris.shaders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FrameLayout {
   private final Map<String, FrameLayout.Entry> entries = new LinkedHashMap<>();
   private int size;

   static int bytes(String type) {
      switch (type) {
         case "float":
         case "int":
         case "uint":
         case "bool":
            return 4;
         case "float2":
         case "int2":
         case "uint2":
         case "bool2":
            return 8;
         case "float3":
         case "int3":
         case "uint3":
         case "bool3":
            return 12;
         case "float4":
         case "int4":
         case "uint4":
         case "bool4":
            return 16;
         case "float2x2c":
            return 24;
         case "float3x3c":
            return 44;
         case "float4x4c":
            return 64;
         default:
            return -1;
      }
   }

   static int words(String type) {
      switch (type) {
         case "float2x2c":
            return 8;
         case "float3x3c":
            return 12;
         case "float4x4c":
            return 16;
         default:
            int b = bytes(type);
            return b < 0 ? -1 : b / 4;
      }
   }

   static boolean integer(String type) {
      return type.startsWith("int") || type.startsWith("uint") || type.startsWith("bool");
   }

   public FrameLayout.Entry entry(String name, String type, int count) {
      String key = name + " " + type + " " + count;
      FrameLayout.Entry e = this.entries.get(key);
      if (e != null) {
         return e;
      } else {
         int b = bytes(type);
         if (b >= 0 && count >= 1 && count <= 256) {
            int w = words(type);
            int stride = Math.max(16, w * 4);
            int offset = this.size + 15 & -16;
            e = new FrameLayout.Entry(name, type, count, offset, stride, b, w, integer(type));
            this.entries.put(key, e);
            this.size = offset + stride * count;
            return e;
         } else {
            return null;
         }
      }
   }

   public List<FrameLayout.Entry> entries() {
      return Collections.unmodifiableList(new ArrayList<>(this.entries.values()));
   }

   public static double[] parseInitializer(String init, int components) {
      String s = init.trim();
      if (s.equals("true")) {
         return new double[]{1.0};
      } else if (s.equals("false")) {
         return new double[]{0.0};
      } else {
         int open = s.indexOf(40);
         if (open >= 0) {
            if (!s.endsWith(")")) {
               return null;
            }

            s = s.substring(open + 1, s.length() - 1);
         }

         String[] parts = s.split(",");
         double[] v = new double[parts.length];

         for (int i = 0; i < parts.length; i++) {
            String n = parts[i].trim();

            while (!n.isEmpty() && "fFuUlL".indexOf(n.charAt(n.length() - 1)) >= 0) {
               n = n.substring(0, n.length() - 1);
            }

            if (!n.equals("true") && !n.equals("false")) {
               try {
                  v[i] = Double.parseDouble(n);
               } catch (NumberFormatException var9) {
                  return null;
               }
            } else {
               v[i] = n.equals("true") ? 1.0 : 0.0;
            }
         }

         if (v.length == 1 && components > 1) {
            double[] r = new double[components];
            Arrays.fill(r, v[0]);
            return r;
         } else {
            return v.length == components ? v : null;
         }
      }
   }

   public int words() {
      return (this.size + 3) / 4;
   }

   public static final class Entry {
      public final String name;
      public final String type;
      public final int count;
      public final int offset;
      public final int stride;
      public final int bytes;
      public final int words;
      public final boolean integer;
      public double[] fallback;

      Entry(String name, String type, int count, int offset, int stride, int bytes, int words, boolean integer) {
         this.name = name;
         this.type = type;
         this.count = count;
         this.offset = offset;
         this.stride = stride;
         this.bytes = bytes;
         this.words = words;
         this.integer = integer;
      }

      public int components() {
         return this.matrix() ? this.words / 4 : this.words;
      }

      public boolean matrix() {
         return this.type.endsWith("c") && this.type.contains("x");
      }
   }
}
