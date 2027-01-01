package dev.aetheris.mc189.perf.mesh;

import dev.aetheris.arc.api.ArcMesher;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.mixin.nativemesh.ChunkCacheNativeMeshAccessor;
import dev.aetheris.mc189.perf.mixin.nativemesh.CompiledChunkNativeMeshInvoker;
import dev.aetheris.mc189.shaders.Shaders;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_17262725;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_57103744;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_62577213;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66617355;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_72061165;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88095733;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_97899968;
import net.minecraft.unmapped.C_32594356.C_55814880;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NativeMesh {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final boolean ON = Opt.nativeMeshRequested();
   static final boolean VERIFY = ON && PerfConfig.bool("aetheris.nativemesh.verify", false);
   static final boolean LOOP = ON && PerfConfig.bool("aetheris.nativemesh.loop", true);
   static final boolean AB = ON && PerfConfig.bool("aetheris.nativemesh.ab", false);
   private static final String VERIFY_OUT = System.getProperty("aetheris.nativemesh.verify.out", "");
   private static final long LOG_NANOS = 30000000000L;
   private static final C_77523700[] LAYER_VALUES = C_77523700.values();
   private static final C_28786548[] FACINGS = C_28786548.values();
   public static volatile boolean benchOff;
   public static final long DEBUG_BIOME_DELAY_MS = ON ? Long.getLong("aetheris.nativemesh.debug.biomeDelayMs", 0L) : 0L;
   static final long DEBUG_VERIFY_DELAY_MS = ON ? Long.getLong("aetheris.nativemesh.debug.verifyDelayMs", 0L) : 0L;
   private static ArcMesher mesher;
   private static boolean loadFailed;
   private static volatile int generation;
   private static Object[] exportKey;
   private static final ThreadLocal<NativeMesh.Worker> WORKERS = new ThreadLocal<>();
   static final LongAdder SECTIONS = new LongAdder();
   static final LongAdder SKIPPED = new LongAdder();
   static final LongAdder SKIPPED_SHADERS = new LongAdder();
   static final LongAdder AB_JAVA = new LongAdder();
   static final LongAdder TAKEN = new LongAdder();
   static final LongAdder JAVA_BLOCKS = new LongAdder();
   static final LongAdder VISITS = new LongAdder();
   static final LongAdder VERTICES = new LongAdder();
   static final LongAdder PREPARE_NANOS = new LongAdder();
   static final LongAdder SNAPSHOT_NANOS = new LongAdder();
   static final LongAdder PLAN_NANOS = new LongAdder();
   static final LongAdder TINT_NANOS = new LongAdder();
   static final LongAdder EMIT_NANOS = new LongAdder();
   static final LongAdder V_BLOCKS = new LongAdder();
   static final LongAdder V_BAD_BLOCKS = new LongAdder();
   static final LongAdder V_VERTICES = new LongAdder();
   static final LongAdder V_BAD_COUNT = new LongAdder();
   static final LongAdder V_BAD_POS = new LongAdder();
   static final LongAdder V_BAD_COLOR = new LongAdder();
   static final LongAdder V_BAD_UV = new LongAdder();
   static final LongAdder V_BAD_LIGHT = new LongAdder();
   static final LongAdder V_SECTIONS = new LongAdder();
   static final LongAdder V_LAYERS = new LongAdder();
   static final LongAdder V_LAYERS_SKIPPED = new LongAdder();
   static final LongAdder V_BAD_LAYERS = new LongAdder();
   static final LongAdder V_BAD_STARTED = new LongAdder();
   static final LongAdder V_BAD_USED = new LongAdder();
   static final LongAdder V_BAD_TILES = new LongAdder();
   static final LongAdder V_BAD_VISIBILITY = new LongAdder();
   static final LongAdder V_FLUID_BLOCKS = new LongAdder();
   static final LongAdder V_CHANGED_SECTIONS = new LongAdder();
   static final LongAdder V_BAD_BLOCKS_CHANGED = new LongAdder();
   static final LongAdder V_BAD_LAYERS_CHANGED = new LongAdder();
   static final LongAdder V_BAD_BLOCKS_UNSTABLE = new LongAdder();
   static final LongAdder V_UNSTABLE_SECTIONS = new LongAdder();
   static final LongAdder V_BAD_LAYERS_UNSTABLE = new LongAdder();
   static final LongAdder V_BAD_LAYERS_GAME_JAVA = new LongAdder();
   private static final AtomicInteger V_LOGGED = new AtomicInteger();
   private static final AtomicInteger V_LOGGED_SECTIONS = new AtomicInteger();
   private static final ConcurrentHashMap<String, LongAdder> V_JAVA_BY_CLASS = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<String, LongAdder> V_NATIVE_BY_CLASS = new ConcurrentHashMap<>();
   private static volatile long lastLog = System.nanoTime();
   private static volatile String failure = "";

   private NativeMesh() {
   }

   public static void onLoadRenderers() {
      if (ON) {
         Minecraft mc = Minecraft.m_20213497();
         if (mc != null && mc.m_01427411() != null) {
            if (mesher == null && !loadFailed) {
               String dll = System.getProperty("aetheris.arc.dll");

               try {
                  Class<?> f = Class.forName("dev.aetheris.arc.ArcMesherFactory", true, NativeMesh.class.getClassLoader());
                  mesher = (ArcMesher)f.getMethod("open", Path.class).invoke(null, dll != null && !dll.isEmpty() ? Path.of(dll) : null);
                  if (mesher.version() != 4) {
                     failure = "native version " + mesher.version() + ", expected 4";
                     mesher = null;
                  }
               } catch (Throwable var13) {
                  Throwable cause = var13 instanceof InvocationTargetException && var13.getCause() != null ? var13.getCause() : var13;
                  failure = "unavailable: " + cause;
                  mesher = null;
               }

               if (mesher == null) {
                  loadFailed = true;
                  LOGGER.warn("[nativemesh] off: {}", failure);
                  return;
               }
            }

            if (mesher != null) {
               C_57103744 dispatcher = mc.m_01427411();
               C_97899968 shapes = dispatcher.m_35215294();
               Object[] key = new Object[]{
                  shapes.m_50076884(C_53524147.f_55862445.m_52891069()),
                  shapes.m_50076884(C_53524147.f_49062041.m_52891069()),
                  C_53524147.f_47832045.m_57757663(),
                  C_53524147.f_42535103.m_57757663(),
                  mc.m_62864302().m_09307214("minecraft:blocks/water_still")
               };
               if (exportKey == null || !Arrays.equals(exportKey, key) || generation <= 0) {
                  long t0 = System.nanoTime();

                  NativeMeshExport.Result r;
                  try {
                     r = NativeMeshExport.build(dispatcher);
                  } catch (Throwable var12) {
                     generation = 0;
                     failure = "export failed: " + var12;
                     LOGGER.warn("[nativemesh] model export failed, sections are meshed in Java", var12);
                     return;
                  }

                  long t1 = System.nanoTime();
                  int g = mesher.load(r.words, r.count);
                  long t2 = System.nanoTime();
                  if (g <= 0) {
                     generation = 0;
                     failure = "load returned " + g;
                     LOGGER.warn("[nativemesh] the native mesher refused the model export ({}), sections are meshed in Java", g);
                  } else {
                     generation = g;
                     exportKey = key;
                     failure = "";
                     LOGGER.info(
                        "[nativemesh] models exported in {} ms, loaded in {} ms: {} state ids native, {} Java, {} render states, {} models, {} quads, {} KiB; generation {}; native loop {}",
                        (t1 - t0) / 1000000L,
                        (t2 - t1) / 1000000L,
                        r.nativeIds,
                        r.javaIds,
                        r.states,
                        r.models,
                        r.quads,
                        r.count / 256,
                        g,
                        LOOP
                     );
                     LOGGER.info("[nativemesh] native blocks: {}", String.join(", ", r.nativeBlocks));
                     if (!r.refused.isEmpty()) {
                        LOGGER.info("[nativemesh] refused: {}", String.join(", ", r.refused));
                     }
                  }
               }
            }
         }
      }
   }

   public static int prepare(C_68333747 renderChunk, C_10443251 task, C_46108969 access) {
      int gen = generation;
      if (gen <= 0 || !(!benchOff && access instanceof ChunkCacheNativeMeshAccessor cache) || access.m_59003592() == C_61837504.f_04417246) {
         SKIPPED.increment();
         return 0;
      } else if (Shaders.tagsChunkBlocks()) {
         SKIPPED.increment();
         SKIPPED_SHADERS.increment();
         return 0;
      } else {
         NativeMesh.Worker w = WORKERS.get();
         if (w == null) {
            ArcMesher.Context ctx = mesher.context();
            if (ctx == null) {
               SKIPPED.increment();
               return 0;
            }

            w = new NativeMesh.Worker(ctx);
            WORKERS.set(w);
         }

         int start = 0;
         if (AB && (w.abTurn = !w.abTurn)) {
            AB_JAVA.increment();
         } else if (w.prepare(renderChunk.m_08421318(), task, cache, access, gen)) {
            ((NativeMeshHooks.Task)task).aetheris$setNativeMesh(w);
            BuildMeter.markNative();
            start = LOOP ? w.startedLayers : 0;
         } else {
            SKIPPED.increment();
         }

         long now = System.nanoTime();
         if (now - lastLog > 30000000000L) {
            lastLog = now;
            LOGGER.info("[nativemesh] {}", summary());
            if (VERIFY) {
               writeVerify();
            }
         }

         return start;
      }
   }

   private static NativeMesh.Worker worker(C_10443251 task) {
      return task instanceof NativeMeshHooks.Task t ? t.aetheris$nativeMesh() : null;
   }

   public static Iterable<C_55814880> blocks(C_10443251 task, C_32594356 from, C_32594356 to) {
      NativeMesh.Worker w = LOOP ? worker(task) : null;
      return w == null ? C_32594356.m_84075973(from, to) : w.visits();
   }

   public static void afterLoop(C_10443251 task) {
      NativeMesh.Worker w = worker(task);
      if (w != null) {
         w.afterLoop(task);
      }
   }

   public static C_72061165 visibility(C_10443251 task, C_17262725 graph) {
      NativeMesh.Worker w = LOOP ? worker(task) : null;
      return w == null ? graph.m_99198939() : w.visibility();
   }

   public static void finish(C_10443251 task) {
      NativeMesh.Worker w = worker(task);
      if (w != null) {
         if (VERIFY) {
            w.verifyResult(task);
         }

         w.release();
         ((NativeMeshHooks.Task)task).aetheris$setNativeMesh(null);
      }
   }

   public static int take(C_10443251 task, C_57103744 d, C_15815210 state, C_32594356 pos, C_46108969 access, C_93396801 wr) {
      NativeMesh.Worker w = worker(task);
      return w == null ? -1 : w.take(state, pos, wr);
   }

   public static String summary() {
      long sections = SECTIONS.sum();
      double prepMs = PREPARE_NANOS.sum() / 1000000.0;
      String s = String.format(
         Locale.ROOT,
         "sections %d (skipped %d, with a shader pack %d, A/B Java %d), blocks native %d / Java %d, visits %d, vertices %d, prepare %.1f ms (%.1f us a section: snapshot %.1f, plan %.1f, colours %.1f, emit %.1f)",
         sections,
         SKIPPED.sum(),
         SKIPPED_SHADERS.sum(),
         AB_JAVA.sum(),
         TAKEN.sum(),
         JAVA_BLOCKS.sum(),
         VISITS.sum(),
         VERTICES.sum(),
         prepMs,
         sections == 0L ? 0.0 : prepMs * 1000.0 / sections,
         perSection(SNAPSHOT_NANOS, sections),
         perSection(PLAN_NANOS, sections),
         perSection(TINT_NANOS, sections),
         perSection(EMIT_NANOS, sections)
      );
      if (VERIFY) {
         s = s
            + String.format(
               Locale.ROOT,
               "; verify: blocks %d (liquids %d), bad %d, vertices %d, bad count %d, pos %d, colour %d, uv %d, light %d; sections %d, layers %d (skipped %d next to unloaded columns), bad layers %d, started %d, used %d, tile entities %d, visibility %d; sections whose data changed during the build %d (bad blocks there %d, bad layers %d); bad blocks whose Java drawing, done again, matched %d; sections whose reference matched when built again %d (bad layers there %d); bad layers that part at a block Java drew in the game's build %d",
               V_BLOCKS.sum(),
               V_FLUID_BLOCKS.sum(),
               V_BAD_BLOCKS.sum(),
               V_VERTICES.sum(),
               V_BAD_COUNT.sum(),
               V_BAD_POS.sum(),
               V_BAD_COLOR.sum(),
               V_BAD_UV.sum(),
               V_BAD_LIGHT.sum(),
               V_SECTIONS.sum(),
               V_LAYERS.sum(),
               V_LAYERS_SKIPPED.sum(),
               V_BAD_LAYERS.sum(),
               V_BAD_STARTED.sum(),
               V_BAD_USED.sum(),
               V_BAD_TILES.sum(),
               V_BAD_VISIBILITY.sum(),
               V_CHANGED_SECTIONS.sum(),
               V_BAD_BLOCKS_CHANGED.sum(),
               V_BAD_LAYERS_CHANGED.sum(),
               V_BAD_BLOCKS_UNSTABLE.sum(),
               V_UNSTABLE_SECTIONS.sum(),
               V_BAD_LAYERS_UNSTABLE.sum(),
               V_BAD_LAYERS_GAME_JAVA.sum()
            );
         s = s + "; Java blocks by class: " + byClass(V_JAVA_BY_CLASS) + "; native blocks by class: " + byClass(V_NATIVE_BY_CLASS);
      }

      if (!failure.isEmpty()) {
         s = s + "; " + failure;
      }

      return s;
   }

   private static String byClass(ConcurrentHashMap<String, LongAdder> counts) {
      StringBuilder b = new StringBuilder();
      counts.entrySet()
         .stream()
         .sorted((x, y) -> Long.compare(y.getValue().sum(), x.getValue().sum()))
         .forEach(e -> b.append(b.length() == 0 ? "" : ", ").append(e.getKey()).append(' ').append(e.getValue().sum()));
      return b.toString();
   }

   private static double perSection(LongAdder nanos, long sections) {
      return sections == 0L ? 0.0 : nanos.sum() / 1000.0 / sections;
   }

   public static void writeVerify() {
      if (!VERIFY_OUT.isEmpty()) {
         String json = String.format(
            Locale.ROOT,
            "{\"sections\":%d,\"skipped\":%d,\"taken\":%d,\"java_blocks\":%d,\"visits\":%d,\"loop\":%b,\"blocks\":%d,\"fluid_blocks\":%d,\"bad_blocks\":%d,\"vertices\":%d,\"bad_count\":%d,\"bad_pos\":%d,\"bad_color\":%d,\"bad_uv\":%d,\"bad_light\":%d,\"v_sections\":%d,\"v_layers\":%d,\"v_layers_skipped\":%d,\"bad_layers\":%d,\"bad_started\":%d,\"bad_used\":%d,\"bad_tiles\":%d,\"bad_visibility\":%d,\"changed_sections\":%d,\"bad_blocks_changed\":%d,\"bad_layers_changed\":%d,\"bad_blocks_unstable\":%d,\"unstable_sections\":%d,\"bad_layers_unstable\":%d,\"bad_layers_game_java\":%d,\"java_by_class\":\"%s\",\"native_by_class\":\"%s\"}%n",
            SECTIONS.sum(),
            SKIPPED.sum(),
            TAKEN.sum(),
            JAVA_BLOCKS.sum(),
            VISITS.sum(),
            LOOP,
            V_BLOCKS.sum(),
            V_FLUID_BLOCKS.sum(),
            V_BAD_BLOCKS.sum(),
            V_VERTICES.sum(),
            V_BAD_COUNT.sum(),
            V_BAD_POS.sum(),
            V_BAD_COLOR.sum(),
            V_BAD_UV.sum(),
            V_BAD_LIGHT.sum(),
            V_SECTIONS.sum(),
            V_LAYERS.sum(),
            V_LAYERS_SKIPPED.sum(),
            V_BAD_LAYERS.sum(),
            V_BAD_STARTED.sum(),
            V_BAD_USED.sum(),
            V_BAD_TILES.sum(),
            V_BAD_VISIBILITY.sum(),
            V_CHANGED_SECTIONS.sum(),
            V_BAD_BLOCKS_CHANGED.sum(),
            V_BAD_LAYERS_CHANGED.sum(),
            V_BAD_BLOCKS_UNSTABLE.sum(),
            V_UNSTABLE_SECTIONS.sum(),
            V_BAD_LAYERS_UNSTABLE.sum(),
            V_BAD_LAYERS_GAME_JAVA.sum(),
            byClass(V_JAVA_BY_CLASS),
            byClass(V_NATIVE_BY_CLASS)
         );

         try {
            Files.writeString(Path.of(VERIFY_OUT), json, StandardCharsets.UTF_8);
         } catch (IOException var2) {
            LOGGER.warn("[nativemesh] cannot write {}: {}", VERIFY_OUT, var2.toString());
         }
      }
   }

   static {
      if (VERIFY) {
         Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOGGER.info("[nativemesh] {}", summary());
            writeVerify();
         }, "Aetheris nativemesh verify"));
      }
   }

   public static final class Worker {
      private final ArcMesher.Context ctx;
      private final ByteBuffer io;
      private final ShortBuffer idsView;
      private final short[] ids = new short[8400];
      private final byte[] light = new byte[8400];
      private final ByteBuffer[] staging = new ByteBuffer[4];
      private final int[] copied = new int[4];
      private final int[] total = new int[4];
      private final C_55814880 tintPos = new C_55814880();
      private final NativeMesh.Worker.Visits visits = new NativeMesh.Worker.Visits();
      private int ox;
      private int oy;
      private int oz;
      private int startedLayers;
      private int usedLayers;
      private int missing;
      private C_46108969 access;
      private boolean abTurn;
      private C_93396801[] reference;
      private final boolean[] refStarted = new boolean[4];
      private final boolean[] refUsed = new boolean[4];
      private C_72061165 refVisibility;
      private boolean refDone;
      private ChunkCacheNativeMeshAccessor snapshotCache;
      private boolean snapshotNoSky;
      private short[] recheckIds;
      private byte[] recheckLight;
      private int sectionBadBlocks;
      private final int[] badBlocks = new int[128];
      private int badBlockCount;
      private C_93396801 single;
      private int[][] refBlocks;
      private final int[] refBlockCount = new int[4];
      private int sectionBadLayers;

      Worker(ArcMesher.Context ctx) {
         this.ctx = ctx;
         this.io = ctx.io();
         this.idsView = this.io.duplicate().position(112).limit(16912).slice().order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
      }

      void release() {
         this.access = null;
         this.snapshotCache = null;
      }

      boolean prepare(C_32594356 origin, C_10443251 task, ChunkCacheNativeMeshAccessor cache, C_46108969 access, int gen) {
         long t0 = System.nanoTime();
         this.ox = origin.m_32364273();
         this.oy = origin.m_62825721();
         this.oz = origin.m_23514936();
         this.access = access;
         this.refDone = false;
         C_64041439 world = cache.aetheris$world();
         boolean noSky = world.f_00524883.m_24546655();
         this.snapshot(cache, noSky);
         if (NativeMesh.VERIFY) {
            this.snapshotCache = cache;
            this.snapshotNoSky = noSky;
         }

         this.io.putInt(0, this.ox);
         this.io.putInt(4, this.oy);
         this.io.putInt(8, this.oz);
         int flags = 0;
         if (Minecraft.m_85834129()) {
            flags |= 1;
         }

         if (Minecraft.m_20213497().f_58088711.f_14375393) {
            flags |= 2;
         }

         if (noSky) {
            flags |= 4;
         }

         if (NativeMesh.LOOP) {
            flags |= 8;
         }

         int cx = this.ox >> 4;
         int cz = this.oz >> 4;
         this.missing = 0;

         for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
               if ((dx != 0 || dz != 0) && world.m_27928573(cx + dx, cz + dz).m_44951106()) {
                  this.missing |= 1 << (dz + 1) * 3 + dx + 1;
               }
            }
         }

         flags |= this.missing << 8;
         this.io.putInt(12, flags);
         long t1 = System.nanoTime();
         int tints = this.ctx.plan(gen);
         long t2 = System.nanoTime();
         if (tints < 0) {
            NativeMesh.failure = "plan returned " + tints;
            return false;
         } else {
            boolean anaglyph = C_03140863.f_07096010;

            for (int i = 0; i < tints; i++) {
               int local = this.io.getInt(58080 + i * 8);
               int tintIndex = this.io.getInt(58080 + i * 8 + 4);
               this.tintPos.m_53471696(this.ox + (local & 15), this.oy + (local >> 8), this.oz + (local >> 4 & 15));
               C_81592558 block = access.m_77852500(this.tintPos).m_41958956();
               int color;
               if (tintIndex == -2) {
                  color = block.m_42775736(access, this.tintPos);
               } else {
                  color = block.m_77595972(access, this.tintPos, tintIndex);
                  if (anaglyph) {
                     color = C_88095733.m_60279823(color);
                  }
               }

               this.io.putInt(90848 + i * 4, color);
            }

            long t3 = System.nanoTime();
            int vertices = this.ctx.emit();
            long t4 = System.nanoTime();
            if (vertices < 0) {
               NativeMesh.failure = "emit returned " + vertices;
               return false;
            } else {
               int layers = this.io.getInt(44);
               this.startedLayers = layers & 15;
               this.usedLayers = layers >> 8 & 15;

               for (int l = 0; l < 4; l++) {
                  this.staging[l] = this.ctx.staging(l);
                  this.copied[l] = 0;
                  this.total[l] = this.io.getInt(24 + l * 4) * 4;
               }

               this.visits.n = NativeMesh.LOOP ? this.io.getInt(40) : 0;
               NativeMesh.SECTIONS.increment();
               NativeMesh.TAKEN.add(this.io.getInt(20));
               NativeMesh.VISITS.add(this.visits.n);
               NativeMesh.VERTICES.add(vertices);
               NativeMesh.SNAPSHOT_NANOS.add(t1 - t0);
               NativeMesh.PLAN_NANOS.add(t2 - t1);
               NativeMesh.TINT_NANOS.add(t3 - t2);
               NativeMesh.EMIT_NANOS.add(t4 - t3);
               NativeMesh.PREPARE_NANOS.add(t4 - t0);
               return true;
            }
         }
      }

      private void snapshot(ChunkCacheNativeMeshAccessor cache, boolean noSky) {
         this.read(cache, noSky, this.ids, this.light);
         this.idsView.put(0, this.ids);
         this.io.put(16912, this.light);
      }

      private void read(ChunkCacheNativeMeshAccessor cache, boolean noSky, short[] ids, byte[] light) {
         C_14917579[][] chunks = cache.aetheris$chunkArray();
         int cx0 = cache.aetheris$chunkX();
         int cz0 = cache.aetheris$chunkZ();
         int i = 0;

         for (int sy = 0; sy < 21; sy++) {
            int wy = this.oy - 3 + sy;
            if (wy >= 0 && wy < 256) {
               int ly = wy & 15;

               for (int sz = 0; sz < 20; sz++) {
                  int wz = this.oz - 2 + sz;
                  int lz = wz & 15;
                  int cz = (wz >> 4) - cz0;
                  int sx = 0;

                  while (sx < 20) {
                     int wx = this.ox - 2 + sx;
                     int lx0 = wx & 15;
                     int run = Math.min(20 - sx, 16 - lx0);
                     int cx = (wx >> 4) - cx0;
                     C_14917579 chunk = cx >= 0 && cx < chunks.length && cz >= 0 && cz < chunks[cx].length ? chunks[cx][cz] : null;
                     if (chunk != null && !chunk.m_44951106()) {
                        C_56057114 s = chunk.m_38475086()[wy >> 4];
                        if (s == null) {
                           for (int k = 0; k < run; k++) {
                              ids[i + k] = 0;
                              light[i + k] = (byte)(wy >= chunk.m_15889799(lx0 + k, lz) ? 240 : 0);
                           }
                        } else {
                           char[] data = s.m_62107772();
                           C_66617355 skyArray = s.m_00079949();
                           byte[] sky = !noSky && skyArray != null ? skyArray.m_83649283() : null;
                           byte[] blk = s.m_43392600().m_83649283();
                           int base = ly << 8 | lz << 4 | lx0;

                           for (int k = 0; k < run; k++) {
                              int idx = base + k;
                              ids[i + k] = (short)data[idx];
                              int shift = (idx & 1) << 2;
                              int b = blk[idx >> 1] >> shift & 15;
                              int l = sky == null ? 0 : sky[idx >> 1] >> shift & 15;
                              light[i + k] = (byte)(l << 4 | b);
                           }
                        }
                     } else {
                        Arrays.fill(ids, i, i + run, (short)0);
                        Arrays.fill(light, i, i + run, (byte)-16);
                     }

                     i += run;
                     sx += run;
                  }
               }
            } else {
               Arrays.fill(ids, i, i + 400, (short)0);
               Arrays.fill(light, i, i + 400, (byte)-16);
               i += 400;
            }
         }
      }

      private void copy(int layer, int upTo, C_93396801 wr) {
         int from = this.copied[layer];
         if (upTo > from) {
            ((NativeMeshHooks.Sink)wr).aetheris$appendVertices(this.staging[layer], from * 28, upTo - from);
            this.copied[layer] = upTo;
         }
      }

      int take(C_15815210 state, C_32594356 pos, C_93396801 wr) {
         int local = pos.m_62825721() - this.oy << 8 | pos.m_23514936() - this.oz << 4 | pos.m_32364273() - this.ox;
         int first = this.io.getInt(25312 + local * 8);
         int span = this.io.getInt(25312 + local * 8 + 4);
         if (first < 0) {
            if (span != -1) {
               this.copy(span >>> 24, span & 16777215, wr);
            }

            NativeMesh.JAVA_BLOCKS.increment();
            if (NativeMesh.VERIFY) {
               NativeMesh.V_JAVA_BY_CLASS.computeIfAbsent(state.m_41958956().getClass().getSimpleName(), k -> new LongAdder()).increment();
            }

            return -1;
         } else {
            int count = span & 16777215;
            this.copy(span >>> 24, first + count, wr);
            return count > 0 ? 1 : 0;
         }
      }

      Iterable<C_55814880> visits() {
         return this.visits;
      }

      void afterLoop(C_10443251 task) {
         C_78125257 cc = task.m_05527801();

         for (int l = 0; l < 4; l++) {
            if (this.total[l] > this.copied[l]) {
               this.copy(l, this.total[l], task.m_78717050().m_61128098(l));
            }

            if ((this.usedLayers >> l & 1) != 0) {
               ((CompiledChunkNativeMeshInvoker)cc).aetheris$setLayerUsed(NativeMesh.LAYER_VALUES[l]);
            }
         }

         if (NativeMesh.VERIFY) {
            if (NativeMesh.DEBUG_VERIFY_DELAY_MS > 0L) {
               try {
                  Thread.sleep(NativeMesh.DEBUG_VERIFY_DELAY_MS);
               } catch (InterruptedException var4) {
                  Thread.currentThread().interrupt();
               }
            }

            this.verifySection(task, cc);
         }
      }

      C_72061165 visibility() {
         C_72061165 v = new C_72061165();
         int mode = this.io.getInt(48);
         if (mode == 1) {
            v.m_00923971(true);
         } else if (mode == 2) {
            v.m_00923971(false);
         } else {
            long mask = this.io.getLong(56);

            for (int a = 0; a < 6; a++) {
               for (int b = a; b < 6; b++) {
                  if ((mask >>> a + 6 * b & 1L) != 0L) {
                     v.m_56271074(NativeMesh.FACINGS[a], NativeMesh.FACINGS[b], true);
                  }
               }
            }
         }

         return v;
      }

      // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      private void verifySection(C_10443251 task, C_78125257 cc) {
         if (this.reference == null) {
            this.reference = new C_93396801[4];

            for (int l = 0; l < 4; l++) {
               this.reference[l] = new C_93396801(l == 0 ? 2097152 : (l == 3 ? 262144 : 131072));
            }
         }

         for (int l = 0; l < 4; l++) {
            this.reference[l].m_90389466(7, C_90362304.f_51724203);
            this.reference[l].m_57169809(-this.ox, -this.oy, -this.oz);
            this.refStarted[l] = false;
            this.refUsed[l] = false;
         }

         this.sectionBadBlocks = 0;
         this.sectionBadLayers = 0;
         this.badBlockCount = 0;
         boolean var7 = false /* VF: Semaphore variable */;

         try {
            var7 = true;
            this.verifyBuild(task, cc);
            var7 = false;
         } finally {
            if (var7) {
               for (int l = 0; l < 4; l++) {
                  this.reference[l].m_21091689();
               }
            }
         }

         for (int l = 0; l < 4; l++) {
            this.reference[l].m_21091689();
         }

         if (!this.recheck() && (this.sectionBadBlocks > 0 || this.sectionBadLayers > 0)) {
            this.explain(task, cc);
         }
      }

      private void explain(C_10443251 task, C_78125257 cc) {
         C_57103744 d = Minecraft.m_20213497().m_01427411();
         if (this.single == null) {
            this.single = new C_93396801(65536);
         }

         for (int i = 0; i < this.badBlockCount; i++) {
            int local = this.badBlocks[i * 4];
            C_32594356 p = new C_32594356(this.ox + (local & 15), this.oy + (local >> 8), this.oz + (local >> 4 & 15));
            C_15815210 state = this.access.m_77852500(p);
            boolean matched = false;

            for (int attempt = 1; attempt <= 2 && !matched; attempt++) {
               this.single.m_90389466(7, C_90362304.f_51724203);
               this.single.m_57169809(-this.ox, -this.oy, -this.oz);
               d.m_04667098(state, p, this.access, this.single);
               this.single.m_21091689();
               matched = this.single.m_34710145() == this.badBlocks[i * 4 + 3]
                  && same(this.single.m_95686520(), 0, this.staging[this.badBlocks[i * 4 + 1]], this.badBlocks[i * 4 + 2], this.badBlocks[i * 4 + 3]);
               if (matched) {
                  NativeMesh.V_BAD_BLOCKS_UNSTABLE.increment();
                  this.log(state, p, "drawn again alone (" + attempt + "), Java gives the mesher's vertices");
               }
            }

            if (!matched) {
               this.log(
                  state,
                  p,
                  "drawn again alone twice, Java still differs (" + this.single.m_34710145() + " vertices, the mesher " + this.badBlocks[i * 4 + 3] + ")"
               );
            }
         }

         if (this.sectionBadLayers != 0) {
            String where = null;

            for (int attemptx = 1; attemptx <= 2; attemptx++) {
               this.rebuildReference(d);
               where = this.firstDifference(task, cc);
               if (where == null) {
                  NativeMesh.V_UNSTABLE_SECTIONS.increment();
                  NativeMesh.V_BAD_LAYERS_UNSTABLE.add(this.sectionBadLayers);
                  this.logSection("the reference built again (" + attemptx + ") matches every layer the game built");
                  return;
               }
            }

            if (where.startsWith("Java")) {
               NativeMesh.V_BAD_LAYERS_GAME_JAVA.add(this.sectionBadLayers);
            }

            this.logSection("the reference built twice more still differs from the game's build; first difference: " + where);
         }
      }

      // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      private void rebuildReference(C_57103744 d) {
         if (this.refBlocks == null) {
            this.refBlocks = new int[4][8192];
         }

         for (int l = 0; l < 4; l++) {
            this.reference[l].m_90389466(7, C_90362304.f_51724203);
            this.reference[l].m_57169809(-this.ox, -this.oy, -this.oz);
            this.refBlockCount[l] = 0;
         }

         boolean var12 = false /* VF: Semaphore variable */;

         try {
            var12 = true;
            C_32594356 var14 = new C_32594356(this.ox, this.oy, this.oz);

            for (C_55814880 p : C_32594356.m_84075973(var14, var14.m_78204897(15, 15, 15))) {
               C_15815210 state = this.access.m_77852500(p);
               C_81592558 block = state.m_41958956();
               if (block.m_43136364() != -1) {
                  int l = block.m_52943252().ordinal();
                  int k = this.refBlockCount[l]++ * 2;
                  this.refBlocks[l][k] = p.m_62825721() - this.oy << 8 | p.m_23514936() - this.oz << 4 | p.m_32364273() - this.ox;
                  this.refBlocks[l][k + 1] = this.reference[l].m_34710145();
                  d.m_04667098(state, p, this.access, this.reference[l]);
               }
            }

            var12 = false;
         } finally {
            if (var12) {
               for (int l = 0; l < 4; l++) {
                  this.reference[l].m_21091689();
               }
            }
         }

         for (int l = 0; l < 4; l++) {
            this.reference[l].m_21091689();
         }
      }

      private String firstDifference(C_10443251 task, C_78125257 cc) {
         for (int l = 0; l < 4; l++) {
            if (cc.m_52089444(NativeMesh.LAYER_VALUES[l])) {
               C_93396801 got = task.m_78717050().m_61128098(l);
               C_93396801 want = this.reference[l];
               int n = want.m_34710145();
               int m = got.m_34710145();
               if (n != m || !same(want.m_95686520(), 0, got.m_95686520(), 0, n)) {
                  for (int k = 0; k < this.refBlockCount[l]; k++) {
                     int from = this.refBlocks[l][k * 2 + 1];
                     boolean last = k + 1 == this.refBlockCount[l];
                     int to = last ? n : this.refBlocks[l][k * 2 + 3];
                     if (to > m || last && m != n || !same(want.m_95686520(), from, got.m_95686520(), from, to - from)) {
                        int local = this.refBlocks[l][k * 2];
                        C_32594356 p = new C_32594356(this.ox + (local & 15), this.oy + (local >> 8), this.oz + (local >> 4 & 15));
                        boolean nat = this.io.getInt(25312 + local * 8) >= 0;
                        return (nat ? "native" : "Java")
                           + ", layer "
                           + NativeMesh.LAYER_VALUES[l]
                           + ", "
                           + this.access.m_77852500(p)
                           + " at "
                           + p.m_32364273()
                           + " "
                           + p.m_62825721()
                           + " "
                           + p.m_23514936()
                           + " (vertices: reference "
                           + n
                           + ", game "
                           + m
                           + ")";
                     }
                  }

                  return "layer " + NativeMesh.LAYER_VALUES[l] + ", no block in the reference (vertices: game " + m + ")";
               }
            }
         }

         return null;
      }

      private static boolean same(ByteBuffer a, int fromA, ByteBuffer b, int fromB, int count) {
         for (int k = 0; k < count * 7; k++) {
            if (a.getInt((fromA * 7 + k) * 4) != b.getInt((fromB * 7 + k) * 4)) {
               return false;
            }
         }

         return true;
      }

      private boolean recheck() {
         if (this.recheckIds == null) {
            this.recheckIds = new short[8400];
            this.recheckLight = new byte[8400];
         }

         this.read(this.snapshotCache, this.snapshotNoSky, this.recheckIds, this.recheckLight);
         int changedIds = 0;
         int changedLight = 0;

         for (int i = 0; i < 8400; i++) {
            if (this.recheckIds[i] != this.ids[i]) {
               changedIds++;
            }

            if (this.recheckLight[i] != this.light[i]) {
               changedLight++;
            }
         }

         boolean changed = changedIds != 0 || changedLight != 0;
         if (changed) {
            NativeMesh.V_CHANGED_SECTIONS.increment();
            NativeMesh.V_BAD_BLOCKS_CHANGED.add(this.sectionBadBlocks);
            NativeMesh.V_BAD_LAYERS_CHANGED.add(this.sectionBadLayers);
         }

         if (this.sectionBadBlocks > 0 || this.sectionBadLayers > 0) {
            this.logSection(
               (changed ? "data changed during the build: " + changedIds + " block cells, " + changedLight + " light cells" : "no data change during the build")
                  + " (bad blocks "
                  + this.sectionBadBlocks
                  + ", bad layers "
                  + this.sectionBadLayers
                  + ")"
            );
         }

         return changed;
      }

      private void verifyBuild(C_10443251 task, C_78125257 cc) {
         C_57103744 d = Minecraft.m_20213497().m_01427411();
         C_17262725 graph = new C_17262725();
         List<C_40735137> tiles = new ArrayList<>();
         C_32594356 origin = new C_32594356(this.ox, this.oy, this.oz);

         for (C_55814880 p : C_32594356.m_84075973(origin, origin.m_78204897(15, 15, 15))) {
            C_15815210 state = this.access.m_77852500(p);
            C_81592558 block = state.m_41958956();
            if (block.m_57757663()) {
               graph.m_70208903(p);
            }

            if (block.m_48193954()) {
               C_40735137 te = this.access.m_40611090(new C_32594356(p));
               C_62577213<C_40735137> r = C_73390696.f_87512249.m_35890212(te);
               if (te != null && r != null) {
                  tiles.add(te);
               }
            }

            int j = block.m_52943252().ordinal();
            if (block.m_43136364() != -1) {
               this.refStarted[j] = true;
               C_93396801 ref = this.reference[j];
               int from = ref.m_34710145();
               boolean drawn = d.m_04667098(state, p, this.access, ref);
               this.refUsed[j] = this.refUsed[j] | drawn;
               int local = p.m_62825721() - this.oy << 8 | p.m_23514936() - this.oz << 4 | p.m_32364273() - this.ox;
               int first = this.io.getInt(25312 + local * 8);
               if (first >= 0) {
                  int span = this.io.getInt(25312 + local * 8 + 4);
                  this.compareBlock(state, p, ref, from, drawn, span >>> 24, j, first, span & 16777215);
               }
            }
         }

         this.refVisibility = graph.m_99198939();
         this.refDone = true;
         NativeMesh.V_SECTIONS.increment();

         for (int l = 0; l < 4; l++) {
            if (this.refStarted[l] && cc.m_52089444(NativeMesh.LAYER_VALUES[l])) {
               if (this.missing != 0) {
                  NativeMesh.V_LAYERS_SKIPPED.increment();
               } else {
                  NativeMesh.V_LAYERS.increment();
                  C_93396801 got = task.m_78717050().m_61128098(l);
                  C_93396801 want = this.reference[l];
                  int n = want.m_34710145();
                  boolean bad = got.m_34710145() != n;
                  if (!bad) {
                     ByteBuffer a = want.m_95686520();
                     ByteBuffer b = got.m_95686520();

                     for (int k = 0; k < n * 7; k++) {
                        if (a.getInt(k * 4) != b.getInt(k * 4)) {
                           bad = true;
                           break;
                        }
                     }
                  }

                  if (bad) {
                     NativeMesh.V_BAD_LAYERS.increment();
                     this.sectionBadLayers++;
                     this.logSection("layer " + NativeMesh.LAYER_VALUES[l] + ": vanilla " + n + " vertices, built " + got.m_34710145() + " vertices, different");
                  }
               }
            }
         }

         for (int lx = 0; lx < 4; lx++) {
            if (this.refStarted[lx] != cc.m_52089444(NativeMesh.LAYER_VALUES[lx])) {
               NativeMesh.V_BAD_STARTED.increment();
               this.logSection("layer " + NativeMesh.LAYER_VALUES[lx] + " started: vanilla " + this.refStarted[lx]);
            }
         }

         if (!tiles.equals(cc.m_84877672())) {
            NativeMesh.V_BAD_TILES.increment();
            this.logSection("tile entities: vanilla " + tiles.size() + ", built " + cc.m_84877672().size());
         }
      }

      void verifyResult(C_10443251 task) {
         if (this.refDone) {
            this.refDone = false;
            C_78125257 cc = task.m_05527801();

            for (int l = 0; l < 4; l++) {
               if (this.refUsed[l] == cc.m_72421443(NativeMesh.LAYER_VALUES[l])) {
                  NativeMesh.V_BAD_USED.increment();
                  this.logSection("layer " + NativeMesh.LAYER_VALUES[l] + " used: vanilla " + this.refUsed[l]);
               }
            }

            for (C_28786548 a : NativeMesh.FACINGS) {
               for (C_28786548 b : NativeMesh.FACINGS) {
                  if (this.refVisibility.m_87790781(a, b) != cc.m_81942393(a, b)) {
                     NativeMesh.V_BAD_VISIBILITY.increment();
                     this.logSection("visibility " + a + " " + b + ": vanilla " + this.refVisibility.m_87790781(a, b));
                     return;
                  }
               }
            }
         }
      }

      private void compareBlock(C_15815210 state, C_32594356 pos, C_93396801 ref, int from, boolean drawn, int layer, int refLayer, int first, int count) {
         int n = ref.m_34710145() - from;
         NativeMesh.V_BLOCKS.increment();
         NativeMesh.V_VERTICES.add(n);
         NativeMesh.V_NATIVE_BY_CLASS.computeIfAbsent(state.m_41958956().getClass().getSimpleName(), kx -> new LongAdder()).increment();
         if (state.m_41958956().m_43136364() == 1) {
            NativeMesh.V_FLUID_BLOCKS.increment();
         }

         boolean bad = false;
         if (n == count && drawn == count > 0 && layer == refLayer) {
            ByteBuffer want = ref.m_95686520();
            ByteBuffer got = this.staging[layer];

            for (int v = 0; v < n; v++) {
               for (int k = 0; k < 7; k++) {
                  int a = want.getInt(((from + v) * 7 + k) * 4);
                  int b = got.getInt(((first + v) * 7 + k) * 4);
                  if (a != b) {
                     bad = true;
                     String field;
                     if (k < 3) {
                        NativeMesh.V_BAD_POS.increment();
                        field = "position " + "xyz".charAt(k) + " " + Float.intBitsToFloat(a) + " / " + Float.intBitsToFloat(b);
                     } else if (k == 3) {
                        NativeMesh.V_BAD_COLOR.increment();
                        field = String.format("colour %08x / %08x", a, b);
                     } else if (k < 6) {
                        NativeMesh.V_BAD_UV.increment();
                        field = "uv " + Float.intBitsToFloat(a) + " / " + Float.intBitsToFloat(b);
                     } else {
                        NativeMesh.V_BAD_LIGHT.increment();
                        field = String.format("lightmap %08x / %08x", a, b);
                     }

                     this.log(state, pos, "quad " + v / 4 + " vertex " + v % 4 + " " + field + " (Java / native)");
                  }
               }
            }
         } else {
            NativeMesh.V_BAD_COUNT.increment();
            bad = true;
            this.log(state, pos, "vertex count: Java " + n + " (drawn " + drawn + ", layer " + refLayer + "), native " + count + " (layer " + layer + ")");
         }

         if (bad) {
            NativeMesh.V_BAD_BLOCKS.increment();
            this.sectionBadBlocks++;
            if (this.badBlockCount < this.badBlocks.length / 4) {
               int i = this.badBlockCount++ * 4;
               this.badBlocks[i] = pos.m_62825721() - this.oy << 8 | pos.m_23514936() - this.oz << 4 | pos.m_32364273() - this.ox;
               this.badBlocks[i + 1] = layer;
               this.badBlocks[i + 2] = first;
               this.badBlocks[i + 3] = count;
            }
         }
      }

      private void log(C_15815210 state, C_32594356 pos, String what) {
         if (NativeMesh.V_LOGGED.incrementAndGet() <= 200) {
            NativeMesh.LOGGER.warn("[nativemesh] verify {} at {} {} {}: {}", state, pos.m_32364273(), pos.m_62825721(), pos.m_23514936(), what);
         }
      }

      private void logSection(String what) {
         if (NativeMesh.V_LOGGED_SECTIONS.incrementAndGet() <= 200) {
            NativeMesh.LOGGER
               .warn("[nativemesh] verify section {} {} {} (missing columns {}): {}", this.ox, this.oy, this.oz, Integer.toBinaryString(this.missing), what);
         }
      }

      private final class Visits implements Iterable<C_55814880>, Iterator<C_55814880> {
         private final C_55814880 pos = new C_55814880();
         int n;
         private int i;

         @Override
         public Iterator<C_55814880> iterator() {
            this.i = 0;
            return this;
         }

         @Override
         public boolean hasNext() {
            return this.i < this.n;
         }

         public C_55814880 next() {
            int local = Worker.this.io.getInt(107232 + 4 * this.i++);
            return this.pos.m_53471696(Worker.this.ox + (local & 15), Worker.this.oy + (local >> 8), Worker.this.oz + (local >> 4 & 15));
         }
      }
   }
}
