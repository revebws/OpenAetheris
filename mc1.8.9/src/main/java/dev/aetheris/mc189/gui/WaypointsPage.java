package dev.aetheris.mc189.gui;

import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.mc189.features.WaypointStore;
import dev.aetheris.mc189.features.Waypoints;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.worldhud.Navigation;
import java.util.List;
import net.minecraft.client.Minecraft;

final class WaypointsPage {
   private final Waypoints module;
   private final Runnable rebuild;
   private final TextSetting newName = new TextSetting("waypointName", "Name", "", 32).describe("Empty gives the next free number.");

   WaypointsPage(Waypoints module, Runnable rebuild) {
      this.module = module;
      this.rebuild = rebuild;
   }

   void build(List<Widgets.Widget> rows) {
      Minecraft mc = Minecraft.m_20213497();
      rows.add(new Widgets.Header("Add a waypoint"));
      if (Waypoints.worldKey(mc) == null) {
         rows.add(new Widgets.Note(() -> "Join a world or server to add waypoints. Each world keeps its own."));
      } else {
         rows.add(Widgets.forSetting(this.newName));
         rows.add(new Widgets.Button("Add where you stand", "At your block, in this world and dimension.", "Add", "plus", true, () -> {
            if (this.module.addHere(mc, this.newName.get()) != null) {
               this.newName.set("");
            }

            this.rebuild.run();
         }));
         List<WaypointStore.Waypoint> list = this.module.current(mc);
         rows.add(new Widgets.Header("In this world"));
         if (list.isEmpty()) {
            rows.add(new Widgets.Note(() -> "No waypoints in this world yet."));
         }

         for (WaypointStore.Waypoint w : list) {
            rows.add(new WaypointsPage.WaypointRow(w));
         }
      }
   }

   private static String dimension(int d) {
      return d == -1 ? "Nether" : (d == 1 ? "End" : (d == 0 ? "Overworld" : "Dimension " + d));
   }

   final class WaypointRow extends Widgets.Widget {
      private final WaypointStore.Waypoint point;
      private long confirmUntil;
      private float eyeHover;
      private float binHover;

      WaypointRow(WaypointStore.Waypoint point) {
         this.point = point;
      }

      @Override
      public String label() {
         return this.point.name;
      }

      @Override
      public int height() {
         return 56;
      }

      private float binX() {
         return this.x + this.w - 16 - 30;
      }

      private float eyeX() {
         return this.binX() - 6.0F - 30.0F;
      }

      int[] eyePoint() {
         return new int[]{Math.round(this.eyeX() + 15.0F), this.y + this.height() / 2};
      }

      int[] binPoint() {
         return new int[]{Math.round(this.binX() + 15.0F), this.y + this.height() / 2};
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered);
         float cy = this.y + this.height() / 2.0F;
         int colour = 0xFF000000 | this.point.color;
         p.round(this.x + 16, cy - 12.0F, 24.0F, 24.0F, 12.0F, this.point.visible ? colour : Colors.alpha(colour, 0.35F));
         float room = this.eyeX() - (this.x + 54) - 10.0F;
         p.text(p.fit(this.point.name, room, 13.5F, 1), this.x + 54, cy - 8.0F, 13.5F, 1, this.point.visible ? -1512463 : -9209206);
         Minecraft mc = Minecraft.m_20213497();
         boolean positions = Navigation.visible(mc);
         String where = positions
            ? this.point.x + ", " + this.point.y + ", " + this.point.z + "  " + WaypointsPage.dimension(this.point.dimension)
            : WaypointsPage.dimension(this.point.dimension);
         if (positions && mc.f_28396371.f_11819711 == this.point.dimension) {
            double dx = this.point.x + 0.5 - mc.f_28396371.f_78826675;
            double dy = this.point.y - mc.f_28396371.f_31030949 + Game.overFeet(mc.f_28396371);
            double dz = this.point.z + 0.5 - mc.f_28396371.f_97691941;
            where = where + "  " + Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + " m";
         }

         p.text(p.fit(where, room, 11.5F, 0), this.x + 54, cy + 10.0F, 11.5F, 0, -9209206);
         boolean overEye = hovered && c.mouseX >= this.eyeX() && c.mouseX < this.eyeX() + 30.0F;
         this.eyeHover = Widgets.approach(this.eyeHover, overEye ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(this.eyeX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, Colors.alpha(-1, 0.06F * this.eyeHover));
         p.icon(
            this.point.visible ? "eye" : "eye-off",
            this.eyeX() + 15.0F,
            cy,
            14.0F,
            Colors.mix(-9209206, -1512463, Math.max(this.eyeHover, this.point.visible ? 0.6F : 0.0F))
         );
         boolean confirming = c.now < this.confirmUntil;
         boolean overBin = hovered && c.mouseX >= this.binX();
         this.binHover = Widgets.approach(this.binHover, overBin ? 1.0F : 0.0F, c.dt, 18.0F);
         int bg = confirming ? Colors.alpha(-1019528, 0.2F) : Colors.alpha(-1, 0.06F * this.binHover);
         p.round(this.binX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, bg);
         p.icon("trash", this.binX() + 15.0F, cy, 14.0F, confirming ? -1019528 : Colors.mix(-9209206, -1512463, this.binHover));
         if (confirming) {
            p.textRight("Click again to delete", this.binX() + 30.0F, cy + 22.0F, 10.5F, 0, -1019528);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button != 0) {
            return false;
         } else if (mx >= this.binX()) {
            long now = System.nanoTime();
            if (now < this.confirmUntil) {
               this.confirmUntil = 0L;
               WaypointsPage.this.module.remove(Minecraft.m_20213497(), this.point);
               WaypointsPage.this.rebuild.run();
            } else {
               this.confirmUntil = now + 3000000000L;
            }

            return true;
         } else if (mx >= this.eyeX() && mx < this.eyeX() + 30.0F) {
            this.point.visible = !this.point.visible;
            WaypointsPage.this.module.store.save();
            return true;
         } else if (mx < this.x + 48) {
            int next = 0;

            for (int i = 0; i < Waypoints.PALETTE.length; i++) {
               if (Waypoints.PALETTE[i] == this.point.color) {
                  next = (i + 1) % Waypoints.PALETTE.length;
               }
            }

            this.point.color = Waypoints.PALETTE[next];
            WaypointsPage.this.module.store.save();
            return true;
         } else {
            return false;
         }
      }

      @Override
      void activate() {
         this.point.visible = !this.point.visible;
         WaypointsPage.this.module.store.save();
      }
   }
}
