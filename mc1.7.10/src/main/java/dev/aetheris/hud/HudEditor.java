package dev.aetheris.hud;

import dev.aetheris.ui.KeyCodes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class HudEditor {
   public static final float HANDLE = 6.0F;
   private static final float SNAP_DISTANCE = 6.0F;
   private static final float USUAL_GAP = 2.0F;
   private static final long DOUBLE_CLICK_NANOS = 350000000L;
   private static final float SAME_SCALE = 0.001F;
   private final List<HudItem> items;
   private final HudEdits edits;
   private final BooleanSupplier locked;
   private final List<HudItem> chosen = new ArrayList<>();
   private float width = 1.0F;
   private float height = 1.0F;
   private float unit = 1.0F;
   private HudEditor.Mode mode = HudEditor.Mode.NONE;
   private long lastClick;
   private HudItem clicked;
   private boolean dragged;
   private float grabX;
   private float grabY;
   private boolean leftCorner;
   private boolean upperCorner;
   private float fixedX;
   private float fixedY;
   private float fromX;
   private float fromY;
   private float toX;
   private float toY;
   private final Snapping.Result snap = new Snapping.Result();
   private boolean guided;
   private float sameSize = Float.NaN;
   private float[] lines = new float[16];
   private float[] boxes = new float[16];
   private float[] sizes = new float[16];

   public HudEditor(List<HudItem> items, BooleanSupplier locked) {
      this.items = items;
      this.locked = locked;
      this.edits = new HudEdits(items);
   }

   public void layout(float hudWidth, float hudHeight, float menuUnits) {
      this.width = hudWidth;
      this.height = hudHeight;
      this.unit = menuUnits;
   }

   public HudEditor.Mode mode() {
      return this.mode;
   }

   public boolean isLocked() {
      return this.locked.getAsBoolean();
   }

   public String label(HudItem item) {
      return this.isLocked() ? item.label() + "  locked" : item.label();
   }

   public List<HudItem> chosen() {
      return Collections.unmodifiableList(this.chosen);
   }

   public HudItem single() {
      return this.chosen.size() == 1 ? this.chosen.get(0) : null;
   }

   public Snapping.Result guides() {
      return this.mode == HudEditor.Mode.MOVE && this.guided ? this.snap : null;
   }

   public boolean isAlike(HudItem item) {
      return this.mode == HudEditor.Mode.RESIZE && Math.abs(item.getElement().getScale() - this.sameSize) < 0.001F;
   }

   public float[] frame() {
      return this.mode != HudEditor.Mode.FRAME
         ? null
         : new float[]{Math.min(this.fromX, this.toX), Math.min(this.fromY, this.toY), Math.max(this.fromX, this.toX), Math.max(this.fromY, this.toY)};
   }

   public HudItem hit(float x, float y) {
      float handle = 6.0F / this.unit;
      HudItem best = null;
      float bestArea = Float.MAX_VALUE;

      for (int i = this.items.size() - 1; i >= 0; i--) {
         HudItem m = this.items.get(i);
         if (m.isHudEnabled()) {
            HudElement e = m.getElement();
            float l = e.left(this.width);
            float t = e.top(this.height);
            if (x >= l - handle && x <= l + e.scaledWidth() + handle && y >= t - handle && y <= t + e.scaledHeight() + handle) {
               float area = e.scaledWidth() * e.scaledHeight();
               if (area < bestArea) {
                  best = m;
                  bestArea = area;
               }
            }
         }
      }

      return best;
   }

   public void undo(boolean again) {
      if (this.mode == HudEditor.Mode.NONE && !this.isLocked()) {
         List<HudItem> changed = this.edits.undo(again);
         if (changed.size() == 1) {
            this.choose(changed.get(0));
         }

         this.forgetHidden();
      }
   }

   public void choose(HudItem only) {
      this.chosen.clear();
      this.chosen.add(only);
   }

   private void forgetHidden() {
      this.chosen.removeIf(m -> !m.isHudEnabled());
   }

   public void resetAll() {
      if (!this.isLocked()) {
         this.reset(this.items);
      }
   }

   private void reset(List<HudItem> which) {
      this.edits.begin();

      for (HudItem item : which) {
         item.resetLayout();
      }

      this.edits.end();
   }

   public void show(HudModule m, boolean on, Consumer<HudModule> place) {
      this.edits.begin();
      m.setHudEnabled(on);
      if (on && !m.isPlaced()) {
         place.accept(m);
      }

      this.edits.end();
      if (on) {
         this.choose(m);
      } else {
         this.chosen.remove(m);
      }
   }

   private void remove() {
      this.edits.begin();

      for (HudItem item : this.chosen) {
         if (item instanceof HudModule m) {
            m.setHudEnabled(false);
         }
      }

      this.edits.end();
      this.forgetHidden();
   }

   public void leave() {
      this.edits.begin();
   }

   public void comeBack(boolean sameLayout) {
      if (sameLayout) {
         this.edits.end();
      } else {
         this.edits.clear();
         this.chosen.clear();
      }

      this.forgetHidden();
   }

   public HudItem press(float x, float y, int button, boolean add, long now) {
      HudItem m = this.hit(x, y);
      this.dragged = false;
      this.clicked = null;
      if (m == null) {
         if (!add) {
            this.chosen.clear();
         }

         if (button == 0) {
            this.mode = HudEditor.Mode.FRAME;
            this.fromX = this.toX = x;
            this.fromY = this.toY = y;
         }

         return null;
      } else {
         boolean fixed = this.isLocked();
         if (button == 0 && add) {
            this.lastClick = 0L;
            if (!this.chosen.remove(m)) {
               this.chosen.add(m);
               if (!fixed) {
                  this.beginMove(x, y);
               }
            }

            return null;
         } else {
            boolean twice = m == this.single() && now - this.lastClick < 350000000L;
            this.lastClick = now;
            boolean several = !fixed && this.chosen.size() > 1 && this.chosen.contains(m);
            if (!several) {
               this.choose(m);
            }

            if (button == 0 && twice && m.settings() != null) {
               return m;
            } else {
               if (button == 1 && !fixed) {
                  this.reset(this.chosen);
               }

               if (button == 0 && !fixed) {
                  if (several) {
                     this.clicked = m;
                     this.beginMove(x, y);
                  } else if (!this.beginResize(m, x, y)) {
                     this.beginMove(x, y);
                  }

                  return null;
               } else {
                  return null;
               }
            }
         }
      }
   }

   private boolean beginResize(HudItem m, float x, float y) {
      HudElement e = m.getElement();
      float left = e.left(this.width);
      float top = e.top(this.height);
      float right = left + e.scaledWidth();
      float bottom = top + e.scaledHeight();
      float reach = 7.0F / this.unit;
      float dx = Math.min(Math.abs(x - left), Math.abs(x - right));
      float dy = Math.min(Math.abs(y - top), Math.abs(y - bottom));
      if (!(dx > reach) && !(dy > reach)) {
         this.mode = HudEditor.Mode.RESIZE;
         this.leftCorner = Math.abs(x - left) <= Math.abs(x - right);
         this.upperCorner = Math.abs(y - top) <= Math.abs(y - bottom);
         this.fixedX = this.leftCorner ? right : left;
         this.fixedY = this.upperCorner ? bottom : top;
         this.edits.begin();
         return true;
      } else {
         return false;
      }
   }

   private void beginMove(float x, float y) {
      HudGroup group = new HudGroup(this.chosen, this.width, this.height);
      this.mode = HudEditor.Mode.MOVE;
      this.grabX = x - group.left;
      this.grabY = y - group.top;
      this.edits.begin();
   }

   public void drag(float x, float y, boolean snaps) {
      if (this.mode != HudEditor.Mode.NONE) {
         this.lastClick = 0L;
         this.dragged = true;
         if (this.mode == HudEditor.Mode.FRAME) {
            this.toX = x;
            this.toY = y;
         } else if (this.mode == HudEditor.Mode.MOVE) {
            this.move(x - this.grabX, y - this.grabY, snaps);
         } else if (this.single() != null) {
            this.resize(this.single(), x, y, snaps);
         }
      }
   }

   private void move(float left, float top, boolean snaps) {
      HudGroup group = new HudGroup(this.chosen, this.width, this.height);
      this.guided = snaps;
      if (snaps) {
         float threshold = 6.0F / this.unit;
         int count = this.collectLines(true);
         Snapping.snapAxis(this.snap.x, left, group.width, this.lines, count, threshold);
         this.collectLines(false);
         Snapping.snapAxis(this.snap.y, top, group.height, this.lines, count, threshold);
         count = this.collectBoxes(true);
         Snapping.snapGaps(this.snap.x, left, group.width, top, group.height, this.boxes, count, 2.0F, this.width, threshold);
         left = this.snap.x.start;
         this.collectBoxes(false);
         Snapping.snapGaps(this.snap.y, top, group.height, left, group.width, this.boxes, count, 2.0F, this.height, threshold);
         top = this.snap.y.start;
      }

      group.moveTo(left, top);
   }

   private void resize(HudItem item, float x, float y, boolean snaps) {
      if (item.growsInPlace()) {
         item.dragCorner(x, y);
      } else {
         HudElement e = item.getElement();
         float w = e.getWidth();
         float h = e.getHeight();
         float scaleX = Math.abs(x - this.fixedX) / w;
         float scaleY = Math.abs(y - this.fixedY) / h;
         float scale = Math.max(scaleX, scaleY);
         this.sameSize = Float.NaN;
         if (snaps) {
            int count = this.collectSizes();
            float near = Snapping.snapSize(scale, scaleX >= scaleY ? w : h, this.sizes, count, 6.0F / this.unit);
            if (near != scale) {
               scale = this.sameSize = near;
            }
         }

         item.setScale(scale);
         e.placeAt(
            this.leftCorner ? this.fixedX - e.scaledWidth() : this.fixedX,
            this.upperCorner ? this.fixedY - e.scaledHeight() : this.fixedY,
            this.width,
            this.height
         );
      }
   }

   public void release() {
      if (this.mode == HudEditor.Mode.FRAME) {
         if (this.dragged) {
            for (HudItem m : HudGroup.between(this.items, this.fromX, this.fromY, this.toX, this.toY, this.width, this.height)) {
               if (!this.chosen.contains(m)) {
                  this.chosen.add(m);
               }
            }
         }
      } else if (this.mode != HudEditor.Mode.NONE) {
         HudItem one = this.single();
         if (this.dragged && one != null) {
            one.getElement().clampToScreen(this.width, this.height);
         }

         for (HudItem mx : this.chosen) {
            mx.layoutChanged();
         }

         this.edits.end();
         if (!this.dragged && this.clicked != null) {
            this.choose(this.clicked);
         }
      }

      this.mode = HudEditor.Mode.NONE;
      this.guided = false;
      this.sameSize = Float.NaN;
   }

   public void wheel(float x, float y, int direction, boolean fine, long now) {
      HudItem at = this.hit(x, y);
      HudItem item = at == null ? this.single() : at;
      if (item != null && !this.isLocked()) {
         HudElement e = item.getElement();
         this.edits.step(List.of(item), now, () -> {
            float middleX = e.left(this.width) + e.scaledWidth() / 2.0F;
            float middleY = e.top(this.height) + e.scaledHeight() / 2.0F;
            boolean inPlace = item.growsInPlace();
            item.stepScale(direction, fine);
            if (!inPlace) {
               e.placeAt(middleX - e.scaledWidth() / 2.0F, middleY - e.scaledHeight() / 2.0F, this.width, this.height);
               e.clampToScreen(this.width, this.height);
            }

            item.layoutChanged();
         });
      }
   }

   public void key(int key, boolean far, long now) {
      if (this.mode == HudEditor.Mode.NONE && !this.isLocked()) {
         if (key == 211) {
            this.remove();
         } else if (KeyCodes.isArrow(key) && !this.chosen.isEmpty()) {
            float step = far ? 10.0F : 1.0F;
            float dx = key == 203 ? -step : (key == 205 ? step : 0.0F);
            float dy = key == 200 ? -step : (key == 208 ? step : 0.0F);
            this.edits.step(this.chosen, now, () -> {
               HudGroup group = new HudGroup(this.chosen, this.width, this.height);
               group.moveTo(group.left + dx, group.top + dy);

               for (HudItem item : this.chosen) {
                  item.layoutChanged();
               }
            });
         }
      }
   }

   private boolean attracts(HudItem m) {
      return !this.chosen.contains(m) && m.isHudEnabled() && m.attracts();
   }

   private int collectLines(boolean horizontal) {
      if (this.lines.length < 3 + this.items.size() * 3) {
         this.lines = new float[3 + this.items.size() * 3];
      }

      float size = horizontal ? this.width : this.height;
      int n = 0;
      this.lines[n++] = 0.0F;
      this.lines[n++] = size / 2.0F;
      this.lines[n++] = size;

      for (HudItem m : this.items) {
         if (this.attracts(m)) {
            HudElement o = m.getElement();
            float start = horizontal ? o.left(this.width) : o.top(this.height);
            float length = horizontal ? o.scaledWidth() : o.scaledHeight();
            this.lines[n++] = start;
            this.lines[n++] = start + length / 2.0F;
            this.lines[n++] = start + length;
         }
      }

      return n;
   }

   private int collectBoxes(boolean horizontal) {
      if (this.boxes.length < this.items.size() * 4) {
         this.boxes = new float[this.items.size() * 4];
      }

      int n = 0;

      for (HudItem m : this.items) {
         if (this.attracts(m)) {
            HudElement o = m.getElement();
            this.boxes[n * 4] = horizontal ? o.left(this.width) : o.top(this.height);
            this.boxes[n * 4 + 1] = horizontal ? o.scaledWidth() : o.scaledHeight();
            this.boxes[n * 4 + 2] = horizontal ? o.top(this.height) : o.left(this.width);
            this.boxes[n * 4 + 3] = horizontal ? o.scaledHeight() : o.scaledWidth();
            n++;
         }
      }

      return n;
   }

   private int collectSizes() {
      if (this.sizes.length < this.items.size() + 1) {
         this.sizes = new float[this.items.size() + 1];
      }

      int n = 0;
      this.sizes[n++] = 1.0F;

      for (HudItem m : this.items) {
         if (this.attracts(m)) {
            this.sizes[n++] = m.getElement().getScale();
         }
      }

      return n;
   }

   public static enum Mode {
      NONE,
      MOVE,
      RESIZE,
      FRAME;
   }
}
