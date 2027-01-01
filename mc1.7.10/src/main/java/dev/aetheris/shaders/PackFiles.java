package dev.aetheris.shaders;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public abstract class PackFiles implements Closeable {
   static final int MAX_BYTES = 268435456;
   static final int MAX_TEXT_BYTES = 16777216;
   private final String name;

   PackFiles(String name) {
      this.name = name;
   }

   public String name() {
      return this.name;
   }

   public abstract boolean isFile(String var1);

   public byte[] read(String path) throws IOException {
      return this.read(path, 268435456);
   }

   abstract byte[] read(String var1, int var2) throws IOException;

   static ShaderSource.TooLargeException tooLarge(String path, int max) {
      return new ShaderSource.TooLargeException(path + " is larger than " + (max >> 20) + " MB");
   }

   public abstract List<String> list(String var1);

   public String readText(String path) throws IOException {
      byte[] b = this.read(path, 16777216);
      int start = b.length >= 3 && (b[0] & 255) == 239 && (b[1] & 255) == 187 && (b[2] & 255) == 191 ? 3 : 0;
      return new String(b, start, b.length - start, StandardCharsets.UTF_8);
   }

   @Override
   public void close() throws IOException {
   }

   public static PackFiles open(Path file) throws IOException {
      String fileName = file.getFileName().toString();
      if (Files.isDirectory(file)) {
         Path root = root(file);
         return root == null ? null : new PackFiles.Dir(fileName, root);
      } else if (Files.isRegularFile(file) && fileName.toLowerCase(Locale.ROOT).endsWith(".zip")) {
         ZipFile zip = new ZipFile(file.toFile());
         PackFiles.Zip z = null;

         try {
            z = new PackFiles.Zip(fileName, zip);
         } finally {
            if (z == null || z.entries.isEmpty()) {
               zip.close();
            }
         }

         return z.entries.isEmpty() ? null : z;
      } else {
         return null;
      }
   }

   public static boolean isPackFolder(Path folder) {
      try {
         return root(folder) != null;
      } catch (IOException var2) {
         return false;
      }
   }

   private static Path root(Path folder) throws IOException {
      if (Files.isDirectory(folder.resolve("shaders"))) {
         return folder;
      } else {
         Path found = null;

         for (Path p : entries(folder)) {
            if (Files.isDirectory(p.resolve("shaders"))) {
               if (found != null) {
                  return null;
               }

               found = p;
            }
         }

         return found;
      }
   }

   public static List<Path> entries(Path folder) throws IOException {
      List<Path> out = new ArrayList<>();

      try {
         try (DirectoryStream<Path> s = Files.newDirectoryStream(folder)) {
            for (Path p : s) {
               out.add(p);
            }
         }

         return out;
      } catch (DirectoryIteratorException var7) {
         throw var7.getCause();
      }
   }

   static String normalize(String path) {
      String p = path.replace('\\', '/');
      List<String> out = new ArrayList<>();

      for (String part : p.split("/")) {
         if (!part.isEmpty() && !part.equals(".")) {
            if (part.equals("..")) {
               if (!out.isEmpty()) {
                  out.remove(out.size() - 1);
               }
            } else {
               out.add(part);
            }
         }
      }

      return String.join("/", out);
   }

   private static final class Dir extends PackFiles {
      private final Path root;

      Dir(String name, Path root) {
         super(name);
         this.root = root;
      }

      private Path at(String path) {
         String n = normalize(path);

         try {
            return n.isEmpty() ? this.root : this.root.resolve(n);
         } catch (InvalidPathException var4) {
            return null;
         }
      }

      @Override
      public boolean isFile(String path) {
         Path p = this.at(path);
         return p != null && Files.isRegularFile(p);
      }

      @Override
      byte[] read(String path, int max) throws IOException {
         Path p = this.at(path);
         if (p == null) {
            throw new IOException("not in " + this.name() + ": " + path);
         } else if (Files.size(p) > max) {
            throw tooLarge(path, max);
         } else {
            return Files.readAllBytes(p);
         }
      }

      @Override
      public List<String> list(String dir) {
         List<String> out = new ArrayList<>();
         Path d = this.at(dir);
         if (d != null && Files.isDirectory(d)) {
            try {
               for (Path p : entries(d)) {
                  out.add(p.getFileName().toString() + (Files.isDirectory(p) ? "/" : ""));
               }
            } catch (IOException var6) {
               return out;
            }

            out.sort(null);
            return out;
         } else {
            return out;
         }
      }
   }

   private static final class Zip extends PackFiles {
      private final ZipFile zip;
      final Map<String, ZipEntry> entries = new TreeMap<>();

      Zip(String name, ZipFile zip) {
         super(name);
         this.zip = zip;
         Set<String> folders = new HashSet<>();
         boolean atRoot = false;
         Enumeration<? extends ZipEntry> all = zip.entries();

         while (all.hasMoreElements()) {
            ZipEntry e = all.nextElement();
            String n = normalize(e.getName());
            this.entries.putIfAbsent(n, e);
            String[] at = n.split("/", 3);
            atRoot |= at.length > 1 && at[0].equals("shaders");
            if (at.length > 2 && at[1].equals("shaders")) {
               folders.add(at[0] + "/");
            }
         }

         if (!atRoot) {
            Map<String, ZipEntry> whole = new TreeMap<>(this.entries);
            this.entries.clear();
            if (folders.size() == 1) {
               String folder = folders.iterator().next();

               for (Entry<String, ZipEntry> e : whole.entrySet()) {
                  if (e.getKey().startsWith(folder)) {
                     this.entries.put(e.getKey().substring(folder.length()), e.getValue());
                  }
               }
            }
         }
      }

      @Override
      public boolean isFile(String path) {
         ZipEntry e = this.entries.get(normalize(path));
         return e != null && !e.isDirectory();
      }

      @Override
      byte[] read(String path, int max) throws IOException {
         ZipEntry e = this.entries.get(normalize(path));
         if (e != null && !e.isDirectory()) {
            byte[] var8;
            try (InputStream in = this.zip.getInputStream(e)) {
               if (e.getSize() > max) {
                  throw tooLarge(path, max);
               }

               ByteArrayOutputStream out = new ByteArrayOutputStream((int)Math.max(256L, e.getSize()));
               byte[] buf = new byte[16384];

               int n;
               while ((n = in.read(buf)) > 0) {
                  if ((long)out.size() + n > max) {
                     throw tooLarge(path, max);
                  }

                  out.write(buf, 0, n);
               }

               var8 = out.toByteArray();
            }

            return var8;
         } else {
            throw new IOException("not in " + this.name() + ": " + path);
         }
      }

      @Override
      public List<String> list(String dir) {
         String prefix = normalize(dir);
         prefix = prefix.isEmpty() ? "" : prefix + "/";
         TreeSet<String> out = new TreeSet<>();

         for (Entry<String, ZipEntry> e : this.entries.entrySet()) {
            String n = e.getKey();
            if (n.startsWith(prefix) && n.length() != prefix.length()) {
               String rest = n.substring(prefix.length());
               int slash = rest.indexOf(47);
               out.add(slash < 0 ? rest + (e.getValue().isDirectory() ? "/" : "") : rest.substring(0, slash + 1));
            }
         }

         return new ArrayList<>(out);
      }

      @Override
      public void close() throws IOException {
         this.zip.close();
      }
   }
}
