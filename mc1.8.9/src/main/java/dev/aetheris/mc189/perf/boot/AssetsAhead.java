package dev.aetheris.mc189.perf.boot;

import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.startup.StartupTimeline;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_11789134;
import net.minecraft.unmapped.C_14485255;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_22489972;
import net.minecraft.unmapped.C_34530577;
import net.minecraft.unmapped.C_39151940;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_60600521;
import net.minecraft.unmapped.C_68226429;
import net.minecraft.unmapped.C_79160967;
import net.minecraft.unmapped.C_81137139;
import net.minecraft.unmapped.C_86148239;
import net.minecraft.unmapped.C_87906107;
import net.minecraft.unmapped.C_88095733;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class AssetsAhead {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final Set<Class<?>> PACKS = Set.of(C_60600521.class, C_14485255.class, C_22489972.class);
   private static final int MAX = 20000;
   private static final long MAX_BYTES = 50331648L;
   private static Boolean open;
   private static ReadAhead<AssetsAhead.Asset, Object> ahead;
   private static C_52500310 of;
   private static List<String> list;
   private static List<AssetsAhead.Asset> asked = new ArrayList<>();

   private AssetsAhead() {
   }

   private static Path file() {
      return Minecraft.m_20213497().f_25803373.toPath().resolve("aetheris/cache/assets-1.8.9.txt");
   }

   public static void start(C_52500310 manager, List<C_81137139> packs) {
      stop();
      if (Opt.enabled("imagememory")) {
         ImageIO.setUseCache(false);
      }

      for (C_81137139 p : packs) {
         if (!PACKS.contains(p.getClass())) {
            LOGGER.info("[assetsahead] not for this reload: {} is a {}", p.m_72023005(), p.getClass().getName());
            return;
         }
      }

      if (open()) {
         if (list == null) {
            list = read(file());
         }

         List<AssetsAhead.Asset> known = new ArrayList<>(list.size());

         for (String line : list) {
            AssetsAhead.Asset a = AssetsAhead.Asset.of(line);
            if (a != null) {
               known.add(a);
            }
         }

         if (C_88095733.f_59877693.length != 0) {
            of = manager;
            asked = new ArrayList<>(Math.max(1024, known.size()));
            ahead = new ReadAhead<>(
               "Aetheris assets", workers(Runtime.getRuntime().availableProcessors()), 50331648L, ax -> load(manager, ax), AssetsAhead::bytes
            );
            ahead.add(known);
         }
      }
   }

   static int workers(int processors) {
      return Math.max(1, Math.min(3, processors - 2));
   }

   private static boolean open() {
      if (open == null) {
         String why = MixinTargets.theirs(
            C_79160967.class,
            C_87906107.class,
            C_86148239.class,
            C_60600521.class,
            C_14485255.class,
            C_22489972.class,
            C_11789134.class,
            C_88095733.class,
            C_68226429.class,
            C_39151940.class
         );
         open = why == null;
         if (!open) {
            LOGGER.info("[assetsahead] off: {}", why);
         }
      }

      return open;
   }

   public static void sprites(C_52500310 manager, Collection<C_22168528> files) {
      if (ahead != null && manager == of) {
         List<AssetsAhead.Asset> all = new ArrayList<>(files.size());

         for (C_22168528 f : files) {
            all.add(new AssetsAhead.Asset(AssetsAhead.Kind.SPRITE, f));
         }

         ahead.add(all);
      }
   }

   public static <T> T take(C_52500310 manager, AssetsAhead.Kind kind, C_22168528 file, Class<T> type) {
      if (ahead != null && manager == of && Minecraft.m_20213497().m_33616981()) {
         AssetsAhead.Asset a = new AssetsAhead.Asset(kind, file);
         asked.add(a);
         return type.cast(ahead.take(a));
      } else {
         return null;
      }
   }

   public static void done() {
      if (ahead != null) {
         LOGGER.info("[assetsahead] {}", ahead);
         StartupTimeline.phase("assetsahead.wait", ahead.waitedNanos() / 1000L);
         List<String> lines = asked.stream().map(AssetsAhead.Asset::line).distinct().limit(20000L).toList();
         stop();
         if (!lines.equals(list)) {
            list = lines;
            Path f = file();
            Thread t = new Thread(() -> write(f, lines), "Aetheris asset list");
            t.setDaemon(true);
            t.start();
         }
      }
   }

   private static void stop() {
      if (ahead != null) {
         ahead.close();
         ahead = null;
      }

      of = null;
      asked = new ArrayList<>();
   }

   private static Object load(C_52500310 manager, AssetsAhead.Asset a) throws IOException {
      switch (a.kind) {
         case COLORS:
            return C_88095733.m_42239904(manager, a.file);
         case STATES:
         default: {
            List<C_34530577> all = manager.m_45011247(a.file);
            List<C_39151940> parsed = new ArrayList<>(all.size());

            for (C_34530577 r : all) {
               try (Reader in = new InputStreamReader(r.m_96038928(), StandardCharsets.UTF_8)) {
                  parsed.add(C_39151940.m_87130061(in));
               }
            }

            return new AssetsAhead.States(all, parsed);
         }
         case MODEL: {
            C_34530577 r = manager.m_47960211(a.file);

            AssetsAhead.Model var4;
            try (Reader in = new InputStreamReader(r.m_96038928(), StandardCharsets.UTF_8)) {
               var4 = new AssetsAhead.Model(r, C_68226429.m_71589880(in));
            }

            return var4;
         }
         case SPRITE: {
            C_34530577 r = manager.m_47960211(a.file);
            return new AssetsAhead.Sprite(r, C_88095733.m_44042584(r.m_96038928()));
         }
      }
   }

   private static long bytes(Object o) {
      return o instanceof AssetsAhead.Sprite s ? 4L * s.image.getWidth() * s.image.getHeight() : 4096L;
   }

   static List<String> read(Path f) {
      try {
         if (Files.isRegularFile(f) && Files.size(f) < 4194304L) {
            List<String> lines = Files.readAllLines(f, StandardCharsets.UTF_8);
            return lines.size() <= 20000 ? lines : List.of();
         }
      } catch (RuntimeException | IOException var2) {
         LOGGER.warn("[assetsahead] cannot read {}: {}", f, var2.toString());
      }

      return List.of();
   }

   static void write(Path f, List<String> lines) {
      try {
         Files.createDirectories(f.getParent());
         Files.write(f, lines, StandardCharsets.UTF_8);
      } catch (IOException var3) {
         LOGGER.warn("[assetsahead] cannot write {}: {}", f, var3.toString());
      }
   }

   record Asset(AssetsAhead.Kind kind, C_22168528 file) {
      String line() {
         return this.kind.letter + " " + this.file;
      }

      static AssetsAhead.Asset of(String line) {
         for (AssetsAhead.Kind k : AssetsAhead.Kind.values()) {
            if (line.length() > 2 && line.charAt(1) == ' ' && line.charAt(0) == k.letter) {
               return new AssetsAhead.Asset(k, new C_22168528(line.substring(2)));
            }
         }

         return null;
      }
   }

   public static enum Kind {
      COLORS('C'),
      STATES('S'),
      MODEL('M'),
      SPRITE('T');

      private final char letter;

      private Kind(char letter) {
         this.letter = letter;
      }
   }

   public record Model(C_34530577 resource, C_68226429 model) {
   }

   public record Sprite(C_34530577 resource, BufferedImage image) {
   }

   public record States(List<C_34530577> resources, List<C_39151940> definitions) {
   }
}
