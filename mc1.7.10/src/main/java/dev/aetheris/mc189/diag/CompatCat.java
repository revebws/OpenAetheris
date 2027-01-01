package dev.aetheris.mc189.diag;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.PerfConfig;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Locale;

public final class CompatCat {
   public static final boolean ON = PerfConfig.bool("aetheris.diag.compatcat", false);
   public static final int SCOPE_BASE = 1;
   public static final int GUI_HOTBAR = 12;
   public static final int GUI_STATS = 13;
   public static final int GUI_EXP = 14;
   public static final int GUI_SIDEBAR = 15;
   public static final int GUI_CHAT = 16;
   public static final int GUI_TABLIST = 17;
   public static final int GUI_BOSS = 18;
   public static final int GUI_HUD = 19;
   public static final int ENT_PLAYER = 20;
   public static final int ENT_ARMORSTAND = 21;
   public static final int ENT_LIVING = 22;
   public static final int ENT_ITEM = 23;
   public static final int ENT_ITEMFRAME = 24;
   public static final int ENT_OTHER = 25;
   public static final int ENT_SHADOW = 26;
   public static final int ENT_LABELS = 27;
   public static final int ENT_FIRE = 28;
   public static final int TE_SIGN = 29;
   public static final int TE_SKULL = 30;
   public static final int TE_BANNER = 31;
   public static final int TE_CHEST = 32;
   public static final int TE_OTHER = 33;
   public static final int CLOUD_DEPTH = 34;
   public static final int CLOUD_COLOUR = 38;
   public static final int CLOUD_FAST = 42;
   public static final int COUNT = 43;
   static final String[] NAMES = new String[]{
      "pass",
      "other",
      "gui",
      "screen",
      "hand",
      "sky",
      "particles",
      "weather",
      "selection",
      "entities",
      "clouds",
      "blockentities",
      "gui.hotbar",
      "gui.stats",
      "gui.exp",
      "gui.sidebar",
      "gui.chat",
      "gui.tablist",
      "gui.boss",
      "gui.hud",
      "ent.player",
      "ent.armorstand",
      "ent.living",
      "ent.item",
      "ent.itemframe",
      "ent.other",
      "ent.shadow",
      "ent.labels",
      "ent.fire",
      "te.sign",
      "te.skull",
      "te.banner",
      "te.chest",
      "te.other",
      "clouds.depth.bottom",
      "clouds.depth.top",
      "clouds.depth.x",
      "clouds.depth.z",
      "clouds.colour.bottom",
      "clouds.colour.top",
      "clouds.colour.x",
      "clouds.colour.z",
      "clouds.fast"
   };
   private static final int MAX = 32;
   private static final int[] stack = new int[32];
   private static final int[] stackScope = new int[32];
   private static int depth;
   public static int entity;
   public static int blockEntity;
   private static BufferedWriter out;
   private static boolean failed;
   private static long[] last;
   private static long lastFrames = -1L;

   private CompatCat() {
   }

   public static void push(int cat, int scopeDepth) {
      if (depth < 32) {
         stack[depth] = cat;
         stackScope[depth] = scopeDepth;
      }

      depth++;
   }

   public static void pop() {
      if (depth > 0) {
         depth--;
      }
   }

   public static void leaveScope(int scopeDepth) {
      while (depth > 0 && (depth > 32 || stackScope[depth - 1] >= scopeDepth)) {
         depth--;
      }
   }

   public static void frameStart() {
      depth = 0;
      entity = 0;
      blockEntity = 0;
   }

   public static int tag(int scope, int scopeDepth, int entitiesScope, int blockEntitiesScope) {
      if (depth > 0 && depth <= 32 && stackScope[depth - 1] == scopeDepth) {
         return stack[depth - 1];
      } else if (scope == entitiesScope && entity != 0) {
         return entity;
      } else {
         return scope == blockEntitiesScope && blockEntity != 0 ? blockEntity : 1 + scope;
      }
   }

   public static void row(ArcRenderer r) {
      if (r != null && !failed) {
         ArcCompat c = r.compat();
         long[] s = c == null ? null : c.tagStats();
         long frames = r.stats().frames;
         if (s == null) {
            failed = true;
            AetherisClient.LOGGER.warn("[compatcat] the ARC library has no arc_compat_tag_stats");
         } else {
            long[] o = last;
            long of = lastFrames;
            last = s;
            lastFrames = frames;
            if (o != null && frames > of) {
               try {
                  if (out == null) {
                     String base = System.getProperty("aetheris.diag.out", System.getProperty("aetheris.fpslog", "compatcat"));
                     out = Files.newBufferedWriter(Paths.get(base.trim() + ".compatcat.csv"), StandardCharsets.UTF_8);
                     out.write("unix_ms,frames,tag,name,us_per_frame,draws_per_frame,api_draws_per_frame,backend_us,build_us\n");
                  }

                  double f = frames - of;
                  long now = System.currentTimeMillis();
                  StringBuilder sb = new StringBuilder();

                  for (int t = 0; t < 48; t++) {
                     int k = t * 5;
                     long ns = s[k] - o[k];
                     if (ns != 0L) {
                        sb.append(now)
                           .append(',')
                           .append(frames - of)
                           .append(',')
                           .append(t)
                           .append(',')
                           .append(t < NAMES.length ? NAMES[t] : "tag" + t)
                           .append(
                              String.format(
                                 Locale.ROOT,
                                 ",%.1f,%.2f,%.2f,%.1f,%.1f%n",
                                 ns / 1000.0 / f,
                                 (s[k + 1] - o[k + 1]) / f,
                                 (s[k + 2] - o[k + 2]) / f,
                                 (s[k + 3] - o[k + 3]) / 1000.0 / f,
                                 (s[k + 4] - o[k + 4]) / 1000.0 / f
                              )
                           );
                     }
                  }

                  out.write(sb.toString());
                  out.flush();
               } catch (IOException var17) {
                  failed = true;
                  AetherisClient.LOGGER.error("[compatcat] cannot write the category file", var17);
               }
            }
         }
      }
   }
}
