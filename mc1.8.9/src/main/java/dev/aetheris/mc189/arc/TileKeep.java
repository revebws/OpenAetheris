package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.features.DynamicLights;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.cull.TileCull;
import dev.aetheris.mc189.perf.light.LightGate;
import dev.aetheris.mc189.perf.light.LightMemo;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_78125257;

public final class TileKeep {
   private static final boolean REQUESTED = Opt.enabled("tilekeep") && Opt.enabled("lightmemo");
   private static final boolean ASKED = Boolean.getBoolean("aetheris.opt.tilekeep");
   static final boolean CHECK = REQUESTED && Boolean.getBoolean("aetheris.diag.tileKeepCheck");
   private static final boolean COUNT = CHECK || Boolean.getBoolean("aetheris.diag.tileKeepCount");
   private static final boolean SHIFT = Boolean.getBoolean("aetheris.diag.tileKeepShift");
   static final int OFF = 0;
   static final int RECORD = 1;
   static final int REPLAY = 2;
   static int mode;
   private static volatile boolean possible;
   private static boolean decided;
   private static boolean other;
   private static final AtomicInteger CHANGES = new AtomicInteger();
   private static final int TICKS = 20;
   private static int ticks;
   private static boolean valid;
   private static int changesSeen;
   private static int epochSeen;
   private static C_78125257[] sections = new C_78125257[64];
   private static int sectionCount;
   static int serial;
   private static double camX;
   private static double camY;
   private static double camZ;
   private static double slack;
   private static double viewX;
   private static double viewY;
   private static double viewZ;
   private static TileKeep.Segment[] segments = new TileKeep.Segment[4];
   private static int segmentCount;
   private static int next;
   private static TileBake.SectionBake[] headBake = new TileBake.SectionBake[256];
   private static int[] headIndex = new int[256];
   private static C_40735137[] heads = new C_40735137[256];
   private static int headCount;
   private static int headAt;
   private static C_40735137[] boundaries = new C_40735137[8];
   private static int[] boundaryHeads = new int[8];
   private static int boundaryCount;
   private static int boundaryAt;
   private static boolean broken;
   private static boolean comparing;
   private static long history;
   private static int pause;
   private static long statReplayed;
   private static long statRecorded;
   private static long statPlain;
   private static long statCompared;
   private static long statWrong;
   private static long statOther;
   private static int statChanged;
   private static int statLight;
   private static int statList;
   private static int statFar;
   private static long statBlend;
   private static double statWorst;
   private static long statAt;
   private static String why = "";

   private TileKeep() {
   }

   static void start(boolean ours) {
      possible = REQUESTED && ours && LightGate.OPEN && TileCull.limitSq(new C_44755940()) == Double.POSITIVE_INFINITY;
      other = true;
      decided = false;
      if (REQUESTED && !possible) {
         AetherisClient.LOGGER.info("[tilekeep] off: another mod changes how heads or light are drawn, or heads have a distance limit");
      }
   }

   static boolean pays(boolean d3d12, boolean integrated) {
      return d3d12 && !integrated;
   }

   private static void decide() {
      decided = true;
      if (possible) {
         possible = ASKED || pays("d3d12".equals(ArcFrame.rendererName()), CompatRecorder.deferAvailable());
         AetherisClient.LOGGER
            .info(
               "[tilekeep] {}",
               possible
                  ? "on: placed heads are recorded when something about them changes" + (CHECK ? " (check mode)" : "")
                  : "off: only with DirectX 12 on a graphics card of its own (-Daetheris.opt.tilekeep=true turns it on)"
            );
      }
   }

   static boolean wanted() {
      return possible;
   }

   static String state() {
      return !REQUESTED ? "off" : (ASKED ? "on" : "by renderer");
   }

   public static void changed() {
      CHANGES.incrementAndGet();
   }

   public static void tick() {
      if (++ticks >= 20) {
         ticks = 0;
         changed();
      }
   }

   static void pair(boolean with) {
      other = with;
      valid = false;
   }

   private static void forget() {
      valid = false;
      mode = 0;
      Arrays.fill(sections, 0, sectionCount, null);
      sectionCount = 0;

      for (TileKeep.Segment s : segments) {
         if (s != null) {
            Arrays.fill(s.groups, null);
            s.size = 0;
         }
      }

      segmentCount = 0;
      Arrays.fill(boundaries, null);
      boundaryCount = 0;
      Arrays.fill(heads, null);
      Arrays.fill(headBake, null);
      headCount = 0;
   }

   static int begin(C_78125257[] now, int count, double x, double y, double z) {
      mode = 0;
      comparing = false;
      if (!decided) {
         decide();
      }

      if (!possible || !other || count == 0 || !PacketMode.enabled() || !ArcEntityBridge.recordsTiles() || DynamicLights.lit()) {
         valid = false;
         return 0;
      } else if (pause > 0) {
         pause--;
         return 0;
      } else {
         if (usable(now, count, x, y, z)) {
            history <<= 1;
            if (!CHECK) {
               next = 0;
               boundaryAt = 0;
               mode = 2;
               return 2;
            }

            comparing = true;
         } else {
            history = history << 1 | 1L;
            if (Long.bitCount(history) > 40) {
               history = 0L;
               pause = 64;
               valid = false;
               return 0;
            }
         }

         if (!comparing) {
            valid = false;
            changesSeen = CHANGES.get();
            epochSeen = LightMemo.epoch;
            if (sections.length < count) {
               sections = new C_78125257[now.length];
            } else if (sectionCount > count) {
               Arrays.fill(sections, count, sectionCount, null);
            }

            System.arraycopy(now, 0, sections, 0, count);
            sectionCount = count;
            camX = x;
            camY = y;
            camZ = z;
            slack = Double.MAX_VALUE;
            serial++;
            segmentCount = 0;
         }

         next = 0;
         broken = false;
         headCount = 0;
         headAt = 0;
         boundaryCount = 0;
         boundaryAt = 0;
         mode = 1;
         return 1;
      }
   }

   private static boolean usable(C_78125257[] now, int count, double x, double y, double z) {
      if (valid && changesSeen == CHANGES.get()) {
         if (epochSeen != LightMemo.epoch) {
            statLight++;
            return false;
         } else if (sectionCount != count) {
            statList++;
            return false;
         } else {
            double dx = x - camX;
            double dy = y - camY;
            double dz = z - camZ;
            if (!(dx * dx + dy * dy + dz * dz <= slack * slack)) {
               statFar++;
               return false;
            } else {
               C_78125257[] then = sections;

               for (int i = 0; i < count; i++) {
                  if (then[i] != now[i]) {
                     statList++;
                     return false;
                  }
               }

               return true;
            }
         }
      } else {
         statChanged++;
         return false;
      }
   }

   static void head(TileBake.SectionBake b, int i, C_40735137 te) {
      if (headCount == heads.length) {
         heads = Arrays.copyOf(heads, headCount * 2);
         headBake = Arrays.copyOf(headBake, headCount * 2);
         headIndex = Arrays.copyOf(headIndex, headCount * 2);
      }

      heads[headCount] = te;
      headBake[headCount] = b;
      headIndex[headCount++] = i;
      if (comparing) {
         if (b.keptIn(i) != serial) {
            unknown("a head that is not in the recording");
         }
      } else {
         b.keep(i, serial);
         double away = Math.sqrt(te.m_88525252(camX, camY, camZ)) - Math.sqrt(te.m_63676680());
         slack = Math.min(slack, Math.abs(away) - 1.0E-6);
      }
   }

   static void boundary(C_40735137 te) {
      if (boundaryCount == boundaries.length) {
         boundaries = Arrays.copyOf(boundaries, boundaryCount * 2);
         boundaryHeads = Arrays.copyOf(boundaryHeads, boundaryCount * 2);
      }

      boundaries[boundaryCount] = te;
      boundaryHeads[boundaryCount++] = headCount;
   }

   static void unknown(String reason) {
      if (mode == 1) {
         broken = true;
         why = reason;
      }
   }

   public static boolean taken(C_40735137 te) {
      return mode == 1 && te instanceof C_44755940;
   }

   static boolean loop(int room) {
      if (mode != 2) {
         if (room < 0) {
            mode = 0;
         }

         return true;
      } else {
         int records = 0;

         for (int i = 0; i < segmentCount; i++) {
            records += segments[i].records;
         }

         return records <= room;
      }
   }

   static boolean crosses(C_40735137 te) {
      int i = headAt;

      while (i < headCount && heads[i] != te) {
         i++;
      }

      if (i == headCount) {
         unknown("a head outside the list");
         return false;
      } else {
         headAt = i;
         return boundaryAt < boundaryCount && boundaryHeads[boundaryAt] <= i;
      }
   }

   static void crossed() {
      while (boundaryAt < boundaryCount && boundaryHeads[boundaryAt] <= headAt) {
         boundaryAt++;
      }
   }

   static void refused(C_40735137 te) {
      if (headAt < headCount && heads[headAt] == te && !comparing) {
         headBake[headAt].keep(headIndex[headAt], -1);
      }
   }

   static void drawn(ArcEntity.DrawGroup[] used, int size) {
      if (comparing) {
         compare(used, size);
      } else {
         if (segmentCount == segments.length) {
            segments = Arrays.copyOf(segments, segmentCount * 2);
         }

         TileKeep.Segment s = segments[segmentCount];
         if (s == null) {
            segments[segmentCount] = s = new TileKeep.Segment();
         }

         segmentCount++;
         if (segmentCount == 1) {
            viewX = C_73390696.f_40384514;
            viewY = C_73390696.f_81275363;
            viewZ = C_73390696.f_29392917;
            if (SHIFT) {
               viewX += 0.375;
               viewY -= 0.625;
               viewZ += 0.8125;
            }
         }

         if (s.groups.length < size) {
            s.groups = Arrays.copyOf(s.groups, used.length);
         } else if (s.size > size) {
            Arrays.fill(s.groups, size, s.size, null);
         }

         s.size = size;
         s.boundary = boundaryAt;
         s.records = 0;

         for (int i = 0; i < size; i++) {
            InstanceGroups.Group g = (InstanceGroups.Group)used[i];
            if (((g.flags ^ used[0].flags) & 1) != 0) {
               unknown("heads with and without blending at one place");
            }

            TileKeep.Kept k = s.groups[i];
            if (k == null || k.model != g.model || k.texture != g.texture || k.flags != g.flags) {
               s.groups[i] = k = new TileKeep.Kept(g.model, g.texture, g.flags);
            }

            k.base = null;
            k.count = g.count;
            if (g.base != null) {
               int b = 0;

               while (b < size && used[b] != g.base) {
                  b++;
               }

               if (b >= i) {
                  unknown("a group without its base");
                  return;
               }

               k.base = s.groups[b];
            } else {
               int ints = g.count * 16;
               if (k.data.length < ints) {
                  k.data = new int[Math.max(ints, k.data.length * 2)];
               }

               for (int r = 0; r < g.count; r++) {
                  InstanceGroups.read(g, r, k.data, r * 16);
               }

               if (SHIFT) {
                  for (int r = 0; r < g.count; r++) {
                     int at = r * 16;
                     add(k.data, at + 3, -0.375F);
                     add(k.data, at + 7, 0.625F);
                     add(k.data, at + 11, -0.8125F);
                  }
               }

               s.records = s.records + g.count;
            }
         }
      }
   }

   private static void add(int[] d, int at, float v) {
      d[at] = Float.floatToRawIntBits(Float.intBitsToFloat(d[at]) + v);
   }

   static void before(C_40735137 te) {
      int i = boundaryAt;

      while (i < boundaryCount && boundaries[i] != te) {
         i++;
      }

      if (mode == 2) {
         while (next < segmentCount && segments[next].boundary <= i) {
            draw(segments[next++]);
         }
      }

      boundaryAt = Math.min(i + 1, boundaryCount);
   }

   static void end() {
      if (mode != 2) {
         if (mode == 1) {
            if (comparing && broken) {
               statOther++;
            } else if (comparing) {
               if (next != segmentCount) {
                  wrong("places in the loop: " + next + " instead of " + segmentCount);
               }
            } else {
               valid = !broken;
            }

            statRecorded++;
         } else {
            statPlain++;
         }
      } else {
         while (next < segmentCount) {
            draw(segments[next++]);
         }

         statReplayed++;
      }

      mode = 0;
      if (COUNT) {
         report();
      }
   }

   private static void draw(TileKeep.Segment s) {
      int blend = EntityCapture.MAIN.blend ? 1 : 0;
      if (s.size > 0 && (s.groups[0].flags & 1) != blend) {
         blend(s);
      }

      ArcEntityBridge.drawKept(s.groups, s.size, viewX - C_73390696.f_40384514, viewY - C_73390696.f_81275363, viewZ - C_73390696.f_29392917);
   }

   private static void blend(TileKeep.Segment s) {
      TileKeep.Kept[] now = new TileKeep.Kept[s.groups.length];

      for (int i = 0; i < s.size; i++) {
         TileKeep.Kept k = s.groups[i];
         TileKeep.Kept n = now[i] = new TileKeep.Kept(k.model, k.texture, k.flags ^ 1);
         n.data = k.data;
         n.count = k.count;

         for (int b = 0; k.base != null && b < i; b++) {
            if (s.groups[b] == k.base) {
               n.base = now[b];
            }
         }
      }

      s.groups = now;
      statBlend++;
   }

   private static void compare(ArcEntity.DrawGroup[] used, int size) {
      if (!broken) {
         if (next >= segmentCount) {
            next++;
            wrong("a place in the loop too many");
         } else {
            TileKeep.Segment s = segments[next++];
            if (s.boundary != boundaryAt) {
               wrong("drawn before boundary " + boundaryAt + " instead of " + s.boundary);
            } else {
               if (s.size > 0 && (s.groups[0].flags & 1) != (EntityCapture.MAIN.blend ? 1 : 0)) {
                  blend(s);
               }

               if (s.size != size) {
                  wrong("groups: " + s.size + " kept, " + size + " now; " + list(s.groups, s.size) + " / " + list(used, size));
               } else {
                  float dx = (float)(viewX - C_73390696.f_40384514);
                  float dy = (float)(viewY - C_73390696.f_81275363);
                  float dz = (float)(viewZ - C_73390696.f_29392917);
                  int[] now = new int[16];

                  for (int i = 0; i < size; i++) {
                     InstanceGroups.Group g = (InstanceGroups.Group)used[i];
                     TileKeep.Kept k = s.groups[i];
                     if (k.model == g.model && k.texture == g.texture && k.flags == g.flags && k.count == g.count && k.base == null == (g.base == null)) {
                        if (g.base == null) {
                           for (int r = 0; r < g.count; r++) {
                              InstanceGroups.read(g, r, now, 0);
                              int at = r * 16;
                              statCompared++;

                              for (int w = 0; w < 16; w++) {
                                 if (w != 3 && w != 7 && w != 11) {
                                    if (k.data[at + w] != now[w]) {
                                       wrong(
                                          "word "
                                             + w
                                             + " of record "
                                             + r
                                             + " of group "
                                             + i
                                             + ": "
                                             + Integer.toHexString(k.data[at + w])
                                             + " kept, "
                                             + Integer.toHexString(now[w])
                                             + " now"
                                       );
                                       break;
                                    }
                                 } else {
                                    double off = Math.abs(
                                       Float.intBitsToFloat(k.data[at + w]) + (w == 3 ? dx : (w == 7 ? dy : dz)) - Float.intBitsToFloat(now[w])
                                    );
                                    statWorst = Math.max(statWorst, off);
                                    if (!(off < 5.0E-5)) {
                                       wrong("record " + r + " of group " + i + " is " + off + " blocks away");
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     } else {
                        wrong(
                           "group "
                              + i
                              + ": model "
                              + k.model
                              + "/"
                              + g.model
                              + ", texture "
                              + k.texture
                              + "/"
                              + g.texture
                              + ", flags "
                              + k.flags
                              + "/"
                              + g.flags
                              + ", records "
                              + k.count
                              + "/"
                              + g.count
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static String list(ArcEntity.DrawGroup[] groups, int size) {
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < size; i++) {
         b.append(i == 0 ? "" : ", ").append(groups[i].model).append(':').append(groups[i].texture).append('x').append(groups[i].count);
      }

      return b.toString();
   }

   private static void wrong(String what) {
      if (++statWrong <= 40L) {
         AetherisClient.LOGGER.warn("[tilekeep] check: {}", what);
      }
   }

   private static void report() {
      long now = System.nanoTime();
      if (statAt == 0L) {
         statAt = now;
      }

      if (now - statAt >= 5000000000L) {
         statAt = now;
         int records = 0;

         for (int i = 0; i < segmentCount; i++) {
            records += segments[i].records;
         }

         AetherisClient.LOGGER
            .info(
               "[tilekeep] frames: {} from the recording, {} recorded (something changed {}, light {}, sections {}, camera {}), {} without; {} records in {} parts, blending changed {} times, slack {}{}{}",
               statReplayed,
               statRecorded,
               statChanged,
               statLight,
               statList,
               statFar,
               statPlain,
               records,
               segmentCount,
               statBlend,
               String.format(Locale.ROOT, "%.3f", Math.min(slack, 999.0)),
               CHECK ? "; compared " + statCompared + ", different " + statWrong + ", farthest " + statWorst + "; frames left to the loop " + statOther : "",
               why.isEmpty() ? "" : "; " + why
            );
         statPlain = 0L;
         statRecorded = 0L;
         statReplayed = 0L;
         statFar = 0;
         statList = 0;
         statLight = 0;
         statChanged = 0;
         why = "";
      }
   }

   static {
      WorldEnd.onLeave(TileKeep::forget);
   }

   private static final class Kept extends ArcEntity.DrawGroup {
      Kept(int model, int texture, int flags) {
         super(model, texture, flags);
      }
   }

   private static final class Segment {
      TileKeep.Kept[] groups = new TileKeep.Kept[8];
      int size;
      int records;
      int boundary;
   }
}
