package dev.aetheris.mc189.gui;

import dev.aetheris.core.SettingsGroup;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.SharedLook;
import java.util.Comparator;
import java.util.List;

final class HudLookPage {
   private final SharedLook look;

   HudLookPage(SharedLook look) {
      this.look = look;
   }

   void build(List<Widgets.Widget> rows) {
      this.look.settle();
      this.look.refresh();
      List<HudModule> elements = this.look.elements();
      elements.sort(Comparator.comparing(SettingsGroup::getName, String.CASE_INSENSITIVE_ORDER));
      rows.add(new Widgets.Note(() -> "A change here goes to every HUD element at once, also to those that are off."));

      for (Setting<?> control : this.look.controls()) {
         rows.add(Widgets.forSetting(control));
      }

      rows.add(new Widgets.Button("Make them all alike", "Gives every element all of the look above.", "Apply", "check", false, this.look::giveAll));
      rows.add(new HudLookPage.CopyRow(elements));
      rows.add(
         new Widgets.Button("Undo", "", "Undo", "rotate-ccw", false, () -> this.look.undo(false))
            .usableWhen(() -> this.look.undoText() != null)
            .describe(() -> this.look.undoText() == null ? "Nothing to take back yet." : "Ctrl+Z takes back: " + this.look.undoText() + ".")
      );
      rows.add(new Widgets.Header("Elements with their own look"));
      rows.add(new Widgets.Note(() -> "Changes above leave these as they are. Listed are the elements you have turned on."));

      for (HudModule m : elements) {
         if (m.isEnabled() || m.hasOwnLook()) {
            rows.add(new Widgets.Toggle(m.getName(), "", m::hasOwnLook, own -> {
               m.setOwnLook(own);
               this.look.refresh();
            }));
         }
      }
   }

   private final class CopyRow extends Widgets.Dropdown {
      private final List<HudModule> elements;

      CopyRow(List<HudModule> elements) {
         this.elements = elements;
      }

      @Override
      public String label() {
         return "Copy from one element";
      }

      @Override
      public int height() {
         return this.wrapped + Widgets.rowHeight("Gives");
      }

      @Override
      String[] items() {
         return this.elements.stream().map(SettingsGroup::getName).toArray(String[]::new);
      }

      @Override
      int selected() {
         return -1;
      }

      @Override
      void pick(int i) {
         HudLookPage.this.look.copyFrom(this.elements.get(i));
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Widgets.hoverWash(c, this, hovered);
         Widgets.labels(
            c,
            this,
            this.label(),
            "Gives every element the look one of them has.",
            this.drawSelect(c.p, "Choose an element", this.y + this.height() / 2.0F, 170.0F, -6511694)
         );
      }
   }
}
