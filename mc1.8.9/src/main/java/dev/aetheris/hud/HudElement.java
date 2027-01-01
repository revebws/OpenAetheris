package dev.aetheris.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class HudElement {
   public static final float MIN_SCALE = 0.4F;
   public static final float MAX_SCALE = 4.0F;
   private final Anchor defaultAnchor;
   private final float defaultOffsetX;
   private final float defaultOffsetY;
   private Anchor anchor;
   private float offsetX;
   private float offsetY;
   private float scale = 1.0F;
   private float width = 1.0F;
   private float height = 1.0F;

   public HudElement(Anchor anchor, float offsetX, float offsetY) {
      this.defaultAnchor = anchor;
      this.defaultOffsetX = offsetX;
      this.defaultOffsetY = offsetY;
      this.reset();
   }

   public void reset() {
      this.anchor = this.defaultAnchor;
      this.offsetX = this.defaultOffsetX;
      this.offsetY = this.defaultOffsetY;
      this.scale = 1.0F;
   }

   public Anchor getAnchor() {
      return this.anchor;
   }

   public float getOffsetX() {
      return this.offsetX;
   }

   public float getOffsetY() {
      return this.offsetY;
   }

   public float getScale() {
      return this.scale;
   }

   public void setScale(float s) {
      this.scale = Math.max(0.4F, Math.min(4.0F, s));
   }

   public void followScale(float s) {
      this.scale = s;
   }

   public float getWidth() {
      return this.width;
   }

   public float getHeight() {
      return this.height;
   }

   public void setSize(float w, float h) {
      this.width = Math.max(1.0F, w);
      this.height = Math.max(1.0F, h);
   }

   public float scaledWidth() {
      return this.width * this.scale;
   }

   public float scaledHeight() {
      return this.height * this.scale;
   }

   public float left(float screenW) {
      return inside(this.storedLeft(screenW), screenW - this.scaledWidth());
   }

   public float top(float screenH) {
      return inside(this.storedTop(screenH), screenH - this.scaledHeight());
   }

   private float storedLeft(float screenW) {
      return screenW * this.anchor.fx() + this.offsetX * screenW - this.anchor.fx() * this.scaledWidth();
   }

   private float storedTop(float screenH) {
      return screenH * this.anchor.fy() + this.offsetY * screenH - this.anchor.fy() * this.scaledHeight();
   }

   private static float inside(float at, float room) {
      return Math.max(Math.min(0.0F, room), Math.min(Math.max(0.0F, room), at));
   }

   public void placeAt(float left, float top, float screenW, float screenH) {
      float cx = left + this.scaledWidth() * 0.5F;
      float cy = top + this.scaledHeight() * 0.5F;
      this.anchor = Anchor.nearest(cx, cy, screenW, screenH);
      this.offsetX = (left - screenW * this.anchor.fx() + this.anchor.fx() * this.scaledWidth()) / screenW;
      this.offsetY = (top - screenH * this.anchor.fy() + this.anchor.fy() * this.scaledHeight()) / screenH;
   }

   public void setScaleKeepingTopLeft(float newScale, float screenW, float screenH) {
      float l = this.left(screenW);
      float t = this.top(screenH);
      this.setScale(newScale);
      this.placeAt(l, t, screenW, screenH);
   }

   public void setScaleKeepingCenter(float newScale, float screenW, float screenH) {
      float cx = this.left(screenW) + this.scaledWidth() * 0.5F;
      float cy = this.top(screenH) + this.scaledHeight() * 0.5F;
      this.setScale(newScale);
      this.placeAt(cx - this.scaledWidth() * 0.5F, cy - this.scaledHeight() * 0.5F, screenW, screenH);
   }

   public void clampToScreen(float screenW, float screenH) {
      float l = this.left(screenW);
      float t = this.top(screenH);
      if (l != this.storedLeft(screenW) || t != this.storedTop(screenH)) {
         this.placeAt(l, t, screenW, screenH);
      }
   }

   public void save(JsonObject out) {
      out.addProperty("anchor", this.anchor.name());
      out.addProperty("x", this.offsetX);
      out.addProperty("y", this.offsetY);
      out.addProperty("scale", this.scale);
   }

   public void load(JsonObject in) {
      JsonElement a = in.get("anchor");
      if (a != null && a.isJsonPrimitive()) {
         for (Anchor candidate : Anchor.values()) {
            if (candidate.name().equals(a.getAsString())) {
               this.anchor = candidate;
            }
         }
      }

      this.offsetX = readFloat(in, "x", this.offsetX);
      this.offsetY = readFloat(in, "y", this.offsetY);
      this.setScale(readFloat(in, "scale", this.scale));
   }

   private static float readFloat(JsonObject in, String key, float fallback) {
      JsonElement e = in.get(key);
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
         float v = e.getAsFloat();
         if (!Float.isNaN(v) && !Float.isInfinite(v)) {
            return v;
         }
      }

      return fallback;
   }
}
