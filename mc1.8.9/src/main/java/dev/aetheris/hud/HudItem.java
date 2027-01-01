package dev.aetheris.hud;

import com.google.gson.JsonObject;
import dev.aetheris.core.Module;
import java.util.Locale;

public interface HudItem {
   String getName();

   HudElement getElement();

   default String label() {
      return this.getName() + "  ×" + String.format(Locale.ROOT, "%.2f", this.getElement().getScale());
   }

   boolean isHudEnabled();

   void update(HudCanvas var1);

   void draw(HudCanvas var1);

   void layoutChanged();

   void resetLayout();

   default void setScale(float scale) {
      this.getElement().setScale(scale);
   }

   default void stepScale(int direction, boolean fine) {
      this.setScale(this.getElement().getScale() + direction * (fine ? 0.02F : 0.1F));
   }

   default Module settings() {
      return this instanceof Module m ? m : null;
   }

   default boolean attracts() {
      return true;
   }

   default boolean growsInPlace() {
      return false;
   }

   default void dragCorner(float x, float y) {
   }

   default JsonObject savePlace() {
      JsonObject place = new JsonObject();
      this.getElement().save(place);
      return place;
   }

   default void restorePlace(JsonObject place) {
      this.getElement().load(place);
      this.layoutChanged();
   }
}
