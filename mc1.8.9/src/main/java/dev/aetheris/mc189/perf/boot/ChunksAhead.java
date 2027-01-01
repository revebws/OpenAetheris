package dev.aetheris.mc189.perf.boot;

import dev.aetheris.mc189.perf.MixinTargets;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_27018031;
import net.minecraft.unmapped.C_59053975;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_87593838;
import net.minecraft.unmapped.C_89060550;
import net.minecraft.unmapped.C_97313606;
import net.minecraft.unmapped.C_99656780;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ChunksAhead {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final boolean CHECK = Boolean.getBoolean("aetheris.chunksahead.check");
   private static final int LEAST = 16;
   private static final long MAX_BYTES = 33554432L;
   public static final DataInputStream READY = new DataInputStream(new ByteArrayInputStream(new byte[0]));
   private static ReadAhead<C_97313606, C_74087615> ahead;
   private static Object of;
   private static volatile Thread owner;
   private static int differences;

   private ChunksAhead() {
   }

   public static void start(C_27018031 chunks, int x, int z, int radius) {
      C_99656780 loader = ((ChunksAhead.Provider)chunks).aetheris$loader();
      if (owner != null && !owner.isAlive()) {
         end();
      }

      if (owner == null && loader != null && loader.getClass() == C_87593838.class && ChunksAhead.Holder.OPEN) {
         List<C_97313606> wanted = around(x, z, radius);
         wanted.removeIf(c -> chunks.m_25376265(c.f_77181208, c.f_93738510));
         ChunksAhead.Files files = (ChunksAhead.Files)loader;
         if (wanted.size() >= 16 && files.aetheris$allWritten()) {
            File folder = files.aetheris$folder();
            of = loader;
            ahead = new ReadAhead<>(
               "Aetheris chunk files",
               AssetsAhead.workers(Runtime.getRuntime().availableProcessors()),
               33554432L,
               c -> load(folder, c.f_77181208, c.f_93738510),
               ChunksAhead::bytes
            );
            owner = Thread.currentThread();
            ahead.add(wanted);
         }
      }
   }

   public static C_74087615 take(Object loader, int x, int z) {
      return owner == Thread.currentThread() && loader == of ? ahead.take(new C_97313606(x, z)) : null;
   }

   public static void stop() {
      if (owner == Thread.currentThread()) {
         LOGGER.info("[chunksahead] {}{}", ahead, CHECK ? "; differences: " + differences : "");
         end();
      }
   }

   private static void end() {
      ahead.close();
      ahead = null;
      of = null;
      owner = null;
   }

   public static boolean checks() {
      return CHECK;
   }

   public static void check(C_74087615 ready, DataInputStream file) {
      try {
         if (file == null || !ready.equals(C_08565163.m_07155133(file))) {
            differences++;
         }
      } catch (IOException var3) {
         differences++;
      }
   }

   static List<C_97313606> around(int x, int z, int radius) {
      List<C_97313606> all = new ArrayList<>((2 * radius + 1) * (2 * radius + 1));

      for (int i = x - radius; i <= x + radius; i++) {
         for (int j = z - radius; j <= z + radius; j++) {
            all.add(new C_97313606(i, j));
         }
      }

      return all;
   }

   static C_74087615 load(File folder, int x, int z) throws IOException {
      C_74087615 var4;
      try (DataInputStream in = C_59053975.m_25811662(folder, x, z)) {
         var4 = in == null ? null : C_08565163.m_07155133(in);
      }

      return var4;
   }

   static long bytes(C_74087615 chunk) {
      return 8192L + 12288L * chunk.m_81819352("Level").m_95654166("Sections", 10).m_89439680();
   }

   public interface Files {
      File aetheris$folder();

      boolean aetheris$allWritten();
   }

   private static final class Holder {
      static final boolean OPEN;

      static {
         String why = MixinTargets.theirs(C_87593838.class, C_59053975.class, C_89060550.class, C_08565163.class);
         OPEN = why == null;
         if (!OPEN) {
            ChunksAhead.LOGGER.info("[chunksahead] off: {}", why);
         }
      }
   }

   public interface Provider {
      C_99656780 aetheris$loader();
   }
}
