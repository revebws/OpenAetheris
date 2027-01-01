package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.account.AccountManager;
import dev.aetheris.mc189.account.LauncherLink;
import dev.aetheris.mc189.account.SkinService;
import dev.aetheris.mc189.account.SkinState;
import dev.aetheris.mc189.account.SkinTextures;
import dev.aetheris.mc189.fixes.Outside;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import org.lwjgl.Sys;

final class AccountPages {
   private final Minecraft mc = Minecraft.m_20213497();
   private final AccountManager am = AccountManager.get();
   private final Map<String, AccountPages.AccountRow> accountRows = new HashMap<>();
   private final AccountPages.SignInRow signInRow = new AccountPages.SignInRow();
   private final AccountPages.OfflineRow offlineRow = new AccountPages.OfflineRow();
   private final SkinState<SkinService.Profile> skin = new SkinState<>();
   private String skinMessage = "";
   private boolean skinError;
   private boolean skinBusy;
   private List<File> library = new ArrayList<>();
   private File chosen;
   private boolean slim;
   private int skinVersion;

   int version() {
      return this.am.version() * 31 + this.skinVersion;
   }

   void buildAccounts(List<Widgets.Widget> rows) {
      rows.add(new Widgets.Header("Accounts"));
      if (!this.am.available()) {
         rows.add(new Widgets.Note(() -> "Switching accounts needs the Aetheris launcher."));
      } else {
         if (!this.am.isLoaded() && !this.am.isLoading()) {
            this.am.refresh();
         }

         for (AccountManager.Entry e : this.am.accounts()) {
            AccountPages.AccountRow row = this.accountRows.computeIfAbsent(e.id, k -> new AccountPages.AccountRow());
            row.entry = e;
            rows.add(row);
         }

         if (this.am.accounts().isEmpty()) {
            rows.add(new Widgets.Note(() -> this.am.isLoading() ? "Loading accounts." : "No accounts yet."));
         }

         AccountPages.Message msg = new AccountPages.Message(this.am::message, this.am::messageIsError);
         msg.visible = () -> !this.am.message().isEmpty();
         rows.add(msg);
         rows.add(new Widgets.Header("Add account"));
         rows.add(this.signInRow);
         rows.add(this.offlineRow);
      }
   }

   static void head(Paint p, SkinTextures.Skin s, float x, float y, float size, int argb) {
      int tex = s.texture();
      if (tex != 0) {
         p.image(tex, x, y, size, size, 0.125F, 0.125F, 0.25F, 0.25F, argb);
         p.image(tex, x - size / 16.0F, y - size / 16.0F, size * 1.125F, size * 1.125F, 0.625F, 0.125F, 0.75F, 0.25F, argb);
      }
   }

   static void figure(Paint p, SkinTextures.Skin s, boolean slim, float x, float y, float unit, int argb) {
      int tex = s.texture();
      if (tex != 0) {
         int aw = slim ? 3 : 4;
         part(p, tex, x, y, unit, 8, 8, 8, 8, 4, 0, argb);
         part(p, tex, x, y, unit, 20, 20, 8, 12, 4, 8, argb);
         part(p, tex, x, y, unit, 44, 20, aw, 12, 4 - aw, 8, argb);
         part(p, tex, x, y, unit, 36, 52, aw, 12, 12, 8, argb);
         part(p, tex, x, y, unit, 4, 20, 4, 12, 4, 20, argb);
         part(p, tex, x, y, unit, 20, 52, 4, 12, 8, 20, argb);
         part(p, tex, x, y, unit, 40, 8, 8, 8, 4, 0, argb);
         part(p, tex, x, y, unit, 20, 36, 8, 12, 4, 8, argb);
         part(p, tex, x, y, unit, 44, 36, aw, 12, 4 - aw, 8, argb);
         part(p, tex, x, y, unit, 52, 52, aw, 12, 12, 8, argb);
         part(p, tex, x, y, unit, 4, 36, 4, 12, 4, 20, argb);
         part(p, tex, x, y, unit, 4, 52, 4, 12, 8, 20, argb);
      }
   }

   private static void part(Paint p, int tex, float x, float y, float unit, int u, int v, int w, int h, int dx, int dy, int argb) {
      p.image(tex, x + dx * unit, y + dy * unit, w * unit, h * unit, u / 64.0F, v / 64.0F, (u + w) / 64.0F, (v + h) / 64.0F, argb);
   }

   File skinFolder() {
      return new File(this.mc.f_25803373, "aetheris/skins");
   }

   void buildSkin(List<Widgets.Widget> rows) {
      boolean signedIn = SkinService.signedIn();
      rows.add(new Widgets.Header("Current skin"));
      if (!signedIn) {
         rows.add(new Widgets.Note(() -> "Sign in with a Microsoft account to change your skin."));
      } else {
         if (this.skin.account(SkinService.account())) {
            this.skinMessage = "";
         }

         if (this.skin.ask()) {
            this.loadProfile();
         }

         rows.add(new AccountPages.CurrentSkin());
      }

      AccountPages.Message msg = new AccountPages.Message(() -> this.skinMessage, () -> this.skinError);
      msg.visible = () -> !this.skinMessage.isEmpty();
      rows.add(msg);
      rows.add(new Widgets.Header("Skin folder"));
      if (this.library.isEmpty()) {
         this.scanLibrary();
      }

      rows.add(new AccountPages.Library());
      if (signedIn) {
         rows.add(new AccountPages.ModelRow());
         rows.add(new AccountPages.UploadRow());
      }

      SkinService.Profile profile = this.skin.profile();
      if (signedIn && profile != null && !profile.capes.isEmpty()) {
         rows.add(new Widgets.Header("Cape"));
         rows.add(new AccountPages.CapeRow(null, "No cape"));

         for (SkinService.Cape cape : profile.capes) {
            rows.add(new AccountPages.CapeRow(cape, cape.alias));
         }
      }
   }

   void openSkin() {
      this.skin.opened(System.nanoTime());
   }

   void closeSkin() {
      SkinTextures.releaseFiles();
   }

   private void skinChanged() {
      this.skinVersion++;
   }

   private void sayAboutSkin(String text, boolean error) {
      this.skinMessage = text;
      this.skinError = error;
      this.skinChanged();
   }

   private void loadProfile() {
      String who = SkinService.account();
      SkinService.profile().whenComplete((p, t) -> this.mc.m_78135006(() -> {
         if (this.skin.answer(who, t == null ? p : null, System.nanoTime())) {
            if (t != null) {
               this.sayAboutSkin(reason(t), true);
            } else {
               this.slim = p.slim;
               SkinTextures.now(p.skinUrl, p.slim);
            }

            this.skinChanged();
         }
      }));
   }

   private void scanLibrary() {
      File dir = this.skinFolder();
      File[] files = dir.listFiles((d, n) -> n.toLowerCase(Locale.ROOT).endsWith(".png"));
      List<File> list = new ArrayList<>(files == null ? List.of() : Arrays.asList(files));
      list.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
      this.library = (List<File>)(list.size() > 60 ? new ArrayList<>(list.subList(0, 60)) : list);
      if (this.chosen != null && !this.library.contains(this.chosen)) {
         this.chosen = null;
      }
   }

   private static String reason(Throwable t) {
      Throwable c = t instanceof CompletionException && t.getCause() != null ? t.getCause() : t;
      return c instanceof SkinService.SkinException ? c.getMessage() : "Minecraft services could not be reached.";
   }

   private void choose(File f) {
      this.chosen = f;
      this.slim = SkinTextures.looksSlim(f);
      this.skinChanged();
   }

   private void upload() {
      if (this.chosen != null && !this.skinBusy) {
         this.skinBusy = true;
         String name = displayName(this.chosen);
         this.sayAboutSkin("Uploading " + name + ".", false);
         String who = SkinService.account();
         SkinService.upload(this.chosen, this.slim).whenComplete((p, t) -> this.mc.m_78135006(() -> {
            this.skinBusy = false;
            if (this.skin.isAccount(who)) {
               if (t != null) {
                  this.sayAboutSkin(reason(t), true);
               } else {
                  this.skin.changed(who, p);
                  SkinTextures.now(p.skinUrl, p.slim);
                  this.sayAboutSkin("Skin changed. It shows in game after you rejoin a world or server.", false);
               }
            }
         }));
      }
   }

   private void setCape(SkinService.Cape cape) {
      if (!this.skinBusy) {
         this.skinBusy = true;
         String who = SkinService.account();
         SkinService.cape(cape == null ? null : cape.id).whenComplete((p, t) -> this.mc.m_78135006(() -> {
            this.skinBusy = false;
            if (this.skin.isAccount(who)) {
               if (t != null) {
                  this.sayAboutSkin(reason(t), true);
               } else {
                  this.skin.changed(who, p);
                  this.sayAboutSkin(cape == null ? "Cape hidden." : "Showing " + cape.alias + ".", false);
               }
            }
         }));
      }
   }

   private void saveCurrent() {
      SkinService.Profile profile = this.skin.profile();
      if (profile != null && profile.skinUrl != null && !this.skinBusy) {
         File dir = this.skinFolder();
         dir.mkdirs();
         String base = profile.name.isEmpty() ? "skin" : profile.name;
         File f = new File(dir, base + ".png");

         for (int i = 2; f.exists(); i++) {
            f = new File(dir, base + "-" + i + ".png");
         }

         this.skinBusy = true;
         File target = f;
         SkinService.download(profile.skinUrl, target).whenComplete((file, t) -> this.mc.m_78135006(() -> {
            this.skinBusy = false;
            if (t != null) {
               this.sayAboutSkin(reason(t), true);
            } else {
               this.library.clear();
               this.scanLibrary();
               this.sayAboutSkin("Saved as " + target.getName() + ".", false);
            }
         }));
      }
   }

   void openFolder() {
      File dir = this.skinFolder();
      dir.mkdirs();
      Thread t = new Thread(() -> {
         try {
            Desktop.getDesktop().open(dir);
         } catch (Exception var2x) {
            Sys.openURL(dir.toURI().toString());
         }
      }, "Aetheris open folder");
      t.setDaemon(true);
      t.start();
   }

   private static void openUrl(String url) {
      if (url.startsWith("https://")) {
         Outside.run(() -> Sys.openURL(url));
      }
   }

   private static String displayName(File f) {
      String n = f.getName();
      return n.toLowerCase(Locale.ROOT).endsWith(".png") ? n.substring(0, n.length() - 4) : n;
   }

   AccountPages.AccountRow accountRow(String name) {
      for (AccountPages.AccountRow r : this.accountRows.values()) {
         if (r.entry != null && r.entry.name.equals(name)) {
            return r;
         }
      }

      return null;
   }

   AccountPages.OfflineRow offlineRow() {
      return this.offlineRow;
   }

   static boolean launcherAvailable() {
      return LauncherLink.available();
   }

   final class AccountRow extends Widgets.Widget {
      AccountManager.Entry entry;
      private long confirmUntil;
      private float useHover;
      private float binHover;

      @Override
      public String label() {
         return this.entry.name;
      }

      @Override
      public int height() {
         return 60;
      }

      int[] usePoint() {
         return new int[]{(int)(this.useX() + this.useW() / 2.0F), this.y + this.height() / 2};
      }

      int[] removePoint() {
         return new int[]{this.x + this.w - 31, this.y + this.height() / 2};
      }

      private float useW() {
         return AccountPages.this.am.isCurrent(this.entry) ? 76.0F : (AccountPages.this.am.isSwitching(this.entry) ? 96.0F : 56.0F);
      }

      private float useX() {
         return this.x + this.w - 16 - 30 - 8 - this.useW();
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered);
         float cy = this.y + this.height() / 2.0F;
         p.round(this.x + 14, cy - 18.0F, 36.0F, 36.0F, 9.0F, -14670803);
         AccountPages.head(p, SkinTextures.account(this.entry), this.x + 18, cy - 14.0F, 28.0F, -1);
         boolean current = AccountPages.this.am.isCurrent(this.entry);
         float room = this.useX() - (this.x + 62) - 12.0F;
         p.text(p.fit(this.entry.name, room, 13.5F, 1), this.x + 62, cy - 8.0F, 13.5F, 1, -1512463);
         p.text(this.entry.microsoft ? "Microsoft account" : "Offline account", this.x + 62, cy + 10.0F, 11.5F, 0, -9209206);
         float bx = this.useX();
         float bw = this.useW();
         boolean overUse = hovered && c.mouseX >= bx && c.mouseX < bx + bw;
         this.useHover = Widgets.approach(this.useHover, overUse && !current ? 1.0F : 0.0F, c.dt, 18.0F);
         if (current) {
            p.round(bx, cy - 14.0F, bw, 28.0F, 14.0F, 644644351);
            p.icon("check", bx + 16.0F, cy, 13.0F, -8285953);
            p.text("In use", bx + 27.0F, cy, 12.0F, 1, -8285953);
         } else {
            String label = AccountPages.this.am.isSwitching(this.entry) ? "Switching" : "Use";
            p.round(bx, cy - 15.0F, bw, 30.0F, 9.0F, Colors.mix(-14670803, -14209994, this.useHover));
            p.stroke(bx, cy - 15.0F, bw, 30.0F, 9.0F, 1.0F, 620756991);
            p.textCentre(
               label, bx + bw / 2.0F, cy, 12.5F, 1, AccountPages.this.am.isBusy() && !AccountPages.this.am.isSwitching(this.entry) ? -9209206 : -1512463
            );
         }

         float rx = this.x + this.w - 16 - 30;
         boolean confirming = c.now < this.confirmUntil;
         boolean overBin = hovered && c.mouseX >= rx;
         this.binHover = Widgets.approach(this.binHover, overBin ? 1.0F : 0.0F, c.dt, 18.0F);
         int bg = confirming ? Colors.alpha(-1019528, 0.2F) : Colors.alpha(-1, 0.06F * this.binHover);
         p.round(rx, cy - 15.0F, 30.0F, 30.0F, 9.0F, bg);
         p.icon("trash", rx + 15.0F, cy, 14.0F, confirming ? -1019528 : Colors.mix(-9209206, -1512463, this.binHover));
         if (confirming) {
            p.textRight("Click again to remove", rx - 8.0F - (current ? 0 : 0), cy + 22.0F, 10.5F, 0, -1019528);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button != 0) {
            return false;
         } else {
            long now = System.nanoTime();
            if (mx >= this.x + this.w - 16 - 30) {
               if (now < this.confirmUntil) {
                  this.confirmUntil = 0L;
                  AccountPages.this.am.remove(this.entry);
               } else {
                  this.confirmUntil = now + 3000000000L;
               }

               return true;
            } else if (mx >= this.useX() && mx < this.useX() + this.useW() && !AccountPages.this.am.isCurrent(this.entry) && !AccountPages.this.am.isBusy()) {
               AccountPages.this.am.use(this.entry);
               return true;
            } else {
               return false;
            }
         }
      }

      @Override
      void activate() {
         if (!AccountPages.this.am.isCurrent(this.entry) && !AccountPages.this.am.isBusy()) {
            AccountPages.this.am.use(this.entry);
         }
      }
   }

   final class CapeRow extends Widgets.Widget {
      private final SkinService.Cape cape;
      private final String name;

      CapeRow(SkinService.Cape cape, String name) {
         this.cape = cape;
         this.name = name;
      }

      @Override
      public String label() {
         return this.name;
      }

      @Override
      public int height() {
         return 46;
      }

      private boolean active() {
         if (this.cape != null) {
            return this.cape.active;
         } else {
            SkinService.Profile profile = AccountPages.this.skin.profile();

            for (SkinService.Cape c : profile == null ? List.<SkinService.Cape>of() : profile.capes) {
               if (c.active) {
                  return false;
               }
            }

            return true;
         }
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered);
         float cy = this.y + this.height() / 2.0F;
         Widgets.labels(c, this, this.name, null, this.x + this.w - 60);
         if (this.active()) {
            p.icon("check", this.x + this.w - 30, cy, 15.0F, -8285953);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0 && !this.active()) {
            AccountPages.this.setCape(this.cape);
            return true;
         } else {
            return false;
         }
      }
   }

   final class CurrentSkin extends Widgets.Widget {
      private float saveHover;

      @Override
      public int height() {
         return 136;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         p.round(this.x + 14, this.y + 12, 80.0F, 112.0F, 10.0F, -15789802);
         SkinService.Profile profile = AccountPages.this.skin.profile();
         SkinTextures.Skin s = profile != null && profile.skinUrl != null ? SkinTextures.url(profile.skinUrl, profile.slim) : null;
         if (s != null) {
            AccountPages.figure(p, s, profile.slim, this.x + 14 + 40 - 24, this.y + 20, 3.0F, -1);
         }

         float tx = this.x + 112;
         if (profile == null) {
            p.text(AccountPages.this.skin.loading() ? "Loading" : "Not loaded", tx, this.y + 34, 13.5F, 1, -6511694);
            if (AccountPages.this.skin.failed()) {
               this.button(c, hovered, "Try again", "rotate-ccw");
            }
         } else {
            p.text(profile.name, tx, this.y + 34, 13.5F, 1, -1512463);
            p.text(profile.slim ? "Slim arms" : "Classic arms", tx, this.y + 53, 11.5F, 0, -9209206);
            this.button(c, hovered, "Save to folder", "folder");
         }
      }

      private void button(Widgets.Ctx c, boolean hovered, String text, String icon) {
         Paint p = c.p;
         float tx = this.x + 112;
         float bw = p.width(text, 12.5F, 1) + 46.0F;
         boolean over = hovered && c.mouseX >= tx && c.mouseX < tx + bw && c.mouseY >= this.y + 80 && c.mouseY < this.y + 110;
         this.saveHover = Widgets.approach(this.saveHover, over ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(tx, this.y + 80, bw, 30.0F, 9.0F, Colors.mix(-14670803, -14209994, this.saveHover));
         p.stroke(tx, this.y + 80, bw, 30.0F, 9.0F, 1.0F, 620756991);
         p.icon(icon, tx + 21.0F, this.y + 95, 14.0F, -1512463);
         p.text(text, tx + 34.0F, this.y + 95, 12.5F, 1, -1512463);
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0 && mx >= this.x + 112 && my >= this.y + 80 && my < this.y + 110) {
            if (AccountPages.this.skin.failed()) {
               AccountPages.this.skin.retry();
               AccountPages.this.sayAboutSkin("", false);
            } else {
               AccountPages.this.saveCurrent();
            }

            return true;
         } else {
            return false;
         }
      }
   }

   final class Library extends Widgets.Widget {
      private static final int CELL_W = 96;
      private static final int CELL_H = 140;
      private static final int GAP = 10;
      private final float[] hovers = new float[64];

      Library() {
         this.grouped = false;
      }

      private int columns() {
         return Math.max(1, (this.w + 10) / 106);
      }

      private int cells() {
         return AccountPages.this.library.size() + 1;
      }

      @Override
      public int height() {
         int rowsN = (this.cells() + this.columns() - 1) / this.columns();
         return rowsN * 140 + (rowsN - 1) * 10;
      }

      private int cellAt(int mx, int my) {
         int col = (mx - this.x) / 106;
         int row = (my - this.y) / 150;
         if (col < this.columns() && mx - this.x - col * 106 < 96 && my - this.y - row * 150 < 140) {
            int i = row * this.columns() + col;
            return i < this.cells() ? i : -1;
         } else {
            return -1;
         }
      }

      int[] cellPoint(int i) {
         int cols = this.columns();
         return new int[]{this.x + i % cols * 106 + 48, this.y + i / cols * 150 + 70};
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         int under = hovered ? this.cellAt(c.mouseX, c.mouseY) : -1;
         int cols = this.columns();

         for (int i = 0; i < this.cells(); i++) {
            float cx = this.x + i % cols * 106;
            float cy = this.y + i / cols * 150;
            int hi = Math.min(i, this.hovers.length - 1);
            this.hovers[hi] = Widgets.approach(this.hovers[hi], i == under ? 1.0F : 0.0F, c.dt, 18.0F);
            boolean folderCard = i == AccountPages.this.library.size();
            File f = folderCard ? null : AccountPages.this.library.get(i);
            boolean picked = f != null && f.equals(AccountPages.this.chosen);
            p.round(cx, cy, 96.0F, 140.0F, 12.0F, Colors.mix(-15394785, -15065819, this.hovers[hi]));
            p.stroke(cx, cy, 96.0F, 140.0F, 12.0F, picked ? 1.5F : 1.0F, picked ? -9667073 : Colors.mix(352321535, 620756991, this.hovers[hi]));
            if (folderCard) {
               p.icon("folder", cx + 48.0F, cy + 70.0F - 12.0F, 22.0F, -6511694);
               p.textCentre("Open folder", cx + 48.0F, cy + 70.0F + 16.0F, 12.0F, 1, -6511694);
            } else {
               SkinTextures.Skin s = SkinTextures.file(f);
               if (s != null) {
                  AccountPages.figure(p, s, picked ? AccountPages.this.slim : s.slim, cx + 48.0F - 20.0F, cy + 12.0F, 2.5F, -1);
               } else {
                  p.textCentre("Not a skin", cx + 48.0F, cy + 52.0F, 11.5F, 0, -9209206);
               }

               p.textCentre(p.fit(AccountPages.displayName(f), 82.0F, 11.5F, 0), cx + 48.0F, cy + 140.0F - 16.0F, 11.5F, 0, picked ? -1512463 : -6511694);
            }
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         int i = this.cellAt(mx, my);
         if (button == 0 && i >= 0) {
            if (i == AccountPages.this.library.size()) {
               AccountPages.this.openFolder();
               AccountPages.this.library.clear();
               SkinTextures.releaseFiles();
               AccountPages.this.skinChanged();
            } else if (SkinTextures.file(AccountPages.this.library.get(i)) != null) {
               AccountPages.this.choose(AccountPages.this.library.get(i));
            }

            return true;
         } else {
            return false;
         }
      }
   }

   static final class Message extends Widgets.Widget {
      private final Supplier<String> text;
      private final BooleanSupplier error;

      Message(Supplier<String> text, BooleanSupplier error) {
         this.text = text;
         this.error = error;
      }

      @Override
      public int height() {
         return 40;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         boolean bad = this.error.getAsBoolean();
         p.icon(bad ? "x" : "check", this.x + 24, this.y + 20, 13.0F, bad ? -1019528 : -8285953);
         p.text(p.fit(this.text.get(), this.w - 56, 12.0F, 0), this.x + 40, this.y + 20, 12.0F, 0, bad ? -1019528 : -6511694);
      }
   }

   final class ModelRow extends Widgets.Widget {
      @Override
      public String label() {
         return "Arms";
      }

      @Override
      public int height() {
         return 56;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         float sw = 176.0F;
         float sx = this.x + this.w - 16 - sw;
         float cy = this.y + this.height() / 2.0F;
         Widgets.labels(c, this, "Arms", "Slim skins have arms 3 pixels wide.", sx);
         p.round(sx, cy - 15.0F, sw, 30.0F, 9.0F, -15789802);
         float half = sw / 2.0F;
         float kx = sx + 3.0F + (AccountPages.this.slim ? half : 0.0F);
         p.round(kx, cy - 12.0F, half - 6.0F, 24.0F, 7.0F, -14209994);
         p.textCentre("Classic", sx + half / 2.0F, cy, 12.0F, 1, AccountPages.this.slim ? -9209206 : -1512463);
         p.textCentre("Slim", sx + half * 1.5F, cy, 12.0F, 1, AccountPages.this.slim ? -1512463 : -9209206);
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         float sx = this.x + this.w - 16 - 176;
         if (button == 0 && mx >= sx) {
            AccountPages.this.slim = mx >= sx + 88.0F;
            return true;
         } else {
            return false;
         }
      }

      @Override
      void adjust(int direction) {
         AccountPages.this.slim = direction > 0;
      }
   }

   final class OfflineRow extends Widgets.Widget {
      private final Widgets.Input input = new Widgets.Input(16, ch -> ch >= 97 && ch <= 122 || ch >= 65 && ch <= 90 || ch >= 48 && ch <= 57 || ch == 95);
      private float addHover;

      @Override
      public String label() {
         return "Offline account";
      }

      @Override
      public int height() {
         return 56;
      }

      @Override
      public boolean isCapturingKeys() {
         return this.input.editing;
      }

      void submit(String name) {
         this.input.set(name);
         this.add();
      }

      private float fieldW() {
         return Math.min(180.0F, Math.max(110.0F, this.w * 0.28F));
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered || this.input.editing);
         float cy = this.y + this.height() / 2.0F;
         float aw = 64.0F;
         float ax = this.x + this.w - 16 - aw;
         float fw = this.fieldW();
         float fx = ax - 8.0F - fw;
         Widgets.labels(c, this, "Offline account", "Offline-mode servers.", fx);
         this.input.draw(c, fx, cy, fw, this.input.draft(), "Name", 11.0F);
         boolean overAdd = hovered && c.mouseX >= ax;
         this.addHover = Widgets.approach(this.addHover, overAdd ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(ax, cy - 15.0F, aw, 30.0F, 9.0F, Colors.mix(-14670803, -14209994, this.addHover));
         p.stroke(ax, cy - 15.0F, aw, 30.0F, 9.0F, 1.0F, 620756991);
         p.icon("plus", ax + 18.0F, cy, 13.0F, -1512463);
         p.text("Add", ax + 29.0F, cy, 12.5F, 1, -1512463);
      }

      private void add() {
         String name = this.input.draft().trim();
         if (name.length() >= 3) {
            this.input.editing = false;
            AccountPages.this.am.addOffline(name, ok -> {
               if (ok) {
                  this.input.set("");
               }
            });
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button != 0) {
            return false;
         } else {
            if (mx >= this.x + this.w - 16 - 64) {
               this.add();
            } else if (mx >= this.x + this.w - 16 - 64 - 8 - this.fieldW()) {
               this.input.press(mx, this.input.draft());
            }

            return true;
         }
      }

      @Override
      public void blur() {
         this.input.editing = false;
      }

      @Override
      void activate() {
         this.input.editing = true;
      }

      @Override
      public boolean keyTyped(char ch, int key) {
         if (!this.input.editing) {
            return false;
         } else {
            if (key == 1 || key == 15) {
               this.input.editing = false;
            } else if (key != 28 && key != 156) {
               this.input.type(ch, key);
            } else {
               this.add();
            }

            return true;
         }
      }
   }

   final class SignInRow extends Widgets.Widget {
      private float press;

      @Override
      public String label() {
         return "Microsoft account";
      }

      @Override
      public int height() {
         return 56;
      }

      private String[] text() {
         AccountManager.SignIn s = AccountPages.this.am.signIn();
         if (s == null) {
            return new String[]{"Microsoft account", "Sign in with your browser."};
         } else {
            String var2 = s.step;
            switch (var2) {
               case "browser":
                  return new String[]{"Waiting for the browser", "Finish signing in on the page that opened."};
               case "device":
                  return new String[]{"Enter the code " + (s.code == null ? "" : s.code), "On " + (s.url == null ? "" : s.url)};
               case "token":
               case "xbox":
               case "minecraft":
               case "profile":
                  return new String[]{"Signing in", this.stepName(s.step)};
               default:
                  return new String[]{"Starting sign-in", "Opening the browser."};
            }
         }
      }

      private String stepName(String step) {
         switch (step) {
            case "xbox":
               return "Xbox Live";
            case "minecraft":
               return "Minecraft services";
            case "profile":
               return "Minecraft profile";
            default:
               return "Microsoft account";
         }
      }

      private float buttonW(Paint p, String label) {
         return p.width(label, 12.5F, 1) + 46.0F;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered);
         this.press = Widgets.approach(this.press, 0.0F, c.dt, 10.0F);
         String[] t = this.text();
         boolean running = AccountPages.this.am.signIn() != null;
         String label = running ? "Cancel" : "Sign in";
         float bw = this.buttonW(p, label);
         float bx = this.x + this.w - 16 - bw;
         float cy = this.y + this.height() / 2.0F;
         Widgets.labels(c, this, t[0], t[1], bx);
         int base = running ? -14670803 : -9667073;
         int hot = running ? -14209994 : -8285953;
         p.round(bx, cy - 15.0F, bw, 30.0F, 9.0F, Colors.mix(Colors.mix(base, hot, this.hover), -1, this.press * 0.25F));
         if (running) {
            p.stroke(bx, cy - 15.0F, bw, 30.0F, 9.0F, 1.0F, 620756991);
         }

         int fg = running ? -1512463 : -1;
         p.icon(running ? "x" : "log-in", bx + 21.0F, cy, 14.0F, fg);
         p.text(label, bx + 34.0F, cy, 12.5F, 1, fg);
         AccountManager.SignIn s = AccountPages.this.am.signIn();
         if (s != null && s.url != null) {
            String open = "Open page";
            float ow = p.width(open, 12.0F, 1);
            float ox = bx - 14.0F - ow;
            p.text(open, ox, cy, 12.0F, 1, -8285953);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button != 0) {
            return false;
         } else {
            Paint p = Paint.get();
            AccountManager.SignIn s = AccountPages.this.am.signIn();
            String label = s != null ? "Cancel" : "Sign in";
            float bx = this.x + this.w - 16 - this.buttonW(p, label);
            if (mx >= bx) {
               this.press = 1.0F;
               if (s != null) {
                  AccountPages.this.am.cancelSignIn();
               } else if (!AccountPages.this.am.isBusy()) {
                  AccountPages.this.am.startSignIn();
               }

               return true;
            } else if (s != null && s.url != null && mx >= bx - 14.0F - p.width("Open page", 12.0F, 1) - 6.0F) {
               AccountPages.openUrl(s.url);
               return true;
            } else {
               return false;
            }
         }
      }
   }

   final class UploadRow extends Widgets.Widget {
      private float press;

      @Override
      public String label() {
         return "Use this skin";
      }

      @Override
      public int height() {
         return 56;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered && AccountPages.this.chosen != null);
         this.press = Widgets.approach(this.press, 0.0F, c.dt, 10.0F);
         String action = AccountPages.this.skinBusy ? "Working" : "Upload";
         float bw = p.width(action, 12.5F, 1) + 46.0F;
         float bx = this.x + this.w - 16 - bw;
         float cy = this.y + this.height() / 2.0F;
         Widgets.labels(
            c,
            this,
            "Use this skin",
            AccountPages.this.chosen == null
               ? "Choose a skin in the folder above."
               : AccountPages.displayName(AccountPages.this.chosen) + (AccountPages.this.slim ? ", slim arms" : ", classic arms"),
            bx
         );
         boolean enabled = AccountPages.this.chosen != null && !AccountPages.this.skinBusy;
         int base = enabled ? -9667073 : -14670803;
         p.round(bx, cy - 15.0F, bw, 30.0F, 9.0F, Colors.mix(Colors.mix(base, enabled ? -8285953 : base, this.hover), -1, this.press * 0.25F));
         int fg = enabled ? -1 : -9209206;
         p.icon("arrow-up", bx + 21.0F, cy, 14.0F, fg);
         p.text(action, bx + 34.0F, cy, 12.5F, 1, fg);
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0 && AccountPages.this.chosen != null && !AccountPages.this.skinBusy) {
            this.press = 1.0F;
            AccountPages.this.upload();
            return true;
         } else {
            return false;
         }
      }
   }
}
