package dev.aetheris.mc189.gui;

import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.features.SoundNames;
import dev.aetheris.mc189.features.Sounds;
import dev.aetheris.mc189.gui.gfx.Colors;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class SoundsPage {
   private final Sounds module;
   private String query = "";
   private boolean onlyChanged;
   private boolean any = true;

   SoundsPage(Sounds module) {
      this.module = module;
   }

   void build(List<Widgets.Widget> rows) {
      List<List<SoundsPage.SoundRow>> groups = new ArrayList<>();

      for (SoundNames.Group g : SoundNames.Group.values()) {
         groups.add(new ArrayList<>());
      }

      for (String event : Sounds.events()) {
         groups.get(SoundNames.group(event).ordinal()).add(new SoundsPage.SoundRow(event));
      }

      rows.add(new Widgets.Header("Volume of each sound"));
      rows.add(new Widgets.Search("Search sounds", q -> {
         this.query = q.trim().toLowerCase(Locale.ROOT);
         this.filter(groups);
      }));
      rows.add(new Widgets.Toggle("Only changed sounds", "", () -> this.onlyChanged, on -> {
         this.onlyChanged = on;
         this.filter(groups);
      }));

      for (SoundNames.Group g : SoundNames.Group.values()) {
         List<SoundsPage.SoundRow> list = groups.get(g.ordinal());
         if (!list.isEmpty()) {
            list.sort((a, b) -> a.label().compareToIgnoreCase(b.label()));
            Widgets.Header header = new Widgets.Header(g.label);
            header.visible = () -> {
               for (SoundsPage.SoundRow r : list) {
                  if (r.shown) {
                     return true;
                  }
               }

               return false;
            };
            rows.add(header);
            rows.addAll(list);
         }
      }

      Widgets.Note none = new Widgets.Note(() -> this.onlyChanged && this.query.isEmpty() ? "No sound has been changed yet." : "No sound matches.");
      none.visible = () -> !this.any;
      rows.add(none);
   }

   private void filter(List<List<SoundsPage.SoundRow>> groups) {
      this.any = false;

      for (List<SoundsPage.SoundRow> list : groups) {
         for (SoundsPage.SoundRow r : list) {
            r.shown = (this.query.isEmpty() || r.label().toLowerCase(Locale.ROOT).contains(this.query) || r.event.toLowerCase(Locale.ROOT).contains(this.query))
               && (!this.onlyChanged || this.module.volume(r.event) != 100);
            this.any = this.any | r.shown;
         }
      }
   }

   final class SoundRow extends Widgets.Slider {
      private static final int BUTTON = 30;
      final String event;
      private final SliderSetting volume;
      private boolean shown = true;
      private int before = 100;
      private float muteHover;
      private float playHover;

      SoundRow(String event) {
         this(event, new SliderSetting(event, SoundNames.name(event), 100.0, 0.0, 100.0, 1.0).suffix("%").snaps(25.0, 50.0, 75.0));
      }

      private SoundRow(String event, SliderSetting volume) {
         super(volume);
         this.event = event;
         this.volume = volume;
         this.visible = () -> this.shown;
         volume.set(SoundsPage.this.module.volume(event));
         volume.observe(() -> SoundsPage.this.module.setVolume(event, volume.getInt()));
      }

      @Override
      float inset() {
         return 64.0F;
      }

      private float muteX() {
         return this.x + this.w - 12 - 60;
      }

      private float playX() {
         return this.x + this.w - 12 - 30;
      }

      int[] mutePoint() {
         return new int[]{Math.round(this.muteX() + 15.0F), this.y + this.height() / 2};
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         super.draw(c, hovered);
         float cy = this.y + this.height() / 2.0F;
         boolean muted = this.volume.getInt() == 0;
         this.muteHover = this.button(c, this.muteX(), cy, muted ? "volume-x" : "volume-2", muted, hovered, this.muteHover);
         this.playHover = this.button(c, this.playX(), cy, "play", false, hovered, this.playHover);
      }

      private float button(Widgets.Ctx c, float bx, float cy, String icon, boolean on, boolean hovered, float hover) {
         boolean over = hovered && c.mouseX >= bx && c.mouseX < bx + 30.0F;
         float h = Widgets.approach(hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
         c.p.round(bx, cy - 15.0F, 30.0F, 30.0F, 9.0F, Colors.alpha(-1, 0.06F * h));
         c.p.icon(icon, bx + 15.0F, cy, 14.0F, on ? -1019528 : Colors.mix(-6511694, -1512463, h));
         return h;
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0 && mx >= this.playX()) {
            SoundsPage.this.module.preview(this.event);
            return true;
         } else if (button == 0 && mx >= this.muteX()) {
            if (this.volume.getInt() > 0) {
               this.before = this.volume.getInt();
               this.volume.set(0.0);
            } else {
               this.volume.set(this.before);
            }

            return true;
         } else {
            return super.mouseDown(mx, my, button);
         }
      }
   }
}
