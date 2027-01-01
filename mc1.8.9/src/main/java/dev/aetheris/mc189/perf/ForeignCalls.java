package dev.aetheris.mc189.perf;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.mc189.start.Baked;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.spongepowered.asm.mixin.FabricUtil;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

public final class ForeignCalls {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final String PERF = "aetheris.perf.mixins.json";
   private static final String FEATURES = "aetheris.mixins.json";
   private static final String MIXIN = "Lorg/spongepowered/asm/mixin/";
   private static final String INJECTION = "Lorg/spongepowered/asm/mixin/injection/";
   private static final String EXTRAS = "Lcom/llamalad7/mixinextras/injector/";
   private static final String REDIRECT = "Lorg/spongepowered/asm/mixin/injection/Redirect;";
   private static final String OVERWRITE = "Lorg/spongepowered/asm/mixin/Overwrite;";
   private static final Set<String> REPLACES = Set.of("Lorg/spongepowered/asm/mixin/Intrinsic;", "Lorg/spongepowered/asm/mixin/SoftOverride;");
   private static final String OURS = "dev.aetheris.mc189.";
   private static final String OPTS = "dev.aetheris.mc189.perf.mixin.";
   private static final int PRIORITY = 1000;
   static final List<ForeignCalls.Around> GOES_AROUND = List.of(
      new ForeignCalls.Around(
         "nativemesh",
         "RenderChunk.rebuildChunk",
         ForeignCalls.Part.INSIDE,
         "dev.aetheris.mc189.perf.mixin.nativemesh.RenderChunkNativeMeshMixin",
         "aetheris$nativeMeshBlocks"
      ),
      new ForeignCalls.Around(
         "nativemesh",
         "VisGraph.computeVisibility",
         ForeignCalls.Part.CALLED,
         "dev.aetheris.mc189.perf.mixin.nativemesh.RenderChunkNativeMeshMixin",
         "aetheris$nativeMeshVisibility"
      ),
      new ForeignCalls.Around(
         "nativemesh",
         "BlockRendererDispatcher",
         ForeignCalls.Part.CLASS,
         "dev.aetheris.mc189.perf.mixin.nativemesh.BlockRendererDispatcherNativeMeshAccessor",
         null
      ),
      new ForeignCalls.Around("nativemesh", "BlockModelRenderer", ForeignCalls.Part.CLASS, "dev.aetheris.mc189.mixin.ShadersAoMixin", null),
      new ForeignCalls.Around(
         "nativemesh", "BlockFluidRenderer", ForeignCalls.Part.CLASS, "dev.aetheris.mc189.perf.mixin.nativemesh.BlockFluidRendererNativeMeshAccessor", null
      ),
      new ForeignCalls.Around(
         "itemdirect", "LayerHeldItem.doRenderLayer", ForeignCalls.Part.CALL, "dev.aetheris.mc189.mixin.LayerHeldItemAnimationsMixin", "aetheris$oldPose"
      ),
      new ForeignCalls.Around(
         "nametags", "Render.renderLivingLabel", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.nametags.RenderLabelMixin", "aetheris$recordLabel"
      ),
      new ForeignCalls.Around(
         "livinglabel", "getDisplayName", ForeignCalls.Part.CALLED, "dev.aetheris.mc189.perf.mixin.livinglabel.RenderNameMixin", "aetheris$label"
      ),
      new ForeignCalls.Around(
         "livinglabel", "getFormattedText", ForeignCalls.Part.CALLED, "dev.aetheris.mc189.perf.mixin.livinglabel.RenderNameMixin", "aetheris$text"
      ),
      new ForeignCalls.Around(
         "chatmemo", "getFormattedText", ForeignCalls.Part.CALLED, "dev.aetheris.mc189.perf.mixin.chatmemo.GuiNewChatChatMemoMixin", "aetheris$keptText"
      ),
      new ForeignCalls.Around(
         "quads", "EntityFX.renderParticle", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.quads.ParticleQuadMixin", "aetheris$quad"
      ),
      new ForeignCalls.Around(
         "vertexfast", "WorldRenderer.pos", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.vertexfast.WorldRendererVertexFastMixin", "aetheris$pos"
      ),
      new ForeignCalls.Around(
         "vertexfast", "WorldRenderer.tex", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.vertexfast.WorldRendererVertexFastMixin", "aetheris$tex"
      ),
      new ForeignCalls.Around(
         "vertexfast",
         "WorldRenderer.color",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.vertexfast.WorldRendererVertexFastMixin",
         "aetheris$color"
      ),
      new ForeignCalls.Around(
         "quadwords",
         "TileEntityBeaconRenderer.renderTileEntityAt",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.quadwords.BeaconBeamMixin",
         "aetheris$pos"
      ),
      new ForeignCalls.Around(
         "quadwords",
         "TileEntityBeaconRenderer.renderTileEntityAt",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.quadwords.BeaconBeamMixin",
         "aetheris$tex"
      ),
      new ForeignCalls.Around(
         "quadwords",
         "TileEntityBeaconRenderer.renderTileEntityAt",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.quadwords.BeaconBeamMixin",
         "aetheris$color"
      ),
      new ForeignCalls.Around(
         "quadwords",
         "TileEntityBeaconRenderer.renderTileEntityAt",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.quadwords.BeaconBeamMixin",
         "aetheris$endVertex"
      ),
      new ForeignCalls.Around(
         "quadwords", "WorldRenderer.pos", ForeignCalls.Part.CALLED, "dev.aetheris.mc189.perf.mixin.quadwords.BeaconBeamMixin", "aetheris$pos"
      ),
      new ForeignCalls.Around(
         "quadwords", "WorldRenderer.tex", ForeignCalls.Part.CALLED, "dev.aetheris.mc189.perf.mixin.quadwords.BeaconBeamMixin", "aetheris$tex"
      ),
      new ForeignCalls.Around(
         "quadwords", "WorldRenderer.color", ForeignCalls.Part.CALLED, "dev.aetheris.mc189.perf.mixin.quadwords.BeaconBeamMixin", "aetheris$color"
      ),
      new ForeignCalls.Around(
         "quadwords", "WorldRenderer.endVertex", ForeignCalls.Part.CALLED, "dev.aetheris.mc189.perf.mixin.quadwords.BeaconBeamMixin", "aetheris$endVertex"
      ),
      new ForeignCalls.Around(
         "shadowfast",
         "Render.renderShadowBlock",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.shadowfast.RenderShadowFastMixin",
         "aetheris$shadowBlock"
      ),
      new ForeignCalls.Around(
         "modelbatch",
         "BlockModelRenderer.renderModelBrightnessColor",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.modelbatch.BlockModelRendererModelBatchMixin",
         "aetheris$oneDraw"
      ),
      new ForeignCalls.Around(
         "itemlists",
         "RenderItem.renderModel",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.itemlists.RenderItemItemListsMixin",
         "aetheris$fromList"
      ),
      new ForeignCalls.Around(
         "guibatch", "Gui.drawTexturedModalRect", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.guibatch.GuiTexturedRectMixin", "aetheris$batchRect"
      ),
      new ForeignCalls.Around(
         "signcache",
         "TileEntitySignRenderer.renderTileEntityAt",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.signcache.TileEntitySignRendererMixin",
         "aetheris$cachedText"
      ),
      new ForeignCalls.Around(
         "chunkfeed", "RenderGlobal.updateChunks", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.chunkfeed.RenderGlobalFeedMixin", "aetheris$feed"
      ),
      new ForeignCalls.Around(
         "chunkfill", "Chunk.generateHeightMap", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.chunkfill.ChunkChunkFillMixin", "aetheris$heightMap"
      ),
      new ForeignCalls.Around(
         "chunkfill",
         "ExtendedBlockStorage.removeInvalidBlocks",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.chunkfill.ExtendedBlockStorageChunkFillMixin",
         "aetheris$counts"
      ),
      new ForeignCalls.Around(
         "ticksave",
         "WorldServer.getPendingBlockUpdates",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.ticksave.WorldServerTickSaveMixin",
         "aetheris$indexedTicks"
      ),
      new ForeignCalls.Around(
         "skincache",
         "ThreadDownloadImageData.loadTexture",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.skincache.CachedSkinMixin",
         "aetheris$cachedSkin"
      ),
      new ForeignCalls.Around(
         "soundjoin", "CodecJOrbis.readAll", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.soundjoin.CodecJOrbisJoinMixin", "aetheris$readAll"
      ),
      new ForeignCalls.Around(
         "soundjoin", "CodecJOrbis.read", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.soundjoin.CodecJOrbisJoinMixin", "aetheris$read"
      ),
      new ForeignCalls.Around(
         "soundjoin",
         "CodecJOrbis.appendByteArrays",
         ForeignCalls.Part.CALLED,
         "dev.aetheris.mc189.perf.mixin.soundjoin.CodecJOrbisJoinMixin",
         "aetheris$collect"
      ),
      new ForeignCalls.Around(
         "deadparticles",
         "EffectRenderer.updateEffectAlphaLayer",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.deadparticles.EffectRendererDeadParticlesMixin",
         "aetheris$removeDead"
      ),
      new ForeignCalls.Around(
         "assetsahead",
         "GrassColorReloadListener.onResourceManagerReload",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.assetsahead.ColorsAheadMixin",
         "aetheris$colors"
      ),
      new ForeignCalls.Around(
         "assetsahead",
         "ModelBakery.getModelBlockDefinition",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.assetsahead.ModelBakeryAheadMixin",
         "aetheris$openStates"
      ),
      new ForeignCalls.Around(
         "assetsahead",
         "ModelBakery.getModelBlockDefinition",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.assetsahead.ModelBakeryAheadMixin",
         "aetheris$parseStates"
      ),
      new ForeignCalls.Around(
         "assetsahead",
         "ModelBakery.loadModel",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.assetsahead.ModelBakeryAheadMixin",
         "aetheris$openModel"
      ),
      new ForeignCalls.Around(
         "assetsahead",
         "ModelBakery.loadModel",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.assetsahead.ModelBakeryAheadMixin",
         "aetheris$parseModel"
      ),
      new ForeignCalls.Around(
         "assetsahead",
         "TextureMap.loadTextureAtlas",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.assetsahead.TextureMapAheadMixin",
         "aetheris$open"
      ),
      new ForeignCalls.Around(
         "assetsahead",
         "TextureMap.loadTextureAtlas",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.assetsahead.TextureMapAheadMixin",
         "aetheris$decode"
      ),
      new ForeignCalls.Around(
         "chunksahead",
         "AnvilChunkLoader.loadChunk",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.chunksahead.AnvilChunkLoaderAheadMixin",
         "aetheris$open"
      ),
      new ForeignCalls.Around(
         "chunksahead",
         "AnvilChunkLoader.loadChunk",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.chunksahead.AnvilChunkLoaderAheadMixin",
         "aetheris$unpack"
      ),
      new ForeignCalls.Around(
         "mipmaps",
         "TextureUtil.generateMipmapData",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.mipmaps.TextureUtilMipmapsMixin",
         "aetheris$mipmaps"
      ),
      new ForeignCalls.Around(
         "imagepixels",
         "TextureUtil.uploadTextureImageSubImpl, readImageData",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.imagepixels.PicturePixelsMixin",
         "aetheris$pixels"
      ),
      new ForeignCalls.Around(
         "packlist",
         "ResourcePackRepository.updateRepositoryEntriesAll",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.packlist.PackRepositoryMixin",
         "aetheris$read"
      ),
      new ForeignCalls.Around(
         "packlist",
         "ResourcePackRepository.Entry.updateResourcePack",
         ForeignCalls.Part.CALLED,
         "dev.aetheris.mc189.perf.mixin.packlist.PackRepositoryMixin",
         "aetheris$read"
      ),
      new ForeignCalls.Around(
         "packlist",
         "ResourcePackRepository.Entry.equals",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.packlist.PackEntryMixin",
         "aetheris$sameFile"
      ),
      new ForeignCalls.Around(
         "imagepixels",
         "TextureAtlasSprite.loadSprite",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.imagepixels.SpritePixelsMixin",
         "aetheris$pixels"
      ),
      new ForeignCalls.Around(
         "titleahead",
         "OpenGlHelper.initializeTextures",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.titleahead.OpenGlHelperProcessorMixin",
         "aetheris$beside"
      ),
      new ForeignCalls.Around(
         "commandlog",
         "MinecraftServer.addChatMessage",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.commandlog.MinecraftServerCommandLogMixin",
         "aetheris$later"
      ),
      new ForeignCalls.Around(
         "serverkeys",
         "IntegratedServer.startServer",
         ForeignCalls.Part.CALL,
         "dev.aetheris.mc189.perf.mixin.serverkeys.IntegratedServerKeysMixin",
         "aetheris$beside"
      ),
      new ForeignCalls.Around(
         "particlejob",
         "EffectRenderer.renderParticles",
         ForeignCalls.Part.METHOD,
         "dev.aetheris.mc189.perf.mixin.particlejob.EffectRendererParticleJobMixin",
         "aetheris$takeJob"
      ),
      new ForeignCalls.Around(
         "particlejob", "EntityFX.renderParticle", ForeignCalls.Part.OVERRIDES, "dev.aetheris.mc189.perf.mixin.quads.ParticleQuadMixin", "aetheris$quad"
      ),
      new ForeignCalls.Around(
         "widewalk",
         "RenderGlobal.setupTerrain",
         ForeignCalls.Part.INSIDE,
         "dev.aetheris.mc189.perf.mixin.terrainwalk.RenderGlobalTerrainWalkMixin",
         "aetheris$maybeSkipWalk"
      ),
      new ForeignCalls.Around(
         "widewalk",
         "RenderGlobal.getRenderChunkOffset",
         ForeignCalls.Part.CALLED,
         "dev.aetheris.mc189.perf.mixin.arcterrain.RenderGlobalNeighborMixin",
         "aetheris$neighbor"
      ),
      new ForeignCalls.Around(
         "clouds", "RenderGlobal.renderClouds", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.clouds.RenderGlobalCloudsMixin", "aetheris$fastClouds"
      ),
      new ForeignCalls.Around(
         "clouds", "RenderGlobal.renderCloudsFancy", ForeignCalls.Part.METHOD, "dev.aetheris.mc189.perf.mixin.clouds.RenderGlobalCloudsMixin", "aetheris$fancy"
      )
   );
   private static final Set<String> ALONE = Set.of(
      "dev.aetheris.mc189.perf.mixin.arcterrain.RenderGlobalNeighborMixin",
      "dev.aetheris.mc189.perf.mixin.d3d11frame.ListedRenderChunkMixin",
      "dev.aetheris.mc189.perf.mixin.d3d11frame.ModelListMixin",
      "dev.aetheris.mc189.perf.mixin.d3d11frame.RenderChunkMatrixBufferMixin",
      "dev.aetheris.mc189.perf.mixin.matrices.ActiveRenderInfoMixin",
      "dev.aetheris.mc189.perf.mixin.matrices.ClippingHelperImplMixin",
      "dev.aetheris.mc189.perf.mixin.matrices.EntityRendererPerspectiveMixin",
      "dev.aetheris.mc189.perf.mixin.texmirror.GuiMainMenuCopyMixin",
      "dev.aetheris.mc189.perf.mixin.texmirror.TextureUtilBindMixin",
      "dev.aetheris.mc189.perf.mixin.texmirror.TextureUtilDeleteMixin",
      "dev.aetheris.mc189.perf.mixin.texmirror.TextureUtilGenMixin"
   );
   private static final Map<String, List<ForeignCalls.Handler>> FOREIGN = new HashMap<>();
   private static final Map<String, Map<String, String>> REFMAPS = new HashMap<>();
   private static final Map<String, String> OFF = new TreeMap<>();
   private static final Set<String> LEFT_OUT = new TreeSet<>();
   private static final Map<String, WeakReference<ForeignCalls.Config>> CONFIGS = new ConcurrentHashMap<>();
   private static final Map<String, ClassNode> CODE = new HashMap<>();
   private static final Set<String> AGAIN = Set.of("fontbatch", "lightmemo", "loopcost", "noalloc");
   private static final Set<String> OWN_GATE = Set.of("fontbatch", "lightmemo");

   private ForeignCalls() {
   }

   static boolean off(String opt) {
      return OFF.containsKey(opt);
   }

   static boolean leftOut(String mixin) {
      return LEFT_OUT.contains(mixin);
   }

   public static String at(String mixin, String handler) {
      return at(new ForeignCalls.Around(null, null, ForeignCalls.Part.CALL, mixin, handler));
   }

   public static String in(String mixin, String handler) {
      return at(new ForeignCalls.Around(null, null, ForeignCalls.Part.METHOD, mixin, handler));
   }

   public static String called(String mixin, String handler) {
      return at(new ForeignCalls.Around(null, null, ForeignCalls.Part.CALLED, mixin, handler));
   }

   public static String inBut(String mixin, String handler, String stillMixin, String stillHandler) {
      if (FOREIGN.isEmpty()) {
         return null;
      } else {
         try {
            ForeignCalls.Ours o = ForeignCalls.Ours.of(mixin);
            ForeignCalls.Ours still = ForeignCalls.Ours.of(stillMixin);
            Set<String> replaced = replaced(o, o.handler(handler), still.handler(stillHandler).methods);
            return met(o.node, o.refmap, f -> f.isIn(replaced));
         } catch (RuntimeException | IOException var7) {
            return unread(mixin, var7);
         }
      }
   }

   public static Set<String> methodsOf(String mixin, String handler) throws IOException {
      return ForeignCalls.Ours.of(mixin).handler(handler).methods;
   }

   public static Map<String, String> refmap(String mixin) {
      return REFMAPS.get(mixin.replace('/', '.'));
   }

   public static boolean without(String opt, String part, String by) {
      if (by != null) {
         LOGGER.info("[perf] {}: without {}, {} changes it", opt, part, by);
      }

      return by != null;
   }

   public static ForeignCalls.Change from(String mixin, String handler, String lateMixin, String late) {
      if (FOREIGN.isEmpty()) {
         return null;
      } else {
         String by = null;

         try {
            ForeignCalls.Ours o = ForeignCalls.Ours.of(mixin);
            ForeignCalls.Ours l = ForeignCalls.Ours.of(lateMixin);
            ForeignCalls.Handler h = o.handler(handler);
            String target = targets(o.node, o.refmap).iterator().next();
            String call = l.handler(late).calls.iterator().next();
            Set<String> replaced = replaced(o, h, Set.of());
            List<ForeignCalls.Handler> theirs = FOREIGN.getOrDefault(target, List.of()).stream().filter(f -> f.isIn(replaced)).toList();
            if (theirs.isEmpty()) {
               return null;
            }

            by = theirs.get(0).mixin;

            for (MethodNode m : code(bytes(target + ".class")).methods) {
               MethodInsnNode at = h.methods.contains(m.name) ? call(m, call) : null;
               if (at != null && theirs.stream().allMatch(f -> f.methods.equals(Set.of(m.name)) && !within(f, m, null, at.getPrevious()))) {
                  return new ForeignCalls.Change(by, false);
               }
            }
         } catch (RuntimeException | IOException var15) {
            unread(mixin, var15);
         }

         return new ForeignCalls.Change(by, true);
      }
   }

   private static String at(ForeignCalls.Around a) {
      if (FOREIGN.isEmpty()) {
         return null;
      } else {
         try {
            ForeignCalls.Ours o = ForeignCalls.Ours.of(a.mixin);
            ForeignCalls.Handler h = a.part == ForeignCalls.Part.CLASS ? null : o.handler(a.handler);

            return switch (a.part) {
               case CALL -> met(o.node, o.refmap, f -> (f.kind == ForeignCalls.Kind.REDIRECT || f.kind == ForeignCalls.Kind.CHANGE) && f.meets(h));
               case METHOD -> {
                  Set<String> replaced = replaced(o, h, Set.of());
                  yield met(o.node, o.refmap, f -> f.isIn(replaced));
               }
               case INSIDE -> met(o.node, o.refmap, f -> f.sameMethod(h) && !f.atTheEnds());
               case CALLED -> called(h);
               case OVERRIDES -> (String)FOREIGN.values()
                  .stream()
                  .flatMap(Collection::stream)
                  .filter(f -> f.sameName(h))
                  .map(ForeignCalls.Handler::mixin)
                  .findFirst()
                  .orElse(null);
               case CLASS -> met(o.node, o.refmap, f -> f.kind != ForeignCalls.Kind.PLAIN);
            };
         } catch (RuntimeException | IOException var4) {
            return unread(a.mixin, var4);
         }
      }
   }

   private static String unread(String mixin, Exception e) {
      LOGGER.warn("[perf] {} not read ({})", mixin, e.toString());
      return null;
   }

   private static String called(ForeignCalls.Handler ours) {
      for (Entry<String, List<ForeignCalls.Handler>> e : FOREIGN.entrySet()) {
         for (ForeignCalls.Handler f : e.getValue()) {
            if (!Collections.disjoint(f.methods, ours.calls) || ours.calls.contains(e.getKey()) && f.methods.contains("<init>")) {
               return f.mixin;
            }
         }
      }

      return null;
   }

   private static Set<String> replaced(ForeignCalls.Ours o, ForeignCalls.Handler h, Set<String> still) throws IOException {
      Set<String> out = new HashSet<>(h.methods);

      for (String target : targets(o.node, o.refmap)) {
         byte[] game = FOREIGN.containsKey(target) ? bytes(target + ".class") : null;
         if (game != null) {
            ClassNode code = code(game);
            boolean more = true;

            while (more) {
               more = false;

               for (MethodNode m : code.methods) {
                  if (out.contains(m.name)) {
                     for (AbstractInsnNode n : m.instructions) {
                        more |= n instanceof MethodInsnNode c
                           && c.owner.equals(target)
                           && !c.name.startsWith("<")
                           && !still.contains(c.name)
                           && out.add(c.name);
                     }
                  }
               }
            }
         }
      }

      return out;
   }

   private static void decide() throws IOException {
      ForeignCalls.Config config = ForeignCalls.Config.of("aetheris.perf.mixins.json");
      boolean alone = !System.getProperty("aetheris.renderer", "").trim().toLowerCase(Locale.ROOT).endsWith("-frame");
      Set<String> replaced = replacedIn();

      for (String mixin : config.mixins) {
         String opt = Opt.nameOf(mixin.replace('/', '.'));
         if (opt != null && !OFF.containsKey(opt) && (!opt.startsWith("diag") || !Opt.inert(opt))) {
            byte[] bytes = bytes(mixin + ".class");
            boolean redirects = has(bytes, "Lorg/spongepowered/asm/mixin/injection/Redirect;");
            boolean bodies = has(bytes, "Lorg/spongepowered/asm/mixin/Overwrite;")
               || !replaced.isEmpty() && has(bytes, "targets")
               || replaced.stream().anyMatch(t -> has(bytes, t));
            if (redirects || bodies) {
               Map<String, String> refmap = config.refmap(mixin);
               ClassNode node = node(bytes);
               List<ForeignCalls.Handler> handlers = handlers(node, refmap, null, config.priority);
               if (!bodies || !lost(opt, handlers, targets(node, refmap), alone)) {
                  for (ForeignCalls.Handler h : handlers) {
                     String by = h.kind != ForeignCalls.Kind.REDIRECT ? null : met(node, refmap, f -> f.kind == ForeignCalls.Kind.REDIRECT && f.meets(h));
                     if (by != null && alone && ALONE.contains(h.mixin)) {
                        LEFT_OUT.add(h.mixin);
                        LOGGER.info("[perf] {}: without {}, {} redirects the same call", opt, h.name, by);
                        break;
                     }

                     if (by != null) {
                        OFF.put(opt, by);
                        LOGGER.info("[perf] {}: off, {} redirects the same call ({})", opt, by, h.name);
                        break;
                     }
                  }
               }
            }
         }
      }

      for (ForeignCalls.Around a : GOES_AROUND) {
         String byx = OFF.containsKey(a.opt) ? null : at(a);
         if (byx != null) {
            OFF.put(a.opt, byx);
            LOGGER.info("[perf] {}: off, it goes around {}, which {} changes", a.opt, a.place, byx);
         }
      }

      if (!OFF.containsKey("bootoverlap")) {
         overlap(config);
      }
   }

   private static Set<String> replacedIn() throws IOException {
      Set<String> out = new HashSet<>();

      for (Entry<String, List<ForeignCalls.Handler>> e : FOREIGN.entrySet()) {
         for (ForeignCalls.Handler f : e.getValue()) {
            if (f.kind == ForeignCalls.Kind.OVERWRITE || f.kind == ForeignCalls.Kind.PLAIN && method(e.getKey(), f) != null) {
               out.add(e.getKey());
               break;
            }
         }
      }

      return out;
   }

   private static boolean lost(String opt, List<ForeignCalls.Handler> ours, Set<String> targets, boolean alone) throws IOException {
      for (String target : targets) {
         for (ForeignCalls.Handler f : FOREIGN.getOrDefault(target, List.of())) {
            for (ForeignCalls.Handler h : ours) {
               boolean body = h.kind == ForeignCalls.Kind.OVERWRITE;
               boolean theirs = f.replaces()
                  && h.kind != ForeignCalls.Kind.PLAIN
                  && (!body || !AGAIN.contains(opt) || h.in.priority >= f.in.priority)
                  && lost(target, h, f);
               if (theirs && alone && ALONE.contains(h.mixin)) {
                  LEFT_OUT.add(h.mixin);
                  LOGGER.info("[perf] {}: without {}, {} replaces that method", opt, h.name, f.mixin);
                  return true;
               }

               if (theirs
                  || body
                     && !f.replaces()
                     && (!OWN_GATE.contains(opt) || f.passesOver(h.name))
                     && (lost(target, f, h) || opt.equals("gldirect") && f.isIn(h.methods) && !f.needs.isEmpty())) {
                  OFF.put(opt, f.mixin);
                  LOGGER.info(
                     "[perf] {}: off, {} {} ({})", opt, f.mixin, theirs ? "replaces a method it has code in" : "has code in a method it replaces", h.name
                  );
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean lost(String target, ForeignCalls.Handler hook, ForeignCalls.Handler body) throws IOException {
      boolean over = hook.passesOver(body.name);
      if (over || hook.methods.contains(body.name) && (hook.kind == ForeignCalls.Kind.OVERWRITE || !hook.needs.isEmpty())) {
         MethodNode game = method(target, body);
         if (game == null) {
            return false;
         } else if (hook.kind == ForeignCalls.Kind.OVERWRITE) {
            return true;
         } else if (over) {
            return hook.needs.isEmpty() || hook.needs.stream().anyMatch(n -> n.equals("*") || count(game, n) > 0);
         } else if (hook.in.priority <= body.in.priority) {
            return true;
         } else {
            MethodNode now = method(body.in.file, body);
            return hook.required && hook.needs.stream().anyMatch(n -> n.equals("*") || now == null || count(now, n) < count(game, n));
         }
      } else {
         return false;
      }
   }

   private static MethodNode method(String cls, ForeignCalls.Handler h) throws IOException {
      ClassNode node = CODE.get(cls);
      if (node == null) {
         byte[] bytes = bytes(cls + ".class");
         if (bytes == null || !has(bytes, h.name)) {
            return null;
         }

         CODE.put(cls, node = code(bytes));
      }

      return node.methods.stream().filter(m -> m.name.equals(h.name) && m.desc.equals(h.in.desc)).findFirst().orElse(null);
   }

   private static int count(MethodNode m, String member) {
      int n = 0;

      for (AbstractInsnNode i : m.instructions) {
         n += !(i instanceof MethodInsnNode c && c.name.equals(member))
               && !(i instanceof FieldInsnNode f && f.name.equals(member))
               && (i.getOpcode() != 187 || !((TypeInsnNode)i).desc.equals(member))
            ? 0
            : 1;
      }

      return n;
   }

   private static void overlap(ForeignCalls.Config perf) throws IOException {
      String mixin = "dev.aetheris.mc189.perf.mixin.bootoverlap.MinecraftBootOverlapMixin".replace('.', '/');
      Map<String, String> refmap = perf.refmap(mixin);
      ClassNode ours = node(bytes(mixin + ".class"));
      String minecraft = targets(ours, refmap).iterator().next();
      String register = null;
      String start = null;
      String window = null;

      for (ForeignCalls.Handler h : handlers(ours, refmap, null, 1000)) {
         if (h.kind == ForeignCalls.Kind.REDIRECT) {
            register = h.calls.iterator().next();
         } else if (h.kind == ForeignCalls.Kind.OTHER) {
            start = h.methods.iterator().next();
            window = h.calls.iterator().next();
         }
      }

      byte[] game = bytes(minecraft + ".class");
      if (game != null && register != null && start != null) {
         for (MethodNode m : code(game).methods) {
            MethodInsnNode from = m.name.equals("<init>") ? call(m, register) : null;
            boolean run = m.name.equals("run") && m.desc.equals("()V");
            MethodInsnNode to = run ? call(m, start) : (m.name.equals(start) ? call(m, window) : null);
            if (from != null || to != null) {
               String by = null;
               String place = "Minecraft." + (from != null ? "<init>" : (run ? "run" : "startGame"));
               if (from != null) {
                  String name = from.name;
                  by = FOREIGN.getOrDefault(from.owner, List.of())
                     .stream()
                     .filter(f -> f.methods.contains(name) || f.methods.contains("*"))
                     .map(ForeignCalls.Handler::mixin)
                     .findFirst()
                     .orElse(null);
                  place = by == null ? place : "Bootstrap.register";
               }

               if (by == null) {
                  by = FOREIGN.getOrDefault(minecraft, List.of())
                     .stream()
                     .filter(f -> (f.methods.contains(m.name) || f.methods.contains("*")) && within(f, m, from, to))
                     .map(ForeignCalls.Handler::mixin)
                     .findFirst()
                     .orElse(null);
               }

               if (by != null) {
                  OFF.put("bootoverlap", by);
                  LOGGER.info("[perf] bootoverlap: off, {} has code in {}, which would run beside the registration of the blocks", by, place);
                  return;
               }
            }
         }
      } else {
         OFF.put("bootoverlap", "not readable");
         LOGGER.warn("[perf] bootoverlap: off, there are other mods and the start of the game is not readable");
      }
   }

   private static MethodInsnNode call(MethodNode in, String name) {
      for (AbstractInsnNode n : in.instructions) {
         if (n instanceof MethodInsnNode c && c.name.equals(name)) {
            return c;
         }
      }

      return null;
   }

   private static boolean within(ForeignCalls.Handler f, MethodNode m, AbstractInsnNode from, AbstractInsnNode to) {
      if ((!f.calls.isEmpty() || !f.points.isEmpty()) && !f.calls.contains("*")) {
         for (String p : f.points) {
            boolean end = p.equals("TAIL") || p.equals("RETURN");
            if (p.equals("HEAD") ? from == null : !end || to == null) {
               return true;
            }
         }

         for (AbstractInsnNode n = from == null ? m.instructions.getFirst() : from; n != null; n = n.getNext()) {
            String name = n instanceof MethodInsnNode cx ? cx.name : (n instanceof FieldInsnNode c ? c.name : null);
            String type = n instanceof TypeInsnNode t ? t.desc : (n instanceof MethodInsnNode cxx ? cxx.owner : null);
            if (f.calls.contains(name) || f.calls.contains(type)) {
               return true;
            }

            if (n == to) {
               return false;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static String met(ClassNode ours, Map<String, String> refmap, Predicate<ForeignCalls.Handler> theirs) {
      for (String target : targets(ours, refmap)) {
         for (ForeignCalls.Handler f : FOREIGN.getOrDefault(target, List.of())) {
            if (theirs.test(f)) {
               return f.mixin;
            }
         }
      }

      return null;
   }

   private static Set<String> configs() throws ReflectiveOperationException {
      Set<String> names = new TreeSet<>();

      for (Object name : ((Set)kept(Mixins.class, "registeredConfigs")).toArray()) {
         names.add(name.toString());
      }

      return names;
   }

   private static IMixinConfig made(String name) {
      try {
         Object config = ((Map)kept(org.spongepowered.asm.mixin.transformer.Config.class, "allConfigs")).get(name);
         return ((org.spongepowered.asm.mixin.transformer.Config)config).getConfig();
      } catch (RuntimeException | ReflectiveOperationException var2) {
         LOGGER.warn("[perf] the plugin of {} is not asked ({})", name, var2.toString());
         return null;
      }
   }

   private static Object kept(Class<?> of, String field) throws ReflectiveOperationException {
      Field f = of.getDeclaredField(field);
      f.setAccessible(true);
      return f.get(null);
   }

   private static boolean applies(IMixinConfig config, String target, String mixin) {
      try {
         IMixinConfigPlugin plugin = config.getPlugin();
         return plugin == null || plugin.shouldApplyMixin(target.replace('/', '.'), mixin.replace('/', '.'));
      } catch (Throwable var4) {
         return true;
      }
   }

   private static void read(String name) throws IOException {
      ForeignCalls.Config config = ForeignCalls.Config.of(name);
      if (config != null) {
         IMixinConfig made = made(name);
         String mod = made == null ? name : FabricUtil.getModId(made, name);

         for (String mixin : config.mixins) {
            byte[] bytes = bytes(mixin + ".class");
            if (bytes != null) {
               Map<String, String> refmap = config.refmap(mixin);
               ClassNode node = node(bytes);
               List<ForeignCalls.Handler> handlers = handlers(node, refmap, mod, config.priority);
               if (!handlers.isEmpty()) {
                  for (String target : targets(node, refmap)) {
                     if (made == null || applies(made, target, mixin)) {
                        REFMAPS.put(node.name.replace('/', '.'), refmap);
                        FOREIGN.computeIfAbsent(target, k -> new ArrayList<>()).addAll(handlers);
                     }
                  }
               }
            }
         }
      }
   }

   private static Set<String> targets(ClassNode mixin, Map<String, String> refmap) {
      Set<String> out = new HashSet<>();

      for (AnnotationNode a : annotations(mixin.visibleAnnotations, mixin.invisibleAnnotations)) {
         if (a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")) {
            for (Object o : list(a, "value")) {
               out.add(((Type)o).getInternalName());
            }

            for (Object o : list(a, "targets")) {
               out.add(refmap.getOrDefault(o.toString(), o.toString()).replace('.', '/'));
            }
         }
      }

      return out;
   }

   private static List<ForeignCalls.Handler> handlers(ClassNode mixin, Map<String, String> refmap, String mod, int priority) {
      List<ForeignCalls.Handler> out = new ArrayList<>();
      String name = mixin.name.replace('/', '.');

      for (AnnotationNode a : annotations(mixin.visibleAnnotations, mixin.invisibleAnnotations)) {
         if (a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;") && value(a, "priority") instanceof Integer p) {
            priority = p;
         }
      }

      for (MethodNode m : mixin.methods) {
         ForeignCalls.In in = new ForeignCalls.In(mixin.name, priority, m.desc);
         List<AnnotationNode> all = annotations(m.visibleAnnotations, m.invisibleAnnotations);
         if ((m.access & 4096) == 0
            && !m.name.startsWith("<")
            && all.stream()
               .noneMatch(
                  ax -> ax.desc.startsWith("Lorg/spongepowered/asm/mixin/") && !REPLACES.contains(ax.desc)
                     || ax.desc.startsWith("Lcom/llamalad7/mixinextras/injector/")
               )) {
            out.add(new ForeignCalls.Handler(who(mod, name), m.name, Set.of(m.name), Set.of(), Set.of(), ForeignCalls.Kind.PLAIN, Set.of(), true, in, Set.of()));
         }

         for (AnnotationNode ax : all) {
            boolean overwrite = ax.desc.equals("Lorg/spongepowered/asm/mixin/Overwrite;");
            if (ax.desc.startsWith("Lcom/llamalad7/mixinextras/injector/") || ax.desc.startsWith("Lorg/spongepowered/asm/mixin/injection/") || overwrite) {
               Set<String> methods = new HashSet<>();
               Set<String> several = new HashSet<>();
               if (overwrite) {
                  methods.add(m.name);
               }

               for (Object o : list(ax, "method")) {
                  String reference = refmap.getOrDefault(o.toString(), o.toString());
                  methods.add(member(reference));
                  if (several(reference)) {
                     several.add(member(reference));
                  }
               }

               Set<String> calls = new HashSet<>();
               Set<String> points = new HashSet<>();

               for (Object at : list(ax, "at")) {
                  Object target = value((AnnotationNode)at, "target");
                  if (target != null && !target.toString().isEmpty()) {
                     calls.add(member(refmap.getOrDefault(target.toString(), target.toString())));
                  } else if (String.valueOf(value((AnnotationNode)at, "value")).contains("EXPRESSION")) {
                     calls.add("*");
                  } else {
                     points.add(String.valueOf(value((AnnotationNode)at, "value")));
                  }
               }

               if (!methods.isEmpty()) {
                  boolean changes = ax.desc.startsWith("Lcom/llamalad7/mixinextras/injector/")
                     || ax.desc.startsWith("Lorg/spongepowered/asm/mixin/injection/Modify") && !ax.desc.contains("ModifyVariable");
                  out.add(
                     new ForeignCalls.Handler(
                        who(mod, name),
                        m.name,
                        methods,
                        calls,
                        points,
                        overwrite
                           ? ForeignCalls.Kind.OVERWRITE
                           : (
                              ax.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;")
                                 ? ForeignCalls.Kind.REDIRECT
                                 : (changes && !calls.isEmpty() ? ForeignCalls.Kind.CHANGE : ForeignCalls.Kind.OTHER)
                           ),
                        overwrite ? Set.of() : needs(ax, m, refmap),
                        !Integer.valueOf(0).equals(value(ax, "require")),
                        in,
                        several
                     )
                  );
               }
            }
         }
      }

      return out;
   }

   private static Set<String> needs(AnnotationNode a, MethodNode handler, Map<String, String> refmap) {
      Set<String> out = new HashSet<>();
      List<Object> points = new ArrayList<>((Collection<? extends Object>)list(a, "at"));

      for (Object slice : list(a, "slice")) {
         points.addAll((Collection<? extends Object>)list((AnnotationNode)slice, "from"));
         points.addAll((Collection<? extends Object>)list((AnnotationNode)slice, "to"));
      }

      for (Object point : points) {
         AnnotationNode at = (AnnotationNode)point;
         String where = String.valueOf(value(at, "value"));
         Object target = value(at, "target");
         boolean end = where.equals("HEAD") || (where.equals("RETURN") || where.equals("TAIL")) && value(at, "ordinal") == null;
         if (target != null && !target.toString().isEmpty() && !where.equals("INVOKE_STRING")) {
            out.add(member(refmap.getOrDefault(target.toString(), target.toString())));
         } else if (!end) {
            out.add("*");
         }
      }

      if (value(a, "locals") instanceof String[] l && !l[1].equals("NO_CAPTURE")
         || a.desc.endsWith("/ModifyConstant;")
         || a.desc.endsWith("/ModifyVariable;") && !Boolean.TRUE.equals(value(a, "argsOnly"))) {
         out.add("*");
      }

      for (List<AnnotationNode>[] all : new List[][]{handler.visibleParameterAnnotations, handler.invisibleParameterAnnotations}) {
         for (List<AnnotationNode> parameter : all == null ? new List[0] : all) {
            for (AnnotationNode p : parameter == null ? List.<AnnotationNode>of() : parameter) {
               if (p.desc.endsWith("/sugar/Local;") && !Boolean.TRUE.equals(value(p, "argsOnly"))) {
                  out.add("*");
               }
            }
         }
      }

      return out;
   }

   private static String who(String mod, String mixin) {
      return mod == null ? mixin : "mod " + mod + " (" + mixin + ")";
   }

   static String member(String reference) {
      String s = selector(reference);
      if (s.startsWith("/")) {
         return "*";
      } else if (s.startsWith("L") && s.indexOf(59) == s.length() - 1) {
         return s.substring(1, s.length() - 1);
      } else {
         s = s.substring(Math.max(s.lastIndexOf(59), s.lastIndexOf(46)) + 1);
         s = s.substring(0, s.length() - quantifier(s));
         return s.isEmpty() ? "*" : s;
      }
   }

   static boolean several(String reference) {
      String s = selector(reference);
      return s.startsWith("/") || s.isEmpty() || quantifier(s) > 0;
   }

   private static String selector(String reference) {
      String s = reference.replaceAll("\\s", "");
      if (s.startsWith("/")) {
         return s;
      } else {
         if (s.startsWith("(")) {
            s = s.substring(s.indexOf(41) + 1);
         }

         int end = s.length();

         for (String c : new String[]{"(", ":", "->"}) {
            int i = s.indexOf(c);
            end = i >= 0 ? Math.min(end, i) : end;
         }

         return s.substring(0, end);
      }
   }

   private static int quantifier(String s) {
      return s.endsWith("*") || s.endsWith("+") ? 1 : (s.endsWith("}") && s.indexOf(123) >= 0 ? s.length() - s.indexOf(123) : 0);
   }

   private static List<AnnotationNode> annotations(List<AnnotationNode> a, List<AnnotationNode> b) {
      List<AnnotationNode> out = new ArrayList<>();
      if (a != null) {
         out.addAll(a);
      }

      if (b != null) {
         out.addAll(b);
      }

      return out;
   }

   private static List<?> list(AnnotationNode a, String key) {
      Object v = value(a, key);
      return v instanceof List<?> l ? l : (v == null ? List.of() : List.of(v));
   }

   private static Object value(AnnotationNode a, String key) {
      for (int i = 0; a.values != null && i + 1 < a.values.size(); i += 2) {
         if (key.equals(a.values.get(i))) {
            return a.values.get(i + 1);
         }
      }

      return null;
   }

   private static boolean has(byte[] bytes, String text) {
      byte[] t = text.getBytes(StandardCharsets.US_ASCII);

      label24:
      for (int i = 0; i <= bytes.length - t.length; i++) {
         for (int k = 0; k < t.length; k++) {
            if (bytes[i + k] != t[k]) {
               continue label24;
            }
         }

         return true;
      }

      return false;
   }

   private static ClassNode code(byte[] bytes) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 6);
      return node;
   }

   private static ClassNode node(byte[] bytes) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 7);
      return node;
   }

   private static JsonObject json(String name) throws IOException {
      byte[] b = bytes(name);
      if (b == null) {
         return null;
      } else {
         JsonObject var3;
         try (InputStreamReader in = new InputStreamReader(new ByteArrayInputStream(b), StandardCharsets.UTF_8)) {
            var3 = new JsonParser().parse(in).getAsJsonObject();
         }

         return var3;
      }
   }

   private static byte[] bytes(String resource) throws IOException {
      byte[] var2;
      try (InputStream in = ForeignCalls.class.getClassLoader().getResourceAsStream(resource)) {
         var2 = in == null ? null : in.readAllBytes();
      }

      return var2;
   }

   static {
      try {
         for (String config : Baked.on() ? Set.<String>of() : configs()) {
            if (!config.startsWith("aetheris.") && !config.startsWith("mixinextras.")) {
               read(config);
            }
         }

         if (!FOREIGN.isEmpty()) {
            decide();
            CODE.clear();
         }
      } catch (Throwable var2) {
         LOGGER.warn("[perf] other mods' mixins not read ({})", var2.toString());
      }
   }

   record Around(String opt, String place, ForeignCalls.Part part, String mixin, String handler) {
   }

   public record Change(String by, boolean anywhere) {
   }

   private record Config(String base, List<String> mixins, JsonObject refs, int priority) {
      static ForeignCalls.Config of(String name) throws IOException {
         WeakReference<ForeignCalls.Config> known = ForeignCalls.CONFIGS.get(name);
         ForeignCalls.Config c = known == null ? null : known.get();
         if (c == null && (c = parse(name)) != null) {
            ForeignCalls.CONFIGS.put(name, new WeakReference<>(c));
         }

         return c;
      }

      private static ForeignCalls.Config parse(String name) throws IOException {
         JsonObject json = ForeignCalls.json(name);
         if (json != null && json.has("package")) {
            String base = json.get("package").getAsString().replace('.', '/') + "/";
            List<String> mixins = new ArrayList<>();

            for (String list : new String[]{"mixins", "client"}) {
               if (json.has(list)) {
                  json.getAsJsonArray(list).forEach(e -> mixins.add(base + e.getAsString().replace('.', '/')));
               }
            }

            JsonObject refs = json.has("refmap") ? ForeignCalls.json(json.get("refmap").getAsString()) : null;
            return new ForeignCalls.Config(
               base, mixins, refs == null ? null : refs.getAsJsonObject("mappings"), json.has("mixinPriority") ? json.get("mixinPriority").getAsInt() : 1000
            );
         } else {
            return null;
         }
      }

      Map<String, String> refmap(String mixin) {
         Map<String, String> out = new HashMap<>();
         if (this.refs != null && this.refs.has(mixin)) {
            for (Entry<String, JsonElement> r : this.refs.getAsJsonObject(mixin).entrySet()) {
               out.put(r.getKey(), r.getValue().getAsString());
            }
         }

         return out;
      }
   }

   private record Handler(
      String mixin,
      String name,
      Set<String> methods,
      Set<String> calls,
      Set<String> points,
      ForeignCalls.Kind kind,
      Set<String> needs,
      boolean required,
      ForeignCalls.In in,
      Set<String> several
   ) {
      boolean passesOver(String method) {
         return this.several.contains(method) || this.several.contains("*");
      }

      boolean replaces() {
         return this.kind == ForeignCalls.Kind.OVERWRITE || this.kind == ForeignCalls.Kind.PLAIN;
      }

      boolean meets(ForeignCalls.Handler o) {
         return this.sameMethod(o) && common(this.calls, o.calls);
      }

      boolean sameMethod(ForeignCalls.Handler o) {
         return common(this.methods, o.methods);
      }

      boolean sameName(ForeignCalls.Handler o) {
         return !Collections.disjoint(this.methods, o.methods);
      }

      boolean isIn(Set<String> names) {
         return this.methods.contains("*") || !Collections.disjoint(this.methods, names);
      }

      boolean atTheEnds() {
         return this.kind == ForeignCalls.Kind.OTHER
            && this.calls.isEmpty()
            && !this.points.isEmpty()
            && Set.of("HEAD", "RETURN", "TAIL").containsAll(this.points);
      }

      private static boolean common(Set<String> a, Set<String> b) {
         return a.contains("*") || b.contains("*") || !Collections.disjoint(a, b);
      }
   }

   private record In(String file, int priority, String desc) {
   }

   private static enum Kind {
      REDIRECT,
      CHANGE,
      OTHER,
      PLAIN,
      OVERWRITE;
   }

   private record Ours(ClassNode node, Map<String, String> refmap) {
      static ForeignCalls.Ours of(String mixin) throws IOException {
         String name = mixin.replace('.', '/');
         return new ForeignCalls.Ours(
            ForeignCalls.node(ForeignCalls.bytes(name + ".class")),
            ForeignCalls.Config.of(Opt.nameOf(mixin) != null ? "aetheris.perf.mixins.json" : "aetheris.mixins.json").refmap(name)
         );
      }

      ForeignCalls.Handler handler(String name) {
         return ForeignCalls.handlers(this.node, this.refmap, null, 1000)
            .stream()
            .filter(h -> h.name.equals(name) && h.kind != ForeignCalls.Kind.PLAIN)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("no handler " + name));
      }
   }

   static enum Part {
      CALL,
      METHOD,
      INSIDE,
      CALLED,
      OVERRIDES,
      CLASS;
   }
}
