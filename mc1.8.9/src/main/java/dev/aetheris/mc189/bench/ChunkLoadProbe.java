package dev.aetheris.mc189.bench;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.aetheris.bench.FrameStats;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.ChunkProbeDispatcherAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderChunkAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderGlobalAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderInfoAccessor;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.PerfMixinPlugin;
import dev.aetheris.mc189.perf.mesh.BuildMeter;
import dev.aetheris.mc189.perf.present.PresentDefer;
import dev.aetheris.mc189.perf.walk.TerrainWalk;
import java.io.IOException;
import java.io.Writer;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_10443251.C_56152438;
import org.lwjgl.opengl.GL11;

public final class ChunkLoadProbe {
   private static final String OUT = System.getProperty("aetheris.chunkprobe");
   public static final boolean ON = OUT != null && !OUT.trim().isEmpty() && !"false".equalsIgnoreCase(OUT.trim());
   private static final long QUIET_NANOS = (long)(PerfConfig.number("aetheris.chunkprobe.quiet", 2.0) * 1.0E9);
   private static final long TIMEOUT_NANOS = (long)(PerfConfig.number("aetheris.chunkprobe.timeout", 240.0) * 1.0E9);
   private static final long WINDOW_NANOS = (long)(PerfConfig.number("aetheris.chunkprobe.window", 0.0) * 1.0E9);
   private static final int RADIUS = PerfConfig.integer("aetheris.chunkprobe.radius", -1);
   private static final boolean FLY = PerfConfig.bool("aetheris.chunkprobe.fly", false);
   private static final String MODE = System.getProperty("aetheris.chunkprobe.mode", "");
   private static final String TAG = System.getProperty("aetheris.chunkprobe.tag", "");
   private static final double TELEPORT_BLOCKS = 256.0;
   private static final int SAMPLE_TICKS = 2;
   private static final String[] CURVE_FIELDS = new String[]{
      "t_ms", "received", "visible", "built", "drawable", "stale", "to_update", "compile_q", "upload_q", "published", "frames", "presents", "loop_frames"
   };
   private static final AtomicLong PUBLISHED = new AtomicLong();
   private static final AtomicLong FIRST_PUBLISHED = new AtomicLong();
   private static final AtomicLong LAST_PUBLISH = new AtomicLong();
   private static final AtomicLong BUILDS = new AtomicLong();
   private static final AtomicLong BUILD_NANOS = new AtomicLong();
   private static final ThreadLocal<long[]> BUILD_T0 = ThreadLocal.withInitial(() -> new long[1]);
   private static long packetT0;
   private static long packetNanos;
   private static long packets;
   private static long setupT0;
   private static long setupNanos;
   private static long walkNanos;
   private static final int[] FPS_WINDOWS_S = new int[]{1, 2, 5, 10, 20, 40, 80};
   private static final boolean DEFER = Opt.enabled("presentdefer");
   private static final boolean WALK_OPT = Opt.enabled("terrainwalk");
   private static final int WALK_CHECK_RETRIES = 50;
   private static final int WALK_CHECK_WAITS = 200;
   private static final boolean FRAME_DUMP = PerfConfig.bool("aetheris.chunkprobe.frames", false);
   private static final long[] walkTimes = new long[FRAME_DUMP ? 262144 : 0];
   private static int walkCount;
   private static final long[] loopStart = new long[FRAME_DUMP ? 2097152 : 0];
   private static final int[] loopSetup = new int[loopStart.length];
   private static final int[] loopWalk = new int[loopStart.length];
   private static final int[] loopUpdate = new int[loopStart.length];
   private static int loopN;
   private static long frameSetup;
   private static long frameWalk;
   private static long frameUpdate;
   private static long walks;
   private static Object lastInfos;
   private static long updateT0;
   private static long updateNanos;
   private static long updateCalls;
   private static long updateBudgetNanos;
   private static long updateNoBudget;
   private static long loopFrames;
   private static boolean joinPending;
   private static long joinNanos;
   private static double lastX;
   private static double lastZ;
   private static int lastDimension;
   private static boolean havePos;
   private static int index;
   private static int written;
   private static ChunkLoadProbe.Event current;
   private static long[] frameEnds;
   private static String lastStatus = "";
   private static boolean paused;
   private static final boolean SHOT = PerfConfig.bool("aetheris.chunkprobe.shot", false);
   private static String shotPending;

   private ChunkLoadProbe() {
   }

   public static void packetHead() {
      if (Minecraft.m_20213497().m_33616981()) {
         packetT0 = System.nanoTime();
      }
   }

   public static void packetColumn(int x, int z, boolean loaded, boolean unloaded) {
      ChunkLoadProbe.Event e = current;
      if (e != null && loaded) {
         e.mark(x, z, System.nanoTime());
      }
   }

   public static void packetReturn() {
      if (packetT0 != 0L) {
         packetNanos = packetNanos + (System.nanoTime() - packetT0);
         packets++;
         packetT0 = 0L;
      }
   }

   public static void joinGame() {
      BuildMeter.init();
      joinPending = true;
      joinNanos = System.nanoTime();
      havePos = false;
   }

   public static void positionPacket() {
      Minecraft mc = Minecraft.m_20213497();
      C_57778754 p = mc.f_28396371;
      if (p != null && mc.f_26407825 != null) {
         long now = System.nanoTime();
         if (paused) {
            joinPending = false;
         } else if (joinPending) {
            joinPending = false;
            start(new ChunkLoadProbe.Event("join", joinNanos, now, p, mc.f_58088711.f_97289845));
         } else if (havePos && p.f_11819711 != lastDimension) {
            start(new ChunkLoadProbe.Event("dimension", now, now, p, mc.f_58088711.f_97289845));
         } else if (havePos) {
            double dx = p.f_78826675 - lastX;
            double dz = p.f_97691941 - lastZ;
            if (dx * dx + dz * dz > 65536.0) {
               start(new ChunkLoadProbe.Event("teleport", now, now, p, mc.f_58088711.f_97289845));
            }
         }

         lastX = p.f_78826675;
         lastZ = p.f_97691941;
         lastDimension = p.f_11819711;
         havePos = true;
      }
   }

   public static void sectionPublished(C_78125257 old, C_78125257 now) {
      if (now != old && now != C_78125257.f_72200739) {
         PUBLISHED.incrementAndGet();
         if (old == C_78125257.f_72200739) {
            FIRST_PUBLISHED.incrementAndGet();
         }

         long t = System.nanoTime();
         LAST_PUBLISH.accumulateAndGet(t, Math::max);
      }
   }

   public static void buildStart() {
      BUILD_T0.get()[0] = System.nanoTime();
      BuildMeter.start();
   }

   public static void buildEnd(C_78125257 compiled) {
      long[] t0 = BUILD_T0.get();
      if (t0[0] != 0L) {
         BUILD_NANOS.addAndGet(System.nanoTime() - t0[0]);
         BUILDS.incrementAndGet();
         t0[0] = 0L;
      }

      BuildMeter.end(compiled);
   }

   public static void setupStart() {
      setupT0 = System.nanoTime();
   }

   public static void setupEnd() {
      long d = System.nanoTime() - setupT0;
      setupNanos += d;
      frameSetup += d;
   }

   public static void walkEnd(Object renderInfos) {
      long now = System.nanoTime();
      walkNanos = walkNanos + (now - setupT0);
      if (renderInfos != lastInfos) {
         frameWalk = frameWalk + (now - setupT0);
         lastInfos = renderInfos;
         walks++;
         if (FRAME_DUMP && current != null && walkCount < walkTimes.length) {
            walkTimes[walkCount++] = now;
         }
      }
   }

   private static void dumpFrames(ChunkLoadProbe.Event e, long end) {
      StringBuilder sb = new StringBuilder(e.frames * 8 + walkCount * 8 + 64);
      sb.append("{\"kind\":\"").append(e.kind).append("\",\"index\":").append(e.idx).append(",\"frame_end_us\":[");

      for (int i = 0; i < e.frames && frameEnds[i] <= end; i++) {
         sb.append(i > 0 ? "," : "").append((frameEnds[i] - e.t0) / 1000L);
      }

      sb.append("],\"walk_end_us\":[");
      boolean first = true;

      for (int i = 0; i < walkCount; i++) {
         if (walkTimes[i] >= e.t0 && walkTimes[i] <= end) {
            sb.append(first ? "" : ",").append((walkTimes[i] - e.t0) / 1000L);
            first = false;
         }
      }

      sb.append("],\"loops\":[");
      first = true;

      for (int ix = 0; ix + 1 < loopN; ix++) {
         if (loopStart[ix] >= e.t0 && loopStart[ix] <= end) {
            sb.append(first ? "" : ",")
               .append('[')
               .append((loopStart[ix] - e.t0) / 1000L)
               .append(',')
               .append((loopStart[ix + 1] - loopStart[ix]) / 1000L)
               .append(',')
               .append(loopSetup[ix])
               .append(',')
               .append(loopWalk[ix])
               .append(',')
               .append(loopUpdate[ix])
               .append(']');
            first = false;
         }
      }

      sb.append("]}\n");
      walkCount = 0;
      loopN = 0;

      try {
         Path path = Paths.get(OUT.trim() + ".frames.jsonl");
         Files.write(path, sb.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (IOException var6) {
         AetherisClient.LOGGER.error("[chunkprobe] could not write frame dump", var6);
      }
   }

   public static void updateStart(long finishTimeNano) {
      long now = System.nanoTime();
      updateT0 = now;
      long budget = finishTimeNano - now;
      if (budget > 0L) {
         updateBudgetNanos += budget;
      } else {
         updateNoBudget++;
      }
   }

   public static void updateEnd() {
      long d = System.nanoTime() - updateT0;
      updateNanos += d;
      frameUpdate += d;
      updateCalls++;
   }

   public static void onFrame() {
      loopFrames++;
      if (FRAME_DUMP) {
         if (current != null && loopN < loopStart.length) {
            if (loopN > 0) {
               loopSetup[loopN - 1] = (int)(frameSetup / 1000L);
               loopWalk[loopN - 1] = (int)(frameWalk / 1000L);
               loopUpdate[loopN - 1] = (int)(frameUpdate / 1000L);
            }

            loopStart[loopN++] = System.nanoTime();
         }

         frameSetup = 0L;
         frameWalk = 0L;
         frameUpdate = 0L;
      }

      if (shotPending != null && MeshPairs.ON) {
         MeshPairs.start(Minecraft.m_20213497(), "pair-" + (TAG.isEmpty() ? "probe" : TAG) + "-" + shotPending);
         shotPending = null;
      }

      MeshPairs.onFrame(Minecraft.m_20213497());
      if (shotPending != null) {
         Minecraft mc = Minecraft.m_20213497();
         String name = "chunkload-"
            + (TAG.isEmpty() ? "probe" : TAG)
            + "-"
            + MODE
            + "-"
            + shotPending
            + "-"
            + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
            + ".png";
         C_51413985.m_82944719(mc.f_25803373, name, mc.f_31800787, mc.f_74192110, mc.m_17688331());
         AetherisClient.LOGGER.info("[chunkprobe] screenshot screenshots/{}", name);
         shotPending = null;
      }
   }

   private static C_68333747[] snapshot(List<?> infos) {
      C_68333747[] out = new C_68333747[infos.size()];

      for (int i = 0; i < out.length; i++) {
         out[i] = ((ChunkProbeRenderInfoAccessor)infos.get(i)).aetheris$probeRenderChunk();
      }

      return out;
   }

   private static void compareWalk(ChunkLoadProbe.Event e, C_68333747[] fresh) {
      C_68333747[] kept = e.walkCheck;
      Set<C_68333747> a = Collections.newSetFromMap(new IdentityHashMap<>());
      Collections.addAll(a, kept);
      int missing = 0;

      for (C_68333747 rc : fresh) {
         if (!a.remove(rc)) {
            missing++;
         }
      }

      int orderDiffs = 0;
      int n = Math.min(kept.length, fresh.length);

      for (int i = 0; i < n; i++) {
         if (kept[i] != fresh[i]) {
            orderDiffs++;
         }
      }

      e.checkKept = kept.length;
      e.checkFresh = fresh.length;
      e.checkMissing = missing;
      e.checkExtra = a.size();
      e.checkOrderDiffs = orderDiffs + Math.abs(kept.length - fresh.length);
   }

   public static void onRenderedFrame(long endNanos) {
      ChunkLoadProbe.Event e = current;
      if (e != null && endNanos >= e.t0) {
         if (frameEnds == null) {
            frameEnds = new long[2097152];
         }

         if (e.frames < frameEnds.length) {
            frameEnds[e.frames++] = endNanos;
         }
      }
   }

   public static void onTick(Minecraft mc) {
      C_57778754 p = mc.f_28396371;
      if (SHOT && !mc.f_58088711.f_06955029) {
         mc.f_58088711.f_06955029 = true;
      }

      if (p != null && FLY && p.f_77844715.f_77637162 && !p.f_77844715.f_86452611) {
         p.f_77844715.f_86452611 = true;
         p.m_11118191();
      }

      ChunkLoadProbe.Event e = current;
      if (e != null) {
         long now = System.nanoTime();
         if (mc.f_26407825 != null && p != null) {
            e.ticks++;
            if (e.ticks % 2 == 0) {
               ChunkProbeRenderGlobalAccessor rg = (ChunkProbeRenderGlobalAccessor)mc.f_48619021;
               scan(rg.aetheris$probeRenderInfos(), e);
               int toUpdate = rg.aetheris$probeChunksToUpdate().size();
               C_17334338 d = rg.aetheris$probeDispatcher();
               int compileQ = d == null ? 0 : ((ChunkProbeDispatcherAccessor)d).aetheris$probeCompileQueue().size();
               int uploadQ = 0;
               if (d != null) {
                  Queue<?> q = ((ChunkProbeDispatcherAccessor)d).aetheris$probeUploadQueue();
                  synchronized (q) {
                     uploadQ = q.size();
                  }
               }

               e.maxToUpdate = Math.max(e.maxToUpdate, toUpdate);
               e.maxCompileQ = Math.max(e.maxCompileQ, compileQ);
               e.maxUploadQ = Math.max(e.maxUploadQ, uploadQ);
               e.sample(now, toUpdate, compileQ, uploadQ);
               if (e.windowHold) {
                  if (now - e.t0 >= WINDOW_NANOS) {
                     if (SHOT) {
                        shotPending = e.kind + "-" + e.idx + "-rd" + e.rd;
                     }

                     finish(e, "loaded", now);
                  }
               } else {
                  if (e.drawable > 0 && e.tFirstDrawable < 0L) {
                     e.tFirstDrawable = now;
                  }

                  boolean quiet = e.received == e.total && toUpdate == 0 && compileQ == 0 && uploadQ == 0 && e.stale == 0 && !TerrainWalk.walkOwed();
                  if (e.quietSince >= 0L && (e.unbuilt > 0 || FIRST_PUBLISHED.get() != e.firstAtQuiet)) {
                     e.quietSince = -1L;
                     e.holdResets++;
                  }

                  if (e.quietSince < 0L) {
                     if (quiet) {
                        e.quietSince = now;
                        e.tLoaded = Math.max(e.tReceivedAll, LAST_PUBLISH.get());
                        e.firstAtQuiet = FIRST_PUBLISHED.get();
                        e.publishedAtQuiet = PUBLISHED.get();
                     }
                  } else if (now - e.quietSince >= QUIET_NANOS) {
                     if (e.walkCheck != null) {
                        if (loopFrames - e.checkLoop0 < 3L) {
                           return;
                        }

                        if (PUBLISHED.get() != e.checkPublished && e.checkRetries < 50) {
                           e.checkRetries++;
                           e.walkCheck = null;
                           return;
                        }

                        compareWalk(e, snapshot(rg.aetheris$probeRenderInfos()));
                        if (e.checkInputs != null) {
                           e.checkInputsDiffer = TerrainWalk.inputsDiffer(e.checkInputs, TerrainWalk.lastInputs());
                        }

                        if (now - e.t0 < WINDOW_NANOS) {
                           e.windowHold = true;
                           return;
                        }

                        if (SHOT) {
                           shotPending = e.kind + "-" + e.idx + "-rd" + e.rd;
                        }

                        finish(e, "loaded", now);
                        return;
                     }

                     if ((!quiet || WALK_OPT && TerrainWalk.changePending()) && e.checkWaits++ < 200) {
                        return;
                     }

                     e.walkCheck = snapshot(rg.aetheris$probeRenderInfos());
                     e.checkInputs = WALK_OPT ? TerrainWalk.lastInputs() : null;
                     e.checkPortal = mc.f_28396371 != null ? mc.f_28396371.f_12371388 : 0.0F;
                     e.checkLoop0 = loopFrames;
                     e.checkPublished = PUBLISHED.get();
                     mc.f_48619021.m_75387701();
                     return;
                  }

                  if (now - e.t0 > TIMEOUT_NANOS) {
                     finish(e, "timeout", now);
                  }
               }
            }
         } else {
            finish(e, "aborted", now);
         }
      }
   }

   private static void scan(List<?> infos, ChunkLoadProbe.Event e) {
      int visible = infos.size();
      int built = 0;
      int drawable = 0;
      int stale = 0;
      int unbuilt = 0;

      for (int i = 0; i < visible; i++) {
         C_68333747 rc = ((ChunkProbeRenderInfoAccessor)infos.get(i)).aetheris$probeRenderChunk();
         C_78125257 cc = rc.m_06437328();
         boolean dummy = cc == C_78125257.f_72200739;
         C_10443251 task = ((ChunkProbeRenderChunkAccessor)rc).aetheris$probeCompileTask();
         boolean busy = task != null && task.m_42040679() != C_56152438.f_56781779;
         if (dummy) {
            unbuilt++;
         }

         if (rc.m_34795040() || busy || dummy) {
            stale++;
         }

         if (!dummy) {
            built++;
            C_32594356 at = rc.m_08421318();
            if (!cc.m_46166969() && Math.abs((at.m_32364273() >> 4) - e.cx) <= e.r && Math.abs((at.m_23514936() >> 4) - e.cz) <= e.r) {
               drawable++;
            }
         }
      }

      e.visible = visible;
      e.built = built;
      e.drawable = drawable;
      e.stale = stale;
      e.unbuilt = unbuilt;
   }

   private static void start(ChunkLoadProbe.Event e) {
      long now = System.nanoTime();
      if (current != null) {
         finish(current, "interrupted", now);
      }

      C_34399650 w = Minecraft.m_20213497().f_26407825;

      for (int x = e.cx - e.r; x <= e.cx + e.r; x++) {
         for (int z = e.cz - e.r; z <= e.cz + e.r; z++) {
            if (!w.m_27928573(x, z).m_44951106()) {
               e.mark(x, z, now);
            }
         }
      }

      walkCount = 0;
      loopN = 0;
      current = e;
      AetherisClient.LOGGER
         .info("[chunkprobe] {} #{} at chunk {} {} (render distance {}, {} columns, {} already there)", e.kind, e.idx, e.cx, e.cz, e.rd, e.total, e.received);
   }

   private static void finish(ChunkLoadProbe.Event e, String status, long now) {
      current = null;
      if (e.received < e.total) {
         StringBuilder missing = new StringBuilder();
         C_34399650 w = Minecraft.m_20213497().f_26407825;
         int listed = 0;

         for (int i = 0; i < e.total && listed < 8; i++) {
            if (!e.grid[i]) {
               int x = e.cx - e.r + i / e.side;
               int z = e.cz - e.r + i % e.side;
               boolean has = w != null && !w.m_27928573(x, z).m_44951106();
               missing.append(listed++ == 0 ? "" : ", ").append(x).append(',').append(z).append(has ? " (in the world)" : " (not in the world)");
            }
         }

         AetherisClient.LOGGER.info("[chunkprobe] {} #{}: {} of {} columns not received: {}", e.kind, e.idx, e.total - e.received, e.total, missing);
      }

      long lastPublish = LAST_PUBLISH.get();
      long tLoaded = "loaded".equals(status) ? e.tLoaded : -1L;
      long end = tLoaded > 0L ? tLoaded : now;
      JsonObject o = new JsonObject();
      o.addProperty("probe", 1);
      o.addProperty("kind", e.kind);
      o.addProperty("index", e.idx);
      o.addProperty("status", status);
      o.addProperty("loaded", tLoaded > 0L);
      o.addProperty("mode", MODE);
      o.addProperty("tag", TAG);
      o.addProperty("render_distance", e.rd);
      o.addProperty("radius", e.r);
      o.addProperty("ts", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
      o.addProperty("unix_ms", System.currentTimeMillis());
      JsonArray pos = new JsonArray();
      pos.add(new JsonPrimitive(e.x));
      pos.add(new JsonPrimitive(e.y));
      pos.add(new JsonPrimitive(e.z));
      pos.add(new JsonPrimitive(e.yaw));
      pos.add(new JsonPrimitive(e.pitch));
      o.add("pos", pos);
      o.addProperty("center_chunk", e.cx + "," + e.cz);
      o.addProperty("columns_total", e.total);
      o.addProperty("columns_received", e.received);
      o.addProperty("t_position_s", sec(e.tPos - e.t0));
      o.addProperty("t_first_column_s", e.tFirstReceived > 0L ? sec(e.tFirstReceived - e.t0) : -1.0);
      o.addProperty("t_received_all_s", e.tReceivedAll > 0L ? sec(e.tReceivedAll - e.t0) : -1.0);
      o.addProperty("t_first_drawable_s", e.tFirstDrawable > 0L ? sec(e.tFirstDrawable - e.t0) : -1.0);
      o.addProperty("t_loaded_s", tLoaded > 0L ? sec(tLoaded - e.t0) : -1.0);
      o.addProperty("t_last_publish_s", lastPublish > e.t0 ? sec(lastPublish - e.t0) : -1.0);
      o.addProperty("t_quiet_s", e.quietSince > 0L ? sec(e.quietSince - e.t0) : -1.0);
      o.addProperty("hold_resets", e.holdResets);
      JsonObject wc = new JsonObject();
      wc.addProperty("kept", e.checkKept);
      wc.addProperty("fresh", e.checkFresh);
      wc.addProperty("missing", e.checkMissing);
      wc.addProperty("extra", e.checkExtra);
      wc.addProperty("order_diffs", e.checkOrderDiffs);
      wc.addProperty("retries", e.checkRetries);
      wc.addProperty("waits", e.checkWaits);
      wc.addProperty("inputs_differ", e.checkInputsDiffer);
      wc.addProperty("time_in_portal", e.checkPortal);
      wc.addProperty("identical", e.walkCheck != null && e.checkMissing == 0 && e.checkExtra == 0 && e.checkOrderDiffs == 0);
      o.add("walk_check", wc);
      double hold = e.quietSince > 0L ? (now - e.quietSince) / 1.0E9 : 0.0;
      o.addProperty("hold_rebuilds_per_s", hold > 0.0 ? (PUBLISHED.get() - e.publishedAtQuiet) / hold : 0.0);
      o.addProperty("visible_sections", e.visible);
      o.addProperty("built_sections", e.built);
      o.addProperty("drawable_sections", e.drawable);
      addFractionTimes(o, e);
      o.addProperty("sections_published", PUBLISHED.get() - e.published0);
      o.addProperty("sections_first_built", FIRST_PUBLISHED.get() - e.first0);
      o.addProperty("builds", BUILDS.get() - e.builds0);
      o.addProperty("build_worker_s", (BUILD_NANOS.get() - e.buildNanos0) / 1.0E9);
      o.add("mesh", BuildMeter.json(e.meter0));
      JsonObject main = new JsonObject();
      main.addProperty("chunk_packets", packets - e.packets0);
      main.addProperty("chunk_packet_s", (packetNanos - e.packetNanos0) / 1.0E9);
      main.addProperty("setup_terrain_s", (setupNanos - e.setup0) / 1.0E9);
      main.addProperty("setup_walk_s", (walkNanos - e.walk0) / 1.0E9);
      main.addProperty("walks", walks - e.walks0);
      main.addProperty("update_chunks_s", (updateNanos - e.update0) / 1.0E9);
      long calls = updateCalls - e.updateCalls0;
      main.addProperty("update_chunks_calls", calls);
      main.addProperty("update_budget_us_avg", calls > 0L ? (updateBudgetNanos - e.updateBudget0) / 1000.0 / calls : 0.0);
      main.addProperty("update_no_budget_calls", updateNoBudget - e.updateNoBudget0);
      main.addProperty("loop_frames", loopFrames - e.loop0);
      o.add("main_thread", main);
      o.add("fps_loading", fpsStats(e, end));
      JsonObject windows = new JsonObject();

      for (int w : FPS_WINDOWS_S) {
         long wEnd = e.t0 + w * 1000000000L;
         if (wEnd <= end) {
            windows.add(w + "s", fpsStats(e, wEnd));
         }
      }

      o.add("fps_windows", windows);
      if (WINDOW_NANOS > 0L && e.t0 + WINDOW_NANOS <= now) {
         o.addProperty("window_s", WINDOW_NANOS / 1.0E9);
         o.add("fps_fixed", fpsStats(e, e.t0 + WINDOW_NANOS));
      }

      if (FRAME_DUMP) {
         dumpFrames(e, end);
      }

      o.addProperty("peak_to_update", e.maxToUpdate);
      o.addProperty("peak_compile_q", e.maxCompileQ);
      o.addProperty("peak_upload_q", e.maxUploadQ);
      JsonArray fields = new JsonArray();

      for (String f : CURVE_FIELDS) {
         fields.add(new JsonPrimitive(f));
      }

      o.add("curve_fields", fields);
      JsonArray curve = new JsonArray();
      int n = CURVE_FIELDS.length;

      for (int s = 0; s < e.samples; s++) {
         JsonArray row = new JsonArray();

         for (int k = 0; k < n; k++) {
            row.add(new JsonPrimitive(e.curve[s * n + k]));
         }

         curve.add(row);
      }

      o.add("curve", curve);
      o.addProperty("perf_mixins", PerfMixinPlugin.perfEnabled());
      JsonArray opts = new JsonArray();

      for (String s : Opt.applied()) {
         opts.add(new JsonPrimitive(s));
      }

      o.add("opts", opts);
      o.addProperty("frames_counted_by", PresentDefer.countsGpuFrames() ? "gpu" : "game-loop");
      o.addProperty("gl_renderer", GL11.glGetString(7937));
      o.addProperty("java", System.getProperty("java.version"));
      o.addProperty("jvm_args", String.join(" ", ManagementFactory.getRuntimeMXBean().getInputArguments()));
      Minecraft mc = Minecraft.m_20213497();
      o.addProperty("resolution", mc.f_31800787 + "x" + mc.f_74192110);
      write(o);
      lastStatus = status;
      written++;
      AetherisClient.LOGGER
         .info(
            "[chunkprobe] {} #{} {}: received all {} s, loaded {} s, {} drawable sections, fps {} ",
            e.kind,
            e.idx,
            status,
            o.get("t_received_all_s"),
            o.get("t_loaded_s"),
            e.drawable,
            o.getAsJsonObject("fps_loading").get("avg_fps")
         );
   }

   private static void addFractionTimes(JsonObject o, ChunkLoadProbe.Event e) {
      int n = CURVE_FIELDS.length;
      long fin = e.drawable;
      double[] fr = new double[]{0.5, 0.9, 0.99};
      String[] names = new String[]{"t50_drawable_s", "t90_drawable_s", "t99_drawable_s"};

      for (int k = 0; k < fr.length; k++) {
         double t = -1.0;
         if (fin > 0L) {
            for (int s = 0; s < e.samples; s++) {
               if (e.curve[s * n + 4] >= fr[k] * fin) {
                  t = e.curve[s * n] / 1000.0;
                  break;
               }
            }
         }

         o.addProperty(names[k], t);
      }
   }

   private static JsonObject fpsStats(ChunkLoadProbe.Event e, long end) {
      JsonObject f = new JsonObject();
      int m = 0;

      while (m < e.frames && frameEnds[m] <= end) {
         m++;
      }

      long[] d = new long[m];
      long prev = e.t0;
      int over50 = 0;

      for (int i = 0; i < m; i++) {
         d[i] = frameEnds[i] - prev;
         prev = frameEnds[i];
         if (d[i] > 50000000L) {
            over50++;
         }
      }

      FrameStats.Summary s = FrameStats.summarize(d);
      double span = (end - e.t0) / 1.0E9;
      f.addProperty("frames", m);
      f.addProperty("seconds", span);
      f.addProperty("avg_fps", span > 0.0 ? m / span : 0.0);
      f.addProperty("low_1pct_fps", s.low1Fps);
      f.addProperty("low_0_1pct_fps", s.low01Fps);
      f.addProperty("p50_ms", s.p50Ms);
      f.addProperty("p99_ms", s.p99Ms);
      f.addProperty("max_ms", s.maxFrameMs);
      f.addProperty("frames_over_50ms", over50);
      int n = CURVE_FIELDS.length;
      long presents = -1L;
      long loops = -1L;
      long tEnd = (end - e.t0) / 1000000L;

      for (int ix = 0; ix < e.samples; ix++) {
         if (e.curve[ix * n] >= tEnd) {
            presents = e.curve[ix * n + 11];
            loops = e.curve[ix * n + 12];
            double t = e.curve[ix * n] / 1000.0;
            f.addProperty("presents_per_s", t > 0.0 ? presents / t : 0.0);
            f.addProperty("loop_frames_per_s", t > 0.0 ? loops / t : 0.0);
            break;
         }
      }

      f.addProperty("presents", presents);
      return f;
   }

   private static double sec(long nanos) {
      return Math.round(nanos / 1000000.0) / 1000.0;
   }

   private static void write(JsonObject o) {
      try {
         Path path = Paths.get(OUT.trim());
         Path parent = path.toAbsolutePath().getParent();
         if (parent != null) {
            Files.createDirectories(parent);
         }

         try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            w.write(new Gson().toJson((JsonElement)o));
            w.write(10);
         }
      } catch (IOException var8) {
         AetherisClient.LOGGER.error("[chunkprobe] could not write {}", OUT, var8);
      }
   }

   public static int written() {
      return written;
   }

   public static boolean busy() {
      return current != null || joinPending || shotPending != null || MeshPairs.active();
   }

   public static void startManual(String kind) {
      Minecraft mc = Minecraft.m_20213497();
      C_57778754 p = mc.f_28396371;
      if (p != null && mc.f_26407825 != null) {
         long now = System.nanoTime();
         start(new ChunkLoadProbe.Event(kind, now, now, p, mc.f_58088711.f_97289845));
      }
   }

   static boolean quietNow(Minecraft mc) {
      ChunkProbeRenderGlobalAccessor rg = (ChunkProbeRenderGlobalAccessor)mc.f_48619021;
      if (rg.aetheris$probeChunksToUpdate().isEmpty() && !TerrainWalk.walkOwed()) {
         C_17334338 d = rg.aetheris$probeDispatcher();
         if (d != null) {
            if (!((ChunkProbeDispatcherAccessor)d).aetheris$probeCompileQueue().isEmpty()) {
               return false;
            }

            Queue<?> q = ((ChunkProbeDispatcherAccessor)d).aetheris$probeUploadQueue();
            synchronized (q) {
               if (!q.isEmpty()) {
                  return false;
               }
            }
         }

         List<?> infos = rg.aetheris$probeRenderInfos();

         for (int i = 0; i < infos.size(); i++) {
            C_68333747 rc = ((ChunkProbeRenderInfoAccessor)infos.get(i)).aetheris$probeRenderChunk();
            C_10443251 task = ((ChunkProbeRenderChunkAccessor)rc).aetheris$probeCompileTask();
            if (rc.m_06437328() == C_78125257.f_72200739 || rc.m_34795040() || task != null && task.m_42040679() != C_56152438.f_56781779) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static String waiting(Minecraft mc) {
      ChunkProbeRenderGlobalAccessor rg = (ChunkProbeRenderGlobalAccessor)mc.f_48619021;
      int toUpdate = rg.aetheris$probeChunksToUpdate().size();
      int compile = 0;
      int upload = 0;
      int unbuilt = 0;
      int stale = 0;
      C_17334338 d = rg.aetheris$probeDispatcher();
      if (d != null) {
         compile = ((ChunkProbeDispatcherAccessor)d).aetheris$probeCompileQueue().size();
         Queue<?> q = ((ChunkProbeDispatcherAccessor)d).aetheris$probeUploadQueue();
         synchronized (q) {
            upload = q.size();
         }
      }

      List<?> infos = rg.aetheris$probeRenderInfos();

      for (int i = 0; i < infos.size(); i++) {
         C_68333747 rc = ((ChunkProbeRenderInfoAccessor)infos.get(i)).aetheris$probeRenderChunk();
         C_10443251 task = ((ChunkProbeRenderChunkAccessor)rc).aetheris$probeCompileTask();
         if (rc.m_06437328() == C_78125257.f_72200739) {
            unbuilt++;
         } else if (rc.m_34795040() || task != null && task.m_42040679() != C_56152438.f_56781779) {
            stale++;
         }
      }

      boolean walk = TerrainWalk.walkOwed();
      return toUpdate + compile + upload + unbuilt + stale == 0 && !walk
         ? "0 (of " + infos.size() + " listed sections)"
         : unbuilt
            + " unbuilt, "
            + stale
            + " to build again (of "
            + infos.size()
            + " listed sections), queues "
            + toUpdate
            + "/"
            + compile
            + "/"
            + upload
            + (walk ? ", list walk owed" : "");
   }

   public static String lastStatus() {
      return lastStatus;
   }

   public static void setPaused(boolean p) {
      paused = p;
   }

   private static final class Event {
      final String kind;
      final int idx;
      final long t0;
      final long tPos;
      final int cx;
      final int cz;
      final int r;
      final int rd;
      final double x;
      final double y;
      final double z;
      final float yaw;
      final float pitch;
      final int side;
      final boolean[] grid;
      final int total;
      int received;
      long tReceivedAll = -1L;
      long tFirstReceived = -1L;
      final long published0 = ChunkLoadProbe.PUBLISHED.get();
      final long first0 = ChunkLoadProbe.FIRST_PUBLISHED.get();
      final long builds0 = ChunkLoadProbe.BUILDS.get();
      final long buildNanos0 = ChunkLoadProbe.BUILD_NANOS.get();
      final long[] meter0 = BuildMeter.snapshot();
      final long packetNanos0 = ChunkLoadProbe.packetNanos;
      final long packets0 = ChunkLoadProbe.packets;
      final long setup0 = ChunkLoadProbe.setupNanos;
      final long walk0 = ChunkLoadProbe.walkNanos;
      final long walks0 = ChunkLoadProbe.walks;
      final long update0 = ChunkLoadProbe.updateNanos;
      final long updateCalls0 = ChunkLoadProbe.updateCalls;
      final long updateBudget0 = ChunkLoadProbe.updateBudgetNanos;
      final long updateNoBudget0 = ChunkLoadProbe.updateNoBudget;
      final long loop0 = ChunkLoadProbe.loopFrames;
      final long presents0 = PresentDefer.presents();
      int frames;
      int ticks;
      long quietSince = -1L;
      long tLoaded = -1L;
      boolean windowHold;
      long firstAtQuiet;
      long publishedAtQuiet;
      int holdResets;
      long tFirstDrawable = -1L;
      int visible;
      int built;
      int drawable;
      int stale;
      int unbuilt;
      int maxToUpdate;
      int maxCompileQ;
      int maxUploadQ;
      long[] curve = new long[ChunkLoadProbe.CURVE_FIELDS.length * 256];
      int samples;
      C_68333747[] walkCheck;
      long checkLoop0;
      long checkPublished;
      int checkRetries;
      int checkWaits;
      int checkKept;
      int checkFresh;
      int checkMissing;
      int checkExtra;
      int checkOrderDiffs;
      double[] checkInputs;
      String checkInputsDiffer = "";
      float checkPortal;

      Event(String kind, long t0, long tPos, C_57778754 p, int rd) {
         this.kind = kind;
         this.idx = ++ChunkLoadProbe.index;
         this.t0 = t0;
         this.tPos = tPos;
         this.x = p.f_78826675;
         this.y = p.f_31030949;
         this.z = p.f_97691941;
         this.yaw = p.f_80130373;
         this.pitch = p.f_03549461;
         this.cx = (int)p.f_78826675 >> 4;
         this.cz = (int)p.f_97691941 >> 4;
         this.rd = rd;
         this.r = ChunkLoadProbe.RADIUS > 0 ? ChunkLoadProbe.RADIUS : Math.min(rd, 32);
         this.side = 2 * this.r + 1;
         this.total = this.side * this.side;
         this.grid = new boolean[this.total];
      }

      void mark(int x, int z, long now) {
         int dx = x - this.cx + this.r;
         int dz = z - this.cz + this.r;
         if (dx >= 0 && dz >= 0 && dx < this.side && dz < this.side) {
            int i = dx * this.side + dz;
            if (!this.grid[i]) {
               this.grid[i] = true;
               this.received++;
               if (this.tFirstReceived < 0L) {
                  this.tFirstReceived = now;
               }

               if (this.received == this.total) {
                  this.tReceivedAll = now;
               }
            }
         }
      }

      void sample(long now, int toUpdate, int compileQ, int uploadQ) {
         int n = ChunkLoadProbe.CURVE_FIELDS.length;
         if ((this.samples + 1) * n > this.curve.length) {
            this.curve = Arrays.copyOf(this.curve, this.curve.length * 2);
         }

         int o = this.samples * n;
         this.curve[o] = (now - this.t0) / 1000000L;
         this.curve[o + 1] = this.received;
         this.curve[o + 2] = this.visible;
         this.curve[o + 3] = this.built;
         this.curve[o + 4] = this.drawable;
         this.curve[o + 5] = this.stale;
         this.curve[o + 6] = toUpdate;
         this.curve[o + 7] = compileQ;
         this.curve[o + 8] = uploadQ;
         this.curve[o + 9] = ChunkLoadProbe.PUBLISHED.get() - this.published0;
         this.curve[o + 10] = this.frames;
         this.curve[o + 11] = ChunkLoadProbe.DEFER && PresentDefer.intervalNanos() >= 0L
            ? PresentDefer.presents() - this.presents0
            : ChunkLoadProbe.loopFrames - this.loop0;
         this.curve[o + 12] = ChunkLoadProbe.loopFrames - this.loop0;
         this.samples++;
      }
   }
}
