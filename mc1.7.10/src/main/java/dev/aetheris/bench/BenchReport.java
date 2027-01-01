package dev.aetheris.bench;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class BenchReport {
   public String scene;
   public String timestamp;
   public int warmupSeconds;
   public int durationSeconds;
   public int renderDistance;
   public String resolution;
   public String glRenderer;
   public String glVersion;
   public String javaVersion;
   public List<String> jvmArgs;
   public boolean perfMixinsEnabled;
   public List<String> activeOpts;
   public boolean sceneVerified;
   public String clientVersion;
   public String minecraftVersion;
   public int droppedFrames;
   public FrameStats.Summary stats;
   public String framesCountedBy = "game-loop";
   public long presents = -1L;
   public double presentSeconds;
   public String presentDefer;
   public double swapUsPerPresent = -1.0;
   public double fenceWaitUsPerFrame = -1.0;
   public long blitSkippedFrames = -1L;
   public long postponedPresents = -1L;
   public long vignetteSkippedFrames = -1L;
   public FrameStats.Summary gpuTimestampStats;
   public String arcBackend;
   public String arcDescription;
   public long arcFrames;
   public double arcCpuUsPerFrame;
   public double arcNativeCpuUsPerFrame;
   public double arcGpuPassUsPerFrame = -1.0;
   public double arcGpuFrameUsPerFrame = -1.0;
   public long arcGpuFrames;
   public long arcGpuMissed;
   public long arcRingWaits;
   public long arcDraws;
   public long arcQuads;
   public long arcDroppedQuads;
   public long arcHudFallbacks;
   public double[] arcNativeBreakdownUs;
   public boolean arcTerrain;
   public String arcTerrainPath;
   public double arcTerrainJavaUsPerFrame;
   public double arcTerrainNativeUsPerFrame;
   public double arcTerrainGpuUsPerFrame = -1.0;
   public double arcTerrainCmdsPerFrame;
   public double arcTerrainCallsPerFrame;
   public double arcTerrainQuadsPerFrame;
   public double arcTerrainRebuildsPerFrame;
   public long arcMeshBuilds;
   public double arcMeshBuildUsAvg;
   public long arcMeshCommits;
   public double arcMeshCommitUsAvg;
   public double arcMeshUploadMiB;
   public double arcArenaUsedMiB;
   public double arcArenaCapacityMiB;
   public long arcMeshesLive;
   public boolean arcTileBake;
   public double arcTileBakedPerFrame;
   public double arcTileVanillaPerFrame;
   public double arcTileJavaUsPerFrame;
   public long arcTileSectionBakes;
   public double arcTileBakeUsAvg;
   public long arcTileBakedTes;
   public boolean arcEntity;
   public double arcEntityCapturedPerFrame;
   public double arcEntityVanillaPerFrame;
   public double arcEntityAbortsPerFrame;
   public double arcTileSkullsPerFrame;
   public double arcTileAbortsPerFrame;
   public double arcTilePassesPerFrame;
   public double arcEntityInstancesPerFrame;
   public double arcEntityDrawsPerFrame;
   public double arcEntityJavaUsPerFrame;
   public double arcEntityNativeUsPerFrame;
   public double arcEntityGpuUsPerFrame = -1.0;
   public long arcEntityModels;
   public double arcEntityModelMiB;
   public String arcEntityMode;
   public double arcEntityInViewPerFrame;
   public double arcEntitySkippedPerFrame;
   public double arcEntityBlockEntitiesSkippedPerFrame;
   public double arcEntityShadowsSkippedPerFrame;
   public double arcEntityLoopUsPerFrame;
   public String texMirror;
   public double texMirrorUploadsPerSec;
   public double texMirrorUploadKiBPerSec;
   public double texMirrorJavaUsPerFrame;
   public double texMirrorNativeUsPerFrame;
   public double texMirrorJavaUsPerSec;
   public long texMirrorGlOffUploads;
   public double texMirrorResyncMs;
   public long texMirrorTextures;
   public double texMirrorMiB;

   public JsonObject toJson() {
      JsonObject o = new JsonObject();
      o.addProperty("scene", this.scene);
      o.addProperty("timestamp", this.timestamp);
      o.addProperty("avgFps", round(this.stats.avgFps, 2));
      o.addProperty("low1Fps", round(this.stats.low1Fps, 2));
      o.addProperty("low01Fps", round(this.stats.low01Fps, 2));
      o.addProperty("frames", this.stats.frames);
      o.addProperty("recordedSeconds", round(this.stats.totalSeconds, 3));
      o.addProperty("p50FrameMs", round(this.stats.p50Ms, 4));
      o.addProperty("p95FrameMs", round(this.stats.p95Ms, 4));
      o.addProperty("p99FrameMs", round(this.stats.p99Ms, 4));
      o.addProperty("p999FrameMs", round(this.stats.p999Ms, 4));
      o.addProperty("minFrameMs", round(this.stats.minFrameMs, 4));
      o.addProperty("maxFrameMs", round(this.stats.maxFrameMs, 4));
      o.addProperty("droppedFrames", this.droppedFrames);
      o.addProperty("framesCountedBy", this.framesCountedBy);
      o.addProperty("presents", this.presents);
      if (this.presents >= 0L && this.presentSeconds > 0.0) {
         o.addProperty("presentsPerSec", round(this.presents / this.presentSeconds, 2));
      }

      if (this.presentDefer != null) {
         JsonObject pd = new JsonObject();
         pd.addProperty("policy", this.presentDefer);
         pd.addProperty("swapUsPerPresent", round(this.swapUsPerPresent, 2));
         pd.addProperty("fenceWaitUsPerFrame", round(this.fenceWaitUsPerFrame, 3));
         if (this.blitSkippedFrames >= 0L) {
            pd.addProperty("blitSkippedFrames", this.blitSkippedFrames);
         }

         if (this.postponedPresents >= 0L) {
            pd.addProperty("postponedPresents", this.postponedPresents);
         }

         o.add("presentDefer", pd);
      }

      if (this.vignetteSkippedFrames >= 0L) {
         o.addProperty("vignetteSkippedFrames", this.vignetteSkippedFrames);
      }

      if (this.gpuTimestampStats != null) {
         JsonObject g = new JsonObject();
         g.addProperty("frames", this.gpuTimestampStats.frames);
         g.addProperty("avgFps", round(this.gpuTimestampStats.avgFps, 2));
         g.addProperty("low1Fps", round(this.gpuTimestampStats.low1Fps, 2));
         g.addProperty("low01Fps", round(this.gpuTimestampStats.low01Fps, 2));
         g.addProperty("p99FrameMs", round(this.gpuTimestampStats.p99Ms, 4));
         o.add("gpuTimestamps", g);
      }

      o.addProperty("warmupSeconds", this.warmupSeconds);
      o.addProperty("durationSeconds", this.durationSeconds);
      o.addProperty("renderDistance", this.renderDistance);
      o.addProperty("resolution", this.resolution);
      o.addProperty("glRenderer", this.glRenderer);
      o.addProperty("glVersion", this.glVersion);
      o.addProperty("javaVersion", this.javaVersion);
      JsonArray args = new JsonArray();
      if (this.jvmArgs != null) {
         for (String a : this.jvmArgs) {
            args.add(new JsonPrimitive(a));
         }
      }

      o.add("jvmArgs", args);
      o.addProperty("perfMixinsEnabled", this.perfMixinsEnabled);
      JsonArray opts = new JsonArray();
      if (this.activeOpts != null) {
         for (String a : this.activeOpts) {
            opts.add(new JsonPrimitive(a));
         }
      }

      o.add("activeOpts", opts);
      o.addProperty("sceneVerified", this.sceneVerified);
      o.addProperty("clientVersion", this.clientVersion);
      o.addProperty("minecraftVersion", this.minecraftVersion);
      if (this.arcBackend != null) {
         JsonObject arc = new JsonObject();
         arc.addProperty("backend", this.arcBackend);
         arc.addProperty("description", this.arcDescription);
         arc.addProperty("frames", this.arcFrames);
         arc.addProperty("cpuUsPerFrame", round(this.arcCpuUsPerFrame, 3));
         arc.addProperty("nativeCpuUsPerFrame", round(this.arcNativeCpuUsPerFrame, 3));
         arc.addProperty("gpuPassUsPerFrame", round(this.arcGpuPassUsPerFrame, 3));
         arc.addProperty("gpuFrameSpanUsPerFrame", round(this.arcGpuFrameUsPerFrame, 3));
         arc.addProperty("gpuFrames", this.arcGpuFrames);
         arc.addProperty("gpuMissed", this.arcGpuMissed);
         arc.addProperty("ringWaits", this.arcRingWaits);
         arc.addProperty("draws", this.arcDraws);
         arc.addProperty("quads", this.arcQuads);
         arc.addProperty("droppedQuads", this.arcDroppedQuads);
         arc.addProperty("hudFallbacks", this.arcHudFallbacks);
         if (this.arcNativeBreakdownUs != null && this.arcNativeBreakdownUs.length == 5) {
            JsonObject b = new JsonObject();
            b.addProperty("acquire", round(this.arcNativeBreakdownUs[0], 3));
            b.addProperty("collect", round(this.arcNativeBreakdownUs[1], 3));
            b.addProperty("begin", round(this.arcNativeBreakdownUs[2], 3));
            b.addProperty("submit", round(this.arcNativeBreakdownUs[3], 3));
            b.addProperty("end", round(this.arcNativeBreakdownUs[4], 3));
            arc.add("nativeCpuUsPerFrameBreakdown", b);
         }

         if (this.arcTerrain) {
            JsonObject t = new JsonObject();
            t.addProperty("path", this.arcTerrainPath);
            t.addProperty("javaUsPerFrame", round(this.arcTerrainJavaUsPerFrame, 3));
            t.addProperty("nativeUsPerFrame", round(this.arcTerrainNativeUsPerFrame, 3));
            t.addProperty("gpuUsPerFrame", round(this.arcTerrainGpuUsPerFrame, 3));
            t.addProperty("cmdsPerFrame", round(this.arcTerrainCmdsPerFrame, 1));
            t.addProperty("callsPerFrame", round(this.arcTerrainCallsPerFrame, 1));
            t.addProperty("quadsPerFrame", round(this.arcTerrainQuadsPerFrame, 0));
            t.addProperty("rebuildsPerFrame", round(this.arcTerrainRebuildsPerFrame, 3));
            t.addProperty("meshBuilds", this.arcMeshBuilds);
            t.addProperty("meshBuildUsAvg", round(this.arcMeshBuildUsAvg, 2));
            t.addProperty("meshCommits", this.arcMeshCommits);
            t.addProperty("meshCommitUsAvg", round(this.arcMeshCommitUsAvg, 2));
            t.addProperty("meshUploadMiB", round(this.arcMeshUploadMiB, 2));
            t.addProperty("arenaUsedMiB", round(this.arcArenaUsedMiB, 2));
            t.addProperty("arenaCapacityMiB", round(this.arcArenaCapacityMiB, 2));
            t.addProperty("meshesLive", this.arcMeshesLive);
            if (this.arcTileBake) {
               JsonObject te = new JsonObject();
               te.addProperty("bakedPerFrame", round(this.arcTileBakedPerFrame, 1));
               te.addProperty("vanillaPerFrame", round(this.arcTileVanillaPerFrame, 1));
               te.addProperty("javaUsPerFrame", round(this.arcTileJavaUsPerFrame, 3));
               te.addProperty("sectionBakes", this.arcTileSectionBakes);
               te.addProperty("sectionBakeUsAvg", round(this.arcTileBakeUsAvg, 2));
               te.addProperty("bakedBlockEntities", this.arcTileBakedTes);
               t.add("blockEntities", te);
            }

            arc.add("terrain", t);
         }

         if (this.arcEntity) {
            JsonObject e = new JsonObject();
            e.addProperty("capturedPerFrame", round(this.arcEntityCapturedPerFrame, 1));
            e.addProperty("vanillaPerFrame", round(this.arcEntityVanillaPerFrame, 1));
            e.addProperty("abortsPerFrame", round(this.arcEntityAbortsPerFrame, 2));
            e.addProperty("tileSkullsPerFrame", round(this.arcTileSkullsPerFrame, 1));
            e.addProperty("tileAbortsPerFrame", round(this.arcTileAbortsPerFrame, 2));
            e.addProperty("tilePassesPerFrame", round(this.arcTilePassesPerFrame, 2));
            e.addProperty("instancesPerFrame", round(this.arcEntityInstancesPerFrame, 1));
            e.addProperty("drawsPerFrame", round(this.arcEntityDrawsPerFrame, 1));
            e.addProperty("javaUsPerFrame", round(this.arcEntityJavaUsPerFrame, 3));
            e.addProperty("nativeUsPerFrame", round(this.arcEntityNativeUsPerFrame, 3));
            e.addProperty("gpuUsPerFrame", round(this.arcEntityGpuUsPerFrame, 3));
            e.addProperty("models", this.arcEntityModels);
            e.addProperty("modelMiB", round(this.arcEntityModelMiB, 2));
            if (this.arcEntityMode != null) {
               e.addProperty("mode", this.arcEntityMode);
               e.addProperty("inViewPerFrame", round(this.arcEntityInViewPerFrame, 1));
               e.addProperty("skippedPerFrame", round(this.arcEntitySkippedPerFrame, 1));
               e.addProperty("blockEntitiesSkippedPerFrame", round(this.arcEntityBlockEntitiesSkippedPerFrame, 1));
               e.addProperty("shadowsSkippedPerFrame", round(this.arcEntityShadowsSkippedPerFrame, 1));
               e.addProperty("loopUsPerFrame", round(this.arcEntityLoopUsPerFrame, 3));
            }

            arc.add("entity", e);
         }

         o.add("arc", arc);
      }

      if (this.texMirror != null) {
         JsonObject t = new JsonObject();
         t.addProperty("description", this.texMirror);
         t.addProperty("uploadsPerSec", round(this.texMirrorUploadsPerSec, 1));
         t.addProperty("uploadKiBPerSec", round(this.texMirrorUploadKiBPerSec, 1));
         t.addProperty("javaUsPerFrame", round(this.texMirrorJavaUsPerFrame, 3));
         t.addProperty("nativeUsPerFrame", round(this.texMirrorNativeUsPerFrame, 3));
         t.addProperty("javaUsPerSec", round(this.texMirrorJavaUsPerSec, 1));
         t.addProperty("glOffUploads", this.texMirrorGlOffUploads);
         t.addProperty("resyncMs", round(this.texMirrorResyncMs, 3));
         t.addProperty("textures", this.texMirrorTextures);
         t.addProperty("MiB", round(this.texMirrorMiB, 2));
         o.add("texMirror", t);
      }

      o.addProperty("definitions", "low1Fps/low01Fps = average FPS over the slowest 1% / 0.1% of frames; p* = nearest-rank percentile of frame time");
      return o;
   }

   public String toJsonString() {
      Gson gson = new GsonBuilder().setPrettyPrinting().create();
      return gson.toJson((JsonElement)this.toJson());
   }

   public void write(Path file) throws IOException {
      Files.createDirectories(file.getParent());

      try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
         w.write(this.toJsonString());
      }
   }

   public String summaryLine() {
      String line = String.format(
         "scene=%s avg=%.1f fps  1%%low=%.1f  0.1%%low=%.1f  p50=%.3f ms  p99=%.3f ms  frames=%d",
         this.scene,
         this.stats.avgFps,
         this.stats.low1Fps,
         this.stats.low01Fps,
         this.stats.p50Ms,
         this.stats.p99Ms,
         this.stats.frames
      );
      line = line + "  counted=" + this.framesCountedBy;
      if (this.presents >= 0L && this.presentSeconds > 0.0) {
         line = line + String.format("  presents/s=%.1f", this.presents / this.presentSeconds);
      }

      if (this.gpuTimestampStats != null) {
         line = line + String.format("  gpuTs avg=%.1f 1%%low=%.1f", this.gpuTimestampStats.avgFps, this.gpuTimestampStats.low1Fps);
      }

      if (this.arcBackend != null) {
         line = line + String.format("  arc=%s cpu=%.2f us gpuPass=%.2f us", this.arcBackend, this.arcCpuUsPerFrame, this.arcGpuPassUsPerFrame);
         if (this.arcTerrain) {
            line = line
               + String.format(
                  "  terrain: java=%.1f us native=%.1f us gpu=%.1f us calls=%.0f",
                  this.arcTerrainJavaUsPerFrame,
                  this.arcTerrainNativeUsPerFrame,
                  this.arcTerrainGpuUsPerFrame,
                  this.arcTerrainCallsPerFrame
               );
         }
      }

      return line;
   }

   private static double round(double v, int decimals) {
      double f = Math.pow(10.0, decimals);
      return Math.round(v * f) / f;
   }
}
