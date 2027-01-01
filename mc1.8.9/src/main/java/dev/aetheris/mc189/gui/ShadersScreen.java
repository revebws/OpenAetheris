package dev.aetheris.mc189.gui;

import dev.aetheris.core.StoredFile;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.shaders.PackFiles;
import dev.aetheris.shaders.ShaderSettings;
import java.io.IOException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.unmapped.C_85740840;

public final class ShadersScreen extends MenuScreen {
   private static final int CARD_H = 48;
   private static final int GAP = 6;
   private static final int HEAD = 36;
   private static final int WARN = -867219;
   private final List<String> packs = new ArrayList<>();
   private final List<ShadersScreen.Card> cards = new ArrayList<>();
   private final MenuKit.Scroll list = new MenuKit.Scroll();
   private float infoX;
   private float infoW;
   private MenuKit.Btn options;
   private float setTop;
   private final float[] setHover;
   private static final int SET_ROW = 30;
   private static final int SET_GAP = 6;
   private static final String[] SETTINGS = new String[]{
      "Antialiasing", "Normal Map", "Specular Map", "Render Quality", "Shadow Quality", "Hand Depth", "Old Hand Light", "Old Lighting"
   };
   private static final String[] SETTING_NOTES = new String[]{
      "FXAA over the pack's final image: 2x or 4x (more passes along an edge).",
      "Normal maps of the resource packs (_n textures) for the pack's normals sampler.",
      "Specular maps of the resource packs (_s textures) for the pack's specular sampler.",
      "The world and the pack's passes at this share of the window's resolution.",
      "The shadow map's resolution times this.",
      "How much of the depth range the hand takes (packs that blur by depth use it).",
      "Default: the pack's shaders.properties decides.",
      "Vanilla's darker block sides. Default: the pack's shaders.properties decides."
   };

   public ShadersScreen(C_85740840 parent) {
      super(parent);
      this.setHover = new float[SETTINGS.length];
      this.scan();
   }

   void packOff(Shaders.Notice n) {
      MenuKit.Modal m = new MenuKit.Modal("Shader pack turned off");
      m.message = n.text();
      m.onCancel = this::closeModal;
      if (n.pack() != null) {
         m.button("Turn it on again", 1, () -> {
            this.closeModal();
            Shaders.select(n.pack());
         });
      }

      m.button("OK", 0, this::closeModal);
      this.showModal(m);
   }

   @Override
   public String testDialog() {
      return this.modal == null ? null : this.modal.message;
   }

   public boolean testDialogClick(String label) {
      for (MenuKit.Btn b : this.modal == null ? new ArrayList() : this.modal.buttons) {
         if (b.label.equals(label)) {
            return b.click((int)(b.x + b.w / 2.0F), (int)(b.y + b.h / 2.0F), 0);
         }
      }

      return false;
   }

   @Override
   protected String title() {
      return "Shaders";
   }

   @Override
   protected int maxWidth() {
      return 1000;
   }

   private void scan() {
      this.packs.clear();
      Path dir = Shaders.folder();

      try {
         Files.createDirectories(dir);

         try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
            list(ds, this.packs);
         }
      } catch (IOException var7) {
      }

      this.packs.sort(String.CASE_INSENSITIVE_ORDER);
   }

   static void list(DirectoryStream<Path> folder, List<String> packs) {
      try {
         for (Path p : folder) {
            String n = p.getFileName().toString();
            if (Files.isDirectory(p) ? PackFiles.isPackFolder(p) : n.toLowerCase(Locale.ROOT).endsWith(".zip")) {
               packs.add(n);
            }
         }
      } catch (DirectoryIteratorException var5) {
      }
   }

   @Override
   protected void build() {
      this.headerButtons.clear();
      this.footerLeft.clear();
      this.footerRight.clear();
      String query = this.headerField == null ? "" : this.headerField.text;
      this.headerField = new MenuKit.Field("Search shader packs", "search");
      this.headerField.set(query);
      this.headerField.onChange = s -> this.rebuildCards();
      this.footerLeft.add(new MenuKit.Btn("Open shader folder", "folder-open", 1, () -> MenuKit.openFolder(Shaders.folder().toFile())));
      this.footerLeft.add(new MenuKit.Btn("Reload", "rotate-cw", 1, () -> {
         this.scan();
         this.rebuildCards();
         Shaders.reload();
      }));
      this.options = new MenuKit.Btn("Shader options", "sliders-horizontal", 1, () -> {
         if (!Shaders.selected().isEmpty()) {
            this.f_78495264.m_52715402(new ShaderOptionsScreen(this, Shaders.selected()));
         }
      });
      this.footerRight.add(this.options);
      this.footerRight.add(new MenuKit.Btn("Done", "check", 0, this::onBack));
      this.rebuildCards();
   }

   @Override
   protected void layout() {
      float colW = (this.cw - 16) * 0.55F;
      this.list.bounds(this.cx, this.cy + 36, colW, this.ch - 36);
      this.infoX = this.cx + colW + 16.0F;
      this.infoW = this.cw - colW - 16.0F;
   }

   private void rebuildCards() {
      String q = this.headerField == null ? "" : this.headerField.text.trim().toLowerCase(Locale.ROOT);
      this.cards.clear();
      float y = 0.0F;
      if (q.isEmpty()) {
         ShadersScreen.Card off = new ShadersScreen.Card("", false);
         off.y = y;
         y += 54.0F;
         this.cards.add(off);
      }

      for (String n : this.packs) {
         if (q.isEmpty() || n.toLowerCase(Locale.ROOT).contains(q)) {
            ShadersScreen.Card c = new ShadersScreen.Card(n, n.toLowerCase(Locale.ROOT).endsWith(".zip"));
            c.y = y;
            y += 54.0F;
            this.cards.add(c);
         }
      }

      this.list.content = Math.max(0.0F, y - 6.0F);
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      this.options.enabled = !Shaders.selected().isEmpty();
      this.list.update(c.dt);
      Paint p = c.p;
      p.text("Shader packs", this.list.x + 2.0F, this.cy + 14, 13.0F, 1, -1512463);
      float tw = p.width("Shader packs", 13.0F, 1);
      p.text(String.valueOf(this.packs.size()), this.list.x + tw + 10.0F, this.cy + 14, 12.0F, 0, -9209206);
      p.pushClip(this.list.x - 4.0F, this.list.y, this.list.w + 8.0F, this.list.h);

      for (ShadersScreen.Card card : this.cards) {
         float y = this.list.y + card.y - this.list.offset;
         if (!(y > this.list.y + this.list.h) && !(y + 48.0F < this.list.y)) {
            this.drawCard(c, card, y);
         }
      }

      if (this.cards.isEmpty()) {
         p.textCentre("No matching packs", this.list.x + this.list.w / 2.0F, this.list.y + 40.0F, 12.5F, 0, -9209206);
      } else if (this.packs.isEmpty()) {
         p.textCentre("Put shader packs in the shader folder", this.list.x + this.list.w / 2.0F, this.list.y + 48.0F + 6.0F + 30.0F, 12.5F, 0, -9209206);
      }

      p.popClip();
      this.list.drawBar(c);
      this.drawInfo(c);
   }

   private void drawCard(Widgets.Ctx c, ShadersScreen.Card card, float y) {
      Paint p = c.p;
      boolean chosen = card.name.equals(Shaders.selected());
      boolean over = this.list.contains(c.mouseX, c.mouseY) && c.mouseY >= y && c.mouseY < y + 48.0F;
      card.hover = Anim.approach(card.hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
      card(c, this.list.x, y, this.list.w, 48.0F, card.hover, chosen);
      float tx = this.list.x + 16.0F;
      float room = this.list.w - 56.0F;
      String name = card.name.isEmpty() ? "Off" : card.name;
      MenuKit.mcText(p, MenuKit.mcFit(name, room, 11.0F), tx, y + 10.0F, 11.0F, -1, false);
      String sub = card.name.isEmpty() ? "No shader pack" : (card.zip ? "Zip file" : "Folder");
      p.text(sub, tx, y + 33.0F, 11.5F, 0, -9209206);
      if (chosen) {
         p.icon("check", this.list.x + this.list.w - 24.0F, y + 24.0F, 16.0F, -8285953);
      }
   }

   private void drawInfo(Widgets.Ctx c) {
      Paint p = c.p;
      float x = this.infoX;
      float y = this.cy + 36;
      float h = this.ch - 36;
      card(c, x, y, this.infoW, h, 0.0F, false);
      float tx = x + 16.0F;
      float room = this.infoW - 32.0F;
      float ty = y + 22.0F;
      String sel = Shaders.selected();
      p.text(p.fit(sel.isEmpty() ? "Off" : sel, room, 14.0F, 1), tx, ty, 14.0F, 1, -1512463);
      ty += 26.0F;
      if (!Shaders.supported()) {
         p.icon("triangle-alert", tx + 7.0F, ty, 14.0F, -867219);
         ty = paragraph(p, Shaders.unsupported(), tx + 22.0F, ty, room - 22.0F, -867219);
         ty += 8.0F;
      }

      String status = Shaders.status;
      int color = -6511694;
      String state;
      if (sel.isEmpty()) {
         state = "Shaders are off.";
      } else if (!status.isEmpty()) {
         state = status;
         if (status.startsWith("Failed") || status.startsWith("No ") || status.startsWith("Not ")) {
            color = -1019528;
         }
      } else if (Shaders.active()) {
         state = "In use.";
      } else {
         state = Shaders.supported() ? "Waiting for the world." : "Not in use.";
      }

      ty = paragraph(p, state, tx, ty, room, color);
      String problem = StoredFile.problem();
      if (problem != null) {
         ty = paragraph(p, problem, tx, ty + 6.0F, room, -1019528);
      }

      List<String> errors = Shaders.errors;
      if (!sel.isEmpty() && !errors.isEmpty()) {
         ty += 10.0F;
         p.text(errors.size() == 1 ? "1 program did not compile" : errors.size() + " programs did not compile", tx, ty, 12.0F, 1, -1512463);
         ty += 20.0F;

         for (int i = 0; i < errors.size() && ty < settingsTop(y, h) - 30.0F; i++) {
            String first = errors.get(i).split("\n", 2)[0];
            ty = paragraph(p, first, tx, ty, room, -9209206);
            ty += 4.0F;
         }
      }

      this.drawSettings(c, x, y, h);
   }

   private static float settingsTop(float y, float h) {
      int rows = (SETTINGS.length + 1) / 2;
      return y + h - 16.0F - 36.0F - rows * 36;
   }

   private void drawSettings(Widgets.Ctx c, float x, float y, float h) {
      Paint p = c.p;
      ShaderSettings s = Shaders.settings();
      float top = settingsTop(y, h);
      this.setTop = top;
      p.text("Settings", x + 16.0F, top - 14.0F, 12.5F, 1, -1512463);
      float colW = (this.infoW - 32.0F - 6.0F) / 2.0F;
      int hovered = -1;

      for (int i = 0; i < SETTINGS.length; i++) {
         float rx = x + 16.0F + i % 2 * (colW + 6.0F);
         float ry = top + i / 2 * 36;
         boolean over = c.mouseX >= rx && c.mouseX < rx + colW && c.mouseY >= ry && c.mouseY < ry + 30.0F;
         if (over) {
            hovered = i;
         }

         this.setHover[i] = Anim.approach(this.setHover[i], over ? 1.0F : 0.0F, c.dt, 18.0F);
         p.round(rx, ry, colW, 30.0F, 7.0F, Colors.mix(-14670803, -14209994, this.setHover[i]));
         String value = settingValue(s, i);
         float vw = Math.min(p.width(value, 12.0F, 0), colW * 0.45F);
         p.text(p.fit(SETTINGS[i], colW - vw - 30.0F, 12.0F, 1), rx + 10.0F, ry + 15.0F, 12.0F, 1, -1512463);
         p.textRight(p.fit(value, colW * 0.45F, 12.0F, 0), rx + colW - 10.0F, ry + 15.0F, 12.0F, 0, settingDefault(s, i) ? -6511694 : -8285953);
      }

      float ny = top + (SETTINGS.length + 1) / 2 * 36 + 4.0F;
      String note = hovered >= 0 ? SETTING_NOTES[hovered] : "Click for the next value, right click for the previous one.";
      p.text(p.fit(note, this.infoW - 32.0F, 11.5F, 0), x + 16.0F, ny + 8.0F, 11.5F, 0, -9209206);
   }

   private static String settingValue(ShaderSettings s, int i) {
      switch (i) {
         case 0:
            return ShaderSettings.ANTIALIASING_LABELS[s.antialiasing == 4 ? 2 : (s.antialiasing == 2 ? 1 : 0)];
         case 1:
            return s.normalMap ? "On" : "Off";
         case 2:
            return s.specularMap ? "On" : "Off";
         case 3:
            return ShaderSettings.QUALITY_LABELS[ShaderSettings.index(ShaderSettings.QUALITY, s.renderQuality)];
         case 4:
            return ShaderSettings.QUALITY_LABELS[ShaderSettings.index(ShaderSettings.QUALITY, s.shadowQuality)];
         case 5:
            return ShaderSettings.HAND_DEPTH_LABELS[ShaderSettings.index(ShaderSettings.HAND_DEPTH, s.handDepth)];
         case 6:
            return triState(s.oldHandLight);
         default:
            return triState(s.oldLighting);
      }
   }

   private static boolean settingDefault(ShaderSettings s, int i) {
      ShaderSettings d = new ShaderSettings();
      return settingValue(s, i).equals(settingValue(d, i));
   }

   private static String triState(int v) {
      return v == 1 ? "On" : (v == 0 ? "Off" : "Default");
   }

   private static void cycle(ShaderSettings s, int i, int step) {
      switch (i) {
         case 0:
            int k = s.antialiasing == 4 ? 2 : (s.antialiasing == 2 ? 1 : 0);
            s.antialiasing = ShaderSettings.ANTIALIASING[Math.floorMod(k + step, 3)];
            break;
         case 1:
            s.normalMap = !s.normalMap;
            break;
         case 2:
            s.specularMap = !s.specularMap;
            break;
         case 3:
            s.renderQuality = next(ShaderSettings.QUALITY, s.renderQuality, step);
            break;
         case 4:
            s.shadowQuality = next(ShaderSettings.QUALITY, s.shadowQuality, step);
            break;
         case 5:
            s.handDepth = next(ShaderSettings.HAND_DEPTH, s.handDepth, step);
            break;
         case 6:
            s.oldHandLight = nextTri(s.oldHandLight, step);
            break;
         default:
            s.oldLighting = nextTri(s.oldLighting, step);
      }
   }

   private static float next(float[] steps, float v, int step) {
      return steps[Math.floorMod(ShaderSettings.index(steps, v) + step, steps.length)];
   }

   private static int nextTri(int v, int step) {
      int[] order = new int[]{-1, 1, 0};
      int k = v == 1 ? 1 : (v == 0 ? 2 : 0);
      return order[Math.floorMod(k + step, 3)];
   }

   private int settingAt(int mx, int my) {
      float colW = (this.infoW - 32.0F - 6.0F) / 2.0F;

      for (int i = 0; i < SETTINGS.length; i++) {
         float rx = this.infoX + 16.0F + i % 2 * (colW + 6.0F);
         float ry = this.setTop + i / 2 * 36;
         if (mx >= rx && mx < rx + colW && my >= ry && my < ry + 30.0F) {
            return i;
         }
      }

      return -1;
   }

   private static float paragraph(Paint p, String text, float x, float y, float room, int color) {
      StringBuilder line = new StringBuilder();

      for (String word : text.split(" ")) {
         String next = line.length() == 0 ? word : line + " " + word;
         if (line.length() > 0 && p.width(next, 11.5F, 0) > room) {
            p.text(line.toString(), x, y, 11.5F, 0, color);
            y += 16.0F;
            line.setLength(0);
            line.append(word);
         } else {
            line.setLength(0);
            line.append(next);
         }
      }

      if (line.length() > 0) {
         p.text(p.fit(line.toString(), room, 11.5F, 0), x, y, 11.5F, 0, color);
         y += 16.0F;
      }

      return y;
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      if (this.list.mouseDown(mx, my)) {
         return true;
      } else {
         int set = this.settingAt(mx, my);
         if (set < 0 || button != 0 && button != 1) {
            if (button == 0 && this.list.contains(mx, my)) {
               float y = my - this.list.y + this.list.offset;

               for (ShadersScreen.Card card : this.cards) {
                  if (y >= card.y && y < card.y + 48.0F) {
                     Shaders.select(card.name);
                     return true;
                  }
               }

               return false;
            } else {
               return false;
            }
         } else {
            ShaderSettings s = Shaders.settings();
            cycle(s, set, button == 0 ? 1 : -1);
            Shaders.applySettings(s);
            return true;
         }
      }
   }

   @Override
   protected void contentDrag(int mx, int my, int button) {
      this.list.mouseDrag(my);
   }

   @Override
   protected void contentRelease(int mx, int my, int button) {
      this.list.mouseUp();
   }

   @Override
   protected void contentWheel(int mx, int my, int delta) {
      this.list.wheel(delta);
   }

   @Override
   protected boolean contentKey(char ch, int key) {
      if (key != 28 && key != 156) {
         return false;
      } else {
         this.onBack();
         return true;
      }
   }

   public int packCount() {
      return this.packs.size();
   }

   public String testSetting(String label) {
      for (int i = 0; i < SETTINGS.length; i++) {
         if (SETTINGS[i].equals(label)) {
            return settingValue(Shaders.settings(), i);
         }
      }

      return null;
   }

   private static final class Card {
      final String name;
      final boolean zip;
      float y;
      float hover;

      Card(String name, boolean zip) {
         this.name = name;
         this.zip = zip;
      }
   }
}
