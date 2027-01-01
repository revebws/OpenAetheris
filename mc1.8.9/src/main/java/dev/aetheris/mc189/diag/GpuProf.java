package dev.aetheris.mc189.diag;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.BatchAb;
import dev.aetheris.mc189.arc.EntitySort;
import dev.aetheris.mc189.arc.TuneAb;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.PerfConfig;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_52359403;

public final class GpuProf {
   public static final boolean ON = PerfConfig.bool("aetheris.diag.gpu", false);
   private static final int DEPTH = PerfConfig.integer("aetheris.diag.gpu.depth", 5);
   private static final int MAX_MARKS = PerfConfig.integer("aetheris.diag.gpu.max", 256);
   private static final int EVERY = Math.max(2, PerfConfig.integer("aetheris.diag.gpu.every", 16));
   private static final boolean FLUSH = PerfConfig.bool("aetheris.diag.gpu.flush", false);
   private static final boolean DRAIN = PerfConfig.bool("aetheris.diag.gpu.drain", false);
   private static int labelDrain;
   private static final boolean ENTITY_DRAWS = PerfConfig.bool("aetheris.diag.gpu.entityDraws", false);
   private static final boolean STATS = PerfConfig.bool("aetheris.diag.gpu.stats", false);
   private static final boolean SIDES = TuneAb.AB && !TuneAb.LEVELED || BatchAb.AB || EntitySort.AB;
   private static final byte[] sideOf = new byte[16384];
   private static final Map<Integer, Integer> sidedLabel = new HashMap<>();
   private static final int[] labelSide = new int[2048];
   private static final long[] framesBySide = new long[2];
   private static final long[] unsampledBySide = new long[2];
   private static int curSide = -1;
   private static long frameCounter;
   private static boolean sampled;
   private static final int MAX_NODES = 1024;
   private static final int MAX_DEPTH = 64;
   private static final int MAX_LABELS = 2048;
   private static final int BINS = 1800;
   private static final double LOG_STEP = Math.log(1.01);
   private static final String[] LAYERS = new String[]{"solid", "cutout_mipped", "cutout", "translucent", "tile", "tile_text"};
   private static final String[] nodeName = new String[1024];
   private static final int[] nodeParent = new int[1024];
   private static final int[] nodeDepth = new int[1024];
   private static final int[] firstChild = new int[1024];
   private static final int[] nextSibling = new int[1024];
   private static int firstTop = -1;
   private static int nodeCount;
   private static final int[] stack = new int[64];
   private static int depth;
   private static int rootsDone;
   private static int lastMark = -1;
   private static Thread gameThread;
   private static Object gameProfiler;
   private static ArcRenderer arc;
   private static boolean enabled;
   private static boolean failed;
   private static final int PRESENT_RING = 16384;
   private static final byte[] presented = new byte[16384];
   private static final String[] label = new String[2048];
   private static final Map<Integer, Integer> nativeLabel = new HashMap<>();
   private static int labelCount;
   private static int labelBetweenPresent;
   private static int labelBetweenFlush;
   private static int labelBetweenUnknown;
   private static int labelTotal;
   private static boolean recording;
   private static final long[] sumNs = new long[2048];
   private static final long[] framesWith = new long[2048];
   private static final int[][] hist = new int[2048][];
   private static final long[] frameNs = new long[2048];
   private static final int[] touched = new int[2048];
   private static int touchedCount;
   private static long frames;
   private static long unsampledFrames;
   private static long discontinuities;
   private static long prevFrame = -1L;
   private static long prevEnd;
   private static boolean prevHadMarks;
   private static int labelUnsampled;
   private static int labelOutside;
   private static boolean d3d11;
   private static final int[] buf = new int[65536];
   private static final long[] counters = new long[28];
   private static final long[] countersAtReset = new long[28];
   private static final int AUTO_START;
   private static final int AUTO_SECS;
   private static int autoState;
   private static long autoJvmStartNanos;

   private static int abSide() {
      if (TuneAb.AB) {
         return TuneAb.side();
      } else {
         return BatchAb.AB ? BatchAb.side() : EntitySort.side();
      }
   }

   private GpuProf() {
   }

   public static void beforeFrame(ArcRenderer r, Object clientProfiler) {
      if (!enabled && !failed) {
         gameThread = Thread.currentThread();
         gameProfiler = clientProfiler;
         if (!r.gpuMarksEnable(MAX_MARKS)) {
            failed = true;
            AetherisClient.LOGGER.warn("[diag] GPU marks unavailable (needs ARC on the GL 4.4 query-buffer path or D3D11)");
         } else {
            arc = r;
            d3d11 = r.backendId().startsWith("d3d1");
            if (DRAIN && !r.tune(30, 1L)) {
               AetherisClient.LOGGER.warn("[diag] GPU mark drain unavailable (D3D11 only)");
            }

            if (ENTITY_DRAWS && !r.tune(31, 1L)) {
               AetherisClient.LOGGER.warn("[diag] entity draw marks unavailable (D3D11 only)");
            }

            if (STATS && !r.tune(32, 1L)) {
               AetherisClient.LOGGER.warn("[diag] mark statistics unavailable (D3D11 only)");
            }

            enabled = true;
            AetherisClient.LOGGER.info("[diag] GPU-time breakdown on: section depth {}, {} marks per frame", DEPTH, MAX_MARKS);
         }
      }
   }

   public static void frameStart() {
      if (enabled) {
         poll();
         if (AUTO_START >= 0 && autoState < 2) {
            auto();
         }

         depth = 0;
         rootsDone = 0;
         lastMark = -1;
         if (SIDES) {
            long fi = arc != null ? arc.framesEnded() : -1L;
            if (fi >= 0L) {
               sideOf[(int)(fi & sideOf.length - 1)] = (byte)(abSide() + 1);
            }
         }

         sampled = ++frameCounter % EVERY == 0L;
         if (sampled) {
            mark(0);
         }
      }
   }

   private static void auto() {
      long now = System.nanoTime();
      if (autoJvmStartNanos == 0L) {
         autoJvmStartNanos = now - ManagementFactory.getRuntimeMXBean().getUptime() * 1000000L;
      }

      long up = now - autoJvmStartNanos;
      if (autoState == 0 && up >= AUTO_START * 1000000000L) {
         reset();
         autoState = 1;
         AetherisClient.LOGGER.info("[diag] GPU-time breakdown: recording {} s from uptime {} s", AUTO_SECS, AUTO_START);
      } else if (autoState == 1 && up >= ((long)AUTO_START + AUTO_SECS) * 1000000000L) {
         autoState = 2;
         String base = System.getProperty("aetheris.diag.out");
         if (base == null || base.trim().isEmpty()) {
            base = System.getProperty("aetheris.fpslog", "aetheris-diag");
         }

         write(new File(base.trim() + ".gpuprof.csv"));
      }
   }

   public static void afterDisplayUpdate(long arcFramesEnded, boolean swapped) {
      if (arcFramesEnded > 0L) {
         presented[(int)(arcFramesEnded - 1L & 16383L)] = (byte)(swapped ? 1 : 2);
      }
   }

   public static void vanillaStart(Object profiler, String name) {
      if (sampled && profiler == gameProfiler && Thread.currentThread() == gameThread) {
         int p = depth == 0 ? -1 : stack[depth - 1];
         int n = p >= 0 && nodeDepth[p] >= DEPTH ? p : child(p, name);
         if (depth < 64) {
            stack[depth] = n;
         }

         depth++;
         mark(n);
      }
   }

   public static void vanillaEnd(Object profiler) {
      if (sampled && profiler == gameProfiler && Thread.currentThread() == gameThread && depth != 0) {
         depth--;
         if (depth == 0) {
            int n = depth < 64 ? stack[0] : -1;
            if (n >= 0 && "root".equals(nodeName[n])) {
               rootsDone++;
            }

            mark(Math.min(rootsDone, 3));
         } else {
            mark(stack[Math.min(depth, 64) - 1]);
         }
      }
   }

   private static void mark(int id) {
      if (id >= 0 && id != lastMark) {
         lastMark = id;
         if (FLUSH) {
            CompatRecorder.barrier();
         }

         arc.gpuMark(id);
      }
   }

   private static int child(int p, String name) {
      int c = p < 0 ? firstTop : firstChild[p];

      for (int i = c; i >= 0; i = nextSibling[i]) {
         if (nodeName[i] == name) {
            return i;
         }
      }

      for (int ix = c; ix >= 0; ix = nextSibling[ix]) {
         if (nodeName[ix].equals(name)) {
            return ix;
         }
      }

      int n = node(name, p);
      if (n < 0) {
         return p;
      } else {
         if (p < 0) {
            nextSibling[n] = firstTop;
            firstTop = n;
         } else {
            nextSibling[n] = firstChild[p];
            firstChild[p] = n;
         }

         return n;
      }
   }

   private static int node(String name, int p) {
      if (nodeCount >= 1024) {
         return -1;
      } else {
         int n = nodeCount++;
         nodeName[n] = name;
         nodeParent[n] = p;
         nodeDepth[n] = p < 0 ? 1 : nodeDepth[p] + 1;
         firstChild[n] = -1;
         nextSibling[n] = -1;
         label[n] = p < 0 ? name : label[p] + "/" + name;
         return n;
      }
   }

   private static int newLabel(String text) {
      int id = 1024 + labelCount;
      if (id >= 2048) {
         return -1;
      } else {
         labelCount++;
         label[id] = text;
         return id;
      }
   }

   private static int nativeLabel(int javaLabel, int id) {
      int key = javaLabel << 16 | id & 65535;
      Integer l = nativeLabel.get(key);
      if (l != null) {
         return l;
      } else {
         String base = javaLabel >= 0 && label[javaLabel] != null ? label[javaLabel] : "?";
         int sub = id - 61440;
         String name;
         if (sub >= 0 && sub < LAYERS.length) {
            name = "arc.layer." + LAYERS[sub];
         } else if (id == 61680) {
            name = "arc.terrain.begin";
         } else if (id == 61681) {
            name = "arc.entity";
         } else if (id == 61683) {
            name = "arc.clear";
         } else if (id == 61684) {
            name = "arc.lateSky";
         } else if (id == 61685) {
            name = "arc.lateClouds";
         } else if (id == 61687) {
            name = "arc.compat.clear";
         } else if (id == 61688) {
            name = "arc.compat.copy";
         } else if (id == 61690) {
            name = "arc.nearDepth";
         } else if (id == 61689) {
            name = "arc.cloudDepth";
         } else if (id >= 61952 && id < 61995) {
            name = "cat." + CompatCat.NAMES[id - 61952];
         } else if (id >= 62464 && id < 65535) {
            name = "arc.entity.tex " + textureName(id - 62464);
         } else if (id >= 61696 && id <= 61951) {
            name = "shaders.pass." + (id - 61696);
         } else if (id >= 62208 && id < 62336) {
            name = "arc.kept #" + (id - 62208);
         } else if (id >= 62336 && id < 62464) {
            name = "arc.fill #" + (id - 62336);
         } else {
            name = "arc.0x" + Integer.toHexString(id);
         }

         int n = newLabel(base + " > " + name);
         nativeLabel.put(key, n);
         return n;
      }
   }

   private static String textureName(int glName) {
      try {
         Object tm = Minecraft.m_20213497().m_65924382();

         for (Field f : tm.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
               f.setAccessible(true);

               for (Entry<?, ?> e : ((Map<?, ?>)f.get(tm)).entrySet()) {
                  if (e.getValue() instanceof C_52359403) {
                     Field id = C_52359403.class.getDeclaredFields()[0];

                     for (Field g : C_52359403.class.getDeclaredFields()) {
                        if (g.getType() == int.class) {
                           id = g;
                           break;
                        }
                     }

                     id.setAccessible(true);
                     if (id.getInt(e.getValue()) == glName) {
                        return e.getKey() + " gl" + glName;
                     }
                  }
               }
            }
         }
      } catch (Throwable var13) {
      }

      return "gl" + glName;
   }

   private static void poll() {
      int words;
      while ((words = arc.gpuMarksRead(buf, counters)) > 0) {
         int at = 0;

         while (at + 5 <= words) {
            int n = buf[at];
            if (at + 5 + 3 * n > words) {
               break;
            }

            long frame = buf[at + 1] & 4294967295L | (long)buf[at + 2] << 32;
            long end = buf[at + 3] & 4294967295L | (long)buf[at + 4] << 32;
            record(frame, end, at + 5, n);
            at += 5 + 3 * n;
         }

         if (words < buf.length / 2) {
            break;
         }
      }
   }

   private static void record(long frame, long end, int marks, int n) {
      boolean consecutive = prevFrame >= 0L && frame == prevFrame + 1L;
      long pe = prevEnd;
      boolean prevMarked = prevHadMarks;
      prevFrame = frame;
      prevEnd = end;
      prevHadMarks = n > 0;
      if (recording) {
         if (!consecutive) {
            discontinuities++;
         } else {
            touchedCount = 0;
            curSide = SIDES ? sideOf[(int)(frame & sideOf.length - 1)] - 1 : -1;
            if (n == 0) {
               if (!prevMarked) {
                  add(labelUnsampled, end - pe);
                  unsampledFrames++;
                  if (curSide >= 0) {
                     unsampledBySide[curSide]++;
                  }

                  flushFrame();
               }
            } else if (prevMarked) {
               discontinuities++;
            } else {
               long first = ts(marks);
               byte pr = presented[(int)(prevFrameIndex(frame) & 16383L)];
               add(pr == 1 ? labelBetweenPresent : (pr == 2 ? labelBetweenFlush : labelBetweenUnknown), first - pe);
               int javaLabel = -1;
               int current = d3d11 ? labelOutside : -1;
               boolean inPass = false;

               for (int i = 0; i < n; i++) {
                  int o = marks + 3 * i;
                  int id = buf[o];
                  if (id == 61686) {
                     add(labelDrain, (i + 1 < n ? ts(o + 3) : end) - ts(o));
                  } else {
                     if (id < 61440) {
                        javaLabel = id;
                        current = d3d11 && !inPass ? labelOutside : id;
                     } else if (id == 61695) {
                        inPass = false;
                        current = d3d11 ? labelOutside : javaLabel;
                     } else if (id == 61682) {
                        inPass = true;
                        current = javaLabel;
                     } else {
                        if (id == 61680 || id == 61681) {
                           inPass = true;
                        }

                        current = nativeLabel(javaLabel, id);
                     }

                     long t = ts(o);
                     long next = i + 1 < n ? ts(o + 3) : end;
                     if (current >= 0) {
                        add(current, next - t);
                     }
                  }
               }

               add(labelTotal, end - pe);
               frames++;
               if (curSide >= 0) {
                  framesBySide[curSide]++;
               }

               flushFrame();
            }
         }
      }
   }

   private static void flushFrame() {
      for (int k = 0; k < touchedCount; k++) {
         int l = touched[k];
         long v = frameNs[l];
         frameNs[l] = 0L;
         sumNs[l] = sumNs[l] + v;
         framesWith[l]++;
         int[] h = hist[l];
         if (h == null) {
            h = hist[l] = new int[1800];
         }

         h[bin(v)]++;
      }
   }

   private static long prevFrameIndex(long frame) {
      return frame - 1L;
   }

   private static long ts(int o) {
      return buf[o + 1] & 4294967295L | (long)buf[o + 2] << 32;
   }

   private static void add(int l, long ns) {
      if (l >= 0) {
         if (curSide >= 0) {
            l = sided(l, curSide);
            if (l < 0) {
               return;
            }
         }

         if (frameNs[l] == 0L) {
            boolean seen = false;

            for (int k = 0; k < touchedCount; k++) {
               if (touched[k] == l) {
                  seen = true;
                  break;
               }
            }

            if (!seen) {
               touched[touchedCount++] = l;
            }
         }

         frameNs[l] = frameNs[l] + Math.max(0L, ns);
      }
   }

   private static int sided(int l, int side) {
      int key = l * 2 + side;
      Integer s = sidedLabel.get(key);
      if (s != null) {
         return s;
      } else {
         int n = newLabel((side == 1 ? "[on] " : "[off] ") + label[l]);
         if (n >= 0) {
            labelSide[n] = side + 1;
         }

         sidedLabel.put(key, n);
         return n;
      }
   }

   private static int bin(long ns) {
      if (ns <= 10L) {
         return 0;
      } else {
         int b = 1 + (int)(Math.log(ns / 10.0) / LOG_STEP);
         return Math.min(b, 1799);
      }
   }

   private static double binNs(int b) {
      return b == 0 ? 5.0 : 10.0 * Math.exp((b - 0.5) * LOG_STEP);
   }

   private static double quantileUs(int[] h, long count, double q) {
      if (h != null && count != 0L) {
         long target = (long)Math.ceil(q * count);
         long c = 0L;

         for (int b = 0; b < 1800; b++) {
            c += h[b];
            if (c >= Math.max(1L, target)) {
               return binNs(b) / 1000.0;
            }
         }

         return binNs(1799) / 1000.0;
      } else {
         return 0.0;
      }
   }

   public static void reset() {
      if (enabled) {
         poll();
         recording = true;
         Arrays.fill(sumNs, 0L);
         Arrays.fill(framesWith, 0L);

         for (int[] h : hist) {
            if (h != null) {
               Arrays.fill(h, 0);
            }
         }

         frames = 0L;
         unsampledFrames = 0L;
         Arrays.fill(framesBySide, 0L);
         Arrays.fill(unsampledBySide, 0L);
         discontinuities = 0L;
         arc.gpuMarksRead(new int[0], countersAtReset);
      }
   }

   public static void write(File file) {
      if (!enabled) {
         if (ON) {
            AetherisClient.LOGGER.warn("[diag] GPU-time breakdown requested but not available: nothing written");
         }
      } else {
         poll();
         recording = false;
         arc.gpuMarksRead(new int[0], counters);
         List<Integer> order = new ArrayList<>();

         for (int l = 0; l < 2048; l++) {
            if (label[l] != null && framesWith[l] > 0L) {
               order.add(l);
            }
         }

         order.sort((a, b) -> Long.compare(sumNs[b], sumNs[a]));
         long f = Math.max(1L, frames);
         long fu = Math.max(1L, unsampledFrames);
         StringBuilder sb = new StringBuilder();
         sb.append("label,mean_us_all_frames,frames_with,share_frames,median_us,p10_us,p90_us\n");
         double sumSegments = 0.0;

         for (int lx : order) {
            long per = lx == labelUnsampled ? fu : f;
            int side = labelSide[lx] - 1;
            if (side >= 0) {
               boolean unsampled = label[lx].endsWith("<frame:unsampled>");
               per = Math.max(1L, unsampled ? unsampledBySide[side] : framesBySide[side]);
            }

            double mean = sumNs[lx] / 1000.0 / per;
            if (lx != labelTotal && lx != labelUnsampled) {
               sumSegments += mean;
            }

            sb.append('"')
               .append(label[lx])
               .append('"')
               .append(',')
               .append(fmt(mean))
               .append(',')
               .append(framesWith[lx])
               .append(',')
               .append(fmt((double)framesWith[lx] / per))
               .append(',')
               .append(fmt(quantileUs(hist[lx], framesWith[lx], 0.5)))
               .append(',')
               .append(fmt(quantileUs(hist[lx], framesWith[lx], 0.1)))
               .append(',')
               .append(fmt(quantileUs(hist[lx], framesWith[lx], 0.9)))
               .append('\n');
         }

         sb.append("# sampled_frames,").append(frames).append(",every,").append(EVERY).append(",depth,").append(DEPTH).append('\n');
         sb.append("# unsampled_reference_frames,").append(unsampledFrames).append('\n');
         if (SIDES) {
            sb.append("# sampled_frames_off_on,")
               .append(framesBySide[0])
               .append(',')
               .append(framesBySide[1])
               .append(",unsampled_off_on,")
               .append(unsampledBySide[0])
               .append(',')
               .append(unsampledBySide[1])
               .append('\n');
         }

         sb.append("# discontinuities,").append(discontinuities).append('\n');

         for (int i = 0; i < nodeCount; i++) {
            sb.append("# node,0x").append(Integer.toHexString(i)).append(',').append(label[i]).append('\n');
         }

         sb.append("# sum_of_segment_means_us,").append(fmt(sumSegments)).append('\n');
         String[] cn = new String[]{"frames_queued", "dropped_invalid", "dropped_full", "marks_over_budget"};

         for (int i = 0; i < 4; i++) {
            sb.append("# ").append(cn[i]).append(',').append(counters[i] - countersAtReset[i]).append('\n');
         }

         long all = Math.max(1L, counters[0] - countersAtReset[0]);

         for (int layer = 0; layer < LAYERS.length; layer++) {
            long draws = counters[22 + layer] - countersAtReset[22 + layer];
            if (draws > 0L) {
               long cmds = counters[4 + layer] - countersAtReset[4 + layer];
               long quads = counters[10 + layer] - countersAtReset[10 + layer];
               long calls = counters[16 + layer] - countersAtReset[16 + layer];
               sb.append("# layer ")
                  .append(LAYERS[layer])
                  .append(",draws_per_frame,")
                  .append(fmt((double)draws / all))
                  .append(",cmds_per_draw,")
                  .append(fmt((double)cmds / draws))
                  .append(",quads_per_draw,")
                  .append(fmt((double)quads / draws))
                  .append(",api_calls_per_draw,")
                  .append(fmt((double)calls / draws))
                  .append('\n');
            }
         }

         try {
            if (file.getParentFile() != null) {
               Files.createDirectories(file.getParentFile().toPath());
            }

            try (BufferedWriter w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
               w.write(sb.toString());
            }

            AetherisClient.LOGGER
               .info(
                  "[diag] GPU breakdown: {} sampled frames (mean {} us), {} unsampled reference frames (mean {} us), written to {}",
                  frames,
                  fmt(sumNs[labelTotal] / 1000.0 / f),
                  unsampledFrames,
                  fmt(sumNs[labelUnsampled] / 1000.0 / fu),
                  file
               );
            int shown = 0;

            for (int lx : order) {
               if (shown++ >= 25) {
                  break;
               }

               AetherisClient.LOGGER.info("[diag]   {} us  {}", fmt(sumNs[lx] / 1000.0 / (lx == labelUnsampled ? fu : f)), label[lx]);
            }
         } catch (IOException var23) {
            AetherisClient.LOGGER.error("[diag] cannot write the GPU breakdown", var23);
         }
      }
   }

   private static String fmt(double v) {
      return String.format(Locale.ROOT, "%.3f", v);
   }

   static {
      if (ON) {
         node("<gap0>", -1);
         node("<gap1>", -1);
         node("<gap2>", -1);
         node("<gap3+>", -1);
         labelBetweenPresent = newLabel("<between:present>");
         labelBetweenFlush = newLabel("<between:flush>");
         labelBetweenUnknown = newLabel("<between:?>");
         labelTotal = newLabel("<frame>");
         labelUnsampled = newLabel("<frame:unsampled>");
         labelOutside = newLabel("<outside passes>");
         labelDrain = newLabel("<drain idle>");
      }

      AUTO_START = PerfConfig.integer("aetheris.diag.gpu.start", -1);
      AUTO_SECS = PerfConfig.integer("aetheris.diag.gpu.secs", 30);
   }
}
