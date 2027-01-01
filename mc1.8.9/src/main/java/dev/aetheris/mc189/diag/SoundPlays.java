package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.SoundHandlerRegistryAccessor;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_29682944;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_86074376;
import net.minecraft.unmapped.C_95503740;
import paulscode.sound.CommandObject;
import paulscode.sound.FilenameURL;
import paulscode.sound.ICodec;
import paulscode.sound.SoundBuffer;
import paulscode.sound.SoundSystemConfig;

public final class SoundPlays {
   private static final String OUT = System.getProperty("aetheris.diag.soundPlays", "");
   public static final boolean ON = !OUT.isEmpty();
   private static final long AFTER_NS = Long.getLong("aetheris.diag.soundPlays.after", 40L) * 1000000000L;
   private static final long EVERY_NS = Long.getLong("aetheris.diag.soundPlays.ms", 400L) * 1000000L;
   private static final long BEFORE_NS = 300000000L;
   private static final int PARTS = 40;
   private static final long SETTLE_NS = 300000000L;
   private static final long WAIT_NS = 100000000L;
   private static final long START = System.nanoTime();
   private static final Map<String, SoundPlays.Play> OPEN = new HashMap<>();
   private static final Set<String> SEEN = new HashSet<>();
   private static final long[] ENDS = new long[4096];
   private static final long[] LENGTHS = new long[4096];
   private static int frames;
   private static long last;
   private static long worldSince;
   private static List<String> list;
   private static int next;
   private static float volume = -1.0F;
   private static volatile Thread game;

   private SoundPlays() {
   }

   public static boolean onGameThread() {
      return Thread.currentThread() == game;
   }

   public static void called(CommandObject command, long start) {
      if (onGameThread()) {
         long now = System.nanoTime();
         synchronized (OPEN) {
            if (command != null && command.Command == 10) {
               SoundPlays.Play p = new SoundPlays.Play();
               p.file = ((FilenameURL)command.objectArgs[0]).getFilename();
               p.first = SEEN.add(p.file);
               p.stream = command.boolArgs[1];
               p.from = start;

               for (int i = Math.max(0, frames - ENDS.length); i < frames; i++) {
                  if (start - ENDS[i & 4095] < 300000000L) {
                     p.before = Math.max(p.before, LENGTHS[i & 4095]);
                  }
               }

               OPEN.put(command.stringArgs[0], p);
            }

            for (SoundPlays.Play p : OPEN.values()) {
               if (p.to == 0L || now - p.to < 100000000L) {
                  p.waited += now - start;
                  p.call = Math.max(p.call, now - start);
               }
            }
         }
      }
   }

   public static void started(String source, boolean plays) {
      long now = System.nanoTime();
      synchronized (OPEN) {
         SoundPlays.Play p = OPEN.get(source);
         if (p != null && p.to == 0L) {
            p.to = now;
            p.started = plays;
         }
      }
   }

   public static void frame(Minecraft mc) {
      game = Thread.currentThread();
      long now = System.nanoTime();
      long length = last == 0L ? 0L : now - last;
      last = now;
      ENDS[frames & 4095] = now;
      LENGTHS[frames++ & 4095] = length;
      StringBuilder out = null;
      synchronized (OPEN) {
         Iterator<SoundPlays.Play> it = OPEN.values().iterator();

         while (it.hasNext()) {
            SoundPlays.Play p = it.next();
            p.longest = Math.max(p.longest, length);
            if (p.to != 0L && now - p.to > 300000000L || now - p.from > 10000000000L) {
               it.remove();
               if (out == null) {
                  out = new StringBuilder();
               }

               out.append(
                  String.format(
                     Locale.ROOT,
                     "{\"at_ms\": %.3f, \"file\": \"%s\", \"first\": %b, \"stream\": %b, \"started\": %b, \"delay_ms\": %.3f, \"wait_ms\": %.3f, \"call_ms\": %.3f, \"frame_ms\": %.3f, \"before_ms\": %.3f}%n",
                     (p.from - START) / 1000000.0,
                     p.file,
                     p.first,
                     p.stream,
                     p.started,
                     p.to == 0L ? -1.0 : (p.to - p.from) / 1000000.0,
                     p.waited / 1000000.0,
                     p.call / 1000000.0,
                     p.longest / 1000000.0,
                     p.before / 1000000.0
                  )
               );
            }
         }
      }

      if (out != null) {
         write(out.toString());
      }

      play(mc, now);
   }

   private static void play(Minecraft mc, long now) {
      String file = System.getProperty("aetheris.diag.soundPlays.list", "");
      if (!file.isEmpty() && (list == null || next <= list.size()) && mc.f_26407825 != null && mc.f_28396371 != null) {
         if (worldSince == 0L) {
            worldSince = now;
         }

         if (now - worldSince - AFTER_NS >= next * EVERY_NS) {
            if (list == null) {
               try {
                  list = Files.readAllLines(Paths.get(file), StandardCharsets.UTF_8);
               } catch (IOException var6) {
                  throw new IllegalStateException(var6);
               }

               volume = mc.f_58088711.m_19614245(C_28706180.f_07609830);
               mc.f_58088711.m_81604679(C_28706180.f_07609830, 0.01F);
            }

            if (next < list.size()) {
               String name = list.get(next);
               C_22168528 event = name.startsWith("=") ? single(mc.m_08508000(), name.substring(1)) : new C_22168528(name);
               mc.m_08508000()
                  .m_76360080(C_70106630.m_81380250(event, (float)mc.f_28396371.f_78826675, (float)mc.f_28396371.f_31030949, (float)mc.f_28396371.f_97691941));
            } else {
               mc.f_58088711.m_81604679(C_28706180.f_07609830, volume);
               AetherisClient.LOGGER.info("[soundplays] {} sounds played", list.size());
               if (Boolean.getBoolean("aetheris.diag.soundPlays.check")) {
                  C_95503740 handler = mc.m_08508000();
                  Thread t = new Thread(() -> compare(handler), "Aetheris sound check");
                  t.setDaemon(true);
                  t.start();
               }
            }

            next++;
         }
      }
   }

   private static void write(String text) {
      try (BufferedWriter w = Files.newBufferedWriter(Paths.get(OUT), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
         w.write(text);
      } catch (IOException var6) {
         AetherisClient.LOGGER.warn("[soundplays] {}", var6.toString());
      }
   }

   private static C_22168528 single(C_95503740 handler, String file) {
      C_22168528 event = new C_22168528("aetheris_diag", file);
      C_86074376 sound = new C_86074376(event, 1.0, 1.0, C_28706180.f_07609830);
      sound.m_34911890(new C_29682944<C_13152511>() {
         @Override
         public int m_86658146() {
            return 1;
         }

         public C_13152511 m_31395348() {
            return new C_13152511(new C_22168528(file), 1.0, 1.0, false);
         }
      });
      ((SoundHandlerRegistryAccessor)handler).aetheris$registry().m_62296998(sound);
      return event;
   }

   public static int[] compare(C_95503740 handler) {
      final String name = "paulscode.sound.codecs.CodecJOrbis";
      int parts = 0;
      int different = 0;
      Set<String> files = new TreeSet<>();
      Set<String> streams = new HashSet<>();

      try {
         final byte[] raw;
         try (InputStream in = SoundPlays.class.getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
            raw = in.readAllBytes();
         }

         ClassLoader own = new ClassLoader(SoundPlays.class.getClassLoader()) {
            @Override
            protected Class<?> loadClass(String c, boolean resolve) throws ClassNotFoundException {
               if (!c.equals(name)) {
                  return super.loadClass(c, resolve);
               } else {
                  Class<?> loaded = this.findLoadedClass(c);
                  return loaded != null ? loaded : this.defineClass(c, raw, 0, raw.length);
               }
            }
         };
         Class<?> library = own.loadClass(name);

         for (C_22168528 event : ((SoundHandlerRegistryAccessor)handler).aetheris$registry().m_71903807()) {
            C_86074376 sound = handler.m_94760620(event);

            for (int i = 0; sound != null && i < 300; i++) {
               C_13152511 entry = sound.m_55656588();
               if (entry != null && entry != C_95503740.f_53708995) {
                  files.add(entry.m_23777699().toString());
                  if (entry.m_61837812()) {
                     streams.add(entry.m_23777699().toString());
                  }
               }
            }
         }

         for (String f : files) {
            URL url = url(f);
            boolean same = streams.contains(f)
               || same(decode(SoundSystemConfig.getCodec(f), url), decode((ICodec)library.getDeclaredConstructor().newInstance(), url));
            ICodec a = SoundSystemConfig.getCodec(f);
            ICodec b = (ICodec)library.getDeclaredConstructor().newInstance();
            a.initialize(url);
            b.initialize(url);

            for (int ix = 0; same && ix < 40 && !b.endOfStream(); ix++) {
               parts++;
               same = same(a.read(), b.read()) && a.endOfStream() == b.endOfStream();
            }

            a.cleanup();
            b.cleanup();
            if (!same) {
               different++;
               AetherisClient.LOGGER.warn("[soundplays] different: {}", f);
            }
         }
      } catch (ReflectiveOperationException | RuntimeException | IOException var18) {
         AetherisClient.LOGGER.warn("[soundplays] check failed", var18);
         different = -1;
      }

      AetherisClient.LOGGER
         .info("[soundplays] check: {} sound files, {} of them only in parts, {} parts, {} different", files.size(), streams.size(), parts, different);
      return new int[]{files.size(), parts, different};
   }

   public static int decodeHalf(String file) throws IOException {
      byte[] whole;
      try (InputStream in = url(file).openStream()) {
         whole = in.readAllBytes();
      }

      SoundBuffer half = decode(SoundSystemConfig.getCodec(file), url(() -> new ByteArrayInputStream(whole, 0, whole.length / 2)));
      return half != null && half.audioData != null ? half.audioData.length : 0;
   }

   public static URL url(String file) {
      C_22168528 location = new C_22168528(file);
      return url(() -> Minecraft.m_20213497().m_11332062().m_47960211(location).m_96038928());
   }

   private static URL url(SoundPlays.Content content) {
      try {
         return new URL(null, "aetheris:0", new URLStreamHandler() {
            @Override
            protected URLConnection openConnection(URL url) {
               return new URLConnection(url) {
                  @Override
                  public void connect() {
                  }

                  @Override
                  public InputStream getInputStream() throws IOException {
                     return content.open();
                  }
               };
            }
         });
      } catch (MalformedURLException var2) {
         throw new IllegalStateException(var2);
      }
   }

   private static SoundBuffer decode(ICodec codec, URL url) {
      codec.reverseByteOrder(true);
      codec.initialize(url);
      SoundBuffer sound = codec.readAll();
      codec.cleanup();
      return sound;
   }

   private static boolean same(SoundBuffer a, SoundBuffer b) {
      return a != null && b != null ? Arrays.equals(a.audioData, b.audioData) && a.audioFormat.matches(b.audioFormat) : a == b;
   }

   private interface Content {
      InputStream open() throws IOException;
   }

   private static final class Play {
      String file;
      boolean first;
      boolean stream;
      boolean started;
      long from;
      long to;
      long waited;
      long call;
      long longest;
      long before;
   }
}
