package dev.aetheris.mc189.perf.chunk;

import dev.aetheris.mc189.AetherisClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_71226614;

public final class TickSave {
   public static final List<C_71226614> MISS = Collections.unmodifiableList(new ArrayList<>());
   public static final boolean VERIFY = Boolean.getBoolean("aetheris.ticksave.verify");
   private static long verified;
   private static long mismatches;
   private static Thread owner;
   private static int depth;
   private static Object indexWorld;
   private static HashMap<Long, ArrayList<C_71226614>> index;

   private TickSave() {
   }

   public static void begin() {
      Thread t = Thread.currentThread();
      if (owner != t) {
         owner = t;
         depth = 0;
         index = null;
      }

      depth++;
   }

   public static void end() {
      if (owner == Thread.currentThread() && depth > 0 && --depth == 0) {
         index = null;
         indexWorld = null;
         owner = null;
      }
   }

   public static void invalidate(Object world) {
      if (world == indexWorld) {
         index = null;
         indexWorld = null;
      }
   }

   public static List<C_71226614> lookup(Object world, C_14917579 chunk, TreeSet<C_71226614> pending, List<C_71226614> thisTick) {
      if (depth != 0 && owner == Thread.currentThread()) {
         if (index == null || indexWorld != world) {
            build(world, pending, thisTick);
         }

         ArrayList<C_71226614> bucket = index.get(key(chunk.f_61945954, chunk.f_46577147));
         return bucket == null ? null : new ArrayList<>(bucket);
      } else {
         return MISS;
      }
   }

   public static void verify(C_14917579 chunk, List<C_71226614> indexed, List<C_71226614> vanilla) {
      boolean same = indexed == null ? vanilla == null : vanilla != null && indexed.size() == vanilla.size();
      if (same && indexed != null) {
         for (int i = 0; i < indexed.size(); i++) {
            if (indexed.get(i) != vanilla.get(i)) {
               same = false;
               break;
            }
         }
      }

      verified++;
      if (!same) {
         mismatches++;
         AetherisClient.LOGGER
            .warn(
               "[ticksave] mismatch at chunk {} {}: {} vs vanilla {}",
               chunk.f_61945954,
               chunk.f_46577147,
               indexed == null ? 0 : indexed.size(),
               vanilla == null ? 0 : vanilla.size()
            );
      }

      if ((verified & 1023L) == 0L) {
         AetherisClient.LOGGER.info("[ticksave] verified {} chunk saves, {} mismatches", verified, mismatches);
      }
   }

   private static void build(Object world, TreeSet<C_71226614> pending, List<C_71226614> thisTick) {
      HashMap<Long, ArrayList<C_71226614>> map = new HashMap<>();

      for (C_71226614 e : pending) {
         add(map, e);
      }

      for (C_71226614 e : thisTick) {
         add(map, e);
      }

      index = map;
      indexWorld = world;
   }

   private static void add(HashMap<Long, ArrayList<C_71226614>> map, C_71226614 e) {
      int x = e.f_05684558.m_32364273();
      int z = e.f_05684558.m_23514936();
      int cx = x >> 4;
      int cz = z >> 4;
      boolean east = (x & 15) >= 14;
      boolean south = (z & 15) >= 14;
      put(map, cx, cz, e);
      if (east) {
         put(map, cx + 1, cz, e);
      }

      if (south) {
         put(map, cx, cz + 1, e);
      }

      if (east && south) {
         put(map, cx + 1, cz + 1, e);
      }
   }

   private static void put(HashMap<Long, ArrayList<C_71226614>> map, int cx, int cz, C_71226614 e) {
      map.computeIfAbsent(key(cx, cz), k -> new ArrayList<>(4)).add(e);
   }

   private static long key(int cx, int cz) {
      return (long)cx << 32 | cz & 4294967295L;
   }
}
