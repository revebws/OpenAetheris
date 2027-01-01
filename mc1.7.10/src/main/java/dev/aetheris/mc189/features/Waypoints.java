package dev.aetheris.mc189.features;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.worldhud.Navigation;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_64676926;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_98861173;
import org.lwjgl.opengl.GL11;

public final class Waypoints extends Module {
   public static final int[] PALETTE = new int[]{7110143, 4906624, 16106818, 16281969, 3718648, 12616956, 16486972, 16020150};
   private static final double LABEL_DISTANCE = 8.0;
   public final KeySetting addKey = this.add(new KeySetting("addKey", "Add waypoint key", 0)).describe("Adds a waypoint where you stand. Backspace clears it.");
   public final BooleanSetting beam = this.add(new BooleanSetting("beam", "Beam", true)).describe("A column of light at each waypoint.");
   public final BooleanSetting label = this.add(new BooleanSetting("label", "Name and distance", true));
   public final SliderSetting labelSize = this.add(new SliderSetting("labelSize", "Label size", 100.0, 50.0, 200.0, 10.0).suffix("%"))
      .visibleWhen(this.label::get);
   public final BooleanSetting deathPoint = this.add(new BooleanSetting("deathPoint", "Death point", true))
      .describe("Keeps the place where you last died in each world as a waypoint.");
   private static final String OWN = "singleplayer/";
   private static final String GONE = "gone";
   public final WaypointStore store = new WaypointStore();
   private boolean wasDead;
   private boolean started;

   public Waypoints() {
      super("waypoints", "Waypoints", "Mark places in a world and see where they are from anywhere.", Category.VISUAL, false);
   }

   public static String worldKey(Minecraft mc) {
      if (mc.f_26407825 == null || Replay.active()) {
         return null;
      } else if (mc.m_10057689() && mc.m_37046522() != null) {
         C_70668269[] worlds = mc.m_37046522().f_58488472;
         return worlds != null && worlds.length != 0 && worlds[0] != null ? own(mc.m_37046522().m_70179823(), Long.toString(worlds[0].m_92966154())) : null;
      } else {
         C_91543234 server = mc.m_73689431();
         if (server != null && server.f_01631523 != null && !server.f_01631523.isEmpty()) {
            String ip = server.f_01631523.trim().toLowerCase(Locale.ROOT);
            return "server/" + (ip.endsWith(":25565") ? ip.substring(0, ip.length() - 6) : ip);
         } else {
            return null;
         }
      }
   }

   private static String own(String folder, String seed) {
      return "singleplayer/" + seed + "/" + folder;
   }

   static String keyToday(String key, C_98861173 saves) {
      if (key.startsWith("singleplayer/") && key.indexOf(47, "singleplayer/".length()) < 0) {
         String folder = key.substring("singleplayer/".length());
         C_64676926 save = saves.m_18055305(folder);
         if (save != null) {
            return own(folder, Long.toString(save.m_57785247()));
         } else {
            return saves.m_02071135(folder) ? key : own(folder, "gone");
         }
      } else {
         return key;
      }
   }

   private void bindFile() {
      AetherisCore core = AetherisCore.get();
      if (core != null) {
         this.store.setKeys(key -> keyToday(key, Minecraft.m_20213497().m_98129977()));
         this.store.setFile(core.config.getFile().toAbsolutePath().getParent().resolve("waypoints.json"));
      }
   }

   public List<WaypointStore.Waypoint> current(Minecraft mc) {
      this.bindFile();
      return this.store.list(worldKey(mc));
   }

   public WaypointStore.Waypoint addHere(Minecraft mc, String name) {
      this.bindFile();
      String world = worldKey(mc);
      C_40996800 p = mc.f_28396371;
      if (world != null && p != null) {
         List<WaypointStore.Waypoint> list = this.store.list(world);
         String n = name == null ? "" : name.trim();
         if (n.isEmpty()) {
            n = "Waypoint " + (list.size() + 1);
         }

         if (n.length() > 32) {
            n = n.substring(0, 32);
         }

         WaypointStore.Waypoint w = new WaypointStore.Waypoint(
            n,
            C_45510667.m_80489169(p.f_78826675),
            C_45510667.m_80489169(p.f_31030949 - Game.overFeet(p)),
            C_45510667.m_80489169(p.f_97691941),
            p.f_11819711,
            PALETTE[list.size() % PALETTE.length]
         );
         return this.store.add(world, w) ? w : null;
      } else {
         return null;
      }
   }

   public void remove(Minecraft mc, WaypointStore.Waypoint w) {
      this.bindFile();
      this.store.remove(worldKey(mc), w);
   }

   public void tick(Minecraft mc) {
      if (!this.started) {
         this.started = true;
         this.bindFile();
         this.store.list(null);
      }

      this.store.tick();
      C_40996800 p = mc.f_28396371;
      boolean dead = p != null && mc.f_26407825 != null && (p.m_09697920() <= 0.0F || p.f_42219270);
      if (dead && !this.wasDead && this.isEnabled() && this.deathPoint.get()) {
         this.bindFile();
         String world = worldKey(mc);
         if (world != null) {
            WaypointStore.Waypoint w = new WaypointStore.Waypoint(
               "Death",
               C_45510667.m_80489169(p.f_78826675),
               C_45510667.m_80489169(p.f_31030949 - Game.overFeet(p)),
               C_45510667.m_80489169(p.f_97691941),
               p.f_11819711,
               16281969
            );
            w.death = true;
            this.store.add(world, w);
         }
      }

      this.wasDead = dead;
   }

   public void render(Minecraft mc) {
      if (this.isEnabled() && mc.f_26407825 != null && mc.f_28396371 != null && (this.beam.get() || this.label.get())) {
         List<WaypointStore.Waypoint> list = this.current(mc);
         if (!list.isEmpty()) {
            C_32232284 rm = mc.getRenderManager();
            int dim = mc.f_28396371.f_11819711;
            if (this.beam.get()) {
               GlStateManager.disableTexture2D();
               GlStateManager.disableLighting();
               GlStateManager.disableCull();
               GlStateManager.enableBlend();
               GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
               GlStateManager.depthMask(false);
               Tessellator t = Tessellator.getInstance();
               WorldRenderer w = t.getWorldRenderer();
               w.begin(7, DefaultVertexFormats.POSITION_COLOR);
               int top = mc.f_26407825.m_98920689();

               for (WaypointStore.Waypoint p : list) {
                  if (p.visible && p.dimension == dim) {
                     beam(w, p.x + 0.5 - rm.f_38088493, p.z + 0.5 - rm.f_51446732, -rm.f_85335818, top - rm.f_85335818, p.color);
                  }
               }

               t.draw();
               GlStateManager.depthMask(true);
               GlStateManager.enableCull();
               GlStateManager.enableTexture2D();
            }

            if (this.label.get()) {
               for (WaypointStore.Waypoint px : list) {
                  if (px.visible && px.dimension == dim) {
                     this.label(mc, rm, px);
                  }
               }
            }

            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private static void beam(WorldRenderer w, double x, double z, double y0, double y1, int rgb) {
      double r = 0.12;
      int red = rgb >> 16 & 0xFF;
      int green = rgb >> 8 & 0xFF;
      int blue = rgb & 0xFF;
      int a = 90;
      w.pos(x - r, y0, z - r).color(red, green, blue, a).endVertex();
      w.pos(x + r, y0, z + r).color(red, green, blue, a).endVertex();
      w.pos(x + r, y1, z + r).color(red, green, blue, a).endVertex();
      w.pos(x - r, y1, z - r).color(red, green, blue, a).endVertex();
      w.pos(x - r, y0, z + r).color(red, green, blue, a).endVertex();
      w.pos(x + r, y0, z - r).color(red, green, blue, a).endVertex();
      w.pos(x + r, y1, z - r).color(red, green, blue, a).endVertex();
      w.pos(x - r, y1, z + r).color(red, green, blue, a).endVertex();
   }

   private void label(Minecraft mc, C_32232284 rm, WaypointStore.Waypoint p) {
      C_94584382 eye = Game.camera();
      double dx = p.x + 0.5 - rm.f_38088493 - eye.f_96140729;
      double dy = p.y + 1.5 - rm.f_85335818 - eye.f_95060918;
      double dz = p.z + 0.5 - rm.f_51446732 - eye.f_88390642;
      double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
      double shown = Math.max(1.0, Math.min(dist, 8.0));
      double k = dist > 0.001 ? shown / dist : 0.0;
      float scale = (float)(0.0045 * shown * this.labelSize.get() / 100.0);
      C_23014920 font = mc.f_21497584;
      String text = Navigation.visible(mc) ? p.name + " (" + Math.round(dist) + "m)" : p.name;
      int half = font.m_09235706(text) / 2;
      GlStateManager.pushMatrix();
      GlStateManager.translate(eye.f_96140729 + dx * k, eye.f_95060918 + dy * k, eye.f_88390642 + dz * k);
      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(-rm.f_72637476, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(rm.f_55506873.f_33865429 == 2 ? -rm.f_56957493 : rm.f_56957493, 1.0F, 0.0F, 0.0F);
      GlStateManager.scale(-scale, -scale, scale);
      GlStateManager.disableLighting();
      GlStateManager.depthMask(false);
      GlStateManager.disableDepth();
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.disableTexture2D();
      Tessellator t = Tessellator.getInstance();
      WorldRenderer w = t.getWorldRenderer();
      w.begin(7, DefaultVertexFormats.POSITION_COLOR);
      w.pos(-half - 3, -2.0, 0.0).color(0, 0, 0, 110).endVertex();
      w.pos(-half - 3, 9.0, 0.0).color(0, 0, 0, 110).endVertex();
      w.pos(half + 3, 9.0, 0.0).color(0, 0, 0, 110).endVertex();
      w.pos(half + 3, -2.0, 0.0).color(0, 0, 0, 110).endVertex();
      int c = p.color;
      w.pos(-half - 3, 9.0, 0.0).color(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, 255).endVertex();
      w.pos(-half - 3, 10.0, 0.0).color(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, 255).endVertex();
      w.pos(half + 3, 10.0, 0.0).color(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, 255).endVertex();
      w.pos(half + 3, 9.0, 0.0).color(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, 255).endVertex();
      t.draw();
      GlStateManager.enableTexture2D();
      font.m_72964882(text, -half, 0, -1);
      GlStateManager.enableDepth();
      GlStateManager.depthMask(true);
      GlStateManager.popMatrix();
   }
}
