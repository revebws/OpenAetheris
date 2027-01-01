package dev.aetheris.mc189.perf.walk;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.alloc.VisibleFacings;
import dev.aetheris.mc189.perf.mixin.sectionskip.RenderInfoWalkAccessor;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.shaders.Shaders;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_26019040;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_93187338;

public final class WideWalk {
   public static final boolean ON = Opt.enabled("widewalk") && Opt.enabled("terrainwalk") && SectionWalk.ON;
   private static final boolean STAYS = Boolean.getBoolean("aetheris.widewalk.stays");
   private static final int CHECK = Integer.getInteger("aetheris.diag.wideWalkCheck", 0);
   private static final int[] DX = new int[]{0, 0, 0, 0, -1, 1};
   private static final int[] DY = new int[]{-1, 1, 0, 0, 0, 0};
   private static final int[] DZ = new int[]{0, 0, -1, 1, 0, 0};
   private static final int ALL = 63;
   private static final C_28786548[] FACES = C_28786548.values();
   private static final ViewCone CONE = new ViewCone();
   private static boolean on = true;
   private static Object list;
   private static C_93187338 camera;
   private static boolean facesKnown;
   private static int faceX;
   private static int faceY;
   private static int faceZ;
   private static int faceCount;
   private static C_28786548 onlyFace;
   private static boolean leaves;
   private static int[] seen = new int[0];
   private static byte[] in = new byte[0];
   private static int[] queue = new int[1024];
   private static C_68333747[] found = new C_68333747[1024];
   private static int[] columns = new int[0];
   private static int[] rows = new int[0];
   private static int round;
   private static MethodHandle entry;
   private static boolean failed;
   private static long walks;
   private static long checks;
   private static long missing;
   private static long missingSeen;
   private static long missingBlocks;
   private static long extra;
   private static long missingEntities;
   private static long extraEntities;
   private static int frames;
   private static int warned;

   private WideWalk() {
   }

   private static void worldLeft() {
      list = null;
      camera = null;
      facesKnown = false;
      Arrays.fill(found, null);
      CONE.forget();
   }

   public static void pair(boolean now) {
      on = now;
   }

   public static boolean holds(Object infos) {
      return ON && infos == list && infos != null;
   }

   static boolean ends(boolean still) {
      return !on || still && !STAYS || !ArcTerrainBridge.active() || Shaders.active() || Replay.exporting();
   }

   public static void frame(C_93187338 now) {
      camera = now;
   }

   static void look(C_26019040 planes, double[] key, long now) {
      CONE.look(planes.f_03140324, key[15], key[16], key[17], now);
   }

   static boolean covers(double[] key, double[] walked) {
      for (int i = 11; i <= 14; i++) {
         if (key[i] != walked[i]) {
            return false;
         }
      }

      return CONE.holds() && leaves(key, false) == leaves;
   }

   private static boolean leaves(double[] key, boolean anew) {
      int x = C_45510667.m_80489169(key[0]);
      int y = C_45510667.m_80489169(key[3]);
      int z = C_45510667.m_80489169(key[2]);
      if (anew || !facesKnown || x != faceX || y != faceY || z != faceZ) {
         C_64041439 world = Minecraft.m_20213497().f_26407825;
         if (world == null) {
            return false;
         }

         Set<C_28786548> faces = VisibleFacings.compute(world, new C_32594356(x, y, z));
         faceX = x;
         faceY = y;
         faceZ = z;
         faceCount = faces.size();
         onlyFace = faceCount == 1 ? faces.iterator().next() : null;
         facesKnown = true;
      }

      if (faceCount != 1) {
         return faceCount != 0;
      } else {
         double pitch = Math.toRadians(key[4] + (key[12] == 2.0 ? 180.0 : 0.0));
         double yaw = Math.toRadians(key[5]);
         double flat = Math.cos(pitch);
         return C_28786548.m_49310800((float)(-Math.sin(yaw) * flat), (float)(-Math.sin(pitch)), (float)(Math.cos(yaw) * flat)).m_12506097() != onlyFace;
      }
   }

   public static List<?> walk(C_61390454 grid, C_68333747 start, int distance, List<?> before, C_26019040 planes, double[] key, boolean spectator) {
      if (!failed && !spectator && start != null && planes != null && key[13] != 0.0 && distance >= 1 && distance <= 64 && !ends(false)) {
         int span = 2 * distance + 1;
         C_68333747[] chunks = grid.f_18242127;
         int cx = C_45510667.m_80489169(key[0]) >> 4;
         int cy = C_45510667.m_80489169(key[3]) >> 4;
         int cz = C_45510667.m_80489169(key[2]) >> 4;
         if (chunks != null
            && chunks.length == span * span * 16
            && grid.getClass() == C_61390454.class
            && at(start, cx, cy, cz)
            && (entry != null || entryOf(before))) {
            look(planes, key, System.nanoTime());
            if (!CONE.open()) {
               return null;
            } else {
               leaves = leaves(key, true);
               room(span, cx, cz, distance);
               int count = visit(chunks, start, span, distance, cx, cy, cz);
               List<Object> out = new ArrayList<>(count);

               for (int i = 0; i < count; i++) {
                  Object e = entry(found[i]);
                  if (e == null) {
                     failed = true;
                     return null;
                  }

                  out.add(e);
               }

               Arrays.fill(found, 0, count, null);
               list = out;
               walks++;
               return out;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static int visit(C_68333747[] chunks, C_68333747 start, int span, int r, int cx, int cy, int cz) {
      int now = ++round;
      int[] seen = WideWalk.seen;
      int[] queue = WideWalk.queue;
      int[] columns = WideWalk.columns;
      int[] rows = WideWalk.rows;
      byte[] in = WideWalk.in;
      C_68333747[] found = WideWalk.found;
      double[] side = CONE.side;
      double x0 = (cx - r << 4) + 8 - CONE.ox;
      double y0 = 8.0 - CONE.oy;
      double z0 = (cz - r << 4) + 8 - CONE.oz;
      double[] reach = new double[4];

      for (int i = 0; i < 4; i++) {
         reach[i] = side[4 * i + 3] + 8.01 * (Math.abs(side[4 * i]) + Math.abs(side[4 * i + 1]) + Math.abs(side[4 * i + 2]));
      }

      seen[r * span + r << 4 | cy] = now;
      queue[0] = r | r << 8 | cy << 16;
      found[0] = start;
      int tail = 1;
      if (!leaves) {
         return tail;
      } else {
         for (int head = 0; head < tail; head++) {
            int p = queue[head];
            int ix = p & 0xFF;
            int iz = p >>> 8 & 0xFF;
            int iy = p >>> 16;
            int out = 63;
            if (head != 0) {
               long sees = ((WideSection)found[head]).aetheris$sees();
               int from = in[iz * span + ix << 4 | iy];

               int through;
               for (through = 0; from != 0; from &= from - 1) {
                  through |= (int)(sees >>> 6 * Integer.numberOfTrailingZeros(from));
               }

               out = through & ((iy > cy ? 2 : (iy < cy ? 1 : 3)) | (iz > r ? 8 : (iz < r ? 4 : 12)) | (ix > r ? 32 : (ix < r ? 16 : 48)));
            }

            while (out != 0) {
               int f = Integer.numberOfTrailingZeros(out);
               out &= out - 1;
               int jx = ix + DX[f];
               int jy = iy + DY[f];
               int jz = iz + DZ[f];
               if ((jx | jy | jz) >= 0 && jx < span && jz < span && jy <= 15) {
                  int at = jz * span + jx << 4 | jy;
                  byte face = (byte)(1 << (f ^ 1));
                  if (seen[at] == now) {
                     in[at] |= face;
                  } else {
                     seen[at] = now;
                     in[at] = face;
                     double x = x0 + (jx << 4);
                     double y = y0 + (jy << 4);
                     double z = z0 + (jz << 4);
                     if (!(side[0] * x + side[1] * y + side[2] * z + reach[0] <= 0.0)
                        && !(side[4] * x + side[5] * y + side[6] * z + reach[1] <= 0.0)
                        && !(side[8] * x + side[9] * y + side[10] * z + reach[2] <= 0.0)
                        && !(side[12] * x + side[13] * y + side[14] * z + reach[3] <= 0.0)) {
                        C_68333747 next = chunks[(rows[jz] + jy) * span + columns[jx]];
                        if (next != null && at(next, cx + jx - r, jy, cz + jz - r)) {
                           if (tail == queue.length) {
                              queue = WideWalk.queue = Arrays.copyOf(queue, 2 * tail);
                              found = WideWalk.found = Arrays.copyOf(found, 2 * tail);
                           }

                           queue[tail] = jx | jz << 8 | jy << 16;
                           found[tail++] = next;
                        }
                     }
                  }
               }
            }
         }

         return tail;
      }
   }

   private static void room(int span, int cx, int cz, int distance) {
      int places = span * span * 16;
      if (seen.length != places) {
         seen = new int[places];
         in = new byte[places];
         columns = new int[span];
         rows = new int[span];
         round = 0;
      } else if (round == Integer.MAX_VALUE) {
         Arrays.fill(seen, 0);
         round = 0;
      }

      for (int i = 0; i < span; i++) {
         columns[i] = Math.floorMod(cx - distance + i, span);
         rows[i] = Math.floorMod(cz - distance + i, span) * 16;
      }
   }

   private static boolean at(C_68333747 c, int x, int y, int z) {
      C_32594356 p = c.m_08421318();
      return p.m_32364273() == x << 4 && p.m_62825721() == y << 4 && p.m_23514936() == z << 4;
   }

   public static long sees(C_78125257 c) {
      long all = 0L;
      if (c != null) {
         for (int a = 0; a < 6; a++) {
            for (int b = 0; b < 6; b++) {
               if (c.m_81942393(FACES[a], FACES[b])) {
                  all |= 1L << 6 * a + b;
               }
            }
         }
      }

      return all;
   }

   private static boolean entryOf(List<?> before) {
      if (before != null && !before.isEmpty()) {
         try {
            for (Constructor<?> c : before.get(0).getClass().getDeclaredConstructors()) {
               Class<?>[] p = c.getParameterTypes();
               if (p.length == 4 && p[1] == C_68333747.class && p[2] == C_28786548.class && p[3] == int.class) {
                  c.setAccessible(true);
                  entry = MethodHandles.lookup()
                     .unreflectConstructor(c)
                     .asType(MethodType.methodType(Object.class, Object.class, C_68333747.class, C_28786548.class, int.class));
                  return true;
               }
            }

            AetherisClient.LOGGER.warn("[widewalk] off: the entries of the visible list are not made as expected");
         } catch (RuntimeException | ReflectiveOperationException var6) {
            AetherisClient.LOGGER.warn("[widewalk] off: no entries for the visible list", var6);
         }

         failed = true;
         return false;
      } else {
         return false;
      }
   }

   private static Object entry(C_68333747 c) {
      WideSection s = (WideSection)c;
      Object e = s.aetheris$entry();
      if (e == null) {
         try {
            e = (Object)entry.invokeExact((Object)Minecraft.m_20213497().f_48619021, (C_68333747)c, (C_28786548)((C_28786548)null), (int)0);
         } catch (Throwable var4) {
            AetherisClient.LOGGER.warn("[widewalk] off: no entry for the visible list", var4);
            return null;
         }

         s.aetheris$entry(e);
      }

      return e;
   }

   public static boolean inView(double x, double y, double z) {
      return !(camera instanceof C_60973827 f && !f.m_31309795(x, y, z, x + 16.0, y + 16.0, z + 16.0));
   }

   static boolean inView(C_68333747 c) {
      C_93187338 v = camera;
      return v == null || v.m_81792172(c.f_92982318);
   }

   public static boolean checks(Object infos) {
      return CHECK > 0 && holds(infos) && !TerrainWalk.buildsChanged() && ++frames % CHECK == 0;
   }

   public static void compare(List<?> game, List<?> wide) {
      if (ON) {
         C_64041439 world = Minecraft.m_20213497().f_26407825;
         Set<C_68333747> ours = Collections.newSetFromMap(new IdentityHashMap<>());
         Set<C_68333747> theirs = Collections.newSetFromMap(new IdentityHashMap<>());
         wide.forEach(e -> ours.add(((RenderInfoWalkAccessor)e).aetheris$walkChunk()));
         game.forEach(e -> theirs.add(((RenderInfoWalkAccessor)e).aetheris$walkChunk()));
         List<String> first = new ArrayList<>();
         int m = 0;
         int x = 0;
         int me = 0;
         int xe = 0;

         for (C_68333747 c : theirs) {
            if (!ours.contains(c)) {
               C_32594356 p = c.m_08421318();
               boolean seen = CONE.touches(p.m_32364273(), p.m_62825721(), p.m_23514936(), 16.0);
               boolean blocks = !c.m_06437328().m_46166969();
               int there = entities(world, c);
               m++;
               me += there;
               missingSeen += seen ? 1L : 0L;
               missingBlocks += seen && blocks ? 1L : 0L;
               if (seen && first.size() < 4) {
                  first.add(p.m_32364273() + " " + p.m_62825721() + " " + p.m_23514936() + (blocks ? " with blocks" : " empty") + ", " + there + " entities");
               }
            }
         }

         for (C_68333747 cx : ours) {
            if (!theirs.contains(cx) && inView(cx)) {
               x++;
               xe += entities(world, cx);
            }
         }

         checks++;
         missing += m;
         extra += x;
         missingEntities += me;
         extraEntities += xe;
         if (!first.isEmpty() && warned++ < 20) {
            AetherisClient.LOGGER
               .warn("[widewalk] check: {} of {} sections are missing in {}, in view {}, eye {}", m, theirs.size(), ours.size(), first, CONE.eye());
         }

         if (checks == 1L || checks == 100L || checks % 1000L == 0L) {
            AetherisClient.LOGGER
               .info(
                  "[widewalk] check: {} walks compared, {} sections missing ({} entities), {} of them touch the view, {} with blocks; {} more in view ({} entities); {} walks made, last {} of the game, {} here",
                  checks,
                  missing,
                  missingEntities,
                  missingSeen,
                  missingBlocks,
                  extra,
                  extraEntities,
                  walks,
                  theirs.size(),
                  ours.size()
               );
         }
      }
   }

   private static int entities(C_64041439 world, C_68333747 c) {
      C_32594356 p = c.m_08421318();
      int n = 0;
      if (world != null && p.m_62825721() >= 0 && p.m_62825721() < 256) {
         for (C_42232651 ignored : world.m_41814513(p).m_47288479()[p.m_62825721() >> 4]) {
            n++;
         }
      }

      return n;
   }

   static {
      WorldEnd.onLeave(WideWalk::worldLeft);
   }
}
