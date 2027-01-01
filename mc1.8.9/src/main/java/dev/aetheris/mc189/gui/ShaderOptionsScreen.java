package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.shaders.OptionScreens;
import dev.aetheris.shaders.PropertiesText;
import dev.aetheris.shaders.ShaderMacros;
import dev.aetheris.shaders.ShaderOptions;
import dev.aetheris.shaders.ShaderPack;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;

public final class ShaderOptionsScreen extends MenuScreen {
   private static final int ROW = 34;
   private static final int GAP = 8;
   private static final int NOTE = 64;
   private final ShaderOptionsScreen.Session session;
   private final String screen;
   private final MenuKit.Scroll grid = new MenuKit.Scroll();
   private final List<ShaderOptionsScreen.Entry> entries = new ArrayList<>();
   private boolean built;
   private ShaderOptionsScreen.Entry sliding;
   private float noteY;
   private boolean staying;

   public ShaderOptionsScreen(C_85740840 parent, String pack) {
      super(parent);
      this.session = new ShaderOptionsScreen.Session(pack);
      this.screen = "";
      String adapter = ArcFrame.describeRenderer();
      String language = Minecraft.m_20213497().f_58088711.f_30640995;
      Map<String, String> options = Shaders.options(pack);
      Thread t = new Thread(() -> load(this.session, adapter, language, options), "Aetheris shader options");
      t.setDaemon(true);
      t.start();
   }

   private ShaderOptionsScreen(ShaderOptionsScreen parent, String screen) {
      super(parent);
      this.session = parent.session;
      this.screen = screen;
   }

   private static void load(ShaderOptionsScreen.Session s, String adapter, String language, Map<String, String> options) {
      ShaderPack p = null;

      try {
         p = ShaderPack.open(Shaders.folder().resolve(s.name));
         if (p == null) {
            s.error = "Not a shader pack";
            return;
         }

         Shaders.loadOptions(p, s.name, options);
         ShaderMacros.Settings st = Shaders.settings().macros(adapter, new HashMap<>());
         s.opened(p, OptionScreens.read(p, PropertiesText.macros(ShaderMacros.block(st)), language));
      } catch (LinkageError | Exception var8) {
         s.error = "Could not read the pack: " + var8;
         if (p != null) {
            try {
               p.close();
            } catch (IOException var7) {
            }
         }
      }
   }

   @Override
   protected String title() {
      OptionScreens l = this.session.layout;
      return !this.screen.equals("") && l != null ? l.screenLabel(this.screen) : "Shader options";
   }

   @Override
   protected int maxWidth() {
      return 1000;
   }

   @Override
   protected void build() {
      this.footerLeft.clear();
      this.footerRight.clear();
      if (this.screen.equals("")) {
         this.footerLeft.add(new MenuKit.Btn("Reset", "rotate-ccw", 1, () -> {
            ShaderPack p = this.session.pack;
            if (p != null && !p.values().isEmpty()) {
               p.resetValues();
               this.session.changed = true;
            }
         }));
      }

      this.footerRight.add(new MenuKit.Btn("Done", "check", 0, this::onBack));
      this.built = false;
   }

   @Override
   protected void layout() {
      this.grid.bounds(this.cx, this.cy, this.cw, this.ch - 64);
      this.noteY = this.cy + this.ch - 64 + 12;
      this.built = false;
   }

   private void buildEntries() {
      this.entries.clear();
      OptionScreens l = this.session.layout;
      List<String> tokens = l.entries(this.screen);
      int cols = l.columns(this.screen, tokens.size());
      float w = (this.grid.w - 10.0F - (cols - 1) * 8) / cols;

      for (int i = 0; i < tokens.size(); i++) {
         ShaderOptionsScreen.Entry e = new ShaderOptionsScreen.Entry(tokens.get(i));
         e.x = this.grid.x + i % cols * (w + 8.0F);
         e.y = i / cols * 42;
         e.w = w;
         this.entries.add(e);
      }

      int rows = (tokens.size() + cols - 1) / cols;
      this.grid.content = Math.max(0, rows * 42 - 8);
      this.built = true;
   }

   @Override
   protected void onBack() {
      this.staying = !this.screen.equals("");
      super.onBack();
   }

   @Override
   public void m_47002234() {
      super.m_47002234();
      if (!this.staying) {
         this.close();
      }

      this.staying = false;
   }

   private void close() {
      ShaderPack p = this.session.end();
      if (p != null) {
         if (this.session.changed) {
            try {
               Shaders.saveOptions(p, this.session.name, this.session.owner);
            } catch (IOException var4) {
               Shaders.status = "Could not save the options: " + var4.getMessage();
            }

            this.session.changed = false;
         }

         try {
            p.close();
         } catch (IOException var3) {
         }
      }
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      Paint p = c.p;
      ShaderPack pack = this.session.pack;
      OptionScreens l = this.session.layout;
      if (pack != null && l != null) {
         if (!this.built) {
            this.buildEntries();
         }

         this.grid.update(c.dt);
         String hovered = null;
         p.pushClip(this.grid.x - 4.0F, this.grid.y, this.grid.w + 8.0F, this.grid.h);

         for (ShaderOptionsScreen.Entry e : this.entries) {
            float y = this.grid.y + e.y - this.grid.offset;
            if (!(y > this.grid.y + this.grid.h) && !(y + 34.0F < this.grid.y)) {
               boolean over = this.grid.contains(c.mouseX, c.mouseY) && c.mouseX >= e.x && c.mouseX < e.x + e.w && c.mouseY >= y && c.mouseY < y + 34.0F;
               if (over) {
                  hovered = e.token;
               }

               this.drawEntry(c, pack, l, e, y, over);
            }
         }

         if (this.entries.isEmpty()) {
            p.textCentre("This pack has no options here", this.grid.x + this.grid.w / 2.0F, this.grid.y + 40.0F, 12.5F, 0, -9209206);
         }

         p.popClip();
         this.grid.drawBar(c);
         this.drawNote(c, l, hovered);
      } else {
         String ex = this.session.error;
         p.textCentre(
            ex != null ? ex : "Reading the pack's options", this.cx + this.cw / 2.0F, this.cy + this.ch / 2.0F, 12.5F, 0, ex != null ? -1019528 : -9209206
         );
      }
   }

   private void drawEntry(Widgets.Ctx c, ShaderPack pack, OptionScreens l, ShaderOptionsScreen.Entry e, float y, boolean over) {
      String t = e.token;
      if (!t.equals("<empty>")) {
         Paint p = c.p;
         e.hover = Anim.approach(e.hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
         int fill = Colors.mix(-14670803, -14209994, e.hover);
         p.round(e.x, y, e.w, 34.0F, 8.0F, fill);
         float cyy = y + 17.0F;
         float room = e.w - 24.0F;
         if (t.startsWith("[") && t.endsWith("]")) {
            String name = t.substring(1, t.length() - 1);
            p.text(p.fit(l.screenLabel(name), room - 20.0F, 12.5F, 1), e.x + 12.0F, cyy, 12.5F, 1, -1512463);
            p.icon("chevron-right", e.x + e.w - 16.0F, cyy, 14.0F, -9209206);
         } else {
            boolean fixed = false;
            String label;
            String value;
            boolean changed;
            if (t.equals("<profile>")) {
               label = "Profile";
               String cur = l.currentProfile(pack);
               value = l.profileLabel(cur);
               changed = false;
            } else {
               ShaderOptions.Option o = pack.options().get(t);
               label = l.optionLabel(t);
               String v = pack.value(t);
               value = l.valueLabel(t, v);
               changed = o != null && !o.defaultValue.equals(v);
               fixed = o == null || !o.changeable();
               if (o != null && l.slider(t) && o.values.size() > 1) {
                  int i = Math.max(0, o.values.indexOf(v));
                  float f = (float)i / (o.values.size() - 1);
                  float bx = e.x + 12.0F;
                  float bw = e.w - 24.0F;
                  p.round(bx, y + 34.0F - 6.0F, bw, 2.0F, 1.0F, 620756991);
                  p.round(bx, y + 34.0F - 6.0F, Math.max(2.0F, bw * f), 2.0F, 1.0F, -9667073);
               }
            }

            float vw = Math.min(p.width(value, 12.0F, 0), room * 0.5F);
            p.text(p.fit(label, room - vw - 10.0F, 12.5F, 1), e.x + 12.0F, cyy, 12.5F, 1, -1512463);
            p.textRight(p.fit(value, room * 0.5F, 12.0F, 0), e.x + e.w - 12.0F, cyy, 12.0F, 0, changed ? -8285953 : (fixed ? -9209206 : -6511694));
         }
      }
   }

   private void drawNote(Widgets.Ctx c, OptionScreens l, String token) {
      Paint p = c.p;
      p.rect(this.cx, this.noteY - 6.0F, this.cw, 1.0F, 352321535);
      String text;
      if (token == null) {
         text = this.screen.equals("")
            ? "Click for the next value, right click for the previous one, Shift + click for the default. Changes apply when you leave."
            : l.screenComment(this.screen);
      } else if (token.equals("<profile>")) {
         text = l.profileComment();
      } else if (token.startsWith("[")) {
         text = l.screenComment(token.substring(1, token.length() - 1));
      } else {
         text = l.optionComment(token);
      }

      if (text != null && !text.isEmpty()) {
         int color = text.contains("!") ? -1019528 : -6511694;
         List<String> lines = MenuKit.lines(p, text, this.cw - 8);

         for (int i = 0; i < lines.size() && i < 3; i++) {
            p.text(lines.get(i), this.cx + 4, this.noteY + 8.0F + i * 16, 11.5F, 0, color);
         }
      }
   }

   private ShaderOptionsScreen.Entry at(int mx, int my) {
      if (!this.grid.contains(mx, my)) {
         return null;
      } else {
         float y = my - this.grid.y + this.grid.offset;

         for (ShaderOptionsScreen.Entry e : this.entries) {
            if (mx >= e.x && mx < e.x + e.w && y >= e.y && y < e.y + 34.0F) {
               return e;
            }
         }

         return null;
      }
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      ShaderPack pack = this.session.pack;
      OptionScreens l = this.session.layout;
      if (pack == null || l == null) {
         return false;
      } else if (this.grid.mouseDown(mx, my)) {
         return true;
      } else {
         ShaderOptionsScreen.Entry e = this.at(mx, my);
         if (e != null && !e.token.equals("<empty>") && (button == 0 || button == 1)) {
            String t = e.token;
            if (t.startsWith("[") && t.endsWith("]")) {
               if (button == 0) {
                  this.staying = true;
                  this.f_78495264.m_52715402(new ShaderOptionsScreen(this, t.substring(1, t.length() - 1)));
               }

               return true;
            } else if (t.equals("<profile>")) {
               List<String> names = l.profiles();
               int i = names.indexOf(l.currentProfile(pack));
               int n = names.size();
               int next = i < 0 ? (button == 0 ? 0 : n - 1) : (i + (button == 0 ? 1 : n - 1)) % n;
               l.applyProfile(pack, names.get(next));
               this.session.changed = true;
               return true;
            } else {
               ShaderOptions.Option o = pack.options().get(t);
               if (o != null && o.changeable()) {
                  if (button == 0 && C_85740840.m_31868779()) {
                     pack.setValue(t, o.defaultValue);
                  } else if (button == 0 && l.slider(t)) {
                     this.sliding = e;
                     this.slide(mx);
                  } else {
                     int i = Math.max(0, o.values.indexOf(pack.value(t)));
                     int n = o.values.size();
                     pack.setValue(t, o.values.get((i + (button == 0 ? 1 : n - 1)) % n));
                  }

                  this.session.changed = true;
                  return true;
               } else {
                  return o != null;
               }
            }
         } else {
            return false;
         }
      }
   }

   private void slide(int mx) {
      ShaderPack pack = this.session.pack;
      ShaderOptions.Option o = pack != null && this.sliding != null ? pack.options().get(this.sliding.token) : null;
      if (o != null && o.values.size() >= 2) {
         float f = (mx - this.sliding.x - 12.0F) / (this.sliding.w - 24.0F);
         int i = Math.round(Math.max(0.0F, Math.min(1.0F, f)) * (o.values.size() - 1));
         pack.setValue(o.name, o.values.get(i));
         this.session.changed = true;
      }
   }

   @Override
   protected void contentDrag(int mx, int my, int button) {
      if (this.sliding != null) {
         this.slide(mx);
      } else {
         this.grid.mouseDrag(my);
      }
   }

   @Override
   protected void contentRelease(int mx, int my, int button) {
      this.sliding = null;
      this.grid.mouseUp();
   }

   @Override
   protected void contentWheel(int mx, int my, int delta) {
      this.grid.wheel(delta);
   }

   public ShaderOptionsScreen testScreen(String name) {
      this.staying = true;
      return new ShaderOptionsScreen(this, name);
   }

   public List<String> testEntries() {
      OptionScreens l = this.session.layout;
      return this.session.pack != null && l != null ? l.entries(this.screen) : null;
   }

   private static final class Entry {
      final String token;
      float x;
      float y;
      float w;
      float hover;

      Entry(String token) {
         this.token = token;
      }
   }

   private static final class Session {
      final String name;
      final Object owner = Shaders.optionsOwner();
      volatile ShaderPack pack;
      volatile OptionScreens layout;
      volatile String error;
      boolean changed;
      private boolean ended;

      Session(String name) {
         this.name = name;
      }

      synchronized void opened(ShaderPack p, OptionScreens l) throws IOException {
         if (this.ended) {
            p.close();
         } else {
            this.layout = l;
            this.pack = p;
         }
      }

      synchronized ShaderPack end() {
         this.ended = true;
         ShaderPack p = this.pack;
         this.pack = null;
         return p;
      }
   }
}
