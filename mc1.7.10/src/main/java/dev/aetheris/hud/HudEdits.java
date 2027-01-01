package dev.aetheris.hud;

import com.google.gson.JsonObject;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class HudEdits {
   private static final int MAX_EDITS = 100;
   private static final long SAME_EDIT_NANOS = 700000000L;
   private final List<HudItem> all;
   private final ArrayDeque<HudEdits.Edit> undo = new ArrayDeque<>();
   private final ArrayDeque<HudEdits.Edit> redo = new ArrayDeque<>();
   private List<JsonObject> from;
   private List<HudItem> lastStepped = List.of();
   private long lastStep;

   public HudEdits(List<HudItem> all) {
      this.all = all;
   }

   private List<JsonObject> places() {
      List<JsonObject> out = new ArrayList<>(this.all.size());

      for (HudItem item : this.all) {
         out.add(item.savePlace());
      }

      return out;
   }

   public void begin() {
      this.from = this.places();
   }

   public void end() {
      List<JsonObject> was = this.from;
      this.from = null;
      this.lastStepped = List.of();
      if (was != null) {
         HudEdits.Edit edit = new HudEdits.Edit(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

         for (int i = 0; i < this.all.size(); i++) {
            JsonObject now = this.all.get(i).savePlace();
            if (!now.equals(was.get(i))) {
               edit.items.add(this.all.get(i));
               edit.before.add(was.get(i));
               edit.after.add(now);
            }
         }

         if (!edit.items.isEmpty()) {
            this.undo.push(edit);
            this.redo.clear();
            if (this.undo.size() > 100) {
               this.undo.removeLast();
            }
         }
      }
   }

   public void step(List<HudItem> items, long now, Runnable change) {
      HudEdits.Edit last = items.equals(this.lastStepped) && now - this.lastStep < 700000000L ? this.undo.peek() : null;
      this.begin();
      change.run();
      this.end();
      HudEdits.Edit made = this.undo.peek();
      if (last != null && made != last && last.items.equals(made.items)) {
         this.undo.pop();
         this.undo.pop();
         this.undo.push(new HudEdits.Edit(last.items, last.before, made.after));
      }

      this.lastStepped = List.copyOf(items);
      this.lastStep = now;
   }

   public List<HudItem> undo(boolean again) {
      this.lastStepped = List.of();
      HudEdits.Edit edit = (again ? this.redo : this.undo).poll();
      if (edit == null) {
         return List.of();
      } else {
         (again ? this.undo : this.redo).push(edit);
         List<JsonObject> places = again ? edit.after : edit.before;

         for (int i = 0; i < edit.items.size(); i++) {
            edit.items.get(i).restorePlace(places.get(i));
         }

         return edit.items;
      }
   }

   public void clear() {
      this.from = null;
      this.lastStepped = List.of();
      this.undo.clear();
      this.redo.clear();
   }

   private record Edit(List<HudItem> items, List<JsonObject> before, List<JsonObject> after) {
   }
}
