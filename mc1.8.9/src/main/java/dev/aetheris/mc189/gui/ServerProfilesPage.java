package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ProfileStore;
import dev.aetheris.core.ServerProfiles;
import dev.aetheris.mc189.features.ServerSwitch;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

final class ServerProfilesPage {
   private static final String NONE = "Keep current setup";
   private static final int MAX_ADDRESS = 100;
   private final AetherisCore core;
   private final Runnable rebuild;
   private List<String> names = List.of();

   ServerProfilesPage(AetherisCore core, Runnable rebuild) {
      this.core = core;
      this.rebuild = rebuild;
   }

   void build(List<Widgets.Widget> rows, List<ProfileStore.Entry> saved) {
      ServerProfiles ties = this.core.modules.serverProfiles;
      rows.add(new Widgets.Header("Profiles for servers"));
      if (saved.isEmpty() && ties.all().isEmpty()) {
         rows.add(new Widgets.Note(() -> "Save a profile first. Then choose here on which server it is loaded."));
      } else {
         this.names = new ArrayList<>();

         for (ProfileStore.Entry e : saved) {
            this.names.add(e.name);
         }

         this.names.sort(String.CASE_INSENSITIVE_ORDER);
         rows.add(new Widgets.Note(() -> "Loaded once when you join. What you change after that stays until you join again."));
         if (ties.all().values().stream().anyMatch(p -> !p.equals("")) && !this.core.profiles.isSaved()) {
            rows.add(new Widgets.Note(() -> "Your setup is not saved in a profile. Joining a server below replaces it, and it goes to the earlier setups."));
         }

         boolean hide = Minecraft.m_20213497().f_58088711.f_39380965;
         String here = ServerSwitch.currentKey(Minecraft.m_20213497());
         if (!here.isEmpty() && ties.get(here) == null) {
            rows.add(new ServerProfilesPage.ServerRow(here, hide ? "This server" : here, "The server you are on."));
         }

         int n = 0;

         for (String key : ties.all().keySet()) {
            if (!key.equals("*")) {
               n++;
               rows.add(
                  new ServerProfilesPage.ServerRow(
                     key, hide ? (key.equals(here) ? "This server" : "Server " + n) : key, key.equals(here) ? "The server you are on." : ""
                  )
               );
            }
         }

         rows.add(new ServerProfilesPage.ServerRow("*", "Every other server and world", ""));
         rows.add(new ServerProfilesPage.ServerRow(null, "", ""));
      }
   }

   final class ServerRow extends Widgets.Dropdown {
      private final String key;
      private final String title;
      private final String description;
      private final Widgets.Input input;
      private float binHover;

      ServerRow(String key, String title, String description) {
         this.key = key;
         this.title = title;
         this.description = description;
         this.input = key == null ? new Widgets.Input(100) : null;
         this.selInset = 50.0F;
      }

      @Override
      public String label() {
         return this.key == null ? "Add a server" : this.title;
      }

      @Override
      public int height() {
         return this.key == null ? 48 : this.wrapped + Widgets.rowHeight(this.description);
      }

      private String profile() {
         ServerProfiles ties = ServerProfilesPage.this.core.modules.serverProfiles;
         return this.key == null ? null : (this.elsewhere() ? ties.get(this.key) : ties.forServer(this.key));
      }

      private boolean elsewhere() {
         return "*".equals(this.key);
      }

      private boolean onTheList() {
         return this.key != null && !this.elsewhere() && ServerProfilesPage.this.core.modules.serverProfiles.get(this.key) != null;
      }

      private float binX() {
         return this.x + this.w - 12 - 30;
      }

      @Override
      String[] items() {
         List<String> out = new ArrayList<>(ServerProfilesPage.this.names);
         out.add(0, "Keep current setup");
         return out.toArray(new String[0]);
      }

      @Override
      int selected() {
         String tied = this.profile();
         if (tied == null) {
            return this.key == null ? -1 : 0;
         } else {
            for (int i = 0; i < ServerProfilesPage.this.names.size(); i++) {
               if (ServerProfilesPage.this.names.get(i).equalsIgnoreCase(tied)) {
                  return i + 1;
               }
            }

            return -1;
         }
      }

      @Override
      void pick(int i) {
         String profile = i > 0 ? ServerProfilesPage.this.names.get(i - 1) : (this.elsewhere() ? null : "");
         ServerProfilesPage.this.core.modules.serverProfiles.tie(this.key == null ? Servers.key(this.input.draft()) : this.key, profile);
         ServerProfilesPage.this.rebuild.run();
      }

      @Override
      public boolean isCapturingKeys() {
         return this.input != null && this.input.editing;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered || this.isCapturingKeys());
         float cy = this.y + this.height() / 2.0F;
         String tied = this.profile();
         boolean gone = tied != null && this.selected() < 0;
         String value = this.key == null ? "Choose a profile" : (tied == null ? "Keep current setup" : (gone ? tied + " (missing)" : tied));
         float left = this.drawSelect(p, value, cy, 170.0F, gone ? -1019528 : (tied == null ? -6511694 : -1512463));
         if (this.key == null) {
            this.input.draw(c, this.x + 12, cy, left - 8.0F - (this.x + 12), this.input.draft(), "Address of a server to add", 11.0F);
         } else {
            Widgets.labels(c, this, this.title, this.description, left);
         }

         if (this.onTheList()) {
            this.binHover = Widgets.approach(this.binHover, hovered && c.mouseX >= this.binX() ? 1.0F : 0.0F, c.dt, 18.0F);
            p.round(this.binX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, Colors.alpha(-1, 0.06F * this.binHover));
            p.icon("trash", this.binX() + 15.0F, cy, 14.0F, Colors.mix(-9209206, -1512463, this.binHover));
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button != 0) {
            return false;
         } else if (this.onTheList() && mx >= this.binX()) {
            ServerProfilesPage.this.core.modules.serverProfiles.tie(this.key, null);
            ServerProfilesPage.this.rebuild.run();
            return true;
         } else if (!this.overSelect(mx)) {
            if (this.input != null) {
               this.input.press(mx, this.input.draft());
            }

            return true;
         } else {
            this.blur();
            if (this.key == null && Servers.key(this.input.draft()).isEmpty()) {
               return true;
            } else {
               this.open = true;
               return true;
            }
         }
      }

      @Override
      public void blur() {
         if (this.input != null) {
            this.input.editing = false;
         }
      }

      @Override
      void activate() {
         if (this.input != null) {
            this.input.start(this.input.draft());
         }
      }

      @Override
      public boolean keyTyped(char ch, int code) {
         if (code != 1 && code != 28 && code != 156 && code != 15) {
            this.input.type(ch, code);
         } else {
            this.input.editing = false;
         }

         return true;
      }
   }
}
