package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.game.Game;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_01402755;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_96168960;
import org.lwjgl.opengl.GL11;

public final class Hitboxes extends Module {
   public final BooleanSetting players = this.add(new BooleanSetting("players", "Players", true));
   public final BooleanSetting mobs = this.add(new BooleanSetting("mobs", "Mobs", true));
   public final BooleanSetting items = this.add(new BooleanSetting("items", "Items and orbs", false));
   public final BooleanSetting projectiles = this.add(new BooleanSetting("projectiles", "Projectiles", true));
   public final BooleanSetting others = this.add(new BooleanSetting("others", "Other entities", false))
      .describe("Item frames, armor stands, minecarts, boats and the like.");
   public final BooleanSetting perKind = this.add(new BooleanSetting("perKind", "A color for each kind", false));
   public final ColorSetting color = this.add(new ColorSetting("color", "Box color", -1, true)).visibleWhen(() -> !this.perKind.get());
   public final ColorSetting playerColor = this.add(new ColorSetting("playerColor", "Player color", -1, true))
      .visibleWhen(() -> this.perKind.get() && this.players.get());
   public final ColorSetting mobColor = this.add(new ColorSetting("mobColor", "Mob color", -863125, true))
      .visibleWhen(() -> this.perKind.get() && this.mobs.get());
   public final ColorSetting itemColor = this.add(new ColorSetting("itemColor", "Item color", -9652481, true))
      .visibleWhen(() -> this.perKind.get() && this.items.get());
   public final ColorSetting projectileColor = this.add(new ColorSetting("projectileColor", "Projectile color", -5075713, true))
      .visibleWhen(() -> this.perKind.get() && this.projectiles.get());
   public final ColorSetting otherColor = this.add(new ColorSetting("otherColor", "Other color", -7695972, true))
      .visibleWhen(() -> this.perKind.get() && this.others.get());
   public final BooleanSetting aimed = this.add(new BooleanSetting("aimed", "Color what you aim at", false))
      .describe("The entity under the crosshair that a click would hit.");
   public final ColorSetting aimedColor = this.add(new ColorSetting("aimedColor", "Aim color", -1019528, true)).visibleWhen(this.aimed::get);
   public final SliderSetting width = this.add(new SliderSetting("width", "Line width", 2.0, 1.0, 5.0, 0.5).suffix(" px"));
   public final BooleanSetting eyeLine = this.add(new BooleanSetting("eyeLine", "Eye height", true)).describe("The red line at eye height.");
   public final BooleanSetting lookLine = this.add(new BooleanSetting("lookLine", "Look direction", true))
      .describe("The blue line in the direction the entity looks.");
   private final BorrowedSwitch boxes = new BorrowedSwitch();

   public Hitboxes() {
      super("hitboxes", "Hitboxes", "Shows entity hitboxes (like F3+B) with your colors and filters.", Category.VISUAL, false);
   }

   public void tick(Minecraft mc) {
      C_32232284 rm = mc.getRenderManager();
      if (rm != null) {
         rm.setDebugBoundingBox(this.boxes.next(this.isEnabled(), rm.isDebugBoundingBox()));
      }
   }

   public boolean draw(C_42232651 e, double x, double y, double z, float partialTicks) {
      if (!this.isEnabled()) {
         return false;
      } else {
         Hitboxes.Kind kind = kind(e);
         if (!this.shown(kind)) {
            return true;
         } else {
            GlStateManager.depthMask(false);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GL11.glLineWidth(this.width.getFloat());
            C_82690114 b = e.getEntityBoundingBox();
            C_82690114 box = new C_82690114(
               b.f_87518512 - e.f_78826675 + x,
               b.f_80314167 - e.f_31030949 + y,
               b.f_85940458 - e.f_97691941 + z,
               b.f_89130367 - e.f_78826675 + x,
               b.f_98553650 - e.f_31030949 + y,
               b.f_24562106 - e.f_97691941 + z
            );
            int c = this.color(e, kind);
            Game.outline(box, c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, c >>> 24);
            if (e instanceof C_74425583) {
               float half = e.f_89295741 / 2.0F;
               if (this.eyeLine.get()) {
                  double eye = y + Game.eyes(e);
                  Game.outline(new C_82690114(x - half, eye - 0.01, z - half, x + half, eye + 0.01, z + half), 255, 0, 0, 255);
               }

               if (this.lookLine.get()) {
                  C_94584382 look = e.getLook(partialTicks);
                  Tessellator t = Tessellator.getInstance();
                  WorldRenderer w = t.getWorldRenderer();
                  w.begin(3, DefaultVertexFormats.POSITION_COLOR);
                  w.pos(x, y + Game.eyes(e), z).color(0, 0, 255, 255).endVertex();
                  w.pos(x + look.f_96140729 * 2.0, y + Game.eyes(e) + look.f_95060918 * 2.0, z + look.f_88390642 * 2.0).color(0, 0, 255, 255).endVertex();
                  t.draw();
               }
            }

            GL11.glLineWidth(2.0F);
            GlStateManager.enableTexture2D();
            GlStateManager.enableLighting();
            GlStateManager.enableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            return true;
         }
      }
   }

   private static Hitboxes.Kind kind(C_42232651 e) {
      if (e instanceof C_40996800) {
         return Hitboxes.Kind.PLAYER;
      } else if (e instanceof C_74425583) {
         return Hitboxes.Kind.MOB;
      } else if (!(e instanceof C_06774341) && !(e instanceof C_96168960)) {
         return e instanceof C_01402755 ? Hitboxes.Kind.PROJECTILE : Hitboxes.Kind.OTHER;
      } else {
         return Hitboxes.Kind.ITEM;
      }
   }

   private boolean shown(Hitboxes.Kind kind) {
      return switch (kind) {
         case PLAYER -> this.players.get();
         case MOB -> this.mobs.get();
         case ITEM -> this.items.get();
         case PROJECTILE -> this.projectiles.get();
         case OTHER -> this.others.get();
      };
   }

   private int color(C_42232651 e, Hitboxes.Kind kind) {
      C_24654288 target = Minecraft.m_20213497().f_81460813;
      if (this.aimed.get() && target != null && target.f_38514196 == e) {
         return this.aimedColor.get();
      } else if (!this.perKind.get()) {
         return this.color.get();
      } else {
         return switch (kind) {
            case PLAYER -> this.playerColor.get();
            case MOB -> this.mobColor.get();
            case ITEM -> this.itemColor.get();
            case PROJECTILE -> this.projectileColor.get();
            case OTHER -> this.otherColor.get();
         };
      }
   }

   private static enum Kind {
      PLAYER,
      MOB,
      ITEM,
      PROJECTILE,
      OTHER;
   }
}
