package dev.aetheris.mc189.packs;

import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.function.DoubleConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public final class PackMaker {
   private static final String MC = "assets/minecraft/";
   private static final Pattern TEXTURE_REF = Pattern.compile("\"(?:[a-zA-Z0-9_]+)\"\\s*:\\s*\"([^\"#][^\"]*)\"");
   private static final Pattern PARENT_REF = Pattern.compile("\"parent\"\\s*:\\s*\"([^\"]+)\"");
   private static final Pattern TEXTURES_BLOCK = Pattern.compile("\"textures\"\\s*:\\s*\\{([^}]*)\\}");
   private static final String[] TOOLS = new String[]{"_pickaxe", "_axe", "_shovel", "_hoe"};
   private static final String[] TOOL_NAMES = new String[]{
      "fishing_rod_cast", "fishing_rod_uncast", "fishing_rod", "flint_and_steel", "shears", "carrot_on_a_stick"
   };
   private static final String[] ARMOR = new String[]{"_helmet", "_chestplate", "_leggings", "_boots"};
   private static final String[] FOOD = new String[]{
      "apple",
      "apple_golden",
      "bread",
      "cookie",
      "melon",
      "pumpkin_pie",
      "cake",
      "carrot",
      "carrot_golden",
      "potato",
      "potato_baked",
      "potato_poisonous",
      "mushroom_stew",
      "rabbit_stew",
      "spider_eye",
      "spider_eye_fermented",
      "rotten_flesh",
      "beef_raw",
      "beef_cooked",
      "porkchop_raw",
      "porkchop_cooked",
      "chicken_raw",
      "chicken_cooked",
      "mutton_raw",
      "mutton_cooked",
      "rabbit_raw",
      "rabbit_cooked",
      "fish_cod_raw",
      "fish_cod_cooked",
      "fish_salmon_raw",
      "fish_salmon_cooked",
      "fish_clownfish_raw",
      "fish_pufferfish_raw",
      "golden_apple",
      "golden_carrot",
      "bowl",
      "milk",
      "bucket_milk",
      "glass_bottle",
      "experience_bottle",
      "speckled_melon",
      "sugar"
   };

   public static String displayName(File pack) {
      String n = pack.getName();
      return n.toLowerCase(Locale.ROOT).endsWith(".zip") ? n.substring(0, n.length() - 4) : n;
   }

   public static PackMaker.Part partOf(String path) {
      String p = path.toLowerCase(Locale.ROOT);
      if (p.endsWith(".mcmeta")) {
         p = p.substring(0, p.length() - 7);
      }

      if (!p.startsWith("assets/minecraft/")) {
         return PackMaker.Part.OTHER;
      } else {
         String r = p.substring("assets/minecraft/".length());
         if (r.startsWith("textures/items/") || r.startsWith("models/item/")) {
            String name = r.substring(r.lastIndexOf(47) + 1);
            int dot = name.indexOf(46);
            if (dot >= 0) {
               name = name.substring(0, dot);
            }

            if (name.endsWith("_sword")) {
               return PackMaker.Part.SWORDS;
            } else {
               for (String t : TOOLS) {
                  if (name.endsWith(t)) {
                     return PackMaker.Part.TOOLS;
                  }
               }

               for (String tx : TOOL_NAMES) {
                  if (name.equals(tx)) {
                     return PackMaker.Part.TOOLS;
                  }
               }

               if (!name.startsWith("bow") && !name.equals("arrow")) {
                  for (String a : ARMOR) {
                     if (name.endsWith(a)) {
                        return PackMaker.Part.ARMOR;
                     }
                  }

                  if (!name.startsWith("potion") && !name.contains("potion")) {
                     for (String f : FOOD) {
                        if (name.equals(f)) {
                           return PackMaker.Part.FOOD;
                        }
                     }

                     return PackMaker.Part.ITEMS;
                  } else {
                     return PackMaker.Part.FOOD;
                  }
               } else {
                  return PackMaker.Part.BOWS;
               }
            }
         } else if (r.startsWith("textures/models/armor/")) {
            return PackMaker.Part.ARMOR;
         } else if (r.startsWith("textures/blocks/")
            || r.startsWith("models/block/")
            || r.startsWith("blockstates/")
            || r.startsWith("textures/colormap/")
            || r.startsWith("mcpatcher/ctm/")
            || r.startsWith("optifine/ctm/")) {
            return PackMaker.Part.BLOCKS;
         } else if (r.startsWith("mcpatcher/cit/") || r.startsWith("optifine/cit/")) {
            return PackMaker.Part.ITEMS;
         } else if (r.startsWith("textures/gui/")) {
            return PackMaker.Part.GUI;
         } else if (r.startsWith("textures/font/") || r.startsWith("font/")) {
            return PackMaker.Part.FONT;
         } else if (r.startsWith("textures/particle/")) {
            return PackMaker.Part.PARTICLES;
         } else if (r.startsWith("textures/environment/") || r.startsWith("mcpatcher/sky/") || r.startsWith("optifine/sky/")) {
            return PackMaker.Part.SKY;
         } else if (r.startsWith("textures/entity/")) {
            return PackMaker.Part.ENTITIES;
         } else if (r.startsWith("textures/misc/")) {
            return PackMaker.Part.EFFECTS;
         } else {
            return !r.startsWith("sounds/") && !r.equals("sounds.json") ? PackMaker.Part.OTHER : PackMaker.Part.SOUNDS;
         }
      }
   }

   public static PackMaker.Result make(
      File dir, String name, File base, Map<PackMaker.Part, PackMaker.Choice> choices, boolean replace, DoubleConsumer progress
   ) throws IOException {
      String clean = cleanName(name);
      if (clean.isEmpty()) {
         throw new IOException("The pack needs a name.");
      } else {
         File out = target(dir, name);
         if (!replace && out.exists()) {
            throw new IOException(out.getName() + " already exists.");
         } else {
            Map<File, PackMaker.Source> sources = new LinkedHashMap<>();
            PackMaker.Result result = new PackMaker.Result();

            PackMaker.Result var56;
            try {
               PackMaker.Source baseSrc = base != null ? open(sources, base) : null;
               Map<PackMaker.Part, PackMaker.Source> partSrc = new EnumMap<>(PackMaker.Part.class);

               for (Entry<PackMaker.Part, PackMaker.Choice> e : choices.entrySet()) {
                  if (e.getValue().pack != null) {
                     partSrc.put(e.getKey(), open(sources, e.getValue().pack));
                  }
               }

               for (PackMaker.Source s : sources.values()) {
                  result.packs.add(displayName(s.file));
               }

               Set<String> all = new TreeSet<>();

               for (PackMaker.Source s : sources.values()) {
                  all.addAll(s.entries);
               }

               all.remove("pack.mcmeta");
               all.remove("pack.png");
               Map<String, PackMaker.Source> pick = new LinkedHashMap<>();

               for (String path : all) {
                  PackMaker.Part part = partOf(path);
                  PackMaker.Choice c = choices.getOrDefault(part, PackMaker.Choice.BASE);
                  if (c != PackMaker.Choice.VANILLA) {
                     PackMaker.Source s = partSrc.get(part);
                     if (s != null && s.has(path)) {
                        pick.put(path, s);
                     } else if (baseSrc != null && baseSrc.has(path)) {
                        pick.put(path, baseSrc);
                     }
                  }
               }

               Deque<String> todo = new ArrayDeque<>();

               for (Entry<String, PackMaker.Source> ex : pick.entrySet()) {
                  if (isModel(ex.getKey())) {
                     todo.add(ex.getKey());
                  }
               }

               Set<String> seen = new LinkedHashSet<>();

               while (!todo.isEmpty()) {
                  String model = todo.poll();
                  if (seen.add(model)) {
                     PackMaker.Source s = pick.get(model);
                     if (s != null) {
                        String text = new String(s.read(model), StandardCharsets.UTF_8);

                        for (String dep : dependencies(model, text)) {
                           if (s.has(dep) && pick.get(dep) != s) {
                              pick.put(dep, s);
                              if (isModel(dep)) {
                                 todo.add(dep);
                              }
                           }

                           String meta = dep + ".mcmeta";
                           if (dep.endsWith(".png") && s.has(meta)) {
                              pick.put(meta, s);
                           }
                        }
                     }
                  }
               }

               File tmp = new File(dir, clean + ".zip.tmp");
               Files.createDirectories(dir.toPath());
               int done = 0;

               try (
                  OutputStream fos = new FileOutputStream(tmp);
                  ZipOutputStream zip = new ZipOutputStream(fos);
               ) {
                  JsonObject pack = new JsonObject();
                  pack.addProperty("pack_format", 1);
                  pack.addProperty("description", "Made from " + String.join(", ", result.packs));
                  JsonObject meta = new JsonObject();
                  meta.add("pack", pack);
                  put(zip, "pack.mcmeta", meta.toString().getBytes(StandardCharsets.UTF_8));
                  PackMaker.Source icon = baseSrc != null && baseSrc.has("pack.png") ? baseSrc : null;
                  if (icon == null) {
                     for (PackMaker.Source s : sources.values()) {
                        if (s.has("pack.png")) {
                           icon = s;
                           break;
                        }
                     }
                  }

                  if (icon != null) {
                     put(zip, "pack.png", icon.read("pack.png"));
                  }

                  for (Entry<String, PackMaker.Source> exx : pick.entrySet()) {
                     put(zip, exx.getKey(), exx.getValue().read(exx.getKey()));
                     if (progress != null && (++done & 63) == 0) {
                        progress.accept((double)done / pick.size());
                     }
                  }
               } catch (RuntimeException | IOException var38) {
                  tmp.delete();
                  throw var38;
               }

               closeAll(sources);

               try {
                  if (replace) {
                     Files.move(tmp.toPath(), out.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                  } else {
                     Files.move(tmp.toPath(), out.toPath());
                  }
               } catch (IOException var35) {
                  tmp.delete();
                  throw new IOException(
                     !replace
                        ? out.getName() + " could not be saved."
                        : "Could not replace " + out.getName() + ". If the game is using it, turn it off first or use another name."
                  );
               }

               result.file = out;
               result.files = pick.size();
               var56 = result;
            } finally {
               closeAll(sources);
            }

            return var56;
         }
      }
   }

   private static void closeAll(Map<File, PackMaker.Source> sources) {
      for (PackMaker.Source s : sources.values()) {
         try {
            s.close();
         } catch (IOException var4) {
         }
      }
   }

   private static PackMaker.Source open(Map<File, PackMaker.Source> sources, File f) throws IOException {
      PackMaker.Source s = sources.get(f);
      if (s == null) {
         s = new PackMaker.Source(f);
         sources.put(f, s);
      }

      return s;
   }

   private static boolean isModel(String path) {
      return path.endsWith(".json") && path.contains("/models/");
   }

   static List<String> dependencies(String modelPath, String json) {
      List<String> out = new ArrayList<>();
      String ns = modelPath.startsWith("assets/") ? modelPath.substring(7, modelPath.indexOf(47, 7)) : "minecraft";
      Matcher pm = PARENT_REF.matcher(json);
      if (pm.find()) {
         out.add(resolve(pm.group(1), ns, "models/", ".json"));
      }

      Matcher tb = TEXTURES_BLOCK.matcher(json);

      while (tb.find()) {
         Matcher tm = TEXTURE_REF.matcher(tb.group(1));

         while (tm.find()) {
            out.add(resolve(tm.group(1), ns, "textures/", ".png"));
         }
      }

      return out;
   }

   private static String resolve(String ref, String ns, String folder, String ext) {
      String domain = ns;
      String path = ref;
      int colon = ref.indexOf(58);
      if (colon >= 0) {
         domain = ref.substring(0, colon);
         path = ref.substring(colon + 1);
      }

      return "assets/" + domain.toLowerCase(Locale.ROOT) + "/" + folder + path + ext;
   }

   private static void put(ZipOutputStream zip, String name, byte[] data) throws IOException {
      zip.putNextEntry(new ZipEntry(name));
      zip.write(data);
      zip.closeEntry();
   }

   public static String cleanName(String name) {
      String s = name == null ? "" : name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "").trim();

      while (s.endsWith(".")) {
         s = s.substring(0, s.length() - 1).trim();
      }

      if (s.toLowerCase(Locale.ROOT).endsWith(".zip")) {
         s = s.substring(0, s.length() - 4).trim();
      }

      return s.length() > 64 ? s.substring(0, 64).trim() : s;
   }

   public static File target(File dir, String name) {
      return new File(dir, cleanName(name) + ".zip");
   }

   public static Map<PackMaker.Part, Integer> contents(File pack) {
      Map<PackMaker.Part, Integer> counts = new EnumMap<>(PackMaker.Part.class);

      try {
         try (PackMaker.Source s = new PackMaker.Source(pack)) {
            for (String e : s.entries) {
               if (!e.equals("pack.mcmeta") && !e.equals("pack.png")) {
                  counts.merge(partOf(e), 1, Integer::sum);
               }
            }
         }

         return counts;
      } catch (IOException var7) {
         return new HashMap<>();
      }
   }

   public static final class Choice {
      public static final PackMaker.Choice BASE = new PackMaker.Choice(null, "Base pack");
      public static final PackMaker.Choice VANILLA = new PackMaker.Choice(null, "Minecraft default");
      public final File pack;
      public final String label;

      private Choice(File pack, String label) {
         this.pack = pack;
         this.label = label;
      }

      public static PackMaker.Choice of(File pack) {
         return new PackMaker.Choice(pack, PackMaker.displayName(pack));
      }

      @Override
      public boolean equals(Object o) {
         return this == o ? true : o instanceof PackMaker.Choice && this.pack != null && this.pack.equals(((PackMaker.Choice)o).pack);
      }

      @Override
      public int hashCode() {
         return this.pack == null ? System.identityHashCode(this) : this.pack.hashCode();
      }
   }

   public static enum Part {
      SWORDS("Swords", "sword"),
      TOOLS("Tools", "pickaxe"),
      BOWS("Bows and arrows", "crosshair"),
      FOOD("Food and potions", "apple"),
      ARMOR("Armor", "shield"),
      ITEMS("Other items", "gem"),
      BLOCKS("Blocks", "boxes"),
      GUI("GUI", "panels-top-left"),
      FONT("Font", "type"),
      PARTICLES("Particles", "sparkles"),
      SKY("Sky", "cloud"),
      ENTITIES("Mobs and entities", "ghost"),
      EFFECTS("Effects", "zap"),
      SOUNDS("Sounds", "volume-2"),
      OTHER("Everything else", "layers");

      public final String label;
      public final String icon;

      private Part(String label, String icon) {
         this.label = label;
         this.icon = icon;
      }
   }

   public static final class Result {
      public File file;
      public int files;
      public final List<String> packs = new ArrayList<>();
   }

   static final class Source implements AutoCloseable {
      final File file;
      private final ZipFile zip;
      final Set<String> entries = new TreeSet<>();

      Source(File file) throws IOException {
         this.file = file;
         if (file.isDirectory()) {
            this.zip = null;
            this.walk(file, "", new ArrayDeque<>());
         } else {
            this.zip = new ZipFile(file);
            Enumeration<? extends ZipEntry> e = this.zip.entries();

            while (e.hasMoreElements()) {
               ZipEntry z = e.nextElement();
               if (!z.isDirectory()) {
                  this.entries.add(z.getName().replace('\\', '/'));
               }
            }
         }
      }

      private void walk(File dir, String prefix, Deque<Path> in) {
         File[] list = dir.listFiles();
         if (list != null) {
            Path real;
            try {
               real = dir.toPath().toRealPath();
            } catch (IOException var11) {
               real = dir.toPath();
            }

            if (!in.contains(real) && in.size() <= 64) {
               in.push(real);

               for (File f : list) {
                  String name = prefix + f.getName();
                  if (f.isDirectory()) {
                     this.walk(f, name + "/", in);
                  } else {
                     this.entries.add(name);
                  }
               }

               in.pop();
            }
         }
      }

      boolean has(String path) {
         return this.entries.contains(path);
      }

      byte[] read(String path) throws IOException {
         byte[] var6;
         try (InputStream in = (InputStream)(this.zip != null
               ? this.zip.getInputStream(this.zip.getEntry(path))
               : new FileInputStream(new File(this.file, path)))) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[16384];

            int n;
            while ((n = in.read(b)) > 0) {
               out.write(b, 0, n);
            }

            var6 = out.toByteArray();
         }

         return var6;
      }

      @Override
      public void close() throws IOException {
         if (this.zip != null) {
            this.zip.close();
         }
      }
   }
}
