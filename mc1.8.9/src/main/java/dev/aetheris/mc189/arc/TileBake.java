package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcTerrain;
import dev.aetheris.bench.BenchReport;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.cull.TileCull;
import dev.aetheris.mc189.perf.font.FontGate;
import dev.aetheris.mc189.perf.light.LightGate;
import dev.aetheris.mc189.perf.mixin.arc.ArcFontRendererAccessor;
import dev.aetheris.mc189.perf.mixin.tebake.FontRendererTebakeAccessor;
import dev.aetheris.mc189.perf.mixin.tebake.RenderGlobalTebakeAccessor;
import dev.aetheris.mc189.perf.mixin.tebake.TileEntityChestRendererAccessor;
import dev.aetheris.mc189.perf.text.SignTextCache;
import dev.aetheris.mc189.shaders.Shaders;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_32120254;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37269997;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42812253;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_51270454;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_54316295;
import net.minecraft.unmapped.C_57247398;
import net.minecraft.unmapped.C_58838815;
import net.minecraft.unmapped.C_62577213;
import net.minecraft.unmapped.C_63498166;
import net.minecraft.unmapped.C_64763561;
import net.minecraft.unmapped.C_65593626;
import net.minecraft.unmapped.C_67186370;
import net.minecraft.unmapped.C_67935091;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_76333330;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_81079132;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_83623978;
import net.minecraft.unmapped.C_85546361;
import net.minecraft.unmapped.C_92437228;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95585584;

public final class TileBake {
   private static final boolean TIMING = System.getProperty("aetheris.bench") != null;
   static final byte VANILLA = 0;
   static final byte CHEST = 1;
   static final byte CHEST_PARTNER = 2;
   static final byte ENDER = 3;
   static final byte SIGN = 4;
   static final byte SKULL = 5;
   private static final int BUILT = 0;
   private static final int LIVE = 1;
   private static final int RELEASED = 2;
   private static Minecraft mc;
   private static ArcRenderer arc;
   private static volatile ArcTerrain terrain;
   private static volatile boolean active;
   private static volatile TileAtlas atlas;
   private static int atlasTexture;
   private static int atlasGeneration;
   private static volatile boolean christmas;
   private static boolean bakeChests;
   private static boolean bakeEnderChests;
   private static boolean bakeSigns;
   private static boolean bakeSkulls;
   private static boolean tecull;
   private static boolean signTextLimit;
   private static boolean warned;
   private static final ThreadLocal<C_46108969> CACHE = new ThreadLocal<>();
   private static final ThreadLocal<TileMesher> MESHER = ThreadLocal.withInitial(TileMesher::new);
   private static C_78125257[] sections = new C_78125257[64];
   private static int sectionCount;
   private static int sectionsHeld;
   private static int frame;
   private static boolean drawn;
   private static double viewX;
   private static double viewY;
   private static double viewZ;
   static final int[][] lists = new int[][]{new int[256], new int[256]};
   static final int[] counts = new int[2];
   private static long[] damaged = new long[8];
   private static int damagedCount;
   private static long statFrames;
   private static long statBaked;
   private static long statVanilla;
   private static long statNs;
   private static final AtomicLong BAKES = new AtomicLong();
   private static final AtomicLong BAKE_NS = new AtomicLong();
   private static final AtomicLong BAKED_TES = new AtomicLong();
   private static final C_32594356[] CRACK_TEST = parseCrackTest(System.getProperty("aetheris.tebake.crackTest"));
   static long drawnFrames;
   static long drawnModels;

   private TileBake() {
   }

   private static void worldLeft() {
      sectionCount = 0;
      sectionsHeld = 0;
      Arrays.fill(sections, null);
   }

   private static C_32594356[] parseCrackTest(String v) {
      if (v != null && !v.trim().isEmpty()) {
         String[] parts = v.split(";");
         C_32594356[] out = new C_32594356[parts.length];

         for (int i = 0; i < parts.length; i++) {
            String[] c = parts[i].trim().split(",");
            out[i] = new C_32594356(Integer.parseInt(c[0].trim()), Integer.parseInt(c[1].trim()), Integer.parseInt(c[2].trim()));
         }

         return out;
      } else {
         return null;
      }
   }

   static void devCrackTest(Minecraft minecraft) {
      if (CRACK_TEST != null && minecraft.f_26407825 != null) {
         for (int i = 0; i < CRACK_TEST.length; i++) {
            minecraft.f_48619021.m_83094077(-4242 - i, CRACK_TEST[i], 5);
         }
      }
   }

   static void start(Minecraft minecraft, ArcRenderer renderer, ArcTerrain t) {
      if (Opt.tebakeRequested()) {
         if (!LightGate.OPEN) {
            AetherisClient.LOGGER.info("[arc] block entities are not baked: another mod changes the light");
         } else {
            mc = minecraft;
            arc = renderer;
            C_73390696 d = C_73390696.f_87512249;
            boolean all = same("all", C_73390696.class, C_62577213.class, C_36076665.class, C_94760802.class, C_67186370.class, C_92437228.class);
            bakeChests = all && rendererIs(d, C_51369719.class, C_54316295.class) && same("chests", C_54316295.class, C_81079132.class, C_95585584.class);
            bakeEnderChests = all && rendererIs(d, C_85546361.class, C_83623978.class) && same("ender chests", C_83623978.class, C_81079132.class);
            bakeSigns = all && FontGate.OPEN && rendererIs(d, C_22460678.class, C_64763561.class) && same("signs", C_64763561.class, C_51270454.class);
            bakeSkulls = all && rendererIs(d, C_44755940.class, C_29751036.class) && same("skulls", C_29751036.class, C_32120254.class, C_37269997.class);
            TileKeep.start(bakeSkulls && same("players' heads", C_44755940.class));
            if (bakeChests) {
               christmas = ((TileEntityChestRendererAccessor)d.m_41930510(C_51369719.class)).aetheris$isChristmas();
            }

            tecull = Opt.enabled("tecull");
            signTextLimit = Opt.enabled("signcache");
            terrain = t;
            ((C_67935091)mc.m_11332062()).m_53526000(new TileBake.Reloader());
            if (atlas == null) {
               terrain = null;
               AetherisClient.LOGGER.warn("[arc] block entity atlas unavailable: block entities render the vanilla way");
            } else {
               active = true;
               AetherisClient.LOGGER
                  .info(
                     "[arc] block entities baked into ARC (chests {}, ender chests {}, signs {}, skulls {})",
                     bakeChests,
                     bakeEnderChests,
                     bakeSigns,
                     bakeSkulls
                  );
            }
         }
      }
   }

   private static boolean rendererIs(C_73390696 d, Class<? extends C_40735137> te, Class<?> renderer) {
      C_62577213<?> r = d.m_41930510(te);
      return r != null && r.getClass() == renderer;
   }

   private static boolean same(String what, Class<?>... classes) {
      String other = MixinTargets.theirs(classes);
      if (other != null) {
         AetherisClient.LOGGER.info("[arc] block entities: {}: {} drawn the vanilla way", other, what);
      }

      return other == null;
   }

   static void stop() {
      active = false;
      terrain = null;
   }

   public static boolean active() {
      return active && !Shaders.active();
   }

   public static void captureCache(C_46108969 cache) {
      CACHE.set(cache);
   }

   public static void clearCache() {
      CACHE.remove();
   }

   public static void bakeSection(C_68333747 renderChunk, C_10443251 generator) {
      C_46108969 cache = CACHE.get();
      CACHE.remove();
      TileAtlas a = atlas;
      ArcTerrain t = terrain;
      if (cache != null && a != null && t != null && active) {
         C_78125257 cc = generator.m_05527801();
         if (cc != null && cc != C_78125257.f_72200739) {
            List<C_40735137> list = cc.m_84877672();
            int n = list.size();
            if (n != 0) {
               long t0 = System.nanoTime();
               C_23014920 font = mc.f_21497584;
               TileBake.SectionBake b = new TileBake.SectionBake(renderChunk, list, a.generation, fontState(font), Features.NICK_HIDER.state());
               TileMesher m = MESHER.get();
               int baked = 0;

               for (int i = 0; i < n; i++) {
                  C_40735137 te = b.tes[i];

                  try {
                     if (te instanceof C_51369719) {
                        if (bakeChests) {
                           bakeChest(b, i, (C_51369719)te, cache, m, a, t);
                        }
                     } else if (te instanceof C_22460678) {
                        if (bakeSigns) {
                           bakeSign(b, i, (C_22460678)te, cache, m, a, t, font);
                        }
                     } else if (te instanceof C_85546361) {
                        if (bakeEnderChests) {
                           bakeEnderChest(b, i, te, cache, m, a, t);
                        }
                     } else if (te instanceof C_44755940 && bakeSkulls) {
                        bakeSkull(b, i, (C_44755940)te, cache, m, a, t);
                     }
                  } catch (RuntimeException var17) {
                     b.drop(i, t);
                     warnOnce("bake of " + te.getClass().getSimpleName() + " failed: " + var17);
                  }

                  if (b.kind[i] != 0) {
                     baked++;
                  }
               }

               if (baked != 0 || TileKeep.wanted()) {
                  ((TileBakeHolder)cc).aetheris$setTileBake(b);
                  generator.m_09644687(b::release);
                  if (TIMING) {
                     BAKES.incrementAndGet();
                     BAKE_NS.addAndGet(System.nanoTime() - t0);
                     BAKED_TES.addAndGet(baked);
                  }
               }
            }
         }
      }
   }

   private static void warnOnce(String msg) {
      if (!warned) {
         warned = true;
         AetherisClient.LOGGER.warn("[arc] tebake: {}", msg);
      }
   }

   static int fontState(C_23014920 font) {
      return (font.m_04045367() ? 1 : 0) | (font.m_47211777() ? 2 : 0);
   }

   private static boolean isChest(C_46108969 cache, C_32594356 p, int type) {
      C_81592558 b = cache.m_77852500(p).m_41958956();
      return b instanceof C_57247398 && ((C_57247398)b).f_58500326 == type;
   }

   private static int chestYaw(int meta) {
      switch (meta) {
         case 2:
            return 180;
         case 3:
         default:
            return 0;
         case 4:
            return 90;
         case 5:
            return -90;
      }
   }

   private static void bakeChest(TileBake.SectionBake b, int i, C_51369719 te, C_46108969 cache, TileMesher m, TileAtlas a, ArcTerrain t) {
      C_32594356 p = te.m_98430793();
      C_15815210 st = cache.m_77852500(p);
      C_81592558 block = st.m_41958956();
      if (block instanceof C_57247398) {
         int type = ((C_57247398)block).f_58500326;
         if (!isChest(cache, p.m_27527718(), type) && !isChest(cache, p.m_10876766(), type)) {
            int meta = block.m_14593609(st);
            if (meta >= 2 && meta <= 5) {
               boolean xp = isChest(cache, p.m_15177183(), type);
               boolean zp = isChest(cache, p.m_76976825(), type);
               boolean large = xp || zp;
               int region;
               if (christmas) {
                  region = large ? 5 : 4;
               } else if (type == 1) {
                  region = large ? 3 : 2;
               } else {
                  region = large ? 1 : 0;
               }

               m.begin(a, cache.m_72193523(p, 0));
               m.translate(0.0, 1.0, 1.0);
               m.scale(1.0, -1.0, -1.0);
               m.translate(0.5, 0.5, 0.5);
               if (meta == 2 && xp) {
                  m.translate(1.0, 0.0, 0.0);
               }

               if (meta == 5 && zp) {
                  m.translate(0.0, 0.0, -1.0);
               }

               m.rotateY(chestYaw(meta));
               m.translate(-0.5, -0.5, -0.5);
               chestModel(m, region, large);
               int h = m.build(t, p.m_32364273(), p.m_62825721(), p.m_23514936());
               if (h > 0) {
                  b.kind[i] = 1;
                  b.model[i] = h;
                  b.meta[i] = meta;
                  b.extra[i] = (xp ? 1 : 0) | (zp ? 2 : 0) | type << 2;
               }
            }
         } else {
            b.kind[i] = 2;
         }
      }
   }

   private static void chestModel(TileMesher m, int region, boolean large) {
      float tw = large ? 128.0F : 64.0F;
      int w = large ? 30 : 14;
      m.part(1.0, 7.0, 15.0, region, tw, 64.0F, 0, 0, 0.0F, -5.0F, -14.0F, w, 5, 14, 0.0F, false);
      m.part(large ? 16.0 : 8.0, 7.0, 15.0, region, tw, 64.0F, 0, 0, -1.0F, -2.0F, -15.0F, 2, 4, 1, 0.0F, false);
      m.part(1.0, 6.0, 1.0, region, tw, 64.0F, 0, 19, 0.0F, 0.0F, 0.0F, w, 10, 14, 0.0F, false);
   }

   private static void bakeEnderChest(TileBake.SectionBake b, int i, C_40735137 te, C_46108969 cache, TileMesher m, TileAtlas a, ArcTerrain t) {
      C_32594356 p = te.m_98430793();
      C_15815210 st = cache.m_77852500(p);
      if (st.m_41958956() instanceof C_63498166) {
         int meta = st.m_41958956().m_14593609(st);
         m.begin(a, cache.m_72193523(p, 0));
         m.translate(0.0, 1.0, 1.0);
         m.scale(1.0, -1.0, -1.0);
         m.translate(0.5, 0.5, 0.5);
         m.rotateY(chestYaw(meta));
         m.translate(-0.5, -0.5, -0.5);
         chestModel(m, 6, false);
         int h = m.build(t, p.m_32364273(), p.m_62825721(), p.m_23514936());
         if (h > 0) {
            b.kind[i] = 3;
            b.model[i] = h;
            b.meta[i] = meta;
         }
      }
   }

   private static boolean plainText(C_95231345 c) {
      if (!(c instanceof C_69136080)) {
         return false;
      } else {
         for (C_95231345 s : c.m_45452323()) {
            if (!plainText(s)) {
               return false;
            }
         }

         return true;
      }
   }

   private static void bakeSign(TileBake.SectionBake b, int i, C_22460678 te, C_46108969 cache, TileMesher m, TileAtlas a, ArcTerrain t, C_23014920 font) {
      if (fontState(font) == 0) {
         C_32594356 p = te.m_98430793();
         C_15815210 st = cache.m_77852500(p);
         C_81592558 block = st.m_41958956();
         boolean standing = block == C_53524147.f_27539439;
         if (standing || block == C_53524147.f_49412985) {
            int meta = block.m_14593609(st);
            C_95231345[] refs = (C_95231345[])te.f_27758266.clone();
            String[] lines = new String[refs.length];

            for (int j = 0; j < refs.length; j++) {
               C_95231345 c = refs[j];
               if (c != null) {
                  if (!plainText(c)) {
                     return;
                  }

                  List<C_95231345> split = C_76333330.m_07783905(c, 90, font, false, true);
                  lines[j] = split != null && !split.isEmpty() ? split.get(0).m_42269114() : "";
               }
            }

            float f = 0.6666667F;
            m.begin(a, cache.m_72193523(p, 0));
            m.translate(0.5, 0.75F * f, 0.5);
            if (standing) {
               m.rotateY(-(meta * 360 / 16.0F));
            } else {
               float yaw = meta == 2 ? 180.0F : (meta == 4 ? 90.0F : (meta == 5 ? -90.0F : 0.0F));
               m.rotateY(-yaw);
               m.translate(0.0, -0.3125, -0.4375);
            }

            m.push();
            m.scale(f, -f, -f);
            m.part(0.0, 0.0, 0.0, 7, 64.0F, 32.0F, 0, 0, -12.0F, -14.0F, -1.0F, 24, 12, 2, 0.0F, false);
            if (standing) {
               m.part(0.0, 0.0, 0.0, 7, 64.0F, 32.0F, 0, 14, -1.0F, -2.0F, -1.0F, 2, 14, 2, 0.0F, false);
            }

            m.pop();
            int model = m.build(t, p.m_32364273(), p.m_62825721(), p.m_23514936());
            if (model > 0) {
               b.model[i] = model;
               m.restart();
               float h = 0.015625F * f;
               m.translate(0.0, 0.5F * f, 0.07F * f);
               m.scale(h, -h, h);
               float lit = m.textLight(h);
               int[] charWidth = ((ArcFontRendererAccessor)font).aetheris$arcCharWidth();
               int[] colorCode = ((FontRendererTebakeAccessor)font).aetheris$colorCode();

               for (int jx = 0; jx < lines.length; jx++) {
                  String s = lines[jx];
                  if (s != null && !m.text(s, -font.m_09235706(s) / 2, jx * 10 - lines.length * 5, 0, lit, charWidth, colorCode, font.f_30706543)) {
                     b.drop(i, t);
                     return;
                  }
               }

               int text = m.build(t, p.m_32364273(), p.m_62825721(), p.m_23514936());
               if (text < 0) {
                  b.drop(i, t);
               } else {
                  b.kind[i] = 4;
                  b.text[i] = text;
                  b.meta[i] = meta;
                  b.extra[i] = standing ? 1 : 0;
                  b.refs[i] = refs;
               }
            }
         }
      }
   }

   private static void bakeSkull(TileBake.SectionBake b, int i, C_44755940 te, C_46108969 cache, TileMesher m, TileAtlas a, ArcTerrain t) {
      int type = te.m_32489636();
      if (type != 3) {
         int rot = te.m_16554456();
         C_32594356 p = te.m_98430793();
         C_15815210 st = cache.m_77852500(p);
         if (st.m_41958956() instanceof C_42812253) {
            int facing = st.m_41958956().m_14593609(st) & 7;
            float yaw = rot * 360 / 16.0F;
            m.begin(a, cache.m_72193523(p, 0));
            switch (facing) {
               case 1:
                  m.translate(0.5, 0.0, 0.5);
                  break;
               case 2:
                  m.translate(0.5, 0.25, 0.74F);
                  break;
               case 3:
                  m.translate(0.5, 0.25, 0.26F);
                  yaw = 180.0F;
                  break;
               case 4:
                  m.translate(0.74F, 0.25, 0.5);
                  yaw = 270.0F;
                  break;
               default:
                  m.translate(0.26F, 0.25, 0.5);
                  yaw = 90.0F;
            }

            m.scale(-1.0, -1.0, 1.0);
            float rad = yaw / (180.0F / (float)Math.PI);
            if (rad != 0.0F) {
               m.rotateY(rad * (180.0F / (float)Math.PI));
            }

            float texH = 32.0F;
            int region;
            switch (type) {
               case 1:
                  region = 10;
                  break;
               case 2:
                  region = 11;
                  texH = 64.0F;
                  break;
               case 3:
               default:
                  region = 9;
                  break;
               case 4:
                  region = 12;
            }

            m.box(region, 64.0F, texH, 0, 0, -4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F, true);
            if (type == 2) {
               m.box(region, 64.0F, 64.0F, 32, 0, -4.0F, -8.0F, -4.0F, 8, 8, 8, 0.25F, true);
            }

            int h = m.build(t, p.m_32364273(), p.m_62825721(), p.m_23514936());
            if (h > 0) {
               b.kind[i] = 5;
               b.model[i] = h;
               b.meta[i] = facing;
               b.extra[i] = type | rot << 8;
            }
         }
      }
   }

   public static void onReplace(C_78125257 old, C_78125257 next) {
      if (old != null && old != next) {
         Object b = ((TileBakeHolder)old).aetheris$tileBake();
         if (b != null) {
            ((TileBake.SectionBake)b).release();
         }
      }
   }

   static void beginSections() {
      sectionCount = 0;
   }

   static void noteSection(C_78125257 cc) {
      if (((TileBakeHolder)cc).aetheris$tileBake() != null) {
         if (sectionCount == sections.length) {
            sections = Arrays.copyOf(sections, sectionCount * 2);
         }

         sections[sectionCount++] = cc;
      }
   }

   static void endSections() {
      if (sectionCount < sectionsHeld) {
         Arrays.fill(sections, sectionCount, sectionsHeld, null);
      }

      sectionsHeld = sectionCount;
   }

   static void beginFrame() {
      drawn = false;
      counts[0] = 0;
      counts[1] = 0;
   }

   static void markDrawn() {
      drawn = true;
      drawnFrames++;
      drawnModels = drawnModels + counts[0];
   }

   static boolean drawn() {
      return drawn;
   }

   public static void endEntities() {
      drawn = false;
   }

   static int collect(double partialTicks, C_42232651 e) {
      long t0 = TIMING ? System.nanoTime() : 0L;
      frame++;
      TileKeep.mode = 0;
      ArcTerrain t = terrain;
      TileAtlas a = atlas;
      if (t != null && a != null && active) {
         viewX = e.f_09368719 + (e.f_78826675 - e.f_09368719) * partialTicks;
         viewY = e.f_93723721 + (e.f_31030949 - e.f_93723721) * partialTicks;
         viewZ = e.f_84066837 + (e.f_97691941 - e.f_84066837) * partialTicks;
         collectDamaged();
         if (!sort(t, a, TileKeep.begin(sections, sectionCount, viewX, viewY, viewZ))) {
            withoutKept(t, a);
         }

         if (TIMING) {
            statNs = statNs + (System.nanoTime() - t0);
            statFrames++;
         }

         return counts[0] + counts[1];
      } else {
         return 0;
      }
   }

   static void takeBack() {
      if (active) {
         withoutKept(terrain, atlas);
      }
   }

   private static void withoutKept(ArcTerrain t, TileAtlas a) {
      TileKeep.mode = 0;
      counts[0] = 0;
      counts[1] = 0;
      if (t != null && a != null) {
         sort(t, a, 0);
      }
   }

   private static boolean sort(ArcTerrain t, TileAtlas a, int keep) {
      double cx = viewX;
      double cy = viewY;
      double cz = viewZ;
      int font = fontState(mc.f_21497584);
      int nick = Features.NICK_HIDER.state();
      int baked = 0;
      int vanilla = 0;

      for (int s = 0; s < sectionCount; s++) {
         TileBake.SectionBake b = (TileBake.SectionBake)((TileBakeHolder)sections[s]).aetheris$tileBake();
         if (b != null && b.generation == a.generation && b.ensureLive(t)) {
            ArrayList<C_40735137> rest = b.remainder;
            rest.clear();
            C_40735137[] tes = b.tes;

            for (int i = 0; i < tes.length; i++) {
               C_40735137 te = tes[i];
               boolean asBaked;
               switch (b.kind[i]) {
                  case 1:
                     asBaked = chestStatic(b, i, (C_51369719)te);
                     break;
                  case 2:
                     C_51369719 c = (C_51369719)te;
                     if (c.f_76573272 != null || c.f_51108160 != null) {
                        continue;
                     }

                     asBaked = false;
                     break;
                  case 3:
                     C_85546361 c_675 = (C_85546361)te;
                     asBaked = c_675.f_22238538 == 0.0F && c_675.f_50473126 == 0.0F && te.m_99453028() == b.meta[i] && !isDamaged(te.m_98430793());
                     break;
                  case 4:
                     asBaked = signStatic(b, i, (C_22460678)te, font, nick);
                     break;
                  case 5:
                     asBaked = skullStatic(b, i, (C_44755940)te);
                     break;
                  default:
                     asBaked = false;
               }

               if (!asBaked) {
                  if (keep != 2 || b.keptIn(i) != TileKeep.serial) {
                     if (keep == 1 && te instanceof C_44755940) {
                        if (b.kind[i] == 0) {
                           TileKeep.head(b, i, te);
                        } else {
                           TileKeep.unknown("a baked head left to the loop");
                        }
                     } else if (keep == 1 && ArcEntityBridge.mayBlend(te)) {
                        TileKeep.boundary(te);
                     }

                     rest.add(te);
                     vanilla++;
                  }
               } else {
                  double d = te.m_88525252(cx, cy, cz);
                  if (!(d >= te.m_63676680()) && (!tecull || !(d > TileCull.limitSq(te)))) {
                     add(0, b.model[i]);
                     int text = b.text[i];
                     if (text > 0 && (!signTextLimit || d <= SignTextCache.textDistanceSq())) {
                        add(1, text);
                     }

                     baked++;
                  }
               }
            }

            b.frame = frame;
         } else {
            if (keep == 2) {
               return false;
            }

            TileKeep.unknown("a section without its bake");
         }
      }

      if (TIMING) {
         statBaked += baked;
         statVanilla += vanilla;
      }

      return true;
   }

   private static void add(int list, int handle) {
      int n = counts[list];
      int[] a = lists[list];
      if (n == a.length) {
         a = Arrays.copyOf(a, n * 2);
         lists[list] = a;
      }

      a[n] = handle;
      counts[list] = n + 1;
   }

   private static boolean lidClosed(C_51369719 c) {
      return c == null || c.f_30164962 == 0.0F && c.f_82155738 == 0.0F;
   }

   private static boolean chestStatic(TileBake.SectionBake b, int i, C_51369719 c) {
      int x = b.extra[i];
      C_51369719 xp = c.f_70017841;
      C_51369719 zp = c.f_39924096;
      return c.f_76573272 == null
         && c.f_51108160 == null
         && xp != null == ((x & 1) != 0)
         && zp != null == ((x & 2) != 0)
         && lidClosed(c)
         && lidClosed(xp)
         && lidClosed(zp)
         && c.m_99453028() == b.meta[i]
         && c.m_33117904() == x >> 2
         && !isDamaged(c.m_98430793())
         && (xp == null || !isDamaged(xp.m_98430793()))
         && (zp == null || !isDamaged(zp.m_98430793()));
   }

   private static boolean signStatic(TileBake.SectionBake b, int i, C_22460678 s, int font, int nick) {
      if (nick != b.nick) {
         b.requestRebuild(i);
         return false;
      } else {
         C_95231345[] refs = b.refs[i];
         C_95231345[] now = s.f_27758266;

         for (int j = 0; j < refs.length; j++) {
            if (now[j] != refs[j]) {
               b.requestRebuild(i);
               return false;
            }
         }

         boolean standing = b.extra[i] != 0;
         return s.f_23440166 < 0
            && font == b.fontState
            && s.m_99453028() == b.meta[i]
            && s.m_17864208() == C_53524147.f_27539439 == standing
            && !isDamaged(s.m_98430793());
      }
   }

   private static boolean skullStatic(TileBake.SectionBake b, int i, C_44755940 s) {
      int x = b.extra[i];
      if (s.m_32489636() == (x & 0xFF) && s.m_16554456() == x >> 8) {
         return (s.m_99453028() & 7) == b.meta[i] && !isDamaged(s.m_98430793());
      } else {
         b.requestRebuild(i);
         return false;
      }
   }

   private static void collectDamaged() {
      damagedCount = 0;
      Map<Integer, C_58838815> map = ((RenderGlobalTebakeAccessor)mc.f_48619021).aetheris$damagedBlocks();
      if (!map.isEmpty()) {
         for (C_58838815 p : map.values()) {
            if (damagedCount == damaged.length) {
               damaged = Arrays.copyOf(damaged, damagedCount * 2);
            }

            damaged[damagedCount++] = p.m_16942310().m_14165896();
         }
      }
   }

   private static boolean isDamaged(C_32594356 p) {
      if (damagedCount == 0) {
         return false;
      } else {
         long k = p.m_14165896();

         for (int i = 0; i < damagedCount; i++) {
            if (damaged[i] == k) {
               return true;
            }
         }

         return false;
      }
   }

   public static List<C_40735137> tileEntities(C_78125257 cc, List<C_40735137> all) {
      if (!drawn) {
         return all;
      } else {
         Object o = ((TileBakeHolder)cc).aetheris$tileBake();
         if (o == null) {
            if (!all.isEmpty()) {
               TileKeep.unknown("a section that was never baked");
            }

            return all;
         } else {
            TileBake.SectionBake b = (TileBake.SectionBake)o;
            return (List<C_40735137>)(b.frame == frame ? b.remainder : all);
         }
      }
   }

   static int atlasTexture() {
      return atlasTexture;
   }

   static void resetStats() {
      statFrames = 0L;
      statBaked = 0L;
      statVanilla = 0L;
      statNs = 0L;
      BAKES.set(0L);
      BAKE_NS.set(0L);
      BAKED_TES.set(0L);
   }

   static void fillReport(BenchReport r) {
      r.arcTileBake = active;
      long f = Math.max(1L, statFrames);
      r.arcTileBakedPerFrame = (double)statBaked / f;
      r.arcTileVanillaPerFrame = (double)statVanilla / f;
      r.arcTileJavaUsPerFrame = statNs / 1000.0 / f;
      long bakes = BAKES.get();
      r.arcTileSectionBakes = bakes;
      r.arcTileBakeUsAvg = bakes > 0L ? BAKE_NS.get() / 1000.0 / bakes : 0.0;
      r.arcTileBakedTes = BAKED_TES.get();
   }

   static {
      WorldEnd.onLeave(TileBake::worldLeft);
   }

   private static final class Reloader implements C_65593626 {
      @Override
      public void m_94505059(C_52500310 manager) {
         ArcRenderer r = TileBake.arc;
         if (r != null && !r.failed()) {
            try {
               TileAtlas a = TileAtlas.load(manager, ((ArcFontRendererAccessor)TileBake.mc.f_21497584).aetheris$arcFontTexture(), ++TileBake.atlasGeneration);
               if (TileBake.atlasTexture <= 0) {
                  TileBake.atlasTexture = r.createTexture(a.width, a.height, a.argb, false, false);
                  if (TileBake.atlasTexture <= 0) {
                     throw new IllegalStateException("arc_texture_create failed");
                  }
               } else if (!r.updateTexture(TileBake.atlasTexture, a.width, a.height, a.argb)) {
                  throw new IllegalStateException("arc_texture_update failed");
               }

               a.argb = null;
               TileBake.atlas = a;
               TileKeep.changed();
               AetherisClient.LOGGER.info("[arc] block entity atlas {}x{} (generation {})", a.width, a.height, a.generation);
            } catch (Exception var4) {
               TileBake.atlas = null;
               AetherisClient.LOGGER.warn("[arc] block entity atlas could not be built: {}", var4.toString());
            }
         }
      }
   }

   static final class SectionBake {
      final C_68333747 renderChunk;
      final C_40735137[] tes;
      final byte[] kind;
      final int[] model;
      final int[] text;
      final int[] meta;
      final int[] extra;
      final C_95231345[][] refs;
      final int generation;
      final int fontState;
      final int nick;
      private boolean rebuildRequested;
      private int state = 0;
      final ArrayList<C_40735137> remainder;
      int frame = -1;
      private int[] kept;

      SectionBake(C_68333747 renderChunk, List<C_40735137> list, int generation, int fontState, int nick) {
         int n = list.size();
         this.renderChunk = renderChunk;
         this.tes = list.toArray(new C_40735137[n]);
         this.kind = new byte[n];
         this.model = new int[n];
         this.text = new int[n];
         this.meta = new int[n];
         this.extra = new int[n];
         this.refs = new C_95231345[n][];
         this.generation = generation;
         this.fontState = fontState;
         this.nick = nick;
         this.remainder = new ArrayList<>(n);
      }

      void keep(int i, int serial) {
         if (this.kept == null) {
            this.kept = new int[this.tes.length];
         }

         this.kept[i] = serial;
      }

      int keptIn(int i) {
         return this.kept == null ? 0 : this.kept[i];
      }

      void drop(int i, ArcTerrain t) {
         if (this.model[i] > 0) {
            t.releaseMesh(this.model[i]);
         }

         if (this.text[i] > 0) {
            t.releaseMesh(this.text[i]);
         }

         this.model[i] = 0;
         this.text[i] = 0;
         this.kind[i] = 0;
      }

      synchronized boolean ensureLive(ArcTerrain t) {
         if (this.state == 0) {
            for (int i = 0; i < this.kind.length; i++) {
               if (this.kind[i] != 0 && this.kind[i] != 2) {
                  int r = t.commitMesh(this.model[i]);
                  if (r == 0 && this.text[i] > 0) {
                     r = t.commitMesh(this.text[i]);
                  }

                  if (r != 0) {
                     TileBake.warnOnce("arc_mesh_commit failed (" + r + ")");
                     this.drop(i, t);
                  }
               }
            }

            this.state = 1;
         }

         return this.state == 1;
      }

      synchronized void release() {
         if (this.state != 2) {
            this.state = 2;
            ArcTerrain t = TileBake.terrain;
            if (t != null) {
               for (int i = 0; i < this.kind.length; i++) {
                  if (this.model[i] > 0) {
                     t.releaseMesh(this.model[i]);
                  }

                  if (this.text[i] > 0) {
                     t.releaseMesh(this.text[i]);
                  }
               }
            }
         }
      }

      void requestRebuild(int i) {
         if (!this.rebuildRequested) {
            this.rebuildRequested = true;
            this.renderChunk.m_53687520(true);
         }
      }
   }
}
