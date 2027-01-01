package dev.aetheris.shaders;

import java.io.IOException;
import java.util.List;

public final class ShaderSource {
   public static final int MAX_INCLUDE_DEPTH = 10;
   public static final int MAX_CHARS = 16777216;
   public static final int MAX_INCLUDES = 20000;

   private ShaderSource() {
   }

   public static String programFolder(PackFiles pack, int dimension) {
      String world = "world" + dimension + "/";
      List<String> top = pack.list("shaders");
      return top.contains(world) ? "shaders/" + world.substring(0, world.length() - 1) : "shaders";
   }

   public static String expand(PackFiles pack, String path) throws IOException {
      StringBuilder out = new StringBuilder(32768);
      expand(pack, PackFiles.normalize(path), out, 0, new int[1]);
      return out.toString();
   }

   private static void expand(PackFiles pack, String path, StringBuilder out, int depth, int[] includes) throws IOException {
      if (depth > 10) {
         throw new IOException("#include nested deeper than 10 at " + path);
      } else if (!pack.isFile(path)) {
         throw new IOException("missing file " + path);
      } else {
         String text = pack.readText(path);
         if ((long)out.length() + text.length() > 16777216L) {
            throw new ShaderSource.TooLargeException(path + " makes a shader larger than 16 MB with its includes");
         } else {
            String dir = path.lastIndexOf(47) < 0 ? "" : path.substring(0, path.lastIndexOf(47));
            int pos = 0;
            int n = text.length();

            while (pos < n) {
               int eol = text.indexOf(10, pos);
               if (eol < 0) {
                  eol = n;
               }

               String line = text.substring(pos, eol);
               if (line.endsWith("\r")) {
                  line = line.substring(0, line.length() - 1);
               }

               String t = line.trim();
               String inc = t.startsWith("#") ? includeTarget(t) : null;
               if (inc != null) {
                  if (++includes[0] > 20000) {
                     throw new ShaderSource.TooLargeException(path + " makes a shader with more than 20000 includes");
                  }

                  String target = inc.startsWith("/") ? "shaders" + inc : dir + "/" + inc;
                  expand(pack, PackFiles.normalize(target), out, depth + 1, includes);
               } else {
                  out.append(line).append('\n');
               }

               pos = eol + 1;
            }
         }
      }
   }

   static String includeTarget(String trimmed) {
      String t = trimmed.substring(1).trim();
      if (!t.startsWith("include")) {
         return null;
      } else {
         int a = t.indexOf(34);
         int b = t.lastIndexOf(34);
         return a >= 0 && b > a ? t.substring(a + 1, b) : null;
      }
   }

   public static String withMacros(String src, String macros) {
      int pos = 0;

      for (int line = 1; pos < src.length(); line++) {
         int eol = src.indexOf(10, pos);
         if (eol < 0) {
            eol = src.length();
         }

         if (src.substring(pos, eol).trim().startsWith("#version")) {
            return src.substring(0, Math.min(eol + 1, src.length())) + macros + "#line " + (line + 1) + "\n" + src.substring(Math.min(eol + 1, src.length()));
         }

         pos = eol + 1;
      }

      return macros + "#line 1\n" + src;
   }

   public static final class TooLargeException extends IOException {
      TooLargeException(String message) {
         super(message);
      }
   }
}
