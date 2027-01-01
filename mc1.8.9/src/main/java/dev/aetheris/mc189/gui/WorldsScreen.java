package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.unmapped.C_08489468;
import net.minecraft.unmapped.C_64676926;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87007645;
import net.minecraft.unmapped.C_90716798;
import net.minecraft.unmapped.C_98861173;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class WorldsScreen extends MenuScreen {
   private static final Logger LOGGER = LogManager.getLogger("Aetheris");
   private static final int CARD_H = 64;
   private static final int GAP = 8;
   private static final int WARN = -867219;
   private static final SimpleDateFormat DATE = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT);
   private static volatile Thread deleting;
   private final MenuKit.Scroll scroll = new MenuKit.Scroll();
   private List<C_87007645> worlds = new ArrayList<>();
   private final List<WorldsScreen.Row> rows = new ArrayList<>();
   private WorldsScreen.Row selected;
   private WorldsScreen.Row lastClicked;
   private long lastClick;
   private boolean launching;
   private String loadError;
   private final Map<String, String> newer = new HashMap<>();
   private int hidden;
   private MenuKit.Btn versions;
   private MenuKit.Btn play;
   private MenuKit.Btn rename;
   private MenuKit.Btn recreate;
   private MenuKit.Btn delete;

   public WorldsScreen(C_85740840 parent) {
      super(parent);
   }

   @Override
   protected String title() {
      return "Singleplayer";
   }

   @Override
   protected void build() {
      this.headerButtons.clear();
      this.footerLeft.clear();
      this.footerRight.clear();
      MenuKit.Btn folder = new MenuKit.Btn("", "folder-open", 2, () -> MenuKit.openFolder(new File(this.f_78495264.f_25803373, "saves")));
      folder.tip = "Open saves folder";
      this.headerButtons.add(folder);
      this.versions = new MenuKit.Btn("", "eye", 2, () -> {
         hideNewer().toggle();
         this.rebuildRows();
      });
      this.headerButtons.add(this.versions);
      String query = this.headerField == null ? "" : this.headerField.text;
      this.headerField = new MenuKit.Field("Search worlds", "search");
      this.headerField.set(query);
      this.headerField.onChange = s -> this.rebuildRows();
      this.footerLeft.add(new MenuKit.Btn("Create world", "plus", 0, () -> this.f_78495264.m_52715402(new C_90716798(this))));
      this.delete = new MenuKit.Btn("Delete", "trash", 1, this::confirmDelete);
      this.rename = new MenuKit.Btn("Rename", "pencil", 1, this::openRename);
      this.recreate = new MenuKit.Btn("Re-create", "rotate-ccw", 1, this::recreate);
      this.recreate.tip = "A new world with this world's settings and seed";
      this.play = new MenuKit.Btn("Play world", "play", 0, this::playSelected);
      this.footerRight.add(this.delete);
      this.footerRight.add(this.rename);
      this.footerRight.add(this.recreate);
      this.footerRight.add(this.play);
      this.load();
   }

   @Override
   protected void layout() {
      this.scroll.bounds(this.cx, this.cy, this.cw, this.ch);
   }

   private void load() {
      try {
         C_98861173 saves = this.f_78495264.m_98129977();
         this.worlds = new ArrayList<>(saves.m_45201496());
         Collections.sort(this.worlds);
         this.loadError = null;
         this.newer.clear();

         for (C_87007645 s : this.worlds) {
            String version = WorldVersion.newer(new File(this.f_78495264.f_25803373, "saves/" + s.m_07607595()));
            if (version != null) {
               this.newer.put(s.m_07607595(), version);
            }
         }
      } catch (Exception var5) {
         LOGGER.error("Could not read the world list", var5);
         this.worlds = new ArrayList<>();
         this.loadError = "Could not read the saves folder: " + var5.getMessage();
      }

      this.rebuildRows();
   }

   private void rebuildRows() {
      String keep = this.selected == null ? null : this.selected.save.m_07607595();
      String q = this.headerField == null ? "" : this.headerField.text.trim().toLowerCase(Locale.ROOT);
      this.rows.clear();
      this.selected = null;
      this.hidden = 0;
      float y = 0.0F;

      for (C_87007645 s : this.worlds) {
         if (this.newer.containsKey(s.m_07607595()) && hideNewer().get()) {
            this.hidden++;
         } else if (q.isEmpty() || name(s).toLowerCase(Locale.ROOT).contains(q) || s.m_07607595().toLowerCase(Locale.ROOT).contains(q)) {
            WorldsScreen.Row r = new WorldsScreen.Row(s);
            r.y = y;
            y += 72.0F;
            this.rows.add(r);
            if (s.m_07607595().equals(keep)) {
               this.selected = r;
            }
         }
      }

      if (this.selected == null && !this.rows.isEmpty() && q.isEmpty()) {
         this.selected = this.rows.get(0);
      }

      this.scroll.content = Math.max(0.0F, y - 8.0F);
      this.updateButtons();
      if (this.versions != null) {
         this.versions.visible = !this.newer.isEmpty();
         this.versions.icon = this.hidden > 0 ? "eye-off" : "eye";
         this.versions.tip = this.hidden > 0 ? "Show worlds of newer versions (" + this.hidden + ")" : "Hide worlds of newer versions";
      }
   }

   private static BooleanSetting hideNewer() {
      return AetherisCore.get().modules.client.hideNewerWorlds;
   }

   private void updateButtons() {
      if (this.play != null) {
         boolean on = this.selected != null;
         this.play.enabled = on && !this.launching;
         this.rename.enabled = on;
         this.recreate.enabled = on;
         this.delete.enabled = on;
      }
   }

   private static String name(C_87007645 s) {
      String n = s.m_59791697();
      return n != null && !n.isEmpty() ? n : s.m_07607595();
   }

   private static String shortName(C_87007645 s) {
      String n = name(s);
      return n.length() > 128 ? n.substring(0, 128) + "…" : n;
   }

   private void playSelected() {
      if (this.selected != null && !this.launching) {
         String file = this.selected.save.m_07607595();
         if (!canOpen(this.f_78495264.m_98129977(), file)) {
            this.showUnreadable();
         } else {
            String version = this.newer.get(file);
            if (version != null) {
               this.askForNewer(file, version);
            } else {
               this.open(file);
            }
         }
      }
   }

   private void open(String file) {
      this.launching = true;
      this.updateButtons();
      this.f_78495264.m_16362034(file, name(this.selected.save), null);
   }

   private void askForNewer(String file, String version) {
      MenuKit.Modal m = new MenuKit.Modal("World from a newer version");
      m.message = "\""
         + shortName(this.selected.save)
         + "\" was last saved in "
         + (version.startsWith("a ") ? version : "Minecraft " + version)
         + ". Minecraft 1.8.9 removes every block and item it doesn't know, for good. Copy the world's folder first to keep it.";
      m.onCancel = this::closeModal;
      m.button("Cancel", 2, this::closeModal);
      m.button("Open anyway", 3, () -> {
         this.closeModal();
         this.open(file);
      });
      this.showModal(m);
   }

   static boolean canOpen(C_98861173 saves, String file) {
      if (!saves.m_02071135(file)) {
         return false;
      } else {
         try {
            return saves.m_46878601(file, false).m_16306786() != null;
         } catch (RuntimeException var3) {
            LOGGER.warn("World {} can't be opened: {}", file, var3.toString());
            return false;
         }
      }
   }

   private void showUnreadable() {
      MenuKit.Modal m = new MenuKit.Modal("Can't open world");
      m.message = "\""
         + shortName(this.selected.save)
         + "\" could not be opened. Another program or another version of the game may be using it, or its files may be damaged.";
      m.onCancel = this::closeModal;
      m.button("OK", 0, this::closeModal);
      this.showModal(m);
   }

   private void openRename() {
      if (this.selected != null) {
         WorldsScreen.Row row = this.selected;
         MenuKit.Modal m = new MenuKit.Modal("Rename world");
         MenuKit.Field field = m.field("World name", "New World", shortName(row.save));
         field.max = 64;
         Runnable save = () -> {
            String n = field.text.trim();
            if (n.isEmpty()) {
               m.error = "Enter a name.";
            } else {
               C_98861173 saves = this.f_78495264.m_98129977();
               saves.m_84108631(row.save.m_07607595(), n);
               this.closeModal();
               this.load();
            }
         };
         m.onSubmit = save;
         m.onCancel = this::closeModal;
         m.button("Cancel", 2, this::closeModal);
         m.button("Rename", 0, save);
         this.showModal(m);
      }
   }

   private void recreate() {
      if (this.selected != null) {
         if (!canOpen(this.f_78495264.m_98129977(), this.selected.save.m_07607595())) {
            this.showUnreadable();
         } else {
            C_90716798 create = new C_90716798(this);
            C_08489468 handler = this.f_78495264.m_98129977().m_46878601(this.selected.save.m_07607595(), false);
            C_64676926 info = handler.m_16306786();
            handler.m_69780808();
            if (info != null) {
               create.m_72829637(info);
               this.f_78495264.m_52715402(create);
            }
         }
      }
   }

   private void confirmDelete() {
      if (this.selected != null) {
         WorldsScreen.Row row = this.selected;
         MenuKit.Modal m = new MenuKit.Modal("Delete world");
         m.message = "\"" + shortName(row.save) + "\" and everything in it will be deleted for good. This can't be undone.";
         m.onCancel = this::closeModal;
         m.button("Cancel", 2, this::closeModal);
         m.button("Delete world", 3, () -> {
            m.onCancel = null;

            for (MenuKit.Btn b : m.buttons) {
               b.enabled = false;
            }

            this.f_78495264.m_98129977().m_05162239();
            this.delete(row.save.m_07607595(), () -> {
               this.selected = null;
               this.closeModal();
               this.load();
            });
         });
         this.showModal(m);
      }
   }

   private void delete(String file, Runnable then) {
      C_98861173 saves = this.f_78495264.m_98129977();
      deleting = new Thread(() -> {
         boolean gone = false;

         try {
            gone = saves.m_45678673(file);
         } catch (RuntimeException var6) {
            LOGGER.warn("Deleting world {} ended early", file, var6);
         }

         if (!gone) {
            LOGGER.warn("Could not delete every file of world {}", file);
         }

         this.f_78495264.m_78135006(then);
      }, "Aetheris delete world");
      deleting.setDaemon(true);
      deleting.start();
   }

   public static void finishDeleting() {
      Thread t = deleting;
      if (t != null) {
         try {
            t.join(30000L);
         } catch (InterruptedException var2) {
            Thread.currentThread().interrupt();
         }
      }
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      Paint p = c.p;
      this.scroll.update(c.dt);
      p.pushClip(this.cx - 4, this.cy, this.cw + 8, this.ch);

      for (WorldsScreen.Row r : this.rows) {
         float y = this.cy + r.y - this.scroll.offset;
         if (!(y > this.cy + this.ch) && !(y + 64.0F < this.cy)) {
            this.drawRow(c, r, y);
         }
      }

      if (this.rows.isEmpty()) {
         float ey = this.cy + 40;
         boolean searched = this.headerField != null && !this.headerField.text.trim().isEmpty();
         p.icon(this.loadError != null ? "triangle-alert" : "map", this.cx + this.cw / 2.0F, ey, 28.0F, -9209206);
         p.textCentre(
            this.loadError != null ? "Saves unavailable" : (searched ? "No matching worlds" : (this.hidden > 0 ? "Newer worlds are hidden" : "No worlds yet")),
            this.cx + this.cw / 2.0F,
            ey + 34.0F,
            15.0F,
            1,
            -1512463
         );
         String sub = this.loadError != null
            ? this.loadError
            : (searched ? "Try another name." : (this.hidden > 0 ? "The eye above shows them." : "Create a world with the button below."));
         p.textCentre(p.fit(sub, this.cw - 40, 12.5F, 0), this.cx + this.cw / 2.0F, ey + 56.0F, 12.5F, 0, -9209206);
      }

      p.popClip();
      this.scroll.drawBar(c);
   }

   private void drawRow(Widgets.Ctx c, WorldsScreen.Row r, float y) {
      Paint p = c.p;
      C_87007645 s = r.save;
      boolean over = this.scroll.contains(c.mouseX, c.mouseY) && c.mouseX >= this.cx && c.mouseX < this.cx + this.cw && c.mouseY >= y && c.mouseY < y + 64.0F;
      r.hover = Anim.approach(r.hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
      card(c, this.cx, y, this.cw, 64.0F, r.hover, r == this.selected);
      float ix = this.cx + 10;
      float iy = y + 10.0F;
      boolean hardcore = s.m_72439530();
      C_36868821 mode = s.m_12400919();
      String icon = hardcore
         ? "skull"
         : (mode == C_36868821.f_11202516 ? "box" : (mode == C_36868821.f_11460060 ? "compass" : ("SPECTATOR".equals(mode.name()) ? "eye" : "pickaxe")));
      p.round(ix, iy, 44.0F, 44.0F, 10.0F, -14670803);
      boolean overIcon = over && c.mouseX < ix + 44.0F && c.mouseY >= iy && c.mouseY < iy + 44.0F;
      if (overIcon) {
         p.round(ix, iy, 44.0F, 44.0F, 10.0F, -9667073);
         p.icon("play", ix + 22.0F, iy + 22.0F, 20.0F, -1);
      } else {
         p.icon(icon, ix + 22.0F, iy + 22.0F, 20.0F, hardcore ? -1019528 : -6511694);
      }

      float tx = this.cx + 68;
      String modeText = hardcore ? "Hardcore" : (mode == null ? "" : capital(mode.m_51006294()));
      StringBuilder tags = new StringBuilder(modeText);
      if (s.m_70348337()) {
         tags.append(tags.length() > 0 ? "  ·  " : "").append("Cheats");
      }

      float right = this.cx + this.cw - 16;
      String version = this.newer.get(s.m_07607595());
      if (version != null) {
         p.textRight(version.startsWith("a ") ? "Newer version" : "Saved in " + version, right, y + 22.0F, 11.5F, 1, -867219);
      } else if (s.m_88572589()) {
         p.textRight("Will be updated", right, y + 22.0F, 11.5F, 1, -867219);
      } else if (tags.length() > 0) {
         p.textRight(tags.toString(), right, y + 22.0F, 11.5F, 1, hardcore ? -1019528 : -6511694);
      }

      float room = right - tx - 120.0F;
      p.text(p.fit(name(s), room, 14.0F, 1), tx, y + 22.0F, 14.0F, 1, -1512463);
      String played = s.m_72519233() > 0L ? DATE.format(new Date(s.m_72519233())) : "Never played";
      String sub = s.m_07607595().equals(name(s)) ? played : s.m_07607595() + "  ·  " + played;
      p.text(p.fit(sub, this.cw - 90, 12.5F, 0), tx, y + 44.0F, 12.5F, 0, -9209206);
   }

   private static String capital(String s) {
      return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      if (this.scroll.mouseDown(mx, my)) {
         return true;
      } else if (this.scroll.contains(mx, my) && button == 0) {
         float y = my - this.cy + this.scroll.offset;

         for (WorldsScreen.Row r : this.rows) {
            if (y >= r.y && y < r.y + 64.0F) {
               this.selected = r;
               this.updateButtons();
               float ry = this.cy + r.y - this.scroll.offset;
               boolean onIcon = mx >= this.cx + 10 && mx < this.cx + 54 && my >= ry + 10.0F && my < ry + 54.0F;
               long now = System.currentTimeMillis();
               if (!onIcon && (r != this.lastClicked || now - this.lastClick >= 300L)) {
                  this.lastClicked = r;
                  this.lastClick = now;
               } else {
                  this.lastClicked = null;
                  this.playSelected();
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   protected void contentDrag(int mx, int my, int button) {
      this.scroll.mouseDrag(my);
   }

   @Override
   protected void contentRelease(int mx, int my, int button) {
      this.scroll.mouseUp();
   }

   @Override
   protected void contentWheel(int mx, int my, int delta) {
      this.scroll.wheel(delta);
   }

   @Override
   protected boolean contentKey(char ch, int key) {
      if (key == 28 || key == 156) {
         this.playSelected();
         return true;
      } else if (key == 211 && this.selected != null) {
         this.confirmDelete();
         return true;
      } else if (key == 60 && this.selected != null) {
         this.openRename();
         return true;
      } else if ((key == 200 || key == 208) && !this.rows.isEmpty()) {
         int i = this.rows.indexOf(this.selected);
         i = i < 0 ? 0 : Math.max(0, Math.min(this.rows.size() - 1, i + (key == 200 ? -1 : 1)));
         this.selected = this.rows.get(i);
         this.scroll.reveal(this.selected.y, 64.0F);
         this.updateButtons();
         return true;
      } else {
         return false;
      }
   }

   public int worldCount() {
      return this.rows.size();
   }

   public String testPlay(String file) {
      WorldsScreen.Row asked = null;

      for (WorldsScreen.Row r : this.rows) {
         if (r.save.m_07607595().equals(file)) {
            asked = r;
         }
      }

      if (asked == null) {
         return null;
      } else {
         this.selected = asked;
         this.playSelected();
         return this.modal == null ? null : this.modal.title;
      }
   }

   public int[] testWorld(String file) {
      for (WorldsScreen.Row r : this.rows) {
         if (r.save.m_07607595().equals(file)) {
            this.scroll.reveal(r.y, 64.0F);
            return new int[]{this.cx + this.cw / 2, (int)(this.cy + r.y - this.scroll.offset + 32.0F)};
         }
      }

      return null;
   }

   @Override
   public String testDialog() {
      return this.modal == null ? null : this.modal.title + ": " + this.modal.message;
   }

   public void testClose() {
      this.closeModal();
   }

   public boolean testHideNewer(boolean press) {
      if (press && this.versions.visible) {
         this.versions.action.run();
      }

      return this.versions.visible;
   }

   public String selectedWorld() {
      return this.selected == null ? null : this.selected.save.m_07607595();
   }

   private static final class Row {
      final C_87007645 save;
      float y;
      float hover;

      Row(C_87007645 save) {
         this.save = save;
      }
   }
}
