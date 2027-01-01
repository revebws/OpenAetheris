package dev.aetheris.hud;

import com.google.gson.JsonElement;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SharedLook {
   public static final List<String> IDS = List.of(
      "textColor", "accentColor", "shadow", "background", "backgroundColor", "padding", "radius", "border", "borderColor"
   );
   private static final int MAX_STEPS = 50;
   private static final long SAME_STEP_NANOS = 700000000L;
   private final List<HudModule> all;
   private final List<Setting<?>> controls = new ArrayList<>();
   private final ArrayDeque<SharedLook.Step> done = new ArrayDeque<>();
   private final ArrayDeque<SharedLook.Step> undone = new ArrayDeque<>();
   private Setting<?> held;
   private Setting<?> last;
   private long lastChange;
   private boolean showing;

   public SharedLook(List<HudModule> all) {
      this.all = all;
      BooleanSetting background = new BooleanSetting("background", "Background", true);
      BooleanSetting border = new BooleanSetting("border", "Border", false);
      this.add(new ColorSetting("textColor", "Text color", -1, false));
      this.add(new ColorSetting("accentColor", "Accent color", -6433281, false));
      this.add(new BooleanSetting("shadow", "Text shadow", true));
      this.add(background);
      this.add(new ColorSetting("backgroundColor", "Background color", Integer.MIN_VALUE, true)).visibleWhen(background::get);
      this.add(new SliderSetting("padding", "Padding", 3.0, 0.0, 8.0, 1.0).suffix(" px")).visibleWhen(background::get);
      this.add(new SliderSetting("radius", "Corner radius", 2.0, 0.0, 6.0, 1.0).suffix(" px")).visibleWhen(background::get);
      this.add(border).visibleWhen(background::get);
      this.add(new ColorSetting("borderColor", "Border color", -1711276033, true)).visibleWhen(() -> background.get() && border.get());
   }

   private <S extends Setting<S>> S add(S control) {
      this.controls.add(control);
      return control.observe(() -> this.spread(control));
   }

   public List<Setting<?>> controls() {
      return this.controls;
   }

   public List<HudModule> elements() {
      List<HudModule> out = new ArrayList<>();

      for (HudModule m : this.all) {
         if (m.getSettings().stream().anyMatch(s -> IDS.contains(s.getId()))) {
            out.add(m);
         }
      }

      return out;
   }

   private static Setting<?> find(HudModule element, Setting<?> control) {
      for (Setting<?> s : element.getSettings()) {
         if (s.getId().equals(control.getId()) && s.getClass() == control.getClass()) {
            return s;
         }
      }

      return null;
   }

   public void refresh() {
      this.showing = true;

      for (Setting<?> control : this.controls) {
         Map<JsonElement, Integer> values = new HashMap<>();
         JsonElement most = null;
         int count = 0;

         for (HudModule element : this.all) {
            Setting<?> s = element.hasOwnLook() ? null : find(element, control);
            if (s != null) {
               count++;
               if (values.merge(s.toJson(), 1, Integer::sum) > (most == null ? 0 : values.getOrDefault(most, 0)) || most == null) {
                  most = s.toJson();
               }
            }
         }

         if (most != null) {
            control.load(most);
         }

         control.describe(
            count == 0
               ? "No element follows."
               : (values.size() > 1 ? "Not the same on every element." : (count == 1 ? "On 1 element." : "The same on " + count + " elements."))
         );
      }

      this.showing = false;
   }

   public boolean differs() {
      for (Setting<?> control : this.controls) {
         JsonElement first = null;

         for (HudModule element : this.all) {
            Setting<?> s = element.hasOwnLook() ? null : find(element, control);
            if (s != null) {
               if (first != null && !first.equals(s.toJson())) {
                  return true;
               }

               first = s.toJson();
            }
         }
      }

      return false;
   }

   private void spread(Setting<?> control) {
      if (!this.showing) {
         List<SharedLook.Change> changes = new ArrayList<>();
         this.give(control, control.toJson(), null, changes);
         long now = System.nanoTime();
         SharedLook.Step before = this.done.peek();
         if (!changes.isEmpty()
            && before != null
            && this.undone.isEmpty()
            && control == this.last
            && (control == this.held || now - this.lastChange < 700000000L)) {
            this.done.pop();
            changes = joined(before.changes, changes);
         }

         this.held = control;
         this.last = control;
         this.lastChange = now;
         this.record(control.getName(), changes);
         this.refresh();
      }
   }

   public void giveAll() {
      List<SharedLook.Change> changes = new ArrayList<>();

      for (Setting<?> control : this.controls) {
         this.give(control, control.toJson(), null, changes);
      }

      this.settle();
      this.record("The whole look", changes);
      this.refresh();
   }

   public void copyFrom(HudModule element) {
      List<SharedLook.Change> changes = new ArrayList<>();

      for (Setting<?> control : this.controls) {
         Setting<?> from = find(element, control);
         if (from != null) {
            this.give(control, from.toJson(), element, changes);
         }
      }

      this.settle();
      this.record("Look of " + element.getName(), changes);
      this.refresh();
   }

   private void give(Setting<?> control, JsonElement value, HudModule except, List<SharedLook.Change> changes) {
      for (HudModule element : this.all) {
         Setting<?> s = !element.hasOwnLook() && element != except ? find(element, control) : null;
         if (s != null) {
            JsonElement before = s.toJson();
            s.apply(value);
            if (!before.equals(s.toJson())) {
               changes.add(new SharedLook.Change(element, s, before, s.toJson()));
            }
         }
      }
   }

   private static List<SharedLook.Change> joined(List<SharedLook.Change> first, List<SharedLook.Change> second) {
      List<SharedLook.Change> out = new ArrayList<>(first);

      for (SharedLook.Change c : second) {
         boolean known = false;

         for (int i = 0; i < out.size() && !known; i++) {
            if (out.get(i).setting == c.setting) {
               out.set(i, new SharedLook.Change(c.element, c.setting, out.get(i).before, c.after));
               known = true;
            }
         }

         if (!known) {
            out.add(c);
         }
      }

      out.removeIf(cx -> cx.before.equals(cx.after));
      return out;
   }

   private void record(String name, List<SharedLook.Change> changes) {
      if (!changes.isEmpty()) {
         this.done.push(new SharedLook.Step(name, changes));
         this.undone.clear();
         if (this.done.size() > 50) {
            this.done.removeLast();
         }
      }
   }

   public void settle() {
      this.held = null;
      this.last = null;
   }

   public String undoText() {
      SharedLook.Step step = this.done.peek();
      return step == null ? null : step.name + ", " + step.elements() + (step.elements() == 1 ? " element" : " elements");
   }

   public boolean undo(boolean again) {
      SharedLook.Step step = (again ? this.undone : this.done).poll();
      if (step == null) {
         return false;
      } else {
         (again ? this.done : this.undone).push(step);

         for (SharedLook.Change c : step.changes) {
            if (!c.element.hasOwnLook() && c.setting.toJson().equals(again ? c.before : c.after)) {
               c.setting.apply(again ? c.after : c.before);
            }
         }

         this.settle();
         this.refresh();
         return true;
      }
   }

   private record Change(HudModule element, Setting<?> setting, JsonElement before, JsonElement after) {
   }

   private record Step(String name, List<SharedLook.Change> changes) {
      int elements() {
         return (int)this.changes.stream().map(SharedLook.Change::element).distinct().count();
      }
   }
}
