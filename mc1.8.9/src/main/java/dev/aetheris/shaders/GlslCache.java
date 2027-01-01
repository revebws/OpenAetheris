package dev.aetheris.shaders;

import dev.aetheris.arc.api.ArcGlsl;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.CRC32;

public final class GlslCache implements ArcGlsl {
   private static final int MAGIC = 1095189297;
   private static final int FORMAT = 3;
   private static final long MOST_BYTES = 67108864L;
   private static final String SUFFIX = ".dxbc";
   private final ArcGlsl inner;
   private final Path dir;
   private volatile String compiler;
   public final AtomicInteger hits = new AtomicInteger();
   public final AtomicInteger misses = new AtomicInteger();

   public GlslCache(ArcGlsl inner, Path dir) {
      this.inner = inner;
      this.dir = dir;
   }

   @Override
   public ArcGlsl.Result compile(ArcGlsl.Program p) {
      String key = this.key(p);
      Path file = this.dir.resolve(key + ".dxbc");
      ArcGlsl.Result cached = read(file, key);
      if (cached != null) {
         this.hits.incrementAndGet();

         try {
            Files.setLastModifiedTime(file, FileTime.fromMillis(System.currentTimeMillis()));
         } catch (IOException var6) {
         }

         return cached;
      } else {
         this.misses.incrementAndGet();
         ArcGlsl.Result r = this.inner.compile(p);
         if (r.status == 0 || r.status == 1) {
            this.write(file, key, r);
         }

         return r;
      }
   }

   @Override
   public String describe() {
      return this.inner.describe();
   }

   @Override
   public String identity() {
      return this.inner.identity();
   }

   String key(ArcGlsl.Program p) {
      try {
         MessageDigest md = MessageDigest.getInstance("SHA-256");
         ByteArrayOutputStream buf = new ByteArrayOutputStream();
         DataOutputStream out = new DataOutputStream(buf);
         out.writeInt(3);
         String c = this.compiler;
         if (c == null) {
            this.compiler = c = this.inner.identity();
         }

         text(out, c);
         text(out, p.name);
         out.writeInt(p.kind);
         out.writeInt(p.flags);
         text(out, p.vertex);
         text(out, p.geometry);
         text(out, p.fragment);
         out.flush();
         byte[] h = md.digest(buf.toByteArray());
         StringBuilder sb = new StringBuilder(64);

         for (byte b : h) {
            sb.append(Character.forDigit(b >> 4 & 15, 16)).append(Character.forDigit(b & 15, 16));
         }

         return sb.toString();
      } catch (NoSuchAlgorithmException | IOException var12) {
         throw new IllegalStateException(var12);
      }
   }

   private static void text(DataOutputStream out, String s) throws IOException {
      if (s == null) {
         out.writeInt(-1);
      } else {
         byte[] b = s.getBytes(StandardCharsets.UTF_8);
         out.writeInt(b.length);
         out.write(b);
      }
   }

   private static void bytes(DataOutputStream out, byte[] b) throws IOException {
      if (b == null) {
         out.writeInt(-1);
      } else {
         out.writeInt(b.length);
         out.write(b);
      }
   }

   private static String readText(DataInputStream in) throws IOException {
      byte[] b = readBytes(in);
      return b == null ? null : new String(b, StandardCharsets.UTF_8);
   }

   private static byte[] readBytes(DataInputStream in) throws IOException {
      int n = in.readInt();
      if (n < 0) {
         return null;
      } else if (n > in.available()) {
         throw new IOException("longer than the file");
      } else {
         byte[] b = new byte[n];
         in.readFully(b);
         return b;
      }
   }

   private static ArcGlsl.Result read(Path file, String key) {
      try {
         if (Files.isRegularFile(file) && Files.size(file) <= 67108864L) {
            byte[] all = Files.readAllBytes(file);
            int n = all.length - 4;
            if (n >= 0 && checksum(all, n) == ByteBuffer.wrap(all).getInt(n)) {
               DataInputStream in = new DataInputStream(new ByteArrayInputStream(all, 0, n));
               if (in.readInt() == 1095189297 && in.readInt() == 3 && key.equals(readText(in))) {
                  int status = in.readInt();
                  String log = readText(in);
                  String info = readText(in);
                  byte[] v = readBytes(in);
                  byte[] g = readBytes(in);
                  byte[] f = readBytes(in);
                  byte[] line = readBytes(in);
                  return in.read() == -1 && (status == 0 || status == 1)
                     ? new ArcGlsl.Result(status, log == null ? "" : log, info == null ? "" : info, v, g, f, line)
                     : null;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      } catch (RuntimeException | IOException var12) {
         return null;
      }
   }

   private static int checksum(byte[] b, int n) {
      CRC32 crc = new CRC32();
      crc.update(b, 0, n);
      return (int)crc.getValue();
   }

   private void write(Path file, String key, ArcGlsl.Result r) {
      Path tmp = null;

      try {
         Files.createDirectories(this.dir);
         tmp = Files.createTempFile(this.dir, "w", ".tmp");
         ByteArrayOutputStream all = new ByteArrayOutputStream(65536);
         DataOutputStream out = new DataOutputStream(all);
         out.writeInt(1095189297);
         out.writeInt(3);
         text(out, key);
         out.writeInt(r.status);
         text(out, r.log);
         text(out, r.info);
         bytes(out, r.vertex);
         bytes(out, r.geometry);
         bytes(out, r.fragment);
         bytes(out, r.lineGeometry);
         out.writeInt(checksum(all.toByteArray(), all.size()));
         Files.write(tmp, all.toByteArray());

         try {
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var17) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
         }

         tmp = null;
      } catch (RuntimeException | IOException var18) {
      } finally {
         if (tmp != null) {
            try {
               Files.deleteIfExists(tmp);
            } catch (IOException var16) {
            }
         }
      }
   }

   public long prune(long maxBytes) {
      List<Path> files = new ArrayList<>();
      List<Long> sizes = new ArrayList<>();
      List<Long> times = new ArrayList<>();
      long total = 0L;
      long now = System.currentTimeMillis();
      if (!Files.isDirectory(this.dir)) {
         return 0L;
      } else {
         try (DirectoryStream<Path> ds = Files.newDirectoryStream(this.dir)) {
            for (Path f : ds) {
               String n = f.getFileName().toString();

               try {
                  long t = Files.getLastModifiedTime(f).toMillis();
                  if (n.endsWith(".tmp")) {
                     if (now - t > 3600000L) {
                        Files.deleteIfExists(f);
                     }
                  } else if (n.endsWith(".dxbc")) {
                     long s = Files.size(f);
                     files.add(f);
                     sizes.add(s);
                     times.add(t);
                     total += s;
                  }
               } catch (IOException var20) {
               }
            }
         } catch (DirectoryIteratorException | IOException var22) {
            return total;
         }

         if (total <= maxBytes) {
            return total;
         } else {
            Integer[] order = new Integer[files.size()];

            for (int i = 0; i < order.length; i++) {
               order[i] = i;
            }

            Arrays.sort(order, (a, b) -> Long.compare(times.get(a), times.get(b)));
            long target = maxBytes / 4L * 3L;

            for (Integer i : order) {
               if (total <= target) {
                  break;
               }

               try {
                  Files.deleteIfExists(files.get(i));
                  total -= sizes.get(i);
               } catch (IOException var19) {
               }
            }

            return total;
         }
      }
   }
}
