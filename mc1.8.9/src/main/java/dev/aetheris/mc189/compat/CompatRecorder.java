package dev.aetheris.mc189.compat;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.arc.api.KeptPasses;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.EntityAbShot;
import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.arc.TileKeep;
import dev.aetheris.mc189.diag.CompatCat;
import dev.aetheris.mc189.diag.ParticleTime;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.gui.HudKeep;
import dev.aetheris.mc189.perf.limits.FastLabels;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.render.blur.FrameMix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.unmapped.C_93396801;

public final class CompatRecorder {
   public static final boolean ON = Opt.compatRequested();
   public static boolean enabled = true;
   private static ArcCompat arc;
   public static final int OTHER = 0;
   public static final int GUI = 1;
   public static final int SCREEN = 2;
   public static final int HAND = 3;
   public static final int SKY = 4;
   public static final int PARTICLES = 5;
   public static final int WEATHER = 6;
   public static final int SELECTION = 7;
   public static final int ENTITIES = 8;
   public static final int CLOUDS = 9;
   public static final int BLOCK_ENTITIES = 10;
   public static final int SCOPES = 11;
   static final String[] SCOPE_NAMES = new String[]{
      "other", "gui", "screen", "hand", "sky", "particles", "weather", "selection", "entities", "clouds", "blockentities"
   };
   private static int scope;
   private static final int[] scopeStack = new int[32];
   private static int scopeDepth;
   private static final int SCOPE_MASK = scopeMask(System.getProperty("aetheris.compat.scopes", "all"));
   private static int tagSent = -1;
   private static final int[] TAG_WORD = new int[1];
   private static int arrayUpdates;
   private static int listUpdates;
   private static boolean byteNormal127 = true;
   private static int listNormals;
   private static int arrayNormals;
   private static final int[] recorded = new int[11];
   private static final int[] glDraws = new int[11];
   private static int passes;
   private static final Map<String, Integer> reasons = new HashMap<>();
   private static final int[] lastRecorded = new int[11];
   private static final int[] lastGlDraws = new int[11];
   private static int lastPasses;
   private static final boolean STATS = PerfConfig.bool("aetheris.compat.stats", false);
   private static final int VERIFY = PerfConfig.integer("aetheris.compat.verify", 0);
   private static final int VERIFY_DRAWS = PerfConfig.integer("aetheris.compat.verifydraws", 0);
   private static long verifiedDraws;
   private static long frames;
   private static long statsAt = System.nanoTime();
   private static long statFrames;
   private static long statRecorded;
   private static long statGl;
   private static long statPasses;
   private static boolean full;
   private static BooleanSupplier frameOpener;
   private static final int[] dropped = new int[11];
   private static final int[] lastDropped = new int[11];
   private static long droppedTotal;
   private static long approximatedTotal;
   private static long clearsTotal;
   private static long copiesTotal;
   private static long postsTotal;
   private static final Map<String, Integer> dropReasons = new HashMap<>();
   private static final Map<String, Integer> approxReasons = new HashMap<>();
   private static int modelId = -1;
   private static long meshEpoch = 1L;
   private static final int[] retired = new int[384];
   private static int retiredCount;
   private static boolean labelRun;
   private static int labelPass;
   public static final int[] labelParts = new int[256];
   public static long stoppedClock = -1L;
   private static final int DRAW_WORDS = 172;
   private static final int[] W = new int[38];
   private static final int[] REFS = new int[32];
   private static int refCount;
   private static boolean refOverflow;
   private static int[] refStamps = new int[1024];
   private static int refPass;
   private static final int REF_NAMES = 1048576;
   private static boolean refStamped = true;
   private static String lastOpenFailure = "";
   private static String lastRefusal = "";
   private static boolean overlaySent;
   private static final float[] overlaySentColor = new float[4];
   private static long overlayDrawsTotal;
   private static boolean digestOn;
   private static long digest;
   private static long labelsDigest;
   private static int digestDraws;
   private static int labelsDraws;
   private static final int[] DW = new int[38];
   private static int knownFormat;
   private static ByteBuffer knownBuffer;
   private static int knownOffset;
   private static int knownCount;
   private static int immPrim = -1;
   private static boolean immUnsupported;
   private static int immCount;
   private static final int IMM_STRIDE = 28;
   private static ByteBuffer immBuf = ByteBuffer.allocateDirect(7168).order(ByteOrder.nativeOrder());
   private static long multisamplesTotal;
   public static long motionsTotal;
   public static long framesTotal;
   static final boolean LATE_SKY = PerfConfig.bool("aetheris.latesky", true);
   private static boolean lateSky;
   private static boolean deferAvailable;
   public static final boolean LATE_SKY_AB = Boolean.getBoolean("aetheris.diag.lateSkyAB");
   public static boolean lateSkyAbOff = LATE_SKY_AB;
   private static int lateSkyRow;
   private static long rowLate;
   private static long rowEarly;
   private static int deferSent;
   private static boolean kept;
   private static boolean cloudPrepass;
   private static boolean keptDepth;
   public static boolean opaqueTerrainNext;
   private static long keptReplays;
   private static long keptEarly;
   private static final boolean HUD_KEEP = Opt.hudKeepRequested();

   private CompatRecorder() {
   }

   private static int scopeMask(String s) {
      if (s.trim().equalsIgnoreCase("all")) {
         return -1;
      } else {
         int m = 0;

         for (String part : s.split(",")) {
            for (int i = 0; i < SCOPE_NAMES.length; i++) {
               if (SCOPE_NAMES[i].equalsIgnoreCase(part.trim())) {
                  m |= 1 << i;
               }
            }
         }

         return m;
      }
   }

   public static void push(int s) {
      if (scopeDepth < scopeStack.length) {
         scopeStack[scopeDepth] = scope;
      }

      scopeDepth++;
      scope = s;
   }

   public static void pop() {
      if (scopeDepth > 0) {
         scopeDepth--;
         scope = scopeDepth < scopeStack.length ? scopeStack[scopeDepth] : 0;
         if (CompatCat.ON) {
            CompatCat.leaveScope(scopeDepth + 1);
         }
      }
   }

   public static int scopeDepth() {
      return scopeDepth;
   }

   private static void emitTag() {
      int t = CompatCat.tag(scope, scopeDepth, 8, 10);
      if (t != tagSent) {
         TAG_WORD[0] = t;
         arc.group(83, TAG_WORD, 1);
         tagSent = t;
      }
   }

   private static void normalRule(int format, int flags) {
      if ((CompatFormats.attribs(format) & 8) != 0 && CompatGl.driverFlags != flags) {
         CompatGl.driverFlags = flags;
         CompatGl.dirty |= 1;
      }
   }

   static int listUpdates() {
      return listUpdates;
   }

   static ArcCompat arc() {
      return arc;
   }

   public static String matrixReport() {
      return CompatSync.matrixReport();
   }

   private static void fallback(String why) {
      if (STATS) {
         reasons.merge(SCOPE_NAMES[scope] + ": " + why, 1, Integer::sum);
      }
   }

   public static void start(ArcCompat a) {
      int[] p = CompatSync.probe();
      arrayUpdates = p[0];
      listUpdates = p[1];
      byteNormal127 = p[2] != 0;
      String rule = System.getProperty("aetheris.compat.lastvertex");
      if (rule != null) {
         arrayUpdates = rule.contains("arrays") ? 15 : 0;
         listUpdates = rule.contains("lists") ? 15 : 0;
      }

      CompatSync.pull();
      listNormals = byteNormal127 ? 0 : 8388608;
      String an = System.getProperty("aetheris.compat.arraynormals", "snorm");
      arrayNormals = an.equals("biased") ? 8388608 : (an.equals("lists") ? listNormals : 0);
      arc = a;
      a.setCloser(CompatRecorder::flush);
      int[] lists = CompatLists.counts();
      AetherisClient.LOGGER
         .info(
            "[compat] compat pass on: driver keeps the last vertex's values after arrays 0x{} / lists 0x{} (colour 1, normal 2, uv 4, lightmap 8), byte normals {}; scopes {}; {} display lists known, {} capturable",
            Integer.toHexString(arrayUpdates),
            Integer.toHexString(listUpdates),
            byteNormal127 ? "c/127" : "(2c+1)/255",
            SCOPE_MASK == -1 ? "all" : Integer.toHexString(SCOPE_MASK),
            lists[0],
            lists[1]
         );
   }

   public static void stop() {
      if (arc != null) {
         meshEpoch++;
         retiredCount = 0;
         arc = null;
         CompatLists.forgetMeshes();
      }
   }

   public static void startFull(ArcCompat a, BooleanSupplier opener) {
      start(a);
      frameOpener = opener;
      full = true;
      CompatGl.glOff = true;
      deferAvailable = a.canDefer();
      lateSky = LATE_SKY && a.canKeep();
      a.setBeforePass(lateSky ? CompatRecorder::beforePass : null);
      AetherisClient.LOGGER.info("[compat] late sky {}", lateSky ? "on" : (LATE_SKY ? "off (ARC keeps no draws on this renderer)" : "off"));
   }

   public static boolean deferAvailable() {
      return deferAvailable;
   }

   public static boolean full() {
      return full;
   }

   public static boolean listDrawable(int id, int generation) {
      if (!full) {
         return true;
      } else if (generation != CompatLists.generation) {
         return false;
      } else {
         CompatLists.Entry e = CompatLists.get(id);
         return e != null && e.captured;
      }
   }

   public static int listGeneration() {
      return CompatLists.generation;
   }

   public static boolean listCompiling() {
      return CompatGl.compilingList != 0;
   }

   public static int newModelId() {
      while (modelId != Integer.MIN_VALUE) {
         modelId--;
         if (CompatLists.get(modelId) == null) {
            return modelId;
         }
      }

      throw new IllegalStateException("model list IDs exhausted");
   }

   public static int capturedLists() {
      return CompatLists.counts()[1];
   }

   public static long meshEpoch() {
      return meshEpoch;
   }

   public static boolean canReplayGlyphs() {
      return full && ready() && CompatGl.glOff && CompatGl.compilingList == 0;
   }

   public static boolean labelsReady() {
      return !Shaders.active() && canReplayGlyphs() && CompatGl.unsupported(CompatFormats.attribs(12)) == null;
   }

   public static boolean labelOps() {
      return arc != null && arc.canLabel() && !Shaders.active();
   }

   public static int labelTexture() {
      return CompatGl.activeUnit == 0 ? CompatGl.bound[0] : -1;
   }

   public static boolean label(int faintParts, int opaqueParts, ByteBuffer opaqueSrc) {
      int partWords = 4 * (faintParts + opaqueParts);
      if (!open(193 + partWords, 0)) {
         return false;
      } else {
         int carried = 128 | (labelRun && labelPass == passes ? 24 : 0);
         labelRun = false;
         CompatGl.dirty &= ~carried;
         emit();
         if (lateSky) {
            keep();
         }

         labelRun = true;
         labelPass = passes;
         int[] p = labelParts;
         arc.label(CompatGl.matrix(0), CompatGl.matrixOffset(0), CompatGl.texCoord1[0], CompatGl.texCoord1[1], p, faintParts, opaqueParts);
         if (FastLabels.CHECK && digestOn) {
            for (int i = 0; i < partWords; i++) {
               mix(p[i]);
            }

            digestDraws += faintParts + opaqueParts;
         }

         if ((CompatGl.caps & 1024) != 0) {
            for (int i = 0; i < partWords; i += 4) {
               ref(p[i]);
            }
         }

         if ((CompatGl.caps & 2048) != 0) {
            ref(CompatGl.bound[1]);
         }

         recorded[scope] = recorded[scope] + faintParts + opaqueParts;
         if (arrayUpdates != 0) {
            if (opaqueSrc != null) {
               CompatFormats.leaveLastVertex(12, opaqueSrc, 0, p[partWords - 2] + p[partWords - 1], arrayUpdates, byteNormal127);
            } else {
               CompatFormats.leaveUnknown(12, arrayUpdates);
            }
         }

         return true;
      }
   }

   public static boolean sceneBackgrounds(int first, int count, int[] words, int n) {
      if (canReplayGlyphs() && CompatGl.unsupported(CompatFormats.attribs(2)) == null && open(176 + n, 0)) {
         emit();
         if (lateSky) {
            keep();
         }

         if (deferSent == 0 && arc.sceneLabels(0, first, count, words, n)) {
            noteTextures();
            recorded[scope]++;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean sceneTexts(int first, int count, int[] words, int n, int[] textures, int textureN, int draws, ByteBuffer lastSrc, int lastVertices) {
      if (!open(176 + n, 0)) {
         return false;
      } else {
         float[] m = CompatGl.matrix(0);
         int o = CompatGl.matrixOffset(0);

         for (int i = 0; i < 16; i++) {
            words[i] = Float.floatToRawIntBits(m[o + i]);
         }

         int carried = 128 | (labelRun && labelPass == passes ? 24 : 0);
         labelRun = false;
         CompatGl.dirty &= ~carried;
         emit();
         if (lateSky) {
            keep();
         }

         if (deferSent == 0 && arc.sceneLabels(1, first, count, words, n)) {
            labelRun = true;
            labelPass = passes;
            if ((CompatGl.caps & 1024) != 0) {
               for (int i = 0; i < textureN; i++) {
                  ref(textures[i]);
               }
            }

            if ((CompatGl.caps & 2048) != 0) {
               ref(CompatGl.bound[1]);
            }

            recorded[scope] = recorded[scope] + draws;
            if (arrayUpdates != 0) {
               if (lastSrc != null) {
                  CompatFormats.leaveLastVertex(12, lastSrc, 0, lastVertices, arrayUpdates, byteNormal127);
               } else {
                  CompatFormats.leaveUnknown(12, arrayUpdates);
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean keepsLastVertex() {
      return arrayUpdates != 0;
   }

   public static boolean sceneShadows(int[] words, int n, ByteBuffer last) {
      if (canReplayGlyphs() && CompatGl.unsupported(CompatFormats.attribs(11)) == null && open(173 + n, 0)) {
         emit();
         if (lateSky) {
            keep();
         }

         if (deferSent == 0 && arc.sceneShadows(words, n)) {
            noteTextures();
            recorded[scope]++;
            if (last != null) {
               CompatFormats.leaveLastVertex(5, last, 0, 1, arrayUpdates, byteNormal127);
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean takesParticles() {
      return full && arc != null && arc.canParticles();
   }

   public static boolean particles(int[] words, int[] records, int at, int ints, ByteBuffer last) {
      if (canReplayGlyphs() && CompatGl.unsupported(CompatFormats.attribs(11)) == null && open(189, ints * 4)) {
         emit();
         if (lateSky) {
            keep();
         }

         if (deferSent == 0 && arc.particles(words, records, at, ints)) {
            noteTextures();
            recorded[scope]++;
            CompatFormats.leaveLastVertex(11, last, 0, 1, arrayUpdates, byteNormal127);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean labelMesh(int mesh, int first, int count, ByteBuffer src) {
      if (!open(172, 0)) {
         return false;
      } else {
         recordMesh(mesh, 12, first, count, src);
         return true;
      }
   }

   public static boolean tryGlyphRange(int mesh, int first, int count, ByteBuffer src) {
      if (mesh > 0 && canReplayGlyphs() && CompatGl.unsupported(CompatFormats.attribs(12)) == null && open(172, 0)) {
         recordMesh(mesh, 12, first, count, src);
         return true;
      } else {
         return false;
      }
   }

   public static void retireMesh(int handle, long epoch) {
      if (handle > 0 && epoch == meshEpoch && arc != null) {
         replayKept(false);
         if (retiredCount == retired.length) {
            flush();
         }

         if (arc.isOpen()) {
            retired[retiredCount++] = handle;
         } else {
            arc.meshRelease(handle);
         }
      }
   }

   private static void drop(String why) {
      dropped[scope]++;
      droppedTotal++;
      dropReasons.merge(SCOPE_NAMES[scope] + ": " + why, 1, Integer::sum);
   }

   private static void approximate(String why) {
      approximatedTotal++;
      approxReasons.merge(SCOPE_NAMES[scope] + ": " + why, 1, Integer::sum);
   }

   public static long droppedTotal() {
      return droppedTotal;
   }

   public static long approximatedTotal() {
      return approximatedTotal;
   }

   public static long clearsTotal() {
      return clearsTotal;
   }

   public static long copiesTotal() {
      return copiesTotal;
   }

   public static String lastDroppedByScope() {
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < 11; i++) {
         if (lastDropped[i] > 0) {
            sb.append(sb.length() > 0 ? " " : "").append(SCOPE_NAMES[i]).append(' ').append(lastDropped[i]);
         }
      }

      return sb.toString();
   }

   public static String takeReasons() {
      if (dropReasons.isEmpty() && approxReasons.isEmpty()) {
         return "";
      } else {
         StringBuilder sb = new StringBuilder();
         dropReasons.entrySet()
            .stream()
            .sorted((x, y) -> y.getValue() - x.getValue())
            .limit(6L)
            .forEach(e -> sb.append(sb.length() > 0 ? "; " : "").append("dropped ").append(e.getKey()).append(" x").append(e.getValue()));
         approxReasons.entrySet()
            .stream()
            .sorted((x, y) -> y.getValue() - x.getValue())
            .limit(4L)
            .forEach(e -> sb.append(sb.length() > 0 ? "; " : "").append("approximated ").append(e.getKey()).append(" x").append(e.getValue()));
         dropReasons.clear();
         approxReasons.clear();
         return sb.toString();
      }
   }

   public static void frameStart() {
      scope = 0;
      scopeDepth = 0;
      if (CompatCat.ON) {
         CompatCat.frameStart();
      }

      kept = false;
      cloudPrepass = false;
      keptDepth = false;
      LateCloudDepth.forget();
      System.arraycopy(recorded, 0, lastRecorded, 0, 11);
      System.arraycopy(glDraws, 0, lastGlDraws, 0, 11);
      System.arraycopy(dropped, 0, lastDropped, 0, 11);
      Arrays.fill(dropped, 0);
      lastPasses = passes;
      frames++;
      if (STATS) {
         for (int i = 0; i < 11; i++) {
            statRecorded = statRecorded + recorded[i];
            statGl = statGl + glDraws[i];
         }

         statPasses = statPasses + passes;
         statFrames++;
         long now = System.nanoTime();
         if (now - statsAt > 10000000000L) {
            logStats(now);
         }
      }

      Arrays.fill(recorded, 0);
      Arrays.fill(glDraws, 0);
      passes = 0;
      if (VERIFY > 0 && frames % VERIFY == 0L && CompatGl.compilingList == 0) {
         List<String> d = CompatSync.compare();
         if (!d.isEmpty()) {
            AetherisClient.LOGGER.warn("[compat] mirror differs from GL at frame start: {}", d);
         }
      }
   }

   private static void logStats(long now) {
      double f = Math.max(1L, statFrames);
      StringBuilder sb = new StringBuilder();
      reasons.entrySet()
         .stream()
         .sorted((x, y) -> y.getValue() - x.getValue())
         .limit(12L)
         .forEach(e -> sb.append(String.format(Locale.ROOT, "%n  %.1f/frame %s", e.getValue().intValue() / f, e.getKey())));
      StringBuilder scopes = new StringBuilder();

      for (int i = 0; i < 11; i++) {
         if (lastRecorded[i] + lastGlDraws[i] > 0) {
            scopes.append(' ').append(SCOPE_NAMES[i]).append(' ').append(lastRecorded[i]).append('/').append(lastRecorded[i] + lastGlDraws[i]);
         }
      }

      int[] lists = CompatLists.counts();
      AetherisClient.LOGGER
         .info(
            String.format(
               Locale.ROOT,
               "[compat] %.0f frames: %.1f draws recorded, %.1f drawn by GL, %.1f passes per frame; last frame recorded/all by scope:%s; lists %d (captured %d, meshes %d); GL fallbacks:%s",
               f,
               statRecorded / f,
               statGl / f,
               statPasses / f,
               scopes,
               lists[0],
               lists[1],
               lists[2],
               sb
            )
         );
      if (!CompatLists.refusals().isEmpty()) {
         AetherisClient.LOGGER.info("[compat] lists not captured: {}", CompatLists.refusals());
      }

      reasons.clear();
      statFrames = 0L;
      statRecorded = 0L;
      statGl = 0L;
      statPasses = 0L;
      statsAt = now;
   }

   public static int frameRecorded() {
      int n = 0;

      for (int v : recorded) {
         n += v;
      }

      return n;
   }

   public static int frameGlDraws() {
      int n = 0;

      for (int v : glDraws) {
         n += v;
      }

      return n;
   }

   public static int framePasses() {
      return passes;
   }

   public static String frameByScope() {
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < 11; i++) {
         if (recorded[i] + glDraws[i] > 0) {
            sb.append(sb.length() > 0 ? " " : "").append(SCOPE_NAMES[i]).append(' ').append(recorded[i]).append('/').append(recorded[i] + glDraws[i]);
         }
      }

      return sb.toString();
   }

   public static String reasons() {
      StringBuilder sb = new StringBuilder();
      reasons.entrySet()
         .stream()
         .sorted((x, y) -> y.getValue() - x.getValue())
         .limit(8L)
         .forEach(e -> sb.append(sb.length() > 0 ? "; " : "").append(e.getKey()).append(" x").append(e.getValue()));
      return sb.toString();
   }

   public static void clearReasons() {
      reasons.clear();
   }

   private static boolean ready() {
      return enabled && arc != null && (SCOPE_MASK & 1 << scope) != 0 && !EntityCapture.MAIN.capturing;
   }

   private static boolean primitiveOk(int prim, int count) {
      switch (prim) {
         case 1:
            return (count & 1) == 0;
         case 2:
         case 3:
            return true;
         case 4:
            return count % 3 == 0;
         case 5:
         case 6:
            return true;
         case 7:
            return (count & 3) == 0;
         default:
            return false;
      }
   }

   private static boolean open(int words, int vertexBytes) {
      ArcCompat a = arc;
      if (a.isOpen()) {
         if (a.room(words, vertexBytes)) {
            return true;
         }

         flush();
      }

      if (a.begin() || full && frameOpener.getAsBoolean() && a.begin()) {
         passes++;
         CompatGl.dirty = 1023;
         tagSent = -1;
         overlaySent = false;
         deferSent = 0;
         refCount = 0;
         refOverflow = false;
         refStamped = RefFast.on();
         if (++refPass == 0) {
            Arrays.fill(refStamps, 0);
            refPass = 1;
         }

         if (!a.room(words, vertexBytes)) {
            flush();
            fallback("draw larger than the ring");
            lastOpenFailure = "frame ring full";
            return false;
         } else {
            return true;
         }
      } else {
         fallback("no pass (other ARC pass open, outside a frame or ring full)");
         lastOpenFailure = "no compat pass (other ARC pass open, no frame or ring full)";
         return false;
      }
   }

   public static long overlayDrawsTotal() {
      return overlayDrawsTotal;
   }

   private static void emitOverlay() {
      boolean on = CompatGl.overlay();
      float[] c = CompatGl.envColor[1];
      float[] sent = overlaySentColor;
      if (on ? !overlaySent || c[0] != sent[0] || c[1] != sent[1] || c[2] != sent[2] || c[3] != sent[3] : overlaySent) {
         int[] w = W;
         w[0] = on ? 1 : 0;

         for (int i = 0; i < 4; i++) {
            sent[i] = on ? c[i] : 0.0F;
            w[1 + i] = Float.floatToRawIntBits(sent[i]);
         }

         arc.group(76, w, 5);
         overlaySent = on;
      }

      if (on) {
         overlayDrawsTotal++;
      }
   }

   public static void labelDigestStart() {
      if (digestOn && EntityAbShot.holdTasks) {
         AetherisClient.LOGGER
            .info(
               "[labels] state digest: labels {} ({} draws), window {} ({} draws), fast {}",
               Long.toHexString(labelsDigest),
               labelsDraws,
               Long.toHexString(digest),
               digestDraws,
               FastLabels.on()
            );
      }

      digestOn = true;
      digest = 0L;
      digestDraws = 0;
   }

   public static void labelDigestEnd() {
      labelsDigest = digest;
      labelsDraws = digestDraws;
   }

   private static void mix(long v) {
      long h = (digest ^ v) * -7046029254386353131L;
      digest = h ^ h >>> 29;
   }

   private static void mixWords(int n) {
      for (int i = 0; i < n; i++) {
         mix(DW[i]);
      }
   }

   private static void mixMatrix(int stack) {
      float[] m = CompatGl.matrix(stack);
      int o = CompatGl.matrixOffset(stack);

      for (int i = 0; i < 16; i++) {
         mix(Float.floatToRawIntBits(m[o + i]));
      }
   }

   private static void digestState(int d) {
      mix(d);
      if ((d & 1) != 0) {
         CompatGl.rasterWords(DW);
         mixWords(14);
      }

      if ((d & 2) != 0) {
         CompatGl.fogWords(DW);
         mixWords(9);
      }

      if ((d & 4) != 0) {
         CompatGl.lightWords(DW);
         mixWords(28);
      }

      if ((d & 8) != 0) {
         CompatGl.currentWords(DW, 0);
         mixWords(11);
      }

      if ((d & 16) != 0) {
         CompatGl.textureWords(DW, 0);
         mixWords(3);
      }

      if ((d & 32) != 0) {
         CompatGl.viewWords(DW, 0);
         mixWords(8);
      }

      if ((d & 64) != 0) {
         mixMatrix(1);
      }

      if ((d & 128) != 0) {
         mixMatrix(0);
      }

      if ((d & 256) != 0) {
         mixMatrix(2);
      }

      if ((d & 512) != 0) {
         mixMatrix(3);
      }
   }

   private static void emit() {
      if (CompatCat.ON) {
         emitTag();
      }

      if (labelRun) {
         labelRun = false;
         CompatGl.dirty |= 153;
      }

      if (full) {
         emitOverlay();
      }

      if (Shaders.inWorld()) {
         Shaders.compatStage(arc, scope, CompatGl.caps, CompatGl.blendSrcRgb, CompatGl.blendDstRgb);
      }

      int d = CompatGl.dirty;
      if (FastLabels.CHECK && digestOn) {
         digestState(d);
      }

      if (d != 0) {
         ArcCompat a = arc;
         int[] w = W;
         if ((d & 1) != 0) {
            CompatGl.rasterWords(w);
            a.group(65, w, 14);
         }

         if ((d & 2) != 0) {
            CompatGl.fogWords(w);
            a.group(66, w, 9);
         }

         if ((d & 4) != 0) {
            CompatGl.lightWords(w);
            a.group(67, w, 28);
         }

         if ((d & 8) != 0) {
            CompatGl.currentWords(w, 0);
            a.group(68, w, 11);
         }

         if ((d & 16) != 0) {
            CompatGl.textureWords(w, 0);
            a.group(69, w, 3);
         }

         if ((d & 32) != 0) {
            CompatGl.viewWords(w, 0);
            a.group(70, w, 8);
         }

         if ((d & 64) != 0) {
            a.matrix(0, CompatGl.matrix(1), CompatGl.matrixOffset(1));
         }

         if ((d & 128) != 0) {
            a.matrix(1, CompatGl.matrix(0), CompatGl.matrixOffset(0));
         }

         if ((d & 256) != 0) {
            a.matrix(2, CompatGl.matrix(2), CompatGl.matrixOffset(2));
         }

         if ((d & 512) != 0) {
            a.matrix(3, CompatGl.matrix(3), CompatGl.matrixOffset(3));
         }

         CompatGl.dirty = 0;
      }
   }

   private static void noteTextures() {
      int caps = CompatGl.caps;
      if ((caps & 1024) != 0) {
         ref(CompatGl.bound[0]);
      }

      if ((caps & 2048) != 0) {
         ref(CompatGl.bound[1]);
      }
   }

   private static void ref(int t) {
      if (RefFast.COUNT) {
         RefFast.calls++;
      }

      if (!refStamped) {
         if (RefFast.COUNT) {
            RefFast.scans++;
         }

         for (int i = 0; i < refCount; i++) {
            if (REFS[i] == t) {
               return;
            }
         }

         if (refCount < REFS.length) {
            REFS[refCount++] = t;
         } else {
            refOverflow = true;
         }
      } else {
         if (t >= 0 && t < 1048576) {
            int[] stamps = refStamps;
            if (t >= stamps.length) {
               refStamps = stamps = Arrays.copyOf(stamps, Integer.highestOneBit(t) << 1);
            }

            stamps[t] = refPass;
         } else {
            refOverflow = true;
         }
      }
   }

   private static boolean referenced(int t) {
      if (refOverflow) {
         return true;
      } else if (!refStamped) {
         for (int i = 0; i < refCount; i++) {
            if (REFS[i] == t) {
               return true;
            }
         }

         return false;
      } else {
         return t >= 0 && t < refStamps.length && refStamps[t] == refPass;
      }
   }

   private static boolean record(int format, int prim, ByteBuffer b, int off, int count) {
      if (!ready()) {
         lastRefusal = "not recording";
         return false;
      } else if (primitiveOk(prim, count)) {
         int attribs = CompatFormats.attribs(format);
         String why = CompatGl.unsupported(attribs);
         if (why == null && prim <= 3 && (CompatGl.exotic & 64) != 0) {
            why = "line smoothing";
         }

         if (why != null) {
            if (!full) {
               fallback(why);
               return false;
            }

            String hard = CompatGl.dropReason(attribs);
            if (hard != null) {
               lastRefusal = hard;
               return false;
            }

            approximate(why);
         }

         int stride = CompatFormats.stride(format);
         if (!open(172, count * stride)) {
            lastRefusal = lastOpenFailure;
            return false;
         } else {
            normalRule(format, arrayNormals);
            emit();
            if (lateSky) {
               keep();
            }

            if (!arc.draw(format, prim, b, off, count, stride)) {
               fallback("ring full");
               lastRefusal = "frame ring full";
               return false;
            } else {
               noteTextures();
               recorded[scope]++;
               if (VERIFY_DRAWS > 0 && ++verifiedDraws % VERIFY_DRAWS == 0L) {
                  CompatSync.checkMatrices(SCOPE_NAMES[scope] + " format " + format);
               }

               if (arrayUpdates != 0 && b != immBuf) {
                  CompatFormats.leaveLastVertex(format, b, off, count, arrayUpdates, byteNormal127);
               }

               return true;
            }
         }
      } else {
         fallback(prim >= 1 && prim <= 7 ? "vertex count" : "points, quad strip or polygon");
         lastRefusal = "primitive or vertex count";
         return false;
      }
   }

   public static int meshCreate(int format, int prim, byte[] data, int count) {
      ArcCompat a = arc;
      int mesh = a == null ? -1 : a.meshCreate(format, prim, data, count);
      if (HUD_KEEP) {
         KeptDraws.meshMade(mesh, format, prim, data);
      }

      return mesh;
   }

   public static void meshRelease(int mesh) {
      ArcCompat a = arc;
      if (a != null && mesh > 0) {
         replayKept(false);
         a.meshRelease(mesh);
      }
   }

   public static boolean drawMeshRange(int mesh, int format, int first, int count, ByteBuffer src) {
      if (!full || count <= 0) {
         return false;
      } else if (ready() && mesh > 0) {
         String why = CompatGl.unsupported(CompatFormats.attribs(format));
         if (why != null) {
            String hard = CompatGl.dropReason(CompatFormats.attribs(format));
            if (hard != null) {
               drop("mesh range: " + hard);
               return false;
            }

            approximate("mesh range: " + why);
         }

         if (!open(172, 0)) {
            drop("mesh range: " + lastOpenFailure);
            return false;
         } else {
            recordMesh(mesh, format, first, count, src);
            return true;
         }
      } else {
         drop("mesh range: not recording");
         return false;
      }
   }

   private static void recordMesh(int mesh, int format, int first, int count, ByteBuffer src) {
      normalRule(format, arrayNormals);
      emit();
      if (lateSky) {
         keep();
      }

      if (FastLabels.CHECK && digestOn) {
         mix(mesh);
         mix(first);
         mix(count);
         digestDraws++;
      }

      arc.drawMesh(mesh, first, count);
      noteTextures();
      recorded[scope]++;
      if (arrayUpdates != 0) {
         if (src != null) {
            CompatFormats.leaveLastVertex(format, src, first * CompatFormats.stride(format), count, arrayUpdates, byteNormal127);
         } else {
            CompatFormats.leaveUnknown(format, arrayUpdates);
         }
      }
   }

   public static boolean tessellator(C_93396801 wr) {
      int count = wr.m_34710145();
      if (count == 0) {
         return false;
      } else {
         int format = CompatFormats.of(wr.m_94117291());
         int prim = wr.m_06051074();
         ByteBuffer b = wr.m_95686520();
         if (CompatGl.compilingList != 0) {
            if (!primitiveOk(prim, count)) {
               CompatLists.arrays(format, 0, b, 0, count);
            } else {
               CompatLists.arrays(format, prim, b, 0, count);
               if (full && CompatGl.compileOnly && CompatGl.compilingList == modelId && modelId < -1) {
                  CompatLists.expectedDraws--;
                  wr.m_21091689();
                  wr.m_69412163();
                  return true;
               }
            }

            return false;
         } else {
            boolean timed = ParticleTime.ON && ParticleTime.recordStart();
            boolean recorded = format != 0 && record(format, prim, b, 0, count);
            if (timed) {
               ParticleTime.recordEnd();
            }

            if (recorded) {
               wr.m_21091689();
               wr.m_69412163();
               return true;
            } else if (full && !EntityCapture.MAIN.capturing) {
               drop(format == 0 ? "vertex format" : lastRefusal);
               wr.m_21091689();
               wr.m_69412163();
               return true;
            } else {
               knownFormat = format;
               knownBuffer = b;
               knownOffset = 0;
               knownCount = count;
               return false;
            }
         }
      }
   }

   public static boolean arrays(int format, int prim, ByteBuffer b, int count) {
      if (count == 0) {
         return false;
      } else if (CompatGl.compilingList != 0) {
         if (!primitiveOk(prim, count)) {
            CompatLists.arrays(format, 0, b, 0, count);
            return false;
         } else {
            CompatLists.arrays(format, prim, b, 0, count);
            if (full && CompatGl.compileOnly && CompatGl.compilingList == modelId && modelId < -1) {
               CompatLists.expectedDraws--;
               return true;
            } else {
               return false;
            }
         }
      } else if (record(format, prim, b, 0, count)) {
         return true;
      } else if (full && !EntityCapture.MAIN.capturing) {
         drop(lastRefusal);
         return true;
      } else {
         return false;
      }
   }

   public static boolean glyphs(ByteBuffer b, int count) {
      if (CompatGl.compilingList != 0) {
         CompatLists.arrays(12, 7, b, 0, count);
         return false;
      } else if (record(12, 7, b, 0, count)) {
         return true;
      } else if (full && !EntityCapture.MAIN.capturing) {
         drop(lastRefusal);
         return true;
      } else {
         knownFormat = 12;
         knownBuffer = b;
         knownOffset = 0;
         knownCount = count;
         return false;
      }
   }

   public static void glDraw() {
      if (CompatGl.compilingList != 0) {
         knownBuffer = null;
         CompatLists.foreignDraw();
      } else if (full) {
         if (!EntityCapture.MAIN.capturing) {
            drop("vertex arrays outside the tessellator");
         }

         knownBuffer = null;
      } else {
         flush();
         glDraws[scope]++;
         if (arrayUpdates != 0) {
            if (knownBuffer != null && knownFormat != 0) {
               CompatFormats.leaveLastVertex(knownFormat, knownBuffer, knownOffset, knownCount, arrayUpdates, byteNormal127);
            } else {
               CompatGl.setCurrentFromVertex(arrayUpdates, null, null, null, null);
            }
         }

         knownBuffer = null;
      }
   }

   public static void glBegin(int mode) {
      if (CompatGl.compilingList != 0) {
         CompatLists.immBegin(mode);
      } else if (full) {
         immBegin(mode);
      } else {
         flush();
         glDraws[scope]++;
      }
   }

   public static void glEnd() {
      if (CompatGl.compilingList != 0) {
         CompatLists.immEnd();
      } else if (immPrim >= 0) {
         immEnd();
      }
   }

   public static void vertex(float x, float y, float z) {
      if (CompatLists.immediate()) {
         CompatLists.immVertex(x, y, z);
      } else if (immPrim >= 0) {
         immVertex(x, y, z);
      }
   }

   public static void vertexOther() {
      if (CompatGl.compilingList != 0) {
         CompatLists.immUnsupported("glVertex4 or glArrayElement");
      } else if (immPrim >= 0) {
         immUnsupported = true;
      }
   }

   private static void immBegin(int mode) {
      switch (mode) {
         case 1:
            immPrim = 1;
            break;
         case 2:
            immPrim = 2;
            break;
         case 3:
            immPrim = 3;
            break;
         case 4:
            immPrim = 4;
            break;
         case 5:
         case 8:
            immPrim = 5;
            break;
         case 6:
         case 9:
            immPrim = 6;
            break;
         case 7:
            immPrim = 7;
            break;
         default:
            immPrim = 0;
      }

      immUnsupported = false;
      immCount = 0;
   }

   private static void immVertex(float x, float y, float z) {
      if ((immCount + 1) * 28 > immBuf.capacity()) {
         ByteBuffer n = ByteBuffer.allocateDirect(immBuf.capacity() * 2).order(ByteOrder.nativeOrder());
         n.put(immBuf.duplicate().position(0).limit(immCount * 28));
         immBuf = n;
      }

      ByteBuffer b = immBuf;
      int p = immCount * 28;
      b.putFloat(p, x).putFloat(p + 4, y).putFloat(p + 8, z);
      b.putFloat(p + 12, CompatGl.texCoord0[0]).putFloat(p + 16, CompatGl.texCoord0[1]);
      float[] c = CompatGl.color;

      for (int k = 0; k < 4; k++) {
         b.put(p + 20 + k, (byte)Math.round(Math.max(0.0F, Math.min(1.0F, c[k])) * 255.0F));
      }

      float[] n = CompatGl.normal;

      for (int k = 0; k < 3; k++) {
         b.put(p + 24 + k, (byte)Math.round(Math.max(-1.0F, Math.min(1.0F, n[k])) * 127.0F));
      }

      b.put(p + 27, (byte)0);
      immCount++;
   }

   private static void immEnd() {
      int prim = immPrim;
      immPrim = -1;
      if (immCount != 0) {
         if (prim != 0 && !immUnsupported) {
            if (!record(8, prim, immBuf, 0, immCount) && !EntityCapture.MAIN.capturing) {
               drop("immediate mode: " + lastRefusal);
            }
         } else {
            drop(prim == 0 ? "immediate-mode points" : "glVertex4 or glArrayElement");
         }
      }
   }

   public static void glClear(int mask) {
      if (full && CompatGl.compilingList == 0) {
         int m = mask & 16640;
         if (m != 0 && enabled && arc != null) {
            if (!open(172, 0)) {
               drop("clear: " + lastOpenFailure);
            } else {
               emit();
               float[] c = CompatGl.clearColor;
               if (arc.clear(m, c[0], c[1], c[2], c[3], CompatGl.clearDepth)) {
                  clearsTotal++;
               } else {
                  drop("clear refused");
               }
            }
         }
      } else {
         barrier();
      }
   }

   public static boolean canPost() {
      ArcCompat a = arc;
      return full && enabled && a != null && a.canPost();
   }

   public static long postsTotal() {
      return postsTotal;
   }

   public static boolean post(float saturation, float contrast, float history, float blur, boolean keep) {
      return post(saturation, contrast, history, blur, keep, 0, 0);
   }

   public static long multisamplesTotal() {
      return multisamplesTotal;
   }

   public static boolean multisample(boolean on) {
      if (!full || !enabled || arc == null || CompatGl.compilingList != 0 || Shaders.active()) {
         return false;
      } else if (!open(172, 0)) {
         drop("multisample: " + lastOpenFailure);
         return false;
      } else if (arc.multisample(on)) {
         multisamplesTotal++;
         return true;
      } else {
         drop("multisample refused");
         return false;
      }
   }

   public static boolean canMotion() {
      ArcCompat a = arc;
      return full && enabled && a != null && a.canMotion();
   }

   public static boolean motion(
      float[] before,
      float[] still,
      float begin,
      float end,
      float longest,
      float amount,
      float centre,
      float centreEdge,
      int samples,
      int sourceWidth,
      int sourceHeight
   ) {
      if (!canMotion() || CompatGl.compilingList != 0) {
         return false;
      } else if (!open(172, 0)) {
         drop("motion: " + lastOpenFailure);
         return false;
      } else if (arc.motion(before, still, begin, end, longest, amount, centre, centreEdge, samples, sourceWidth, sourceHeight)) {
         motionsTotal++;
         return true;
      } else {
         drop("motion refused");
         return false;
      }
   }

   public static boolean frames(FrameMix mix, float amount, float centre, float centreEdge, int sourceWidth, int sourceHeight) {
      if (!canMotion() || CompatGl.compilingList != 0) {
         return false;
      } else if (!open(172, 0)) {
         drop("frames: " + lastOpenFailure);
         return false;
      } else if (arc.frames(mix.fresh, mix.add, mix.keep, mix.slot, mix.open, mix.kept, amount, centre, centreEdge, sourceWidth, sourceHeight)) {
         framesTotal++;
         return true;
      } else {
         drop("frames refused");
         return false;
      }
   }

   public static boolean post(float saturation, float contrast, float history, float blur, boolean keep, int sourceWidth, int sourceHeight) {
      if (!canPost() || CompatGl.compilingList != 0) {
         return false;
      } else if (!open(172, 0)) {
         drop("post: " + lastOpenFailure);
         return false;
      } else if (arc.post(saturation, contrast, history, blur, keep, sourceWidth, sourceHeight)) {
         postsTotal++;
         return true;
      } else {
         drop("post refused");
         return false;
      }
   }

   public static void glCopyTexSubImage2D(int target, int level, int xoffset, int yoffset, int x, int y, int width, int height) {
      if (!full || CompatGl.compilingList != 0) {
         barrier();
      } else if (target != 3553 || CompatGl.activeUnit >= 4 || !enabled || arc == null) {
         drop("copy to a non-2D target");
      } else if (!open(172, 0)) {
         drop("copy: " + lastOpenFailure);
      } else {
         if (arc.copy(CompatGl.bound[CompatGl.activeUnit], level, xoffset, yoffset, x, y, width, height)) {
            copiesTotal++;
         } else {
            drop("copy refused");
         }
      }
   }

   public static boolean callList(int id) {
      if (CompatGl.compilingList != 0) {
         CompatLists.nestedCall(id);
         if (!CompatGl.compileOnly) {
            CompatLists.replay(id);
         }

         return false;
      } else {
         CompatLists.Entry e = CompatLists.get(id);
         if (e != null && e.captured && drawList(e)) {
            return true;
         } else if (full) {
            if (e != null && !EntityCapture.MAIN.capturing && !"no geometry".equals(e.why)) {
               drop(e.captured ? "list: " + lastRefusal : "list not captured: " + e.why);
            }

            CompatLists.replay(id);
            return true;
         } else {
            flush();
            glDraws[scope]++;
            CompatLists.replay(id);
            return false;
         }
      }
   }

   public static void callLists(IntBuffer ids) {
      if (CompatGl.compilingList != 0) {
         for (int i = ids.position(); i < ids.limit(); i++) {
            CompatLists.nestedCall(ids.get(i));
         }

         if (CompatGl.compileOnly) {
            return;
         }
      } else if (full) {
         if (!EntityCapture.MAIN.capturing) {
            drop("glCallLists");
         }
      } else {
         flush();
         glDraws[scope]++;
      }

      CompatLists.replayAll(ids);
   }

   private static boolean drawList(CompatLists.Entry e) {
      if (!ready()) {
         lastRefusal = "not recording";
         return false;
      } else {
         int[] formats = e.segFormats;
         int segs = formats.length;

         for (int format : formats) {
            int attribs = CompatFormats.attribs(format);
            String why = CompatGl.unsupported(attribs);
            if (why != null) {
               if (!full) {
                  fallback("list: " + why);
                  return false;
               }

               String hard = CompatGl.dropReason(attribs);
               if (hard != null) {
                  lastRefusal = hard;
                  return false;
               }

               approximate("list: " + why);
            }
         }

         if (!CompatLists.makeMeshes(e, arc)) {
            fallback("list mesh");
            lastRefusal = "list mesh";
            return false;
         } else if (!open(segs * 172, 0)) {
            lastRefusal = lastOpenFailure;
            return false;
         } else {
            boolean was = CompatGl.replaying;
            CompatGl.replaying = true;

            try {
               CompatLists.Seg[] segAt = e.segAt;
               Runnable[] callAt = e.callAt;

               for (int i = 0; i < segAt.length; i++) {
                  CompatLists.Seg s = segAt[i];
                  if (s != null) {
                     normalRule(s.format, listNormals);
                     emit();
                     if (lateSky) {
                        keep();
                     }

                     arc.drawMesh(s.mesh, 0, s.count);
                     noteTextures();
                     if (VERIFY_DRAWS > 0 && ++verifiedDraws % VERIFY_DRAWS == 0L) {
                        CompatSync.checkMatrices(SCOPE_NAMES[scope] + " list " + e.id);
                     }
                  } else {
                     callAt[i].run();
                  }
               }
            } finally {
               CompatGl.replaying = was;
            }

            recorded[scope]++;
            return true;
         }
      }
   }

   static void listLastVertex(int format, CompatLists.Seg s) {
      if (listUpdates != 0) {
         if (s.data == null) {
            CompatFormats.leaveUnknown(format, listUpdates);
         } else {
            CompatFormats.leaveLastVertex(format, ByteBuffer.wrap(s.data).order(ByteOrder.nativeOrder()), 0, s.count, listUpdates, byteNormal127);
         }
      }
   }

   static void foreignListDraw() {
      if (listUpdates != 0) {
         CompatGl.setCurrentFromVertex(listUpdates, null, null, null, null);
      }
   }

   public static void newList(int id, int mode) {
      flush();
      CompatLists.begin(id, mode);
   }

   public static void endList() {
      CompatLists.end();
   }

   public static void deleteLists(int first, int range) {
      if (CompatLists.hasMeshes(first, range)) {
         flush();
      }

      for (int i = 0; i < range; i++) {
         CompatLists.release(first + i);
      }
   }

   public static void barrier() {
      if (CompatGl.compilingList == 0) {
         flush();
      }
   }

   public static void textureChange() {
      replayKept(false);
      ArcCompat a = arc;
      if (a != null && a.isOpen()) {
         int u = CompatGl.activeUnit;
         if (u >= 4 || referenced(CompatGl.bound[u])) {
            flush();
         }
      }
   }

   public static void deleteTexture(int name) {
      if (HUD_KEEP) {
         HudKeep.changed();
      }

      TileKeep.changed();
      replayKept(false);
      ArcCompat a = arc;
      if (a != null && a.isOpen() && referenced(name)) {
         flush();
      }

      CompatGl.deleteTexture(name);
      if (CompatGl.glOff) {
         TextureMirror.deletedAtGl(name);
      }
   }

   private static void keep() {
      if (lateSky && !Shaders.active()) {
         int m = 0;
         if (lateSkyAbOff) {
            replayKept(false);
         } else if (scope == 4) {
            m = 1;
         } else if (scope == 9 && kept) {
            int mask = 3932160;
            boolean lateDepth = LateCloudDepth.wanted();
            if ((CompatGl.caps & mask) == 0) {
               cloudPrepass = true;
               if (lateDepth) {
                  m = 4;
               }
            } else {
               m = cloudPrepass ? 2 : (lateDepth ? 5 : 3);
            }
         } else if (kept && scope != 9) {
            replayKept(false);
         }

         if (m != deferSent && (m >= 4 ? arc.defer(m, LateCloudDepth.bottom()) : arc.defer(m))) {
            deferSent = m;
         }

         if (deferSent != 0) {
            kept = true;
         }

         if (deferSent == 4 || deferSent == 5) {
            keptDepth = true;
            LateCloudDepth.noteProjection(CompatGl.matrix(1), CompatGl.matrixOffset(1));
         }
      }
   }

   public static boolean cloudsKept() {
      return kept;
   }

   public static boolean keptCloudDepth() {
      return keptDepth;
   }

   public static void replayKeptDepth() {
      if (keptDepth) {
         keptDepth = false;
         LateCloudDepth.forget();
         if (open(4, 0) && arc.replayDepth()) {
            LateCloudDepth.earlyFrames++;
         }
      }
   }

   public static void replayKept() {
      replayKept(true);
   }

   private static void replayKept(boolean late) {
      LateCloudDepth.forget();
      if (kept) {
         kept = false;
         cloudPrepass = false;
         if (keptDepth) {
            keptDepth = false;
            if (late) {
               LateCloudDepth.lateFrames++;
            }
         }

         if (open(4, 0) && arc.replay()) {
            if (late) {
               keptReplays++;
            } else {
               keptEarly++;
            }
         }
      }
   }

   private static void beforePass(int what) {
      if (kept && (what != 2 || !opaqueTerrainNext)) {
         replayKept(false);
      }
   }

   public static long[] lateSkyReplays() {
      return new long[]{keptReplays, keptEarly};
   }

   public static String finishLateSkyRow() {
      String f = "," + (lateSkyAbOff ? 0 : 1) + "," + (keptReplays - rowLate) + "," + (keptEarly - rowEarly);
      rowLate = keptReplays;
      rowEarly = keptEarly;
      lateSkyRow = lateSkyRow + 1 & 7;
      lateSkyAbOff = (150 >>> lateSkyRow & 1) == 0;
      return f;
   }

   static void keptDraws(int n) {
      recorded[scope] = recorded[scope] + n;
      passes++;
   }

   static int append(KeptPasses k, int same) {
      if (ready() && k.valid() && k.inline && !CompatCat.ON && !Shaders.inWorld() && !CompatGl.overlay() && open(k.wordCount, k.vertexBytes + k.align)) {
         if (labelRun) {
            labelRun = false;
            CompatGl.dirty |= 153;
         }

         emitOverlay();
         if (lateSky) {
            keep();
         }

         int dirty = CompatGl.dirty;
         if (HudKeep.CHECK && HudKeep.comparing()) {
            KeptDraws.appendsAt(arc.openWords());
         }

         if (!arc.appendKept(k, dirty, same)) {
            return -1;
         } else {
            for (int i = 0; i < k.textureCount; i++) {
               ref(k.textures[i]);
            }

            recorded[scope] = recorded[scope] + k.draws;
            return dirty;
         }
      } else {
         return -1;
      }
   }

   public static void flush() {
      ArcCompat a = arc;
      if (a != null && a.isOpen()) {
         CompatGl.handbackWords(W);
         a.end(W);

         while (retiredCount > 0) {
            a.meshRelease(retired[--retiredCount]);
         }
      }
   }
}
