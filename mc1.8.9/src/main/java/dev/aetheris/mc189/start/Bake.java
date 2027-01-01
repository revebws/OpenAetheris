package dev.aetheris.mc189.start;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.impl.ModContainerImpl;
import net.fabricmc.loader.impl.launch.knot.Knot;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.SimpleRemapper;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.throwables.ClassMetadataNotFoundException;
import org.spongepowered.asm.mixin.transformer.ClassInfo;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.throwables.IllegalClassLoadError;

public final class Bake {
   static final int OTHER_MODS = 3;
   private static final Set<String> KNOWN = Set.of("minecraft", "aetheris", "java", "fabricloader", "mixinextras");
   private static final String HOOKS = "net/fabricmc/loader/impl/game/minecraft/Hooks";
   private static final String BAKED = "dev/aetheris/mc189/start/Baked";
   private static final String MOD = "fabric.mod.json";
   private static final String CONFIG = ".mixins.json";
   private static final long TIME = 347155200000L;
   private final Knot knot;
   private final IMixinTransformer mixin;
   private final ZipOutputStream zip;
   private final Set<String> written = new HashSet<>();
   private final Set<String> mixins = new HashSet<>();
   private final Deque<String> made = new ArrayDeque<>();
   private final List<String> broken = new ArrayList<>();
   private int same;
   private int changed;
   private int generated;

   private Bake(Knot knot, IMixinTransformer mixin, ZipOutputStream zip) {
      this.knot = knot;
      this.mixin = mixin;
      this.zip = zip;
   }

   public static void main(String[] args) {
      int exit = 1;

      try {
         exit = run(Path.of(args[0]), Arrays.copyOfRange(args, 1, args.length));
      } catch (Throwable var3) {
         var3.printStackTrace();
      }

      System.out.flush();
      System.exit(exit);
   }

   private static int run(Path out, String[] game) throws Exception {
      long t0 = System.nanoTime();
      System.setProperty("java.class.path", Boot.without(System.getProperty("java.class.path"), 1));
      List<String> mods = Boot.mods(Boot.gameDir(game));
      Knot knot = new Knot(EnvType.CLIENT);
      ClassLoader loader = knot.init(game);
      long t1 = System.nanoTime();
      Set<Path> jars = new LinkedHashSet<>();
      String version = null;

      for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
         String id = mod.getMetadata().getId();
         if (!KNOWN.contains(id)) {
            System.out.println("[bake] nothing written: there is another mod, " + id);
            return 3;
         }

         if (id.equals("aetheris")) {
            version = mod.getMetadata().getVersion().getFriendlyString();
         }

         if (!id.equals("java") && !id.equals("fabricloader")) {
            jars.addAll(((ModContainerImpl)mod).getCodeSourcePaths());
         }
      }

      jars.addAll(added(loader));
      Method transformer = Class.forName("net.fabricmc.loader.impl.launch.knot.MixinServiceKnot").getDeclaredMethod("getTransformer");
      transformer.setAccessible(true);
      ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(out), 1048576));

      Bake b;
      try {
         b = new Bake(knot, (IMixinTransformer)transformer.invoke(null), zip);

         for (Path jar : jars) {
            b.jar(jar, name -> true);
         }

         b.libraries();
         b.made();
         List<String> opts = (List<String>)loader.loadClass("dev.aetheris.mc189.perf.BakedOpts").getMethod("record").invoke(null);
         BakeRecord record = new BakeRecord(version, BakeRecord.java(Runtime.version()), mods, BakeRecord.options(System.getProperties()), opts);
         b.put("aetheris/baked.txt", record.text().getBytes(StandardCharsets.UTF_8));
      } catch (Throwable var17) {
         try {
            zip.close();
         } catch (Throwable var16) {
            var17.addSuppressed(var16);
         }

         throw var17;
      }

      zip.close();
      if (b.broken.isEmpty() && version != null) {
         System.out
            .printf(
               "[bake] %d classes as they were, %d changed, %d made by Mixin, %d mixins left out; loader %d ms, classes %d ms, %d bytes%n",
               b.same,
               b.changed,
               b.generated,
               b.mixins.size(),
               (t1 - t0) / 1000000L,
               (System.nanoTime() - t1) / 1000000L,
               Files.size(out)
            );
         return 0;
      } else {
         b.broken.forEach(s -> System.out.println("[bake] " + s));
         System.out.println("[bake] nothing written: " + b.broken.size() + " classes are not whole");
         Files.deleteIfExists(out);
         return 1;
      }
   }

   private static List<Path> added(ClassLoader knot) throws ReflectiveOperationException, URISyntaxException {
      Field f = knot.getClass().getDeclaredField("urlLoader");
      f.setAccessible(true);
      Set<Path> usual = new HashSet<>();

      for (String p : System.getProperty("java.class.path").split(File.pathSeparator)) {
         usual.add(Path.of(p).toAbsolutePath().normalize());
      }

      List<Path> out = new ArrayList<>();

      for (URL u : ((URLClassLoader)f.get(knot)).getURLs()) {
         Path p = Path.of(u.toURI()).toAbsolutePath().normalize();
         if (!usual.contains(p)) {
            out.add(p);
         }
      }

      return out;
   }

   private void jar(Path jar, Predicate<String> which) throws IOException {
      try (ZipFile in = new ZipFile(jar.toFile())) {
         for (ZipEntry e : Collections.list(in.entries())) {
            String name = e.getName();
            if (!e.isDirectory()
               && !name.startsWith("META-INF/")
               && !name.equals("fabric.mod.json")
               && !name.endsWith(".mixins.json")
               && !this.written.contains(name)
               && which.test(name)) {
               byte[] raw;
               try (InputStream i = in.getInputStream(e)) {
                  raw = i.readAllBytes();
               }

               if (name.endsWith(".class")) {
                  this.type(name.substring(0, name.length() - 6), raw);
               } else {
                  this.put(name, raw);
               }
            }
         }
      }
   }

   private void libraries() throws IOException, ReflectiveOperationException, URISyntaxException {
      Field cache = ClassInfo.class.getDeclaredField("cache");
      Field on = ClassInfo.class.getDeclaredField("mixins");
      cache.setAccessible(true);
      on.setAccessible(true);
      Map<Path, Set<String>> packages = new TreeMap<>();

      for (Object o : List.copyOf(((Map)cache.get(null)).values())) {
         if (o != null && !((Set)on.get(o)).isEmpty()) {
            String name = ((ClassInfo)o).getName() + ".class";
            if (!this.written.contains(name)) {
               URL at = Bake.class.getClassLoader().getResource(name);
               if (at != null && at.openConnection() instanceof JarURLConnection in) {
                  packages.computeIfAbsent(Path.of(in.getJarFileURL().toURI()), p -> new TreeSet<>()).add(parent(name));
               } else {
                  this.broken.add(name + " has mixins and is in no jar");
               }
            }
         }
      }

      for (Entry<Path, Set<String>> e : packages.entrySet()) {
         this.jar(e.getKey(), namex -> namex.endsWith(".class") && e.getValue().contains(parent(namex)));
      }
   }

   private static String parent(String name) {
      return name.substring(0, name.lastIndexOf(47) + 1);
   }

   private void type(String name, byte[] raw) throws IOException {
      String dotted = name.replace('/', '.');

      byte[] done;
      try {
         byte[] pre = this.knot.getClassByteArray(dotted, true);
         done = pre == null ? null : this.mixin.transformClassBytes(dotted, dotted, pre);
      } catch (IllegalClassLoadError var6) {
         this.mixins.add(name);
         return;
      }

      if (done == null) {
         this.broken.add(name + " was not given by the loader");
      } else {
         done = hooks(done);
         boolean is = Arrays.equals(raw, done);
         if (is) {
            this.same++;
         } else {
            this.changed++;
         }

         this.put(name + ".class", done);
         if (!is) {
            this.whole(name, raw, done);
         }
      }
   }

   static byte[] hooks(byte[] cls) {
      ClassReader r = new ClassReader(cls);
      if (!classes(r).contains("net/fabricmc/loader/impl/game/minecraft/Hooks")) {
         return cls;
      } else {
         ClassWriter w = new ClassWriter(0);
         r.accept(new ClassRemapper(w, new SimpleRemapper("net/fabricmc/loader/impl/game/minecraft/Hooks", "dev/aetheris/mc189/start/Baked")), 0);
         return w.toByteArray();
      }
   }

   private void whole(String name, byte[] raw, byte[] done) {
      Set<String> more = classes(new ClassReader(done));
      if (raw != null) {
         more.removeAll(classes(new ClassReader(raw)));
      }

      for (String c : more) {
         if (!this.there(c)) {
            this.made.add(name + " " + c);
         }
      }
   }

   private boolean there(String c) {
      return this.written.contains(c + ".class")
         || this.knot.getClass().getClassLoader().getResource(c + ".class") != null
         || ClassLoader.getPlatformClassLoader().getResource(c + ".class") != null;
   }

   private void made() throws IOException {
      while (!this.made.isEmpty()) {
         String[] user = this.made.pop().split(" ");
         String c = user[1];
         if (!this.there(c)) {
            byte[] b = this.mixins.contains(c) ? null : this.generate(c);
            if (b == null) {
               this.broken.add(user[0] + " needs " + c + (this.mixins.contains(c) ? ", a mixin" : ", which is nowhere"));
            } else {
               this.generated++;
               this.put(c + ".class", b);
               this.whole(c, null, b);
            }
         }
      }
   }

   private byte[] generate(String c) {
      try {
         return this.mixin.generateClass(MixinEnvironment.getCurrentEnvironment(), c.replace('/', '.'));
      } catch (ClassMetadataNotFoundException var3) {
         return null;
      }
   }

   static Set<String> classes(ClassReader r) {
      Set<String> out = new TreeSet<>();
      char[] buf = new char[r.getMaxStringLength()];

      for (int i = 1; i < r.getItemCount(); i++) {
         int at = r.getItem(i);
         if (at != 0 && r.readByte(at - 1) == 7) {
            String c = r.readUTF8(at, buf);
            if (c.startsWith("[")) {
               int l = c.lastIndexOf(91) + 1;
               if (c.charAt(l) != 'L') {
                  continue;
               }

               c = c.substring(l + 1, c.length() - 1);
            }

            out.add(c);
         }
      }

      return out;
   }

   private void put(String name, byte[] data) throws IOException {
      if (!this.written.add(name)) {
         throw new IOException("twice: " + name);
      } else {
         ZipEntry e = new ZipEntry(name);
         e.setTime(347155200000L);
         e.setMethod(0);
         e.setSize(data.length);
         e.setCompressedSize(data.length);
         CRC32 c = new CRC32();
         c.update(data);
         e.setCrc(c.getValue());
         this.zip.putNextEntry(e);
         this.zip.write(data);
         this.zip.closeEntry();
      }
   }
}
