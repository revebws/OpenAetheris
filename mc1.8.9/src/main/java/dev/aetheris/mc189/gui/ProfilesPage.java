package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.EarlierSetups;
import dev.aetheris.core.ProfileStore;
import dev.aetheris.core.ProfileTexts;
import dev.aetheris.core.StoredFile;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

final class ProfilesPage {
   private final AetherisCore core;
   private final Runnable rebuild;
   private final ServerProfilesPage servers;
   private final TextSetting newName = new TextSetting("profileName", "Name", "", 32).describe("The name of a new profile, or of a saved one to replace.");
   private String status = "";
   private int statusColour = -6511694;
   private String statusSaved;
   private String asking;
   private List<String> askingSent = List.of();
   private Widgets.Widget question;
   private final Consumer<Widgets.Widget> reveal;
   private String editing;
   private final TextSetting otherName = new TextSetting("otherName", "Name", "", 32);
   private String replacing = "";

   ProfilesPage(AetherisCore core, Runnable rebuild, Consumer<Widgets.Widget> reveal) {
      this.core = core;
      this.rebuild = rebuild;
      this.reveal = reveal;
      this.servers = new ServerProfilesPage(core, rebuild);
   }

   void build(List<Widgets.Widget> rows) {
      ProfileStore store = this.core.profiles;
      rows.add(new Widgets.Header("Save the current setup"));
      rows.add(Widgets.forSetting(this.newName));
      rows.add(
         new Widgets.Button(
            "Save profile", "Modules, their settings and the HUD layout. Client and video settings stay as they are.", "Save", "plus", true, this::saveNew
         )
      );
      if (!this.status.isEmpty()) {
         rows.add(new ProfilesPage.StatusNote(this.status, this.statusColour, this.statusSaved));
      }

      List<ProfileStore.Entry> entries = store.list();
      rows.add(new Widgets.Header("Saved profiles"));
      if (entries.isEmpty()) {
         rows.add(new Widgets.Note(() -> "No profiles yet. Save the current setup above to create one."));
      }

      this.question = null;

      for (ProfileStore.Entry e : entries) {
         rows.add(new ProfilesPage.ProfileRow(e));
         if (e.name.equals(this.asking)) {
            rows.add(new Widgets.Note(() -> "This client did not write “" + e.name + "”. It has messages that would be sent to the chat in your name:"));

            for (String sent : this.askingSent) {
               rows.add(new ProfilesPage.SentRow(sent));
            }

            rows.add(this.question = new ProfilesPage.AnswerRow(e.name));
         }

         if (e.name.equals(this.editing)) {
            this.buildEditing(rows, e.name);
         }
      }

      List<EarlierSetups.Entry> earlier = store.earlier();
      if (!earlier.isEmpty()) {
         rows.add(new Widgets.Header("Earlier setups"));
         rows.add(new Widgets.Note(() -> "What a profile replaced while no profile had it. The last 5 are kept, your own the longest."));

         for (EarlierSetups.Entry e : earlier) {
            rows.add(
               new Widgets.Button(
                  e.title(), store.inUse(e) ? "In use now." : "Replaced " + date(e.when) + ".", "Bring back", "rotate-ccw", false, () -> this.bringBack(e)
               )
            );
         }
      }

      this.servers.build(rows, entries);
      rows.add(new Widgets.Header("Files"));
      rows.add(
         new Widgets.Button(
            "Open profiles folder", "Copy a profile file out to share it, or put one here to add it.", "Open folder", "folder", false, this::openFolder
         )
      );
   }

   void afterBuild() {
      if (this.question != null) {
         this.reveal.accept(this.question);
         this.question = null;
      }
   }

   private void buildEditing(List<Widgets.Widget> rows, String name) {
      rows.add(Widgets.forSetting(this.otherName));
      rows.add(new Widgets.Button("Rename", "Servers and the key keep the profile.", "Rename", "pencil", false, () -> this.rename(name)));
      rows.add(new Widgets.Button("Duplicate", "Saves the same setup under a second name.", "Duplicate", "copy", false, () -> this.duplicate(name)));
      KeySetting key = new KeySetting("profileKey", "Key", 0);
      key.set(this.core.modules.profileKeys.get(name));
      key.observe(() -> this.core.modules.profileKeys.set(name, key.get()));
      rows.add(new Widgets.Key(key, "Key to load it", "Profiles with the same key take turns."));
      BooleanSetting binds = new BooleanSetting("profileKeyBinds", "Include the key binds", false)
         .describe("Loading the profile sets the game's key binds too, as they were when it was saved.");
      binds.set(this.core.profiles.hasKeyBinds(name));
      binds.observe(() -> this.keepKeyBinds(name, binds.get()));
      rows.add(Widgets.forSetting(binds));
   }

   private void keepKeyBinds(String name, boolean keep) {
      try {
         if (this.core.profiles.keepKeyBinds(name, keep)) {
            this.saySaved(keep ? "“" + name + "” has the key binds of now." : "“" + name + "” has no key binds any more.", name);
         } else {
            this.say("“" + name + "” could not be read.", -1019528);
         }
      } catch (Exception var4) {
         AetherisClient.LOGGER.warn("Could not change profile {}", name, var4);
         this.say("“" + name + "” could not be read.", -1019528);
      }

      this.rebuild.run();
   }

   private void edit(String name) {
      this.editing = name.equals(this.editing) ? null : name;
      this.otherName.set(name);
      this.rebuild.run();
   }

   private void rename(String name) {
      String to = ProfileStore.clean(this.otherName.get());
      if (to.equals(name)) {
         this.say("“" + name + "” is its name already.", -6511694);
      } else if (!this.core.profiles.isFree(to, name)) {
         this.say(to.isEmpty() ? "Type a new name first." : "“" + to + "” exists.", -1019528);
      } else {
         try {
            if (this.core.profiles.rename(name, to)) {
               this.core.modules.serverProfiles.profileRenamed(name, to);
               this.core.modules.profileKeys.profileRenamed(name, to);
               this.editing = to;
               this.say("“" + name + "” is now “" + to + "”.", -8285953);
            } else {
               this.say("Could not rename “" + name + "”.", -1019528);
            }
         } catch (Exception var4) {
            AetherisClient.LOGGER.warn("Could not rename profile {}", name, var4);
            this.say("Could not rename “" + name + "”.", -1019528);
         }
      }

      this.rebuild.run();
   }

   private void duplicate(String name) {
      String to = ProfileTexts.copyName(name, this.core.profiles::exists);
      if (this.core.profiles.copy(name, to)) {
         this.saySaved("Saved “" + to + "”.", to);
      } else {
         this.say("“" + name + "” could not be read.", -1019528);
      }

      this.rebuild.run();
   }

   private void say(String text, int colour) {
      this.asking = null;
      this.status = text;
      this.statusColour = colour;
      this.statusSaved = null;
   }

   private void saySaved(String text, String name) {
      this.say(text, -8285953);
      this.statusSaved = name;
   }

   private void saveNew() {
      String name = ProfileStore.clean(this.newName.get());
      if (name.isEmpty()) {
         name = this.freeName();
      }

      boolean replaced = this.core.profiles.exists(name);
      if (replaced && !name.equals(this.replacing)) {
         this.replacing = name;
         this.say("“" + name + "” exists. Click Save again to replace it.", -1019528);
         this.rebuild.run();
      } else {
         this.replacing = "";

         try {
            this.core.profiles.save(name);
            this.saySaved((replaced ? "Replaced " : "Saved ") + "“" + name + "”.", name);
            this.newName.set("");
         } catch (Exception var4) {
            AetherisClient.LOGGER.warn("Could not save profile {}", name, var4);
            this.say("Could not save “" + name + "”.", -1019528);
         }

         this.rebuild.run();
      }
   }

   private String freeName() {
      int i = 1;

      while (true) {
         String n = "Profile " + i;
         if (!this.core.profiles.exists(n)) {
            return n;
         }

         i++;
      }
   }

   private static String date(long millis) {
      return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(millis));
   }

   private static String before(ProfileStore.Change change) {
      StringBuilder b = new StringBuilder(change.kept() ? " The setup before it is one of the earlier setups now." : "");

      for (EarlierSetups.Entry e : change.gone()) {
         b.append(" No longer kept: ").append(e.title()).append(", replaced ").append(date(e.when)).append('.');
      }

      return b.toString();
   }

   private void bringBack(EarlierSetups.Entry e) {
      try {
         ProfileStore.Change change = this.core.profiles.bringBack(e);
         if (change.what() == ProfileStore.Switch.MISSING) {
            this.say("This setup could not be read.", -1019528);
         } else {
            this.say("The setup of " + date(e.when) + " is back." + before(change), -8285953);
         }
      } catch (Exception var3) {
         AetherisClient.LOGGER.warn("Could not bring back an earlier setup", var3);
         this.say("This setup could not be read.", -1019528);
      }

      this.rebuild.run();
   }

   private void load(String name) {
      this.load(name, null);
   }

   private void load(String name, Boolean withSent) {
      try {
         ProfileStore.Change change = withSent == null ? this.core.profiles.choose(name) : this.core.profiles.choose(name, withSent);
         if (change.what() == ProfileStore.Switch.ASKS) {
            this.say("“" + name + "” is not loaded yet, see below it.", -6511694);
            this.asking = name;
            this.askingSent = change.sent();
         } else if (change.what() == ProfileStore.Switch.MISSING) {
            this.say("“" + name + (this.core.profiles.exists(name) ? "” is not a readable profile." : "” is not there any more."), -1019528);
         } else {
            this.say("Loaded “" + name + (change.sent().isEmpty() ? "”." : "” without its messages.") + before(change), -8285953);
         }
      } catch (Exception var4) {
         AetherisClient.LOGGER.warn("Could not load profile {}", name, var4);
         this.say("Could not load “" + name + "”.", -1019528);
      }

      this.rebuild.run();
   }

   private void overwrite(String name) {
      try {
         this.core.profiles.save(name);
         this.saySaved("Saved the current setup to “" + name + "”.", name);
      } catch (Exception var3) {
         AetherisClient.LOGGER.warn("Could not save profile {}", name, var3);
         this.say("Could not save “" + name + "”.", -1019528);
      }

      this.rebuild.run();
   }

   private void delete(String name) {
      try {
         boolean deleted = this.core.profiles.delete(name);
         this.core.modules.serverProfiles.profileDeleted(name);
         this.core.modules.profileKeys.profileDeleted(name);
         this.say(deleted ? "Deleted “" + name + "”." : "“" + name + "” is not there any more.", -6511694);
      } catch (Exception var3) {
         AetherisClient.LOGGER.warn("Could not delete profile {}", name, var3);
         this.say("Could not delete “" + name + "”.", -1019528);
      }

      this.rebuild.run();
   }

   private void openFolder() {
      MenuKit.openFolder(this.core.profiles.getDirectory().toFile(), () -> {
         this.say("Could not open the profiles folder.", -1019528);
         this.rebuild.run();
      });
   }

   final class AnswerRow extends Widgets.Widget {
      private static final int USE = 96;
      private static final int LEAVE = 116;
      private final String name;
      private float useHover;
      private float leaveHover;

      AnswerRow(String name) {
         this.name = name;
      }

      @Override
      public int height() {
         return 50;
      }

      int[] point(boolean use) {
         return new int[]{use ? this.x + 16 + 48 : this.x + 24 + 96 + 58, this.y + 24};
      }

      private boolean onUse(int mx) {
         return mx >= this.x + 16 && mx < this.x + 16 + 96;
      }

      private boolean onLeave(int mx) {
         return mx >= this.x + 24 + 96 && mx < this.x + 24 + 96 + 116;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         float cy = this.y + 24;
         this.useHover = Widgets.approach(this.useHover, hovered && this.onUse(c.mouseX) ? 1.0F : 0.0F, c.dt, 18.0F);
         this.leaveHover = Widgets.approach(this.leaveHover, hovered && this.onLeave(c.mouseX) ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(this.x + 16, cy - 15.0F, 96.0F, 30.0F, 9.0F, Colors.mix(-14670803, -14209994, this.useHover));
         p.stroke(this.x + 16, cy - 15.0F, 96.0F, 30.0F, 9.0F, 1.0F, 620756991);
         p.textCentre("Use them", this.x + 16 + 48.0F, cy, 12.5F, 1, -1512463);
         p.round(this.x + 24 + 96, cy - 15.0F, 116.0F, 30.0F, 9.0F, Colors.mix(-9667073, -8285953, this.leaveHover));
         p.textCentre("Leave them off", this.x + 24 + 96 + 58.0F, cy, 12.5F, 1, -1);
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0 && (this.onUse(mx) || this.onLeave(mx))) {
            ProfilesPage.this.load(this.name, this.onUse(mx));
            return true;
         } else {
            return false;
         }
      }

      @Override
      void activate() {
         ProfilesPage.this.load(this.name, false);
      }
   }

   final class ProfileRow extends Widgets.Widget {
      private final ProfileStore.Entry entry;
      private final boolean keyBinds;
      private long confirmUntil;
      private long replaceUntil;
      private float loadHover;
      private float saveHover;
      private float moreHover;
      private float binHover;

      ProfileRow(ProfileStore.Entry entry) {
         this.entry = entry;
         this.keyBinds = ProfilesPage.this.core.profiles.hasKeyBinds(entry.name);
      }

      @Override
      public String label() {
         return this.entry.name;
      }

      @Override
      public int height() {
         return 60;
      }

      private float binX() {
         return this.x + this.w - 16 - 30;
      }

      private float moreX() {
         return this.binX() - 4.0F - 30.0F;
      }

      private float saveX() {
         return this.moreX() - 8.0F - 60.0F;
      }

      private float loadX() {
         return this.saveX() - 8.0F - 60.0F;
      }

      int[] savePoint() {
         return new int[]{Math.round(this.saveX() + 30.0F), this.y + this.height() / 2};
      }

      int[] loadPoint() {
         return new int[]{Math.round(this.loadX() + 30.0F), this.y + this.height() / 2};
      }

      int[] morePoint() {
         return new int[]{Math.round(this.moreX() + 15.0F), this.y + this.height() / 2};
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered);
         float cy = this.y + this.height() / 2.0F;
         p.round(this.x + 14, cy - 18.0F, 36.0F, 36.0F, 9.0F, -14670803);
         p.icon("folder", this.x + 32, cy, 16.0F, -6511694);
         float room = this.loadX() - (this.x + 62) - 12.0F;
         p.text(p.fit(this.entry.name, room, 13.5F, 1), this.x + 62, cy - 8.0F, 13.5F, 1, -1512463);
         int key = ProfilesPage.this.core.modules.profileKeys.get(this.entry.name);
         String when = ProfileTexts.about(key == 0 ? null : Widgets.Key.keyName(key), ProfilesPage.date(this.entry.modifiedMillis), this.keyBinds);
         p.text(p.fit(when, room, 11.5F, 0), this.x + 62, cy + 10.0F, 11.5F, 0, -9209206);
         boolean overLoad = hovered && c.mouseX >= this.loadX() && c.mouseX < this.loadX() + 60.0F;
         this.loadHover = Widgets.approach(this.loadHover, overLoad ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(this.loadX(), cy - 15.0F, 60.0F, 30.0F, 9.0F, Colors.mix(-9667073, -8285953, this.loadHover));
         p.textCentre("Load", this.loadX() + 30.0F, cy, 12.5F, 1, -1);
         boolean overSave = hovered && c.mouseX >= this.saveX() && c.mouseX < this.saveX() + 60.0F;
         this.saveHover = Widgets.approach(this.saveHover, overSave ? 1.0F : 0.0F, c.dt, 18.0F);
         boolean replacing = c.now < this.replaceUntil;
         p.round(this.saveX(), cy - 15.0F, 60.0F, 30.0F, 9.0F, replacing ? Colors.alpha(-1019528, 0.2F) : Colors.mix(-14670803, -14209994, this.saveHover));
         p.stroke(this.saveX(), cy - 15.0F, 60.0F, 30.0F, 9.0F, 1.0F, 620756991);
         p.textCentre("Save", this.saveX() + 30.0F, cy, 12.5F, 1, replacing ? -1019528 : -1512463);
         boolean overMore = hovered && c.mouseX >= this.moreX() && c.mouseX < this.moreX() + 30.0F;
         this.moreHover = Widgets.approach(this.moreHover, !overMore && !this.entry.name.equals(ProfilesPage.this.editing) ? 0.0F : 1.0F, c.dt, 18.0F);
         p.round(this.moreX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, Colors.alpha(-1, 0.06F * this.moreHover));
         p.icon("pencil", this.moreX() + 15.0F, cy, 14.0F, Colors.mix(-9209206, -1512463, this.moreHover));
         boolean confirming = c.now < this.confirmUntil;
         boolean overBin = hovered && c.mouseX >= this.binX();
         this.binHover = Widgets.approach(this.binHover, overBin ? 1.0F : 0.0F, c.dt, 18.0F);
         int bg = confirming ? Colors.alpha(-1019528, 0.2F) : Colors.alpha(-1, 0.06F * this.binHover);
         p.round(this.binX(), cy - 15.0F, 30.0F, 30.0F, 9.0F, bg);
         p.icon("trash", this.binX() + 15.0F, cy, 14.0F, confirming ? -1019528 : Colors.mix(-9209206, -1512463, this.binHover));
         if (confirming) {
            p.textRight("Click again to delete", this.binX() + 30.0F, cy + 22.0F, 10.5F, 0, -1019528);
         } else if (replacing) {
            p.textRight("Click again to replace", this.saveX() + 60.0F, cy + 22.0F, 10.5F, 0, -1019528);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button != 0) {
            return false;
         } else if (mx >= this.binX()) {
            long now = System.nanoTime();
            this.replaceUntil = 0L;
            if (now < this.confirmUntil) {
               this.confirmUntil = 0L;
               ProfilesPage.this.delete(this.entry.name);
            } else {
               this.confirmUntil = now + 3000000000L;
            }

            return true;
         } else if (mx >= this.moreX()) {
            ProfilesPage.this.edit(this.entry.name);
            return true;
         } else if (mx >= this.saveX() && mx < this.saveX() + 60.0F) {
            long now = System.nanoTime();
            this.confirmUntil = 0L;
            if (now < this.replaceUntil) {
               this.replaceUntil = 0L;
               ProfilesPage.this.overwrite(this.entry.name);
            } else {
               this.replaceUntil = now + 3000000000L;
            }

            return true;
         } else if (mx >= this.loadX() && mx < this.loadX() + 60.0F) {
            ProfilesPage.this.load(this.entry.name);
            return true;
         } else {
            return false;
         }
      }

      @Override
      void activate() {
         ProfilesPage.this.load(this.entry.name);
      }
   }

   private static final class SentRow extends Widgets.Widget {
      private final String text;

      SentRow(String text) {
         this.text = text;
      }

      @Override
      public int height() {
         return this.wrapped + 24;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         String text = Features.NICK_HIDER.apply(this.text);
         int line = 0;

         for (int from = 0; from < text.length(); line++) {
            int to = from + 1;

            while (to < text.length() && c.p.width(text.substring(from, to + 1), 12.5F, 0) <= this.w - 48) {
               to++;
            }

            c.p.text(text.substring(from, to), this.x + 32, this.y + 12 + line * 15, 12.5F, 0, -1512463);
            from = to;
         }

         this.wrapped = (line - 1) * 15;
      }
   }

   private final class StatusNote extends Widgets.Widget {
      private final String text;
      private final int colour;
      private final String saved;

      StatusNote(String text, int colour, String saved) {
         this.text = text;
         this.colour = colour;
         this.saved = saved;
      }

      @Override
      public int height() {
         return this.wrapped + 40;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         boolean failing = this.saved != null && StoredFile.problem() != null && ProfilesPage.this.core.profiles.failing(this.saved);
         String[] lines = Widgets.wrap(p, failing ? "“" + this.saved + "” is not saved yet." : this.text, this.w - 32, 12.5F);

         for (int i = 0; i < lines.length; i++) {
            p.text(p.fit(lines[i], this.w - 32, 12.5F, 0), this.x + 16, this.y + 20 + i * 15, 12.5F, 0, failing ? -1019528 : this.colour);
         }

         this.wrapped = (lines.length - 1) * 15;
      }
   }
}
