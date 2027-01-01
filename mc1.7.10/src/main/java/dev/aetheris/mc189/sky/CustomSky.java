package dev.aetheris.mc189.sky;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_34530577;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_65593626;
import net.minecraft.util.BlockPos;
import org.lwjgl.opengl.GL14;

public final class CustomSky extends Module implements C_65593626 {
   private static final String[] ROOTS = new String[]{"optifine/", "mcpatcher/"};
   private static final int MAX_LAYERS = 256;
   private Map<Integer, SkyLayer[]> worlds = new HashMap<>();
   private long lastNanos;
   private int lastRun;
   private Map<Integer, CustomSky.Celestial> suns = new HashMap<>();
   private Map<Integer, CustomSky.Celestial> moons = new HashMap<>();
   private boolean celestialBlend;
   private boolean celestialSubtract;
   private float celestialAlpha;
   private final Map<C_22168528, C_45915694> textures = new HashMap<>();

   public CustomSky() {
      super("customsky", "Custom Sky", "Shows the sky textures of resource packs that have them (OptiFine format).", Category.VISUAL, true);
   }

   public boolean overrides(int dimension, boolean sun) {
      return (sun ? this.suns : this.moons).containsKey(dimension);
   }

   public int layers(int dimension) {
      SkyLayer[] l = this.worlds.get(dimension);
      return l == null ? 0 : l.length;
   }

   @Override
   public void m_94505059(C_52500310 rm) {
      for (C_45915694 t : this.textures.values()) {
         t.m_39685013();
      }

      this.textures.clear();
      Map<Integer, SkyLayer[]> out = new HashMap<>();
      Map<Integer, CustomSky.Celestial> sunsOut = new HashMap<>();
      Map<Integer, CustomSky.Celestial> moonsOut = new HashMap<>();

      for (int dim : new int[]{0, 1, -1}) {
         for (String root : ROOTS) {
            List<SkyLayer> layers = load(rm, root, dim);
            if (!layers.isEmpty()) {
               layers.removeIf(layer -> !this.loadTexture(rm, layer.texture));
               out.put(dim, layers.toArray(new SkyLayer[0]));
               AetherisClient.LOGGER.info("Custom sky: {} layers for world{} from {}sky", layers.size(), dim, root);
               break;
            }
         }

         CustomSky.Celestial sun = this.loadCelestial(rm, "sun", dim);
         if (sun != null) {
            sunsOut.put(dim, sun);
         }

         CustomSky.Celestial moon = this.loadCelestial(rm, "moon_phases", dim);
         if (moon != null) {
            moonsOut.put(dim, moon);
         }
      }

      this.worlds = out;
      this.suns = sunsOut;
      this.moons = moonsOut;
   }

   private boolean loadTexture(C_52500310 rm, C_22168528 loc) {
      if (this.textures.containsKey(loc)) {
         return true;
      } else {
         C_45915694 t = new C_45915694(loc);

         try {
            t.m_18285387(rm);
            this.textures.put(loc, t);
            return true;
         } catch (Exception var5) {
            AetherisClient.LOGGER.warn("Custom sky: could not load {}", loc, var5);
            t.m_39685013();
            return false;
         }
      }
   }

   private CustomSky.Celestial loadCelestial(C_52500310 rm, String name, int dim) {
      for (String root : ROOTS) {
         String dir = root + "sky/world" + dim + "/";
         Properties p = read(rm, new C_22168528(dir + name + ".properties"));
         if (p != null) {
            C_22168528 texture = resolve(p.getProperty("source"), root, dir, name + ".png");
            if (!exists(rm, texture)) {
               if (p.getProperty("source") != null) {
                  AetherisClient.LOGGER.warn("Custom sky: {}{}.properties: texture {} not found", dir, name, texture);
               }

               texture = null;
            } else if (!this.loadTexture(rm, texture)) {
               texture = null;
            }

            SkyLayer.Blend blend = SkyLayer.parseBlend(p.getProperty("blend"));
            if (texture == null && blend == SkyLayer.Blend.ADD) {
               return null;
            }

            AetherisClient.LOGGER.info("Custom sky: {} for world{} from {}sky ({}, {})", name, dim, root, texture == null ? "vanilla texture" : texture, blend);
            return new CustomSky.Celestial(texture, blend);
         }
      }

      return null;
   }

   private static List<SkyLayer> load(C_52500310 rm, String root, int dim) {
      List<SkyLayer> layers = new ArrayList<>();
      String dir = root + "sky/world" + dim + "/";

      for (int i = 0; i < 256; i++) {
         Properties p = read(rm, new C_22168528(dir + "sky" + i + ".properties"));
         if (p == null) {
            if (i != 0) {
               break;
            }
         } else {
            C_22168528 texture = resolve(p.getProperty("source"), root, dir, "sky" + i + ".png");
            if (!exists(rm, texture)) {
               AetherisClient.LOGGER.warn("Custom sky: {}sky{}.properties: texture {} not found", dir, i, texture);
            } else {
               layers.add(SkyLayer.parse(texture, p));
            }
         }
      }

      return layers;
   }

   private static Properties read(C_52500310 rm, C_22168528 loc) {
      try {
         C_34530577 res = rm.m_47960211(loc);

         Properties var5;
         try (InputStream in = res.m_96038928()) {
            Properties p = new Properties();
            p.load(in);
            var5 = p;
         }

         return var5;
      } catch (RuntimeException | IOException var8) {
         return null;
      }
   }

   private static boolean exists(C_52500310 rm, C_22168528 loc) {
      try {
         rm.m_47960211(loc).m_96038928().close();
         return true;
      } catch (RuntimeException | IOException var3) {
         return false;
      }
   }

   private static C_22168528 resolve(String source, String root, String dir, String fallback) {
      String s = source == null ? "" : source.trim();
      if (s.isEmpty()) {
         return new C_22168528(dir + fallback);
      } else {
         int colon = s.indexOf(58);
         if (colon > 0) {
            return new C_22168528(s.substring(0, colon), s.substring(colon + 1));
         } else if (s.startsWith("./")) {
            return new C_22168528(dir + s.substring(2));
         } else if (s.startsWith("~/")) {
            return new C_22168528(root + s.substring(2));
         } else if (s.startsWith("/")) {
            return new C_22168528(s.substring(1));
         } else {
            return s.indexOf(47) < 0 ? new C_22168528(dir + s) : new C_22168528(s);
         }
      }
   }

   public boolean render(Minecraft mc, float partialTicks, int restoreSrc, int restoreDst) {
      if (this.isEnabled() && !this.worlds.isEmpty()) {
         C_34399650 world = mc.f_26407825;
         if (world == null) {
            return false;
         } else {
            SkyLayer[] layers = this.worlds.get(world.f_00524883.getDimensionId());
            if (layers == null) {
               return false;
            } else {
               ReplaySession replay = Replay.session();
               long now = replay != null ? replay.effectNanos() : System.nanoTime();
               int run = replay != null ? replay.run() : 0;
               if (run != this.lastRun) {
                  this.lastRun = run;
                  this.lastNanos = 0L;

                  for (SkyLayer layer : layers) {
                     layer.condition = -1.0F;
                  }
               }

               float dt = this.lastNanos == 0L ? 1.0F : Math.max(0.0F, Math.min(1.0F, (float)(now - this.lastNanos) / 1.0E9F));
               this.lastNanos = now;
               long time = Features.AMBIENCE.timeIn(world);
               float celestial = world.m_15038091(partialTicks);
               double turns = (float)Math.floorDiv(time - 6000L, 24000L) + celestial;
               float rain = world.m_77661568(partialTicks);
               float thunder = world.m_10970845(partialTicks);
               C_42232651 view = mc.getRenderViewEntity();
               BlockPos pos = view == null ? BlockPos.ORIGIN : new BlockPos(view);
               double y = view == null ? 64.0 : view.f_31030949;
               C_28105876 biome = null;
               boolean drew = false;

               for (SkyLayer layer : layers) {
                  float target = 1.0F;
                  if (layer.biomes != null || layer.heights != null) {
                     if (layer.biomes != null && biome == null) {
                        biome = world.getBiomeGenForCoords(pos);
                     }

                     boolean ok = (layer.biomes == null || layer.inBiome(biome.f_53376351, biome.f_37435859)) && layer.atHeight(y);
                     target = ok ? 1.0F : 0.0F;
                  }

                  if (layer.condition < 0.0F) {
                     layer.condition = target;
                  } else {
                     float step = dt / layer.transition;
                     layer.condition = target > layer.condition ? Math.min(target, layer.condition + step) : Math.max(target, layer.condition - step);
                  }

                  if (layer.onDay(time)) {
                     float b = layer.timeFade(time) * layer.weather(rain, thunder) * layer.condition;
                     if (!(b <= 0.001F)) {
                        this.drawLayer(mc, layer, b, turns);
                        drew = true;
                     }
                  }
               }

               if (drew) {
                  GlStateManager.enableBlend();
                  GlStateManager.tryBlendFuncSeparate(restoreSrc, restoreDst, 1, 0);
                  GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               }

               return drew;
            }
         }
      } else {
         return false;
      }
   }

   public boolean bindCelestial(boolean sun, float partialTicks) {
      C_34399650 world = Minecraft.m_20213497().f_26407825;
      CustomSky.Celestial c = null;
      if (this.isEnabled() && world != null && (!this.suns.isEmpty() || !this.moons.isEmpty())) {
         c = (sun ? this.suns : this.moons).get(world.f_00524883.getDimensionId());
      }

      boolean own = c != null && c.texture != null;
      if (own) {
         GlStateManager.bindTexture(this.textures.get(c.texture).m_94041999());
      }

      SkyLayer.Blend blend = c == null ? SkyLayer.Blend.ADD : c.blend;
      this.endCelestial();
      if (blend != SkyLayer.Blend.ADD) {
         this.celestialAlpha = 1.0F - world.m_77661568(partialTicks);
         this.celestialSubtract = applyBlend(blend, this.celestialAlpha);
         this.celestialBlend = true;
      }

      return own;
   }

   public void endCelestial() {
      if (this.celestialBlend) {
         this.celestialBlend = false;
         if (this.celestialSubtract) {
            GL14.glBlendEquation(32774);
            this.celestialSubtract = false;
         }

         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         GlStateManager.color(1.0F, 1.0F, 1.0F, this.celestialAlpha);
      }
   }

   private void drawLayer(Minecraft mc, SkyLayer layer, float b, double turns) {
      GlStateManager.bindTexture(this.textures.get(layer.texture).m_94041999());
      boolean subtract = applyBlend(layer.blend, b);
      GlStateManager.pushMatrix();
      if (layer.rotate) {
         float angle = (float)(turns * layer.speed % 1.0 * 360.0);
         GlStateManager.rotate(angle, layer.axisX, layer.axisY, layer.axisZ);
      }

      drawCube();
      GlStateManager.popMatrix();
      if (subtract) {
         GL14.glBlendEquation(32774);
      }
   }

   private static boolean applyBlend(SkyLayer.Blend blend, float b) {
      boolean subtract = false;
      GlStateManager.enableBlend();
      switch (blend) {
         case ADD:
            GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, b);
            break;
         case SUBTRACT:
            GL14.glBlendEquation(32779);
            subtract = true;
            GlStateManager.tryBlendFuncSeparate(1, 1, 1, 0);
            GlStateManager.color(b, b, b, 1.0F);
            break;
         case MULTIPLY:
            GlStateManager.tryBlendFuncSeparate(774, 771, 1, 0);
            GlStateManager.color(b, b, b, b);
            break;
         case DODGE:
            GlStateManager.tryBlendFuncSeparate(774, 1, 1, 0);
            GlStateManager.color(b, b, b, 1.0F);
            break;
         case BURN:
            GlStateManager.tryBlendFuncSeparate(0, 769, 1, 0);
            GlStateManager.color(b, b, b, 1.0F);
            break;
         case SCREEN:
            GlStateManager.tryBlendFuncSeparate(775, 1, 1, 0);
            GlStateManager.color(b, b, b, 1.0F);
            break;
         case REPLACE:
            GlStateManager.tryBlendFuncSeparate(1, 0, 1, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            break;
         case OVERLAY:
            GlStateManager.tryBlendFuncSeparate(774, 768, 1, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            break;
         case ALPHA:
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, b);
      }

      return subtract;
   }

   private static void drawCube() {
      Tessellator t = Tessellator.getInstance();
      WorldRenderer w = t.getWorldRenderer();
      w.begin(7, DefaultVertexFormats.POSITION_TEX);
      double r = 50.0;
      face(w, 0, 0, -50.0, -50.0, -50.0, 50.0, -50.0, -50.0, 50.0, -50.0, 50.0, -50.0, -50.0, 50.0);
      face(w, 1, 0, -50.0, 50.0, 50.0, 50.0, 50.0, 50.0, 50.0, 50.0, -50.0, -50.0, 50.0, -50.0);
      face(w, 2, 0, 50.0, 50.0, 50.0, -50.0, 50.0, 50.0, -50.0, -50.0, 50.0, 50.0, -50.0, 50.0);
      face(w, 0, 1, -50.0, 50.0, 50.0, -50.0, 50.0, -50.0, -50.0, -50.0, -50.0, -50.0, -50.0, 50.0);
      face(w, 1, 1, -50.0, 50.0, -50.0, 50.0, 50.0, -50.0, 50.0, -50.0, -50.0, -50.0, -50.0, -50.0);
      face(w, 2, 1, 50.0, 50.0, -50.0, 50.0, 50.0, 50.0, 50.0, -50.0, 50.0, 50.0, -50.0, -50.0);
      t.draw();
   }

   private static void face(
      WorldRenderer w,
      int col,
      int row,
      double tlx,
      double tly,
      double tlz,
      double trx,
      double try_,
      double trz,
      double brx,
      double bry,
      double brz,
      double blx,
      double bly,
      double blz
   ) {
      double u0 = col / 3.0;
      double u1 = (col + 1) / 3.0;
      double v0 = row / 2.0;
      double v1 = (row + 1) / 2.0;
      w.pos(tlx, tly, tlz).tex(u0, v0).endVertex();
      w.pos(blx, bly, blz).tex(u0, v1).endVertex();
      w.pos(brx, bry, brz).tex(u1, v1).endVertex();
      w.pos(trx, try_, trz).tex(u1, v0).endVertex();
   }

   private record Celestial(C_22168528 texture, SkyLayer.Blend blend) {
   }
}
