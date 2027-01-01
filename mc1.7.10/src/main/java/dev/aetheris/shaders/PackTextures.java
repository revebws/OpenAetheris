package dev.aetheris.shaders;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.ToIntFunction;

public final class PackTextures {
   private PackTextures() {
   }

   public static List<PackTextures.Texture> read(ShaderPack pack, Map<String, String> props, List<String> errors) {
      List<PackTextures.Texture> out = new ArrayList<>();
      Iterator var4 = props.entrySet().iterator();

      while (true) {
         Entry<String, String> e;
         String key;
         String value;
         String[] spec;
         PackTextures.Texture t;
         while (true) {
            if (!var4.hasNext()) {
               return out;
            }

            e = (Entry<String, String>)var4.next();
            key = e.getKey();
            if (key.startsWith("texture.")) {
               value = e.getValue().trim();
               spec = null;
               if (value.indexOf(32) > 0 || value.indexOf(9) > 0) {
                  String[] words = value.split("\\s+");
                  value = words[0];
                  spec = Arrays.copyOfRange(words, 1, words.length);
               }

               if (key.equals("texture.noise")) {
                  t = new PackTextures.Texture(null, "noisetex", value);
                  break;
               }

               String[] k = key.split("\\.");
               if (k.length >= 3) {
                  String stage = k[1];
                  if (stage.equals("gbuffers") || stage.equals("deferred") || stage.equals("composite")) {
                     t = new PackTextures.Texture(stage, k[2], value);
                     break;
                  }
               }
            }
         }

         if (!value.isEmpty()) {
            if (spec != null && t.resource()) {
               errors.add(key + ": a raw texture comes from the pack's own files (" + e.getValue().trim() + ")");
            } else {
               if (!t.resource()) {
                  String path = "shaders/" + (value.startsWith("/") ? value.substring(1) : value);

                  try {
                     if (!pack.files().isFile(path)) {
                        errors.add(key + ": " + value + " is not in the pack");
                        continue;
                     }

                     byte[] bytes = pack.files().read(path);
                     if (spec != null) {
                        try {
                           t.raw = RawTexture.read(spec, bytes);
                        } catch (IllegalArgumentException var13) {
                           errors.add(key + ": " + var13.getMessage() + " (" + e.getValue().trim() + ")");
                           continue;
                        }
                     } else {
                        t.data = bytes;
                     }

                     if (t.raw != null) {
                        t.blur = true;
                        t.clamp = true;
                     }

                     if (pack.files().isFile(path + ".mcmeta")) {
                        String meta = new String(pack.files().read(path + ".mcmeta"), StandardCharsets.UTF_8);
                        t.blur = flag(meta, "blur");
                        t.clamp = flag(meta, "clamp");
                     }
                  } catch (IOException var14) {
                     errors.add(key + ": " + var14);
                     continue;
                  }
               }

               out.add(t);
            }
         }
      }
   }

   public static int[] moved(List<PackTextures.Texture> textures, ToIntFunction<PackTextures.Texture> handleNow) {
      int[] pairs = null;
      int n = 0;

      for (PackTextures.Texture t : textures) {
         if (t.line >= 0 && t.resource()) {
            int now = handleNow.applyAsInt(t);
            if (now != t.handle) {
               if (pairs == null) {
                  pairs = new int[2 * textures.size()];
               }

               pairs[n++] = t.line;
               pairs[n++] = now;
            }
         }
      }

      return pairs == null ? null : Arrays.copyOf(pairs, n);
   }

   public static void sent(List<PackTextures.Texture> textures, int[] pairs) {
      for (int i = 0; i + 1 < pairs.length; i += 2) {
         for (PackTextures.Texture t : textures) {
            if (t.line == pairs[i]) {
               t.handle = pairs[i + 1];
            }
         }
      }
   }

   static boolean flag(String json, String name) {
      int i = json.indexOf("\"" + name + "\"");
      if (i < 0) {
         return false;
      } else {
         int c = json.indexOf(58, i);
         return c > 0 && json.substring(c + 1).trim().toLowerCase(Locale.ROOT).startsWith("true");
      }
   }

   static String stageOf(PackCompiler.Compiled c) {
      if (c.kind != 2) {
         return "gbuffers";
      } else if (c.name.startsWith("deferred")) {
         return "deferred";
      } else {
         return !c.name.startsWith("composite") && !c.name.startsWith("final") ? "" : "composite";
      }
   }

   public static int unit(String name, int kind) {
      boolean comp = kind == 2;
      switch (name) {
         case "texture":
         case "gtexture":
         case "tex":
            return comp ? -1 : 0;
         case "lightmap":
            return comp ? -1 : 1;
         case "normals":
            return comp ? -1 : 2;
         case "specular":
            return comp ? -1 : 3;
         case "gcolor":
            return comp ? 0 : -1;
         case "gdepth":
            return comp ? 1 : -1;
         case "gnormal":
            return comp ? 2 : -1;
         case "composite":
            return comp ? 3 : -1;
         case "shadow":
         case "watershadow":
         case "shadowtex0":
            return 4;
         case "shadowtex1":
            return 5;
         case "depthtex0":
         case "gdepthtex":
            return 6;
         case "gaux1":
            return 7;
         case "gaux2":
            return 8;
         case "gaux3":
            return 9;
         case "gaux4":
            return 10;
         case "depthtex1":
            return 11;
         case "depthtex2":
            return 12;
         case "shadowcolor":
         case "shadowcolor0":
            return 13;
         case "shadowcolor1":
            return 14;
         case "noisetex":
            return 15;
         default:
            if (name.startsWith("colortex")) {
               try {
                  int i = Integer.parseInt(name.substring(8));
                  if (i >= 0 && i <= 3) {
                     return comp ? i : -1;
                  }

                  if (i >= 4 && i <= 7) {
                     return i + 3;
                  }

                  if (i >= 8 && i <= 15) {
                     return i + 8;
                  }
               } catch (NumberFormatException var6) {
                  return -1;
               }
            }

            return -1;
      }
   }

   public static final class Texture {
      public final String stage;
      public final String unitName;
      public final String path;
      public byte[] data;
      public RawTexture raw;
      public boolean blur;
      public boolean clamp;
      public int handle;
      public int line = -1;

      Texture(String stage, String unitName, String path) {
         this.stage = stage;
         this.unitName = unitName;
         this.path = path;
      }

      public boolean resource() {
         return this.path.indexOf(58) > 0;
      }

      public String[] location() {
         int colon = this.path.indexOf(58);
         String p = this.path.substring(colon + 1);
         return new String[]{this.path.substring(0, colon), p.equals("dynamic/lightmap_1") ? "dynamic/lightMap_1" : p};
      }
   }
}
