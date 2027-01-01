package dev.aetheris.module;

import com.google.gson.JsonObject;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.GuiScales;
import java.util.List;

public final class GuiScaleModule extends Module {
   public static final String ID = "guiscale";
   private final GuiScaleModule.Window window;
   public final GuiScaleModule.Target hotbar;
   public final GuiScaleModule.Target crosshair;
   public final GuiScaleModule.Target inventory;
   public final GuiScaleModule.Target miscInventory;
   public final GuiScaleModule.Target chest;
   public final GuiScaleModule.Target craftingTable;
   public final GuiScaleModule.Target miscContainer;
   private final List<GuiScaleModule.Target> targets;

   public GuiScaleModule(GuiScaleModule.Window window) {
      super("guiscale", "GUI Scale", "Use other sizes for the hotbar, the crosshair and containers.", Category.VISUAL, false);
      this.window = window;
      this.hotbar = new GuiScaleModule.Target("hotbar", "Hotbar", "");
      this.crosshair = new GuiScaleModule.Target("crosshair", "Vanilla crosshair", "");
      this.inventory = new GuiScaleModule.Target("inventory", "Inventory", "");
      this.miscInventory = new GuiScaleModule.Target("miscInventory", "Misc. inventory", "Creative and horse inventory.");
      this.chest = new GuiScaleModule.Target("chest", "Chest", "Chests and server menus.");
      this.craftingTable = new GuiScaleModule.Target("craftingTable", "Crafting table", "");
      this.miscContainer = new GuiScaleModule.Target("miscContainer", "Misc. container", "Furnace, anvil, enchanting table and the others.");
      this.hotbar.adjust.describe("0.50 doubles the size, -0.50 halves it. Resizing the hotbar in the HUD editor sets this and switches GUI Scale on.");
      this.targets = List.of(this.hotbar, this.crosshair, this.inventory, this.miscInventory, this.chest, this.craftingTable, this.miscContainer);
   }

   public int gameScale() {
      return GuiScales.game(this.window.guiScale(), this.window.width(), this.window.height(), this.window.unicode());
   }

   public float hotbarRatio() {
      return this.isEnabled() ? (float)(this.hotbar.scale() / this.gameScale()) : 1.0F;
   }

   public void setHotbarRatio(double ratio) {
      this.resizeHotbar(ratio * this.gameScale());
   }

   public void stepHotbar(int direction, boolean fine) {
      double step = direction * (fine ? 1 : 5) * this.hotbar.adjust.getStep();
      this.resizeHotbar((this.isEnabled() ? this.hotbar.scale() : this.gameScale()) * GuiScales.factor(step));
   }

   private void resizeHotbar(double wanted) {
      boolean on = this.isEnabled();
      int game = this.gameScale();
      double now = on ? this.hotbar.scale() : game;
      double to = GuiScales.fitting(Math.max(Math.min(now, (double)(0.4F * game)), wanted), game, this.window.width(), 182);
      if (to != now) {
         SliderSetting slider = this.hotbar.adjust;
         GuiScaleModule.Choice from = on ? this.hotbar.get() : this.asGame();
         GuiScaleModule.Choice best = this.choice(to, from.size);
         GuiScaleModule.Choice next = new GuiScaleModule.Choice(best.size, slider.nearest(best.adjustment));
         if (next.size != from.size || !(Math.abs(next.adjustment - from.adjustment) < slider.getStep() / 2.0 - 1.0E-9)) {
            if (!on && this.targets.stream().allMatch(GuiScaleModule.Target::isDefault)) {
               this.targets.forEach(t -> t.set(from));
            }

            this.hotbar.set(next);
            this.setEnabled(true);
         }
      }
   }

   public void resetHotbar() {
      if (this.isEnabled()) {
         GuiScaleModule.Choice game = this.asGame();
         this.hotbar.set(game);
         if (this.targets.stream().allMatch(t -> t.get().equals(game))) {
            this.setEnabled(false);
            this.targets.forEach(GuiScaleModule.Target::reset);
         }
      }
   }

   private GuiScaleModule.Choice asGame() {
      return this.choice(this.gameScale(), GuiScales.Size.of(this.window.guiScale()));
   }

   private int base(GuiScales.Size size) {
      return GuiScales.allowed(size, this.window.width(), this.window.height(), this.window.unicode());
   }

   private GuiScaleModule.Choice choice(double scale, GuiScales.Size first) {
      GuiScaleModule.Choice best = null;
      double bestOff = Double.MAX_VALUE;

      for (GuiScales.Size size : new GuiScales.Size[]{
         first, GuiScales.Size.of(this.window.guiScale()), GuiScales.Size.AUTO, GuiScales.Size.LARGE, GuiScales.Size.MEDIUM, GuiScales.Size.SMALL
      }) {
         double a = GuiScales.adjustment(scale / this.base(size));
         double in = Math.max(-0.5, Math.min(0.5, a));
         if (Math.abs(a - in) < bestOff - 1.0E-9) {
            bestOff = Math.abs(a - in);
            best = new GuiScaleModule.Choice(size, in);
         }
      }

      return best;
   }

   public JsonObject withHotbar(JsonObject state, double ratio) {
      boolean on = state != null
         && state.has("enabled")
         && state.get("enabled").isJsonPrimitive()
         && state.get("enabled").getAsBoolean()
         && state.has("settings")
         && state.get("settings").isJsonObject();
      JsonObject out = on ? state : new JsonObject();
      JsonObject settings = on ? state.getAsJsonObject("settings") : new JsonObject();

      for (GuiScaleModule.Target t : this.targets) {
         if (t == this.hotbar || !on) {
            GuiScaleModule.Choice c = this.choice(t == this.hotbar ? ratio * this.gameScale() : this.gameScale(), GuiScales.Size.of(this.window.guiScale()));
            settings.addProperty(t.size.getId(), c.size.name());
            settings.addProperty(t.adjust.getId(), c.adjustment);
         }
      }

      out.addProperty("enabled", true);
      out.add("settings", settings);
      return out;
   }

   private record Choice(GuiScales.Size size, double adjustment) {
   }

   public final class Target {
      public final EnumSetting<GuiScales.Size> size;
      public final SliderSetting adjust;
      private double adjusted;
      private double factor = 1.0;

      private Target(String id, String section, String description) {
         this.size = GuiScaleModule.this.add(new EnumSetting<>(id + "Scale", "Scale", GuiScales.Size.MEDIUM)).section(section).describe(description);
         this.adjust = GuiScaleModule.this.add(new SliderSetting(id + "Adjust", "Adjustment", 0.0, -0.5, 0.5, 0.01)).loadsBetweenSteps().section(section);
      }

      public double scale() {
         return this.scale(this == GuiScaleModule.this.hotbar ? 182 : 1, 1);
      }

      public double scale(int across, int down) {
         double a = this.adjust.get();
         if (a != this.adjusted) {
            this.adjusted = a;
            this.factor = GuiScales.factor(a);
         }

         int base = GuiScales.allowed(
            this.size.get(), GuiScaleModule.this.window.width(), GuiScaleModule.this.window.height(), GuiScaleModule.this.window.unicode()
         );
         if (this.factor == 1.0) {
            return base;
         } else {
            double scale = GuiScales.fitting(GuiScales.clean(base * this.factor), base, GuiScaleModule.this.window.width(), across);
            return GuiScales.fitting(scale, base, GuiScaleModule.this.window.height(), down);
         }
      }

      private GuiScaleModule.Choice get() {
         return new GuiScaleModule.Choice(this.size.get(), this.adjust.get());
      }

      private void set(GuiScaleModule.Choice choice) {
         this.size.set(choice.size);
         this.adjust.setExact(choice.adjustment);
      }

      private boolean isDefault() {
         return this.size.isDefault() && this.adjust.isDefault();
      }

      private void reset() {
         this.size.reset();
         this.adjust.reset();
      }
   }

   public interface Window {
      int width();

      int height();

      int guiScale();

      boolean unicode();
   }
}
