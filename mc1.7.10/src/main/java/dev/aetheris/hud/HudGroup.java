package dev.aetheris.hud;

import java.util.ArrayList;
import java.util.List;

public final class HudGroup {
   private final List<HudItem> items;
   private final float screenW;
   private final float screenH;
   public final float left;
   public final float top;
   public final float width;
   public final float height;

   public HudGroup(List<HudItem> items, float screenW, float screenH) {
      this.items = items;
      this.screenW = screenW;
      this.screenH = screenH;
      float l = Float.MAX_VALUE;
      float t = Float.MAX_VALUE;
      float r = -Float.MAX_VALUE;
      float b = -Float.MAX_VALUE;

      for (HudItem item : items) {
         HudElement e = item.getElement();
         l = Math.min(l, e.left(screenW));
         t = Math.min(t, e.top(screenH));
         r = Math.max(r, e.left(screenW) + e.scaledWidth());
         b = Math.max(b, e.top(screenH) + e.scaledHeight());
      }

      this.left = l;
      this.top = t;
      this.width = r - l;
      this.height = b - t;
   }

   public void moveTo(float newLeft, float newTop) {
      float dx = Math.max(0.0F, Math.min(this.screenW - this.width, newLeft)) - this.left;
      float dy = Math.max(0.0F, Math.min(this.screenH - this.height, newTop)) - this.top;
      if (dx != 0.0F || dy != 0.0F) {
         for (HudItem item : this.items) {
            HudElement e = item.getElement();
            e.placeAt(e.left(this.screenW) + dx, e.top(this.screenH) + dy, this.screenW, this.screenH);
         }
      }
   }

   public static List<HudItem> between(List<HudItem> items, float x0, float y0, float x1, float y1, float screenW, float screenH) {
      List<HudItem> out = new ArrayList<>();

      for (HudItem item : items) {
         HudElement e = item.getElement();
         float l = e.left(screenW);
         float t = e.top(screenH);
         if (item.isHudEnabled()
            && l >= Math.min(x0, x1)
            && l + e.scaledWidth() <= Math.max(x0, x1)
            && t >= Math.min(y0, y1)
            && t + e.scaledHeight() <= Math.max(y0, y1)) {
            out.add(item);
         }
      }

      return out;
   }
}
