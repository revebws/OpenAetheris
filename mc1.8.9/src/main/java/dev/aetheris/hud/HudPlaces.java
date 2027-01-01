package dev.aetheris.hud;

import java.util.ArrayList;
import java.util.List;

public final class HudPlaces {
   private static final int STEP = 2;
   private static final int GAP = 2;
   private static final int SIDEBAR_LINES = 13;
   private static final int SIDEBAR_WIDTH = 110;
   private static final int CENTER = 32;
   private static final int SMALL_WINDOW_WIDTH = 854;
   private static final int SMALL_WINDOW_HEIGHT = 480;
   private final HudModule module;
   private final List<HudModule> others = new ArrayList<>();
   private final HudPlaces.Overlay overlay;
   private final int width;
   private final int height;

   public HudPlaces(HudModule module, List<HudModule> modules, HudCanvas canvas, int width, int height, HudPlaces.Overlay overlay) {
      this.module = module;
      this.overlay = overlay;
      this.width = width;
      this.height = height;
      HudModule.setEditorPreview(true);

      try {
         module.update(canvas);

         for (HudModule other : modules) {
            if (other != module && other.isHudEnabled() && other.isPlaced()) {
               other.update(canvas);
               this.others.add(other);
            }
         }
      } finally {
         HudModule.setEditorPreview(false);
      }
   }

   public static float[] sidebar(int width, int height) {
      float h = 127.0F;
      return new float[]{width - 110, height / 2.0F + 39.0F - h, 110.0F, h};
   }

   public void place() {
      HudElement e = this.module.getElement();
      float[] at = nearest(e, this.screen(this.width, this.height, true), List.of());
      if (at == null) {
         at = nearest(e, this.screen(this.width, this.height, false), List.of());
      }

      this.put(at);
   }

   public void placeInEditor(int windowWidth, int windowHeight, HudPlaces.Scales scales) {
      HudElement e = this.module.getElement();
      List<int[]> sizes = otherSizes(windowWidth, windowHeight, scales, this.width, this.height);
      float[] at = null;

      for (int parts = 1; parts >= 0 && at == null; parts--) {
         List<HudPlaces.Screen> elsewhere = new ArrayList<>();

         for (int[] size : sizes) {
            elsewhere.add(this.screen(size[0], size[1], parts == 1));
         }

         at = nearest(e, this.screen(this.width, this.height, true), elsewhere);
      }

      this.put(at == null ? new float[]{(this.width - e.scaledWidth()) / 2.0F, (this.height - e.scaledHeight()) / 2.0F} : at);
   }

   private void put(float[] at) {
      HudElement e = this.module.getElement();
      if (at != null && (at[0] != e.left(this.width) || at[1] != e.top(this.height))) {
         e.placeAt(at[0], at[1], this.width, this.height);
      }

      this.module.setPlaced();
   }

   private HudPlaces.Screen screen(int w, int h, boolean parts) {
      List<float[]> taken = new ArrayList<>();

      for (HudModule other : this.others) {
         HudElement o = other.getElement();
         taken.add(new float[]{o.left(w), o.top(h), o.scaledWidth(), o.scaledHeight()});
      }

      taken.add(new float[]{w / 2.0F - 32.0F, h / 2.0F - 32.0F, 64.0F, 64.0F});
      if (parts) {
         taken.addAll(this.overlay.at(w, h));
      }

      return new HudPlaces.Screen(w, h, taken);
   }

   static List<int[]> otherSizes(int windowWidth, int windowHeight, HudPlaces.Scales scales, int width, int height) {
      List<int[]> out = new ArrayList<>();
      int[][] windows = new int[][]{{windowWidth, windowHeight}, {854, 480}};

      for (int[] window : windows) {
         for (int scale : scales.of(window[0], window[1])) {
            int w = GuiScales.units(window[0], scale);
            int h = GuiScales.units(window[1], scale);
            if ((w != width || h != height) && out.stream().noneMatch(o -> o[0] == w && o[1] == h)) {
               out.add(new int[]{w, h});
            }
         }
      }

      return out;
   }

   static float[] nearest(HudElement e, HudPlaces.Screen here, List<HudPlaces.Screen> others) {
      int sw = here.width;
      int sh = here.height;
      float left = e.left(sw);
      float top = e.top(sh);
      float w = e.scaledWidth();
      float h = e.scaledHeight();
      if (free(left, top, w, h, here.taken, 2) && free(e, others)) {
         return new float[]{left, top};
      } else {
         HudElement there = new HudElement(Anchor.TOP_LEFT, 0.0F, 0.0F);
         there.setSize(e.getWidth(), e.getHeight());
         there.setScale(e.getScale());
         float[] best = null;
         float bestCost = Float.MAX_VALUE;

         for (float y = 2.0F; y + h <= sh - 2; y += 2.0F) {
            for (float x = 2.0F; x + w <= sw - 2; x += 2.0F) {
               float dx = Math.abs(x - left) <= 2.0F ? 0.0F : Math.abs(x - left);
               float cost = dx * 3.0F + Math.abs(y - top);
               float at = dx == 0.0F ? left : x;
               if (cost < bestCost && free(at, y, w, h, here.taken, 2)) {
                  there.placeAt(at, y, sw, sh);
                  if (free(there, others)) {
                     bestCost = cost;
                     best = new float[]{at, y};
                  }
               }
            }
         }

         return best;
      }
   }

   private static boolean free(HudElement e, List<HudPlaces.Screen> screens) {
      for (HudPlaces.Screen s : screens) {
         if (!free(e.left(s.width), e.top(s.height), e.scaledWidth(), e.scaledHeight(), s.taken, 0)) {
            return false;
         }
      }

      return true;
   }

   private static boolean free(float x, float y, float w, float h, List<float[]> taken, int gap) {
      for (float[] t : taken) {
         if (x < t[0] + t[2] + gap && x + w + gap > t[0] && y < t[1] + t[3] + gap && y + h + gap > t[1]) {
            return false;
         }
      }

      return true;
   }

   public interface Overlay {
      List<float[]> at(int var1, int var2);
   }

   public interface Scales {
      int[] of(int var1, int var2);
   }

   record Screen(int width, int height, List<float[]> taken) {
   }
}
