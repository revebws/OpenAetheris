package dev.aetheris.mc189.perf.frame;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.mixin.soundpredecode.SoundEventAccessorCompositeAccessor;
import dev.aetheris.mc189.sound.GameSound;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_29682944;
import net.minecraft.unmapped.C_86074376;
import net.minecraft.unmapped.C_95503740;
import paulscode.sound.ICodec;
import paulscode.sound.SoundBuffer;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;

public final class SoundPredecode {
   private static final int MAX = 256;
   private static final int MAX_FILES = 256;
   private static final int MAX_BYTES = 8388608;
   private static final Set<String> HEARD = new LinkedHashSet<>();
   private static volatile SoundSystem current;
   private static List<String> previous;

   private SoundPredecode() {
   }

   private static File file() {
      return new File(Minecraft.m_20213497().f_25803373, "aetheris/cache/sounds-1.8.9.txt");
   }

   public static void start(SoundSystem system, Function<C_22168528, URL> urls) {
      current = system;
      List<String> names;
      synchronized (SoundPredecode.class) {
         if (previous == null) {
            previous = read();
         }

         Set<String> all = new LinkedHashSet<>(HEARD);
         all.addAll(previous);
         names = new ArrayList<>(all);
      }

      if (!names.isEmpty()) {
         Thread t = new Thread(() -> decode(system, names, urls), "Aetheris sound predecode");
         t.setDaemon(true);
         t.setPriority(1);
         t.start();
      }
   }

   private static void decode(SoundSystem system, List<String> events, Function<C_22168528, URL> urls) {
      long t0 = System.nanoTime();
      Set<String> names = new LinkedHashSet<>();
      C_95503740 handler = Minecraft.m_20213497().m_08508000();

      for (String event : events) {
         try {
            C_86074376 sound = handler == null ? null : handler.m_94760620(new C_22168528(event));
            if (sound != null) {
               files(sound, names, 0);
            }
         } catch (RuntimeException var20) {
         }

         if (names.size() >= 256) {
            break;
         }
      }

      SoundDecode atPlay = SoundDecode.of(system);
      int done = 0;

      for (String name : names) {
         if (current != system) {
            return;
         }

         SoundDecode.Job job = null;
         if (atPlay != null) {
            job = atPlay.begin(name);
            if (job == null) {
               continue;
            }

            if (Thread.currentThread().getPriority() != 1) {
               Thread.currentThread().setPriority(1);
            }
         }

         boolean handed = false;
         ICodec codec = null;

         try {
            codec = SoundSystemConfig.getCodec(name);
            if (codec != null) {
               codec.reverseByteOrder(true);
               if (codec.initialize(urls.apply(new C_22168528(name)))) {
                  SoundBuffer buffer = codec.readAll();
                  if (job != null) {
                     job.finish(buffer);
                  }

                  if (buffer != null && buffer.audioData != null && buffer.audioData.length <= 8388608 && current == system) {
                     system.loadSound(buffer.audioData, buffer.audioFormat, name);
                     handed = true;
                     done++;
                  }
               }
            }
         } catch (RuntimeException var19) {
         } finally {
            if (job != null) {
               atPlay.end(job, handed);
            }

            if (codec != null) {
               codec.cleanup();
            }
         }
      }

      AetherisClient.LOGGER
         .info("[soundpredecode] {} of {} sound files ({} events) decoded in {} ms", done, names.size(), events.size(), (System.nanoTime() - t0) / 1000000L);
   }

   private static void files(C_29682944<C_13152511> sound, Set<String> out, int depth) {
      if (!(sound instanceof C_86074376)) {
         C_13152511 entry = sound.m_31395348();
         if (entry != null && !entry.m_61837812() && entry != C_95503740.f_53708995 && out.size() < 256) {
            out.add(entry.m_23777699().toString());
         }
      } else {
         if (depth < 8) {
            for (C_29682944<C_13152511> v : ((SoundEventAccessorCompositeAccessor)sound).aetheris$pool()) {
               files(v, out, depth + 1);
            }
         }
      }
   }

   public static synchronized void heard(String name) {
      if (HEARD.size() < 256) {
         HEARD.add(name);
      }
   }

   public static void stop() {
      current = null;
      if (!GameSound.handingOver()) {
         Set<String> names;
         synchronized (SoundPredecode.class) {
            if (HEARD.isEmpty()) {
               return;
            }

            if (previous == null) {
               previous = read();
            }

            names = new LinkedHashSet<>(HEARD);
            names.addAll(previous);
         }

         List<String> out = new ArrayList<>(names).subList(0, Math.min(256, names.size()));
         File f = file();

         try {
            Files.createDirectories(f.getParentFile().toPath());
            Files.write(f.toPath(), out, StandardCharsets.UTF_8);
         } catch (IOException var4) {
            AetherisClient.LOGGER.warn("[soundpredecode] cannot write {}: {}", f, var4.toString());
         }
      }
   }

   private static List<String> read() {
      File f = file();
      List<String> out = new ArrayList<>();
      if (!f.isFile()) {
         return out;
      } else {
         try {
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
               line = line.trim();
               if (!line.isEmpty() && out.size() < 256) {
                  out.add(line);
               }
            }
         } catch (IOException var4) {
            AetherisClient.LOGGER.warn("[soundpredecode] cannot read {}: {}", f, var4.toString());
         }

         return out;
      }
   }
}
