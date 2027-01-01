package dev.aetheris.hud;

public final class HudPanel {
   private HudPanel() {
   }

   public static void draw(HudCanvas c, float x, float y, float width, float height, int fill, int border, float radius) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         float edge = border >>> 24 == 0 ? 0.0F : Math.min(0.5F, Math.min(width, height) / 2.0F);
         float r = Math.min(Math.max(radius, edge), Math.min(width, height) / 2.0F);
         if (r == 0.0F) {
            c.fillRect(x, y, x + width, y + height, fill);
         } else {
            c.beginRects();

            try {
               float right = x + width;
               float bottom = y + height;

               for (float i = 0.0F; i < r; i += 0.5F) {
                  float j = Math.min(i + 0.5F, r);
                  float mid = (i + j) * 0.5F;
                  float inset = curve(r, r - mid);
                  float inner = edge == 0.0F ? inset : (mid < edge ? width * 0.5F : edge + curve(r - edge, r - mid));
                  strip(c, x, right, y + i, y + j, inset, inner, fill, border);
                  strip(c, x, right, bottom - j, bottom - i, inset, inner, fill, border);
               }

               if (height > 2.0F * r) {
                  strip(c, x, right, y + r, bottom - r, 0.0F, edge, fill, border);
               }
            } finally {
               c.endRects();
            }
         }
      }
   }

   private static float curve(float r, float distance) {
      return r - (float)Math.sqrt(Math.max(0.0F, r * r - distance * distance));
   }

   private static void strip(HudCanvas c, float x, float right, float a, float b, float outer, float inner, int fill, int border) {
      if (inner > outer) {
         c.fillRect(x + outer, a, x + inner, b, border);
         c.fillRect(right - inner, a, right - outer, b, border);
      }

      if (right - inner > x + inner && fill >>> 24 != 0) {
         c.fillRect(x + inner, a, right - inner, b, fill);
      }
   }
}
