package dev.aetheris.hud;

public final class Snapping {
   private static final float MAX_GAP = 32.0F;
   private static final float MAX_SIZE_STEP = 0.05F;
   private static final float SAME = 0.01F;

   private Snapping() {
   }

   public static void snapAxis(Snapping.Axis out, float start, float size, float[] lines, int count, float threshold) {
      float best = threshold + 1.0F;
      float bestDelta = 0.0F;
      float bestGuide = 0.0F;
      boolean hit = false;

      for (int i = 0; i < count; i++) {
         float line = lines[i];
         float d0 = line - start;
         float d1 = line - (start + size * 0.5F);
         float d2 = line - (start + size);
         float a0 = Math.abs(d0);
         float a1 = Math.abs(d1);
         float a2 = Math.abs(d2);
         if (a0 <= threshold && a0 < best) {
            best = a0;
            bestDelta = d0;
            bestGuide = line;
            hit = true;
         }

         if (a1 <= threshold && a1 < best) {
            best = a1;
            bestDelta = d1;
            bestGuide = line;
            hit = true;
         }

         if (a2 <= threshold && a2 < best) {
            best = a2;
            bestDelta = d2;
            bestGuide = line;
            hit = true;
         }
      }

      out.snapped = hit;
      out.guide = bestGuide;
      out.start = hit ? start + bestDelta : start;
      out.distance = hit ? best : Float.MAX_VALUE;
      out.gaps = 0;
   }

   public static void snapGaps(
      Snapping.Axis out, float start, float size, float across, float acrossSize, float[] boxes, int count, float usual, float screen, float threshold
   ) {
      out.limit = threshold;
      int before = -1;
      int after = -1;

      for (int i = 0; i < count * 4; i += 4) {
         float from = boxes[i];
         float to = from + boxes[i + 1];
         float middle = boxes[i + 2] + boxes[i + 3] / 2.0F;
         if (from > 0.01F && from <= 32.0F) {
            out.offer(screen - from - size, start);
            out.mark(0.0F, from, middle);
            out.mark(screen - from, screen, across + acrossSize / 2.0F);
         }

         float rest = screen - to;
         if (rest > 0.01F && rest <= 32.0F) {
            out.offer(rest, start);
            out.mark(to, screen, middle);
            out.mark(0.0F, rest, across + acrossSize / 2.0F);
         }

         if (beside(across, acrossSize, boxes, i)) {
            float shared = shared(across, acrossSize, boxes, i);
            if (to <= start + size / 2.0F) {
               before = before >= 0 && !(to > boxes[before] + boxes[before + 1]) ? before : i;
               int next = neighbor(boxes, count, i, false);
               if (next >= 0) {
                  float end = boxes[next] + boxes[next + 1];
                  out.offer(to + from - end, start);
                  out.mark(end, from, shared(boxes[i + 2], boxes[i + 3], boxes, next));
                  out.mark(to, to + from - end, shared);
               }

               out.offer(to + usual, start);
               out.mark(to, to + usual, shared);
            } else if (from >= start + size / 2.0F) {
               after = after >= 0 && !(from < boxes[after]) ? after : i;
               int next = neighbor(boxes, count, i, true);
               if (next >= 0) {
                  out.offer(from - (boxes[next] - to) - size, start);
                  out.mark(to, boxes[next], shared(boxes[i + 2], boxes[i + 3], boxes, next));
                  out.mark(from - (boxes[next] - to), from, shared);
               }

               out.offer(from - usual - size, start);
               out.mark(from - usual, from, shared);
            }
         }
      }

      if (before >= 0 && after >= 0) {
         float end = boxes[before] + boxes[before + 1];
         float gap = (boxes[after] - end - size) / 2.0F;
         if (gap > 0.01F) {
            out.offer(end + gap, start);
            out.mark(end, end + gap, shared(across, acrossSize, boxes, before));
            out.mark(boxes[after] - gap, boxes[after], shared(across, acrossSize, boxes, after));
         }
      }
   }

   private static int neighbor(float[] boxes, int count, int i, boolean behind) {
      int best = -1;
      float least = Float.MAX_VALUE;

      for (int k = 0; k < count * 4; k += 4) {
         if (k != i && beside(boxes[i + 2], boxes[i + 3], boxes, k)) {
            float gap = behind ? boxes[k] - boxes[i] - boxes[i + 1] : boxes[i] - boxes[k] - boxes[k + 1];
            if (gap > 0.01F && gap < least) {
               least = gap;
               best = k;
            }
         }
      }

      return least <= 32.0F ? best : -1;
   }

   private static boolean beside(float across, float acrossSize, float[] boxes, int i) {
      return boxes[i + 2] < across + acrossSize - 0.01F && boxes[i + 2] + boxes[i + 3] > across + 0.01F;
   }

   private static float shared(float across, float acrossSize, float[] boxes, int i) {
      return (Math.max(across, boxes[i + 2]) + Math.min(across + acrossSize, boxes[i + 2] + boxes[i + 3])) / 2.0F;
   }

   public static float snapSize(float scale, float unit, float[] sizes, int count, float threshold) {
      float best = scale;
      float least = Math.min(0.05F, threshold / Math.max(1.0F, unit));

      for (int i = 0; i < count; i++) {
         float d = Math.abs(sizes[i] - scale);
         if (d <= least) {
            least = d;
            best = sizes[i];
         }
      }

      return best;
   }

   public static final class Axis {
      public float start;
      public boolean snapped;
      public float guide;
      public final float[] gap = new float[6];
      public int gaps;
      private float distance;
      private float limit;
      private boolean taken;

      private void offer(float at, float from) {
         float d = Math.abs(at - from);
         if (d <= this.limit && d < this.distance - 0.01F) {
            this.distance = d;
            this.start = at;
            this.snapped = false;
            this.gaps = 0;
            this.taken = true;
         } else {
            this.taken = false;
         }
      }

      private void mark(float from, float to, float across) {
         if (this.taken && this.gaps < 2) {
            this.gap[this.gaps * 3] = from;
            this.gap[this.gaps * 3 + 1] = to;
            this.gap[this.gaps * 3 + 2] = across;
            this.gaps++;
         }
      }
   }

   public static final class Result {
      public final Snapping.Axis x = new Snapping.Axis();
      public final Snapping.Axis y = new Snapping.Axis();
   }
}
