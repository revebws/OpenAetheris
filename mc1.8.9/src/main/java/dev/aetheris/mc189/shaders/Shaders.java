package dev.aetheris.mc189.shaders;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.arc.api.ArcGlsl;
import dev.aetheris.arc.api.ArcShaders;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RendererChoice;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcEntityBridge;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.arc.RendererStatus;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.mixin.MinecraftModelsAccessor;
import dev.aetheris.mc189.perf.items.ItemLists;
import dev.aetheris.mc189.perf.mixin.arcterrain.EntityRendererFogAccessor;
import dev.aetheris.replay.LookChoice;
import dev.aetheris.replay.RecordingStore;
import dev.aetheris.shaders.BiomeNames;
import dev.aetheris.shaders.CompileMarker;
import dev.aetheris.shaders.CustomUniforms;
import dev.aetheris.shaders.FrameLayout;
import dev.aetheris.shaders.GlslCache;
import dev.aetheris.shaders.IdMap;
import dev.aetheris.shaders.PackBlob;
import dev.aetheris.shaders.PackCompiler;
import dev.aetheris.shaders.PackConfig;
import dev.aetheris.shaders.PackProperties;
import dev.aetheris.shaders.PackReport;
import dev.aetheris.shaders.PackTextures;
import dev.aetheris.shaders.ShaderChoice;
import dev.aetheris.shaders.ShaderOptions;
import dev.aetheris.shaders.ShaderPack;
import dev.aetheris.shaders.ShaderSettings;
import dev.aetheris.shaders.ShaderSource;
import dev.aetheris.shaders.StandardUniforms;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_93396801;
import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLUtil;
import org.lwjgl.opengl.GL11;

public final class Shaders {
   static final int BASIC = 0;
   static final int TEXTURED = 1;
   static final int TEXTURED_LIT = 2;
   static final int SKYBASIC = 3;
   static final int SKYTEXTURED = 4;
   static final int CLOUDS = 5;
   static final int TERRAIN = 6;
   static final int DAMAGEDBLOCK = 7;
   static final int BLOCK = 8;
   static final int BEACONBEAM = 9;
   static final int ITEM = 10;
   static final int ENTITIES = 11;
   static final int ARMOR_GLINT = 12;
   static final int SPIDEREYES = 13;
   static final int HAND = 14;
   static final int WEATHER = 15;
   static final int WATER = 16;
   static final int HAND_WATER = 17;
   static final int SHADOW = 18;
   static final int SLOTS = 19;
   private static final String[] SLOT_NAMES = new String[]{
      "gbuffers_basic",
      "gbuffers_textured",
      "gbuffers_textured_lit",
      "gbuffers_skybasic",
      "gbuffers_skytextured",
      "gbuffers_clouds",
      "gbuffers_terrain",
      "gbuffers_damagedblock",
      "gbuffers_block",
      "gbuffers_beaconbeam",
      "gbuffers_item",
      "gbuffers_entities",
      "gbuffers_armor_glint",
      "gbuffers_spidereyes",
      "gbuffers_hand",
      "gbuffers_weather",
      "gbuffers_water",
      "gbuffers_hand_water",
      "shadow"
   };
   private static final int RS_NONE = 0;
   private static final int RS_SKY = 1;
   private static final int RS_SUN = 4;
   private static final int RS_TERRAIN_SOLID = 8;
   private static final int RS_ENTITIES = 11;
   private static final int RS_BLOCK_ENTITIES = 12;
   private static final int RS_DESTROY = 13;
   private static final int RS_OUTLINE = 14;
   private static final int RS_HAND_SOLID = 16;
   private static final int RS_TERRAIN_TRANSLUCENT = 17;
   private static final int RS_PARTICLES = 19;
   private static final int RS_CLOUDS = 20;
   private static final int RS_RAIN_SNOW = 21;
   private static final int RS_WORLD_BORDER = 22;
   private static final int RS_HAND_TRANSLUCENT = 23;
   private static final int VIEW = Integer.getInteger("aetheris.shaders.view", 0);
   private static volatile boolean on;
   private static boolean world;
   private static boolean handDone;
   static boolean drawingHand;
   private static boolean handWater;
   private static Runnable handLater;
   private static Runnable handNow;
   private static boolean shadowDrawing;
   private static ShaderChoice choice = new ShaderChoice(null, null);
   private static Shaders.Pack loaded;
   private static volatile Shaders.Pack ready;
   private static volatile Thread compiling;
   private static int compilingDim = Integer.MIN_VALUE;
   private static String compilingName = "";
   private static int lastProgram = Integer.MIN_VALUE;
   private static int lastStage = Integer.MIN_VALUE;
   private static int lastEntity = -1;
   private static int lastBlockEntity = -1;
   private static int entityNow = -1;
   private static int blockEntityNow = -1;
   private static boolean beaconNow;
   private static boolean leashNow;
   private static boolean eyesNow;
   private static boolean litParticlesNow;
   private static boolean worldBorderNow;
   private static ArcGlsl glsl;
   private static final long CACHE_BYTES = 268435456L;
   private static final boolean CACHE_OFF = "false".equals(System.getProperty("aetheris.shaders.cache"));
   private static boolean glslFailed;
   public static volatile String status = "";
   public static volatile List<String> errors = new ArrayList<>();
   public static volatile Shaders.Notice notice;
   private static CompileMarker marker;
   private static volatile Shaders.Stall stalled;
   private static final boolean COMPILER = LWJGLUtil.getPlatform() != 1 || Shaders.class.getResource("/natives/linux-x64/libaetheris_glsl.so") != null;
   private static int generation;
   private static int compilingGen;
   private static volatile ShadersBlocks blocks;
   private static boolean flatFaces;
   private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
   private static final int[] STAGE_WORDS = new int[4];

   private Shaders() {
   }

   public static boolean active() {
      return on;
   }

   public static boolean inWorld() {
      return world;
   }

   public static boolean supported() {
      return COMPILER && ArcFrame.full() && ArcFrame.shaders() != null;
   }

   public static String unsupported() {
      return !COMPILER
         ? "This version was built without shader packs."
         : (
            RendererStatus.running() == RendererChoice.Renderer.DX12
               ? "Shader packs run on DirectX 11. With a pack chosen, the next start uses it."
               : "Shader packs run on the DirectX 11 renderer. Choose it"
                  + (RendererChoice.Renderer.offered().contains(RendererChoice.Renderer.AUTO) ? " or Automatic" : "")
                  + " in Video Settings."
         );
   }

   public static boolean blockEntityShadows() {
      Shaders.Pack p = loaded;
      return p != null && p.slots[18] != -1 && p.shadowTerrain && p.shadowBlockEntities;
   }

   public static String selected() {
      return choice.pack();
   }

   public static Path folder() {
      return Minecraft.m_20213497().f_25803373.toPath().resolve("shaderpacks");
   }

   private static Path optionsFile() {
      return Minecraft.m_20213497().f_25803373.toPath().resolve("optionsshaders.txt");
   }

   public static void init() {
      choice = new ShaderChoice(optionsFile(), folder());
      String name = System.getProperty("aetheris.shaders.pack");

      try {
         choice.read(name == null ? null : (!name.equals("OFF") && !name.equals("(internal)") ? name : ""));
      } catch (IOException var3) {
         AetherisClient.LOGGER.warn("[shaders] could not read optionsshaders.txt: {}", var3.toString());
      }

      marker = new CompileMarker(Minecraft.m_20213497().f_25803373.toPath().resolve("aetheris").resolve("shader-compiling.txt"));
      Runtime.getRuntime().addShutdownHook(new Thread(() -> marker.end(), "aetheris-shader-marker"));
      String crashed = marker.takeLeftover();
      String recording = crashed == null ? null : ShaderChoice.markedRecording(crashed);
      if (recording != null) {
         crashedFor(recording, ShaderChoice.markedPack(crashed));
      } else if (name == null && crashed != null && crashed.equals(choice.pack())) {
         AetherisClient.LOGGER.warn("[shaders] the last game ended while {} compiled: the pack is off", crashed);
         choose("");
         notice = new Shaders.Notice(
            crashed,
            "The game closed while it was compiling the shader pack " + crashed + ". The pack is off now, so that this does not happen at every start."
         );
      }

      if (!selected().isEmpty()) {
         AetherisClient.LOGGER.info("[shaders] pack {}", selected());
      }
   }

   private static void crashedFor(String recording, String pack) {
      File dir = new File(RecordingStore.root(), recording);
      if (dir.isDirectory()) {
         AetherisClient.LOGGER.warn("[shaders] the last game ended while {} compiled for a recording: it is off there", pack);
         LookChoice look = LookChoice.of(dir);
         look.shader("");
         look.saveLater();
         notice = new Shaders.Notice(
            null,
            "The game closed while it was compiling the shader pack "
               + pack
               + " for a recording. The recording opens without shaders now. You can choose them again under Packs and shaders."
         );
      }
   }

   private static void followed(String before, boolean again) {
      if (again || !before.equals(selected())) {
         status = "";
         errors = new ArrayList<>();
         reload();
      }
   }

   public static void watch(LookChoice look, String recording, Runnable changed) {
      String before = selected();
      followed(before, choice.watch(look, recording, changed));
   }

   public static void lookChanged() {
      String before = selected();
      followed(before, choice.follow());
   }

   public static void leave() {
      if (choice.watching()) {
         notice = null;
         String before = selected();
         followed(before, choice.leave());
      }
   }

   private static void choose(String name) {
      try {
         choice.choose(name);
      } catch (IOException var2) {
         AetherisClient.LOGGER.warn("[shaders] could not write optionsshaders.txt: {}", var2.toString());
      }
   }

   public static boolean pending() {
      if (!selected().isEmpty() && supported()) {
         C_34399650 w = Minecraft.m_20213497().f_26407825;
         int dim = w == null ? 0 : w.f_00524883.m_94051470();
         return !current(dim) && (compiling != null || ready != null || !tried(dim));
      } else {
         return false;
      }
   }

   public static String failure() {
      if (!selected().isEmpty() && supported() && !pending()) {
         C_34399650 w = Minecraft.m_20213497().f_26407825;
         return current(w == null ? 0 : w.f_00524883.m_94051470()) ? null : ShaderChoice.failure(selected(), status);
      } else {
         return null;
      }
   }

   public static double testSeconds() {
      Shaders.Pack p = loaded;
      return p == null ? -1.0 : p.frame.clock.seconds;
   }

   private static boolean current(int dim) {
      return loaded != null && loaded.name.equals(selected()) && loaded.dimension == dim && loaded.generation == generation;
   }

   private static boolean tried(int dim) {
      return compilingName.equals(selected()) && compilingDim == dim && compilingGen == generation;
   }

   public static void select(String name) {
      String n = name == null ? "" : name;
      if (n.equals(selected()) && (n.isEmpty() || loaded != null || compiling != null)) {
         if (choice.follows()) {
            choose(n);
         }
      } else {
         choose(n);
         status = "";
         errors = new ArrayList<>();
         compilingDim = Integer.MIN_VALUE;
      }
   }

   public static ShaderSettings settings() {
      return choice.settings();
   }

   public static void applySettings(ShaderSettings s) {
      boolean changed = !s.sameRendering(choice.settings());

      try {
         choice.settings(s);
      } catch (IOException var3) {
         AetherisClient.LOGGER.warn("[shaders] could not write optionsshaders.txt: {}", var3.toString());
      }

      if (changed && !selected().isEmpty()) {
         reload();
      }
   }

   public static Map<String, String> options(String pack) {
      return choice.options(pack);
   }

   public static void loadOptions(ShaderPack p, String pack, Map<String, String> options) throws IOException {
      choice.load(p, pack, options);
   }

   public static Object optionsOwner() {
      return choice.owner();
   }

   public static void saveOptions(ShaderPack p, String pack, Object owner) throws IOException {
      try {
         choice.save(p, pack, owner);
      } finally {
         if (pack.equals(selected())) {
            reload();
         }
      }
   }

   public static void reload() {
      compilingDim = Integer.MIN_VALUE;
      generation++;
   }

   public static boolean reloadPack() {
      if (!selected().isEmpty() && supported()) {
         AetherisClient.LOGGER.info("[shaders] {} is read again", selected());
         reload();
         return true;
      } else {
         return false;
      }
   }

   public static void beforeFrame() {
      ArcShaders a = ArcFrame.shaders();
      if (a != null) {
         Minecraft mc = Minecraft.m_20213497();
         Shaders.Stall s = stalled;
         if (s != null) {
            stalled = null;
            if (s.generation == generation && choice.still(s.mark)) {
               String pack = selected();
               select("");
               notice = new Shaders.Notice(pack, "The shader pack " + pack + " is off: " + s.why + ".");
            }
         }

         if (selected().isEmpty()) {
            if (on || a.loaded()) {
               a.unload();
               on = false;
               drop();
            }

            ShadersMaps.configure(false, false, false);
         } else {
            int dim = mc.f_26407825 == null ? 0 : mc.f_26407825.f_00524883.m_94051470();
            if (!current(dim) && compiling == null && !tried(dim)) {
               startCompile(selected(), dim);
            }

            Shaders.Pack p = ready;
            if (p != null) {
               ready = null;
               if (!p.name.equals(selected())) {
                  return;
               }

               ShadersMaps.configure(true, p.settings.normalMap, p.settings.specularMap);
               p.textures.upload(mc);
               p.blob = PackBlob.build(p.result, p.props, p.textures.textures, p.settings);
               if (Boolean.getBoolean("aetheris.shaders.dump")) {
                  try {
                     Files.write(folder().resolve(p.name + ".blob.txt"), p.blob.text.getBytes(StandardCharsets.US_ASCII));
                     Files.write(folder().resolve(p.name + ".ids.txt"), p.blocks.dump().getBytes(StandardCharsets.US_ASCII));
                     StringBuilder fb = new StringBuilder();

                     for (FrameLayout.Entry e : p.blob.frame.entries()) {
                        fb.append(e.name)
                           .append(' ')
                           .append(e.type)
                           .append(' ')
                           .append(e.count)
                           .append(' ')
                           .append(e.offset)
                           .append(e.fallback == null ? "" : " = " + Arrays.toString(e.fallback))
                           .append('\n');
                     }

                     Files.write(folder().resolve(p.name + ".frame.txt"), fb.toString().getBytes(StandardCharsets.US_ASCII));
                  } catch (IOException var8) {
                  }
               }

               String err = a.load(p.blob.blob);
               Shaders.Pack old = loaded;
               loaded = null;
               if (old != null) {
                  old.textures.delete();
               }

               if (err != null) {
                  AetherisClient.LOGGER.warn("[shaders] {}: the renderer refused it: {}", p.name, err);
                  status = "Failed to load: " + err;
                  a.unload();
                  on = false;
                  p.textures.delete();
                  ShadersMaps.configure(false, false, false);
                  setFlatFaces(mc, false);
                  setBlocks(mc, null);
                  return;
               }

               setFlatFaces(mc, !p.oldLighting);
               setBlocks(mc, p.blocks);
               p.frame = new FrameUniforms(p.blob.frame, p.custom, p.result.config, p.items);
               loaded = p;
               on = true;
               status = "";
               ShadersMaps.resend();
               AetherisClient.LOGGER
                  .info(
                     "[shaders] {} loaded: {} programs, {} colour buffers, {} frame words",
                     p.name,
                     p.result.programs.size(),
                     p.blob.buffers.size(),
                     p.blob.frame.words()
                  );
            }
         }
      }
   }

   private static void drop() {
      Shaders.Pack p = loaded;
      loaded = null;
      if (p != null) {
         p.textures.delete();
      }

      ShadersMaps.configure(false, false, false);
      setFlatFaces(Minecraft.m_20213497(), false);
      setBlocks(Minecraft.m_20213497(), null);
   }

   private static void setFlatFaces(Minecraft mc, boolean flat) {
      if (flatFaces != flat) {
         flatFaces = flat;
         long t0 = System.nanoTime();
         C_52500310 rm = mc.m_11332062();
         ((MinecraftModelsAccessor)mc).aetheris$modelManager().m_94505059(rm);
         mc.m_84598725().m_94505059(rm);
         mc.m_01427411().m_94505059(rm);
         ArcEntityBridge.modelsRebaked();
         ItemLists.clear();
         if (mc.f_48619021 != null && mc.f_26407825 != null) {
            mc.f_48619021.m_12518137();
         }

         AetherisClient.LOGGER
            .info("[shaders] block models baked {} vanilla's face shading in {} ms", flat ? "without" : "with", (System.nanoTime() - t0) / 1000000L);
      }
   }

   public static boolean flatFaces() {
      return flatFaces;
   }

   private static void setBlocks(Minecraft mc, ShadersBlocks b) {
      if (blocks != b) {
         blocks = b;
         if (mc.f_48619021 != null && mc.f_26407825 != null) {
            mc.f_48619021.m_12518137();
         }
      }
   }

   public static void benchFreezeTime(boolean frozen) {
      FrameUniforms.benchClock = Double.NaN;
      FrameUniforms.benchFreeze = frozen;
   }

   public static void benchFreezeTime(double seconds) {
      FrameUniforms.benchClock = seconds;
      FrameUniforms.benchFreeze = true;
   }

   public static boolean tagsChunkBlocks() {
      return blocks != null;
   }

   public static C_77523700 chunkLayer(C_81592558 b, C_77523700 own) {
      ShadersBlocks s = blocks;
      C_77523700 l = s == null ? null : s.layer(b);
      return l != null ? l : own;
   }

   public static boolean solidHoles() {
      ShadersBlocks s = blocks;
      return C_53524147.f_47832045.m_52943252() == C_77523700.f_21649834 || s != null && s.movesToSolid;
   }

   public static boolean renderChunkBlock(BooleanSupplier draw, C_15815210 state, C_32594356 pos, C_93396801 wr) {
      ShadersBlocks b = blocks;
      if (b == null) {
         return draw.getAsBoolean();
      } else {
         int from = wr.m_34710145();
         boolean r;
         if (!b.separateAo && b.aoLevel == 1.0F) {
            r = draw.getAsBoolean();
         } else {
            ShadersAoTarget t = (ShadersAoTarget)wr;
            t.aetheris$setAo(true, b.separateAo, b.aoLevel);

            try {
               r = draw.getAsBoolean();
            } finally {
               t.aetheris$setAo(false, false, 1.0F);
            }
         }

         b.tag(wr, from, state, pos);
         return r;
      }
   }

   private static void startCompile(String name, int dim) {
      compilingName = name;
      compilingDim = dim;
      compilingGen = generation;
      if (!glslFailed) {
         if (glsl == null) {
            try {
               Class<?> f = Class.forName("dev.aetheris.arc.ArcGlslFactory");
               glsl = (ArcGlsl)f.getMethod("open", Path.class).invoke(null, (Path)null);
               AetherisClient.LOGGER.info("[shaders] compiler {}", glsl.describe());
            } catch (Throwable var9) {
               glslFailed = true;
               Throwable c = var9 instanceof InvocationTargetException && var9.getCause() != null ? var9.getCause() : var9;
               status = "No shader compiler: " + c;
               AetherisClient.LOGGER.warn("[shaders] no shader compiler: {}", c.toString());
               return;
            }
         }

         String adapter = ArcFrame.describeRenderer();
         Map<String, Double> constants = biomeConstants();
         ShaderSettings set = choice.settings();
         Map<String, String> options = choice.options(name);
         String mark = choice.marker(name);
         status = "Compiling";
         int gen = generation;
         Thread t = new Thread(() -> {
            marker.begin(mark);

            try {
               Shaders.Pack p = compile(name, dim, adapter, constants, set, options);
               if (p != null) {
                  p.generation = gen;
                  ready = p;
               }
            } catch (PackCompiler.StalledException var14) {
               status = var14.getMessage();
               AetherisClient.LOGGER.warn("[shaders] {} given up: {}", name, var14.getMessage());
               stalled = new Shaders.Stall(mark, gen, var14.getMessage());
            } catch (ShaderSource.TooLargeException var15) {
               status = "Failed: " + var15.getMessage();
               AetherisClient.LOGGER.warn("[shaders] {} failed: {}", name, var15.getMessage());
            } catch (Throwable var16) {
               status = "Failed: " + var16;
               AetherisClient.LOGGER.warn("[shaders] {} failed", name, var16);
            } finally {
               marker.end();
               compiling = null;
            }
         }, "Aetheris shader pack");
         t.setDaemon(true);
         compiling = t;
         t.start();
      }
   }

   private static Shaders.Pack compile(String name, int dim, String adapter, Map<String, Double> constants, ShaderSettings set, Map<String, String> options) throws Exception {
      Path file = folder().resolve(name);

      Shaders.Pack var44;
      try (ShaderPack pack = ShaderPack.open(file)) {
         if (pack == null) {
            status = "Not a shader pack";
            return null;
         }

         choice.load(pack, name, options);
         PackProperties properties = PackProperties.read(pack, set, adapter);
         Map<String, String> props = properties.values;
         int threads = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
         GlslCache cache = CACHE_OFF ? null : new GlslCache(glsl, Minecraft.m_20213497().f_25803373.toPath().resolve("aetheris").resolve("shader-cache"));
         boolean separateAo = "true".equals(props.get("separateAo"));
         PackCompiler.Result r = PackCompiler.compile(
            pack,
            dim,
            properties.macros,
            (ArcGlsl)(cache != null ? cache : glsl),
            threads,
            properties.enabled(dim),
            separateAo ? 32 : 0,
            (program, done, total) -> status = "Compiling " + done + "/" + total
         );
         if (Boolean.getBoolean("shaders.debug.save")) {
            r.saveSources(pack, dim, properties.macros, folder().resolve("debug"));
         }

         String skip = System.getProperty("aetheris.shaders.skip", "");
         if (!skip.isEmpty()) {
            Set<String> names = new HashSet<>(Arrays.asList(skip.split(",")));
            r.prepare.removeIf(c -> names.contains(c.name));
            r.deferred.removeIf(c -> names.contains(c.name));
            r.composite.removeIf(c -> names.contains(c.name));
            if (r.finalProgram != null && names.contains("final")) {
               r.finalProgram = null;
            }
         }

         errors = r.errors;

         for (String e : r.errors) {
            AetherisClient.LOGGER.warn("[shaders] {}: {}", name, e);
         }

         if (r.failed) {
            status = "Failed: none of its programs compiles";
            return null;
         }

         CustomUniforms custom = new CustomUniforms(constants);
         custom.read(properties.lines);

         for (String e : custom.errors) {
            AetherisClient.LOGGER.warn("[shaders] {}: shaders.properties {}", name, e);
         }

         for (String e : PackReport.of(pack, properties, r, custom)) {
            AetherisClient.LOGGER.info("[shaders] {}: {}", name, e);
         }

         List<String> texErrors = new ArrayList<>();
         ShadersTextures textures = new ShadersTextures(PackTextures.read(pack, props, texErrors), texErrors);

         for (String e : texErrors) {
            AetherisClient.LOGGER.warn("[shaders] {}: {}", name, e);
         }

         AetherisClient.LOGGER
            .info(
               "[shaders] {} compiled for dimension {} in {} ms ({} failed, {} textures, {})",
               name,
               dim,
               r.nanos / 1000000L,
               r.errors.size(),
               textures.textures.size(),
               cache == null ? "no cache" : cache.hits.get() + " kept, " + cache.misses.get() + " translated"
            );
         if (cache != null) {
            cache.prune(268435456L);
         }

         status = "";
         IdMap blockMap = idMap(properties, "block");
         ShadersBlocks blocks = new ShadersBlocks(blockMap, separateAo, r.config.ambientOcclusionLevel);

         for (String e : blocks.errors) {
            AetherisClient.LOGGER.warn("[shaders] {}: block.properties {}", name, e);
         }

         IdMap itemMap = idMap(properties, "item");
         ShadersItems items = new ShadersItems(itemMap);

         for (String e : items.errors) {
            AetherisClient.LOGGER.warn("[shaders] {}: item.properties {}", name, e);
         }

         IdMap entityMap = idMap(properties, "entity");
         ShadersEntities entities = new ShadersEntities(entityMap);

         for (String e : entities.errors) {
            AetherisClient.LOGGER.warn("[shaders] {}: entity.properties {}", name, e);
         }

         Shaders.Pack made = new Shaders.Pack(name, dim, r, props, custom, textures, blocks, items, entities, set);
         made.blursMotion = ShaderOptions.blursMotion(properties.defines);
         var44 = made;
      }

      return var44;
   }

   private static IdMap idMap(PackProperties properties, String kind) throws IOException {
      List<String> lines = properties.file("shaders/" + kind + ".properties");
      return lines == null ? null : IdMap.read(lines, kind);
   }

   private static Map<String, Double> biomeConstants() {
      Map<String, Integer> biomes = new HashMap<>();

      for (C_28105876 b : C_28105876.m_86806873()) {
         if (b != null && b.f_53376351 != null) {
            biomes.put(b.f_53376351, b.f_37435859);
         }
      }

      Map<String, Double> m = BiomeNames.constants(biomes);
      String[] cats = new String[]{
         "NONE",
         "TAIGA",
         "EXTREME_HILLS",
         "JUNGLE",
         "MESA",
         "PLAINS",
         "SAVANNA",
         "ICY",
         "THE_END",
         "BEACH",
         "FOREST",
         "OCEAN",
         "DESERT",
         "RIVER",
         "SWAMP",
         "MUSHROOM",
         "NETHER"
      };

      for (int i = 0; i < cats.length; i++) {
         m.put("CAT_" + cats[i], (double)i);
      }

      m.put("PPT_NONE", 0.0);
      m.put("PPT_RAIN", 1.0);
      m.put("PPT_SNOW", 2.0);
      return m;
   }

   public static void beginWorld(Minecraft mc, float pt, int pass) {
      world = false;
      handDone = false;
      Shaders.Pack p = loaded;
      ArcShaders a = ArcFrame.shaders();
      if (on && p != null && a != null && pass == 2 && ArcFrame.inFrame()) {
         p.frame.update(mc, pt, p.settings.renderSize(mc.f_31800787), p.settings.renderSize(mc.f_74192110));
         a.frame(p.frame.data(), p.frame.words());
         int[] maps = ShadersMaps.table(p);
         if (maps != null) {
            a.maps(maps, maps.length);
         }

         int[] moved = p.textures.moved(mc);
         if (moved != null && a.textures(moved, moved.length)) {
            PackTextures.sent(p.textures.textures, moved);
         }

         EntityRendererFogAccessor fog = (EntityRendererFogAccessor)mc.f_19113424;
         a.step(
            1,
            (float)StandardUniforms.unit(fog.aetheris$fogRed()),
            (float)StandardUniforms.unit(fog.aetheris$fogGreen()),
            (float)StandardUniforms.unit(fog.aetheris$fogBlue()),
            1.0F
         );
         world = true;
         lastProgram = -1;
         lastStage = Integer.MIN_VALUE;
         shadowPass(a, p, mc, pt);
      }
   }

   private static void shadowPass(ArcShaders a, Shaders.Pack p, Minecraft mc, float pt) {
      int program = p.slots[18];
      if (program != -1 && p.shadowTerrain && mc.m_67314413() != null) {
         a.step(5, 0.0F, 0.0F, 0.0F, 0.0F);
         a.stage(program, 8, -1, -1);
         ArcTerrainBridge.shadowPass(p.frame.shadowProjection, p.frame.shadowModelView, shadowSections(p), pt, mc.m_67314413(), p.shadowTranslucent, () -> {
            shadowEntities(p, mc, pt);
            a.step(6, 0.0F, 0.0F, 0.0F, 0.0F);
            a.stage(program, 17, -1, -1);
         });
         a.step(7, 0.0F, 0.0F, 0.0F, 0.0F);
         a.stage(-1, 0, -1, -1);
         lastProgram = -1;
         lastStage = Integer.MIN_VALUE;
      }
   }

   private static int shadowSections(Shaders.Pack p) {
      PackConfig c = p.result.config;
      return ShadowView.renderSections(c.shadowDistance, c.shadowDistanceRenderMul);
   }

   private static boolean casts(Shaders.Pack p, int sections, double x, double y, double z, double bx, double by, double bz) {
      return ShadowView.inSections(sections, x, y, z, bx, by, bz)
         && ShadowView.sees(p.frame.shadowProjection, p.frame.shadowModelView, bx - x, by - y, bz - z, 4.0);
   }

   private static void shadowEntities(Shaders.Pack p, Minecraft mc, float pt) {
      C_42232651 view = mc.m_67314413();
      C_34399650 w = mc.f_26407825;
      if ((p.shadowEntities || p.shadowBlockEntities) && view != null && w != null) {
         double x = view.f_09368719 + (view.f_78826675 - view.f_09368719) * pt;
         double y = view.f_93723721 + (view.f_31030949 - view.f_93723721) * pt;
         double z = view.f_84066837 + (view.f_97691941 - view.f_84066837) * pt;
         int sections = shadowSections(p);
         C_32232284 rm = mc.m_64046137();
         C_37925375.m_76931806(5889);
         C_37925375.m_55305366();
         MATRIX.clear();
         MATRIX.put(p.frame.shadowProjection).flip();
         GL11.glLoadMatrix(MATRIX);
         C_37925375.m_76931806(5888);
         C_37925375.m_55305366();
         MATRIX.clear();
         MATRIX.put(p.frame.shadowModelView).flip();
         GL11.glLoadMatrix(MATRIX);
         shadowDrawing = true;

         try {
            mc.f_19113424.m_72834990();
            C_14999373.m_00064778();
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            if (p.shadowEntities) {
               rm.m_62512441(w, mc.f_21497584, view, mc.f_30642501, mc.f_58088711, pt);
               rm.m_13250309(x, y, z);
               CompatRecorder.push(8);

               try {
                  for (C_42232651 e : w.f_97717459) {
                     if (e == view || casts(p, sections, x, y, z, e.f_78826675, e.f_31030949, e.f_97691941) && e.m_06081097(x, y, z)) {
                        rm.m_71570940(e, pt, true);
                     }
                  }
               } finally {
                  CompatRecorder.pop();
               }
            }

            if (p.shadowBlockEntities) {
               C_73390696 te = C_73390696.f_87512249;
               te.m_32487759(w, mc.m_65924382(), mc.f_21497584, view, pt);
               C_73390696.f_40384514 = x;
               C_73390696.f_81275363 = y;
               C_73390696.f_29392917 = z;
               CompatRecorder.push(10);

               try {
                  for (C_40735137 t : w.f_26916838) {
                     C_32594356 b = t.m_98430793();
                     if (casts(p, sections, x, y, z, b.m_32364273() + 0.5, b.m_62825721() + 0.5, b.m_23514936() + 0.5)) {
                        te.m_21260670(t, pt, -1);
                     }
                  }
               } finally {
                  CompatRecorder.pop();
               }
            }
         } finally {
            shadowDrawing = false;
            C_14999373.m_94129982();
            mc.f_19113424.m_43380338();
            C_37925375.m_76931806(5889);
            C_37925375.m_23590488();
            C_37925375.m_76931806(5888);
            C_37925375.m_23590488();
         }
      }
   }

   public static boolean shadowDrawing() {
      return shadowDrawing;
   }

   public static void beforeTranslucent(Runnable drawHand) {
      ArcShaders a = ArcFrame.shaders();
      if (world && a != null) {
         a.step(3, 0.0F, 0.0F, 0.0F, 0.0F);
         handLater = null;
         drawHand(drawHand, false);
         handDone = true;
         a.step(2, 0.0F, 0.0F, 0.0F, 0.0F);
      }
   }

   private static void drawHand(Runnable drawHand, boolean water) {
      drawingHand = true;
      handWater = water;
      handNow = drawHand;
      C_37925375.m_76931806(5889);
      C_37925375.m_55305366();
      C_37925375.m_76931806(5888);
      C_37925375.m_55305366();

      try {
         drawHand.run();
      } finally {
         C_37925375.m_76931806(5889);
         C_37925375.m_23590488();
         C_37925375.m_76931806(5888);
         C_37925375.m_23590488();
         drawingHand = false;
         handWater = false;
         handNow = null;
      }
   }

   public static boolean skipHeldItem(C_88708284 held) {
      if (!drawingHand) {
         return false;
      } else {
         C_81592558 b = held == null ? null : C_81592558.m_39854697(held.m_23235460());
         boolean translucent = b != null && b.m_52943252() == C_77523700.f_89803079;
         if (translucent && !handWater) {
            handLater = handNow;
         }

         return translucent != handWater;
      }
   }

   public static boolean skipHandOverlays() {
      return handWater;
   }

   public static void composite() {
      ArcShaders a = ArcFrame.shaders();
      if (world && a != null) {
         Runnable hand = handLater;
         if (hand != null) {
            handLater = null;
            drawHand(hand, true);
         }

         world = false;
         a.step(4, VIEW, 0.0F, 0.0F, 0.0F);
      }
   }

   public static boolean skipVanillaHand() {
      return handDone && !drawingHand;
   }

   public static String blursMotion() {
      Shaders.Pack p = loaded;
      return on && p != null && p.blursMotion ? p.name : null;
   }

   public static void horizon() {
      if (world) {
         Minecraft mc = Minecraft.m_20213497();
         ShadersHorizon.draw(clipDistance(farPlane(mc.f_58088711.f_97289845 * 16.0F, mc), mc));
      }
   }

   public static boolean sun() {
      Shaders.Pack p = loaded;
      return !on || p == null || p.sun;
   }

   public static boolean moon() {
      Shaders.Pack p = loaded;
      return !on || p == null || p.moon;
   }

   public static boolean vignette() {
      Shaders.Pack p = loaded;
      return !on || p == null || p.vignette;
   }

   public static boolean underwaterOverlay() {
      Shaders.Pack p = loaded;
      return !on || p == null || p.underwaterOverlay;
   }

   public static int clouds(int game) {
      Shaders.Pack p = loaded;
      return game != 0 && on && p != null && p.clouds >= 0 ? p.clouds : game;
   }

   public static float sunPathRotation() {
      Shaders.Pack p = loaded;
      return world && p != null ? p.result.config.sunPathRotation : 0.0F;
   }

   public static float farPlane(float vanilla, Minecraft mc) {
      if (on && mc.f_26407825 != null) {
         AetherisCore core = AetherisCore.get();
         return core != null && !core.modules.video.fog.get() ? vanilla : vanilla * 0.83F;
      } else {
         return vanilla;
      }
   }

   public static float clipDistance(float farPlane, Minecraft mc) {
      return on && mc.f_26407825 != null ? Math.max(farPlane * 2.0F, 173.0F) : 0.0F;
   }

   public static C_32594356 fogLightPos(C_32594356 vanilla, C_42232651 e) {
      return on && e != null ? new C_32594356(e.f_78826675, e.f_31030949 + e.m_75246573(), e.f_97691941) : vanilla;
   }

   public static float fogLightChunks(float vanilla, int renderDistance) {
      return on ? Math.max(16.0F, (float)renderDistance) : vanilla;
   }

   public static float fogStart(float vanilla) {
      return on && Minecraft.m_20213497().f_26407825 != null ? 0.8F : vanilla;
   }

   public static float netherFogEnd(float vanilla, float farPlane) {
      return on && Minecraft.m_20213497().f_26407825 != null && vanilla == Math.min(farPlane, 192.0F) * 0.5F ? farPlane : vanilla;
   }

   public static void handProjection() {
      Shaders.Pack p = loaded;
      if (drawingHand) {
         C_37925375.m_77345436(1.0F, 1.0F, p != null ? p.settings.handDepth : 0.125F);
      }
   }

   public static void terrainStage(boolean translucent) {
      Shaders.Pack p = loaded;
      ArcShaders a = ArcFrame.shaders();
      if (world && p != null && a != null) {
         stage(a, p.slots[translucent ? 16 : 6], translucent ? 17 : 8);
      }
   }

   private static void stage(ArcShaders a, int program, int renderStage) {
      if (program != lastProgram || renderStage != lastStage) {
         lastProgram = program;
         lastStage = renderStage;
         lastEntity = -1;
         lastBlockEntity = -1;
         a.stage(program, renderStage, -1, -1);
      }
   }

   public static void compatStage(ArcCompat pass, int scope, int caps, int blendSrc, int blendDst) {
      Shaders.Pack p = loaded;
      if (p != null) {
         boolean tex = (caps & 1024) != 0;
         boolean lit = (caps & 2048) != 0;
         boolean blend = (caps & 1) != 0;
         boolean glint = blend && blendSrc == 768 && blendDst == 1;
         if (shadowDrawing) {
            int program = p.slots[18];
            int stage = scope == 10 ? 12 : 11;
            emitStage(pass, program, stage);
         } else {
            int slot;
            int rs;
            switch (scope) {
               case 3:
                  slot = glint ? 12 : (handWater ? 17 : 14);
                  rs = handWater ? 23 : 16;
                  break;
               case 4:
                  slot = tex ? 4 : 3;
                  rs = tex ? 4 : 1;
                  break;
               case 5:
                  slot = litParticlesNow ? 2 : 1;
                  rs = 19;
                  break;
               case 6:
                  slot = 15;
                  rs = 21;
                  break;
               case 7:
                  slot = tex ? 7 : 0;
                  rs = tex ? 13 : 14;
                  break;
               case 8:
                  slot = glint ? 12 : (leashNow ? 0 : (eyesNow ? 13 : 11));
                  rs = 11;
                  break;
               case 9:
                  slot = 5;
                  rs = 20;
                  break;
               case 10:
                  slot = glint ? 12 : (beaconNow ? 9 : 8);
                  rs = 12;
                  break;
               default:
                  slot = tex ? (!lit && !worldBorderNow ? 1 : 2) : 0;
                  rs = worldBorderNow ? 22 : 0;
            }

            emitStage(pass, p.slots[slot], rs);
         }
      }
   }

   private static void emitStage(ArcCompat pass, int program, int rs) {
      int ent = entityNow;
      int block = blockEntityNow;
      if (program != lastProgram || rs != lastStage || ent != lastEntity || block != lastBlockEntity) {
         lastProgram = program;
         lastStage = rs;
         lastEntity = ent;
         lastBlockEntity = block;
         int[] w = STAGE_WORDS;
         w[0] = program;
         w[1] = rs;
         w[2] = ent;
         w[3] = block;
         pass.group(16, w, 4);
      }
   }

   public static void beacon(boolean drawing) {
      beaconNow = drawing;
   }

   public static void rainDepth() {
      Shaders.Pack p = loaded;
      if (world && p != null && p.rainDepth) {
         C_37925375.m_94091499(true);
      }
   }

   public static boolean frustumOff() {
      Shaders.Pack p = loaded;
      return world && !shadowDrawing && p != null && !p.frustumCulling;
   }

   public static void leash(boolean drawing) {
      leashNow = drawing;
   }

   public static void eyes(boolean drawing) {
      eyesNow = drawing;
   }

   public static void litParticles(boolean drawing) {
      litParticlesNow = drawing;
   }

   public static void worldBorder(boolean drawing) {
      worldBorderNow = drawing;
   }

   public static boolean tracksIds() {
      return on && loaded != null;
   }

   public static int beginEntity(C_42232651 e) {
      int prev = entityNow;
      Shaders.Pack p = loaded;
      if (p != null && on) {
         entityNow = p.entities.id(e);
      }

      return prev;
   }

   public static void endEntity(int prev) {
      entityNow = prev;
   }

   public static int beginBlockEntity(C_40735137 te) {
      int prev = blockEntityNow;
      Shaders.Pack p = loaded;
      if (p != null && on) {
         int id = -1;
         if (te.m_86106940()) {
            C_81592558 b = te.m_17864208();
            if (b != null) {
               id = p.blocks.id(b.m_28027445(te.m_99453028()));
            }
         }

         blockEntityNow = id;
      }

      return prev;
   }

   public static void endBlockEntity(int prev) {
      blockEntityNow = prev;
   }

   public record Notice(String pack, String text) {
   }

   static final class Pack {
      final String name;
      final int dimension;
      final PackCompiler.Result result;
      final Map<String, String> props;
      final CustomUniforms custom;
      final ShadersTextures textures;
      final ShadersBlocks blocks;
      final ShadersItems items;
      final ShadersEntities entities;
      final int[] slots = new int[19];
      final boolean shadowTerrain;
      final boolean shadowTranslucent;
      final boolean shadowEntities;
      final boolean shadowBlockEntities;
      final boolean oldLighting;
      final ShaderSettings settings;
      final boolean sun;
      final boolean moon;
      final boolean vignette;
      final boolean underwaterOverlay;
      final int clouds;
      final boolean rainDepth;
      final boolean frustumCulling;
      boolean blursMotion;
      PackBlob blob;
      int generation;
      FrameUniforms frame;

      Pack(
         String name,
         int dimension,
         PackCompiler.Result result,
         Map<String, String> props,
         CustomUniforms custom,
         ShadersTextures textures,
         ShadersBlocks blocks,
         ShadersItems items,
         ShadersEntities entities,
         ShaderSettings settings
      ) {
         this.name = name;
         this.settings = settings;
         this.dimension = dimension;
         this.result = result;
         this.props = props;
         this.custom = custom;
         this.textures = textures;
         this.blocks = blocks;
         this.items = items;
         this.entities = entities;
         this.shadowTerrain = !"false".equals(props.get("shadowTerrain"));
         this.shadowTranslucent = !"false".equals(props.get("shadowTranslucent"));
         this.shadowEntities = !"false".equals(props.get("shadowEntities"));
         this.shadowBlockEntities = !"false".equals(props.get("shadowBlockEntities"));
         this.oldLighting = settings.oldLighting(props);
         this.sun = !"false".equals(props.get("sun"));
         this.moon = !"false".equals(props.get("moon"));
         this.vignette = !"false".equals(props.get("vignette"));
         this.underwaterOverlay = !"false".equals(props.get("underwaterOverlay"));
         String cl = props.get("clouds");
         this.clouds = "off".equals(cl) ? 0 : ("fast".equals(cl) ? 1 : ("fancy".equals(cl) ? 2 : -1));
         this.rainDepth = "true".equals(props.get("rain.depth"));
         this.frustumCulling = !"false".equals(props.get("frustum.culling"));

         for (int i = 0; i < 19; i++) {
            PackCompiler.Compiled c = result.slot(Shaders.SLOT_NAMES[i]);
            this.slots[i] = c == null ? -1 : c.id;
         }
      }
   }

   private record Stall(String mark, int generation, String why) {
   }
}
