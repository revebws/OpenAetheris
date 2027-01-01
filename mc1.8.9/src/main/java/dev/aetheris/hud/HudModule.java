package dev.aetheris.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;

public abstract class HudModule extends Module implements HudItem {
   private static boolean editorPreview;
   private final HudElement element;
   private boolean placed;
   private boolean ownLook;

   protected HudModule(String id, String name, String description, boolean defaultEnabled, Anchor anchor, float offsetX, float offsetY) {
      this(id, name, description, Category.HUD, defaultEnabled, anchor, offsetX, offsetY);
   }

   protected HudModule(String id, String name, String description, Category category, boolean defaultEnabled, Anchor anchor, float offsetX, float offsetY) {
      super(id, name, description, category, defaultEnabled);
      this.element = new HudElement(anchor, offsetX, offsetY);
   }

   public static void setEditorPreview(boolean on) {
      editorPreview = on;
   }

   public static boolean isEditorPreview() {
      return editorPreview;
   }

   @Override
   public final void layoutChanged() {
      this.placed = true;
      this.changed();
   }

   public final boolean isPlaced() {
      return this.placed;
   }

   public final void setPlaced() {
      this.placed = true;
      this.changed();
   }

   public final boolean hasOwnLook() {
      return this.ownLook;
   }

   public final void setOwnLook(boolean own) {
      if (this.ownLook != own) {
         this.ownLook = own;
         this.changed();
      }
   }

   @Override
   public final HudElement getElement() {
      return this.element;
   }

   @Override
   public boolean isHudEnabled() {
      return this.isEnabled();
   }

   public void setHudEnabled(boolean on) {
      this.setEnabled(on);
   }

   public boolean isHudListed() {
      return true;
   }

   @Override
   public abstract void update(HudCanvas var1);

   @Override
   public abstract void draw(HudCanvas var1);

   @Override
   public final void resetLayout() {
      this.element.reset();
      this.placed = false;
      this.changed();
   }

   @Override
   public JsonObject savePlace() {
      JsonObject place = HudItem.super.savePlace();
      place.addProperty("placed", this.placed);
      place.addProperty("enabled", this.isEnabled());
      return place;
   }

   @Override
   public void restorePlace(JsonObject place) {
      this.element.load(place);
      this.placed = place.get("placed").getAsBoolean();
      this.setEnabled(place.get("enabled").getAsBoolean());
      this.changed();
   }

   @Override
   public void resetSettings() {
      super.resetSettings();
      this.element.reset();
      this.placed = false;
      this.ownLook = false;
      this.changed();
   }

   @Override
   public void save(JsonObject out) {
      super.save(out);
      JsonObject hud = new JsonObject();
      this.element.save(hud);
      hud.addProperty("placed", this.placed);
      if (this.ownLook) {
         hud.addProperty("ownLook", true);
      }

      out.add("hud", hud);
   }

   @Override
   public void apply(JsonObject in) {
      super.apply(in);
      JsonElement hud = in.get("hud");
      if (hud != null && hud.isJsonObject()) {
         this.element.load(hud.getAsJsonObject());
         this.readPlaced(hud.getAsJsonObject());
         this.changed();
      }
   }

   @Override
   public void load(JsonObject in) {
      super.load(in);
      JsonElement hud = in.get("hud");
      if (hud != null && hud.isJsonObject()) {
         this.element.load(hud.getAsJsonObject());
         this.readPlaced(hud.getAsJsonObject());
      }
   }

   private void readPlaced(JsonObject hud) {
      JsonElement p = hud.get("placed");
      this.placed = p == null || !p.isJsonPrimitive() || p.getAsBoolean();
      JsonElement own = hud.get("ownLook");
      this.ownLook = own != null && own.isJsonPrimitive() && own.getAsBoolean();
   }
}
