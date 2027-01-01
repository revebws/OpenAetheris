package dev.aetheris.arc;

import java.io.IOException;
import java.io.InputStream;
import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;

final class NativeLoader {
   static final String PLATFORM = platform(System.getProperty("os.name", ""), System.getProperty("os.arch", ""));
   static final String FILE_NAME = fileName("aetheris_arc");
   static final String RESOURCE = resource(FILE_NAME);
   private static final String[] DXVK = new String[]{"libdxvk_dxgi.so.0", "libdxvk_d3d11.so.0"};
   private static final Map<String, Path> FOUND = new HashMap<>();

   private NativeLoader() {
   }

   static String platform(String os, String arch) {
      if (!arch.equals("amd64") && !arch.equals("x86_64")) {
         return null;
      } else {
         String name = os.toLowerCase(Locale.ROOT);
         return name.startsWith("windows") ? "windows-x64" : (name.startsWith("linux") ? "linux-x64" : null);
      }
   }

   static String fileName(String name) {
      return "linux-x64".equals(PLATFORM) ? "lib" + name + ".so" : name + ".dll";
   }

   static String resource(String fileName) {
      return "/natives/" + PLATFORM + "/" + fileName;
   }

   static Path locate(Path override, Path nativeRoot) throws IOException {
      return locate(override, nativeRoot, RESOURCE, FILE_NAME);
   }

   static Path locate(Path override, Path nativeRoot, String resource, String fileName) throws IOException {
      if (override != null) {
         if (!Files.isRegularFile(override)) {
            throw new IOException("DLL override does not exist: " + override);
         } else {
            return override;
         }
      } else if (PLATFORM == null) {
         throw new IOException("ARC has no native build for " + System.getProperty("os.name") + "/" + System.getProperty("os.arch"));
      } else {
         String key = resource + "\n" + nativeRoot.toAbsolutePath() + "\n" + fileName;
         synchronized (FOUND) {
            Path file = FOUND.get(key);
            if (file == null || !Files.isRegularFile(file)) {
               file = extract(bundled(resource, fileName), nativeRoot, fileName);
               if ("linux-x64".equals(PLATFORM) && resource.equals(RESOURCE)) {
                  for (String name : DXVK) {
                     if (NativeLoader.class.getResource(resource(name)) != null) {
                        put(bundled(resource(name), name), file.getParent(), name);
                     }
                  }
               }

               FOUND.put(key, file);
            }

            return file;
         }
      }
   }

   private static byte[] bundled(String resource, String fileName) throws IOException {
      byte[] var3;
      try (InputStream in = NativeLoader.class.getResourceAsStream(resource)) {
         if (in == null) {
            throw new IOException(fileName + " is not bundled (" + resource + "); build with native/arc");
         }

         var3 = in.readAllBytes();
      }

      return var3;
   }

   static Path extract(byte[] bytes, Path nativeRoot, String fileName) throws IOException {
      return put(bytes, nativeRoot.resolve("natives").resolve(hashPrefix(bytes)), fileName);
   }

   private static Path put(byte[] bytes, Path dir, String fileName) throws IOException {
      Path file = dir.resolve(fileName);
      if (holds(file, bytes)) {
         return file;
      } else {
         Files.createDirectories(dir);
         Path tmp = Files.createTempFile(dir, "arc-", ".tmp");

         try {
            Files.write(tmp, bytes);
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE);
         } catch (AccessDeniedException | FileAlreadyExistsException var9) {
         } finally {
            Files.deleteIfExists(tmp);
         }

         if (!holds(file, bytes)) {
            throw new IOException(file + " is damaged and cannot be replaced");
         } else {
            return file;
         }
      }
   }

   private static boolean holds(Path file, byte[] bytes) throws IOException {
      if (Files.isRegularFile(file) && Files.size(file) == bytes.length) {
         try (InputStream in = Files.newInputStream(file)) {
            byte[] part = new byte[65536];
            int at = 0;
            int n;

            while ((n = in.readNBytes(part, 0, part.length)) > 0) {
               if (n > bytes.length - at || !Arrays.equals(part, 0, n, bytes, at, at + n)) {
                  return false;
               }

               at += n;
            }

            return at == bytes.length;
         }
      } else {
         return false;
      }
   }

   static SymbolLookup open(Path dll) {
      return SymbolLookup.libraryLookup(dll, Arena.global());
   }

   private static String hashPrefix(byte[] bytes) {
      try {
         byte[] d = MessageDigest.getInstance("SHA-256").digest(bytes);
         return HexFormat.of().formatHex(d, 0, 8);
      } catch (NoSuchAlgorithmException var2) {
         throw new IllegalStateException(var2);
      }
   }
}
