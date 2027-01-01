package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.mixin.ResourcePackEntryAccessor;
import dev.aetheris.mc189.replay.ReplayPacks;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.replay.LookChoice;
import dev.aetheris.replay.LookList;
import dev.aetheris.replay.PackStore;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.zip.ZipFile;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_14485255;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_53553981;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_75889634;
import net.minecraft.unmapped.C_85740840;

public final class LookScreen extends MenuScreen {
   private static final int CARD_H = 60;
   private static final int GAP = 6;
   private static final int HEAD = 36;
   private static final int WARN = -867219;
   private final ReplaySession session;
   private final LookChoice look;
   private final Runnable then;
   private final C_02398648 repo;
   private final Map<String, C_53553981> entries = new HashMap<>();
   private final Map<String, LookScreen.Server> servers = new HashMap<>();
   private final List<LookChoice.Item> before;
   private LookList list;
   private boolean changed;
   private final List<LookScreen.Card> cards = new ArrayList<>();
   private final MenuKit.Scroll scroll = new MenuKit.Scroll();
   private final MenuTextures textures = new MenuTextures();
   private MenuKit.Btn shaders;
   private MenuKit.Btn recorded;
   private static final int WHEN_W = 124;
   private static final int LINE = 17;

   LookScreen(C_85740840 parent, ReplaySession session, Runnable then) {
      super(parent);
      this.session = session;
      this.then = then;
      this.look = session.look();
      this.before = this.look.packs();
      this.repo = Minecraft.m_20213497().m_21067396();
      this.repo.m_62580839();

      for (C_53553981 e : (Iterable<C_53553981>)this.repo.m_08797075()) {
         this.entries.put(e.m_46157105(), e);
      }

      for (String sha1 : session.rec.packs()) {
         this.servers.put(sha1, this.server(sha1));
      }

      this.read();
   }

   public static boolean partOf(C_85740840 screen) {
      return screen instanceof LookScreen || screen instanceof ShadersScreen || screen instanceof ShaderOptionsScreen;
   }

   private void read() {
      this.list = new LookList(this.look.list(this.session.recordedPacks(), this.names(), this.session.rec.packs()));
   }

   private List<String> names() {
      List<String> out = new ArrayList<>(this.entries.keySet());
      out.sort(String.CASE_INSENSITIVE_ORDER.reversed());
      return out;
   }

   private LookScreen.Server server(String sha1) {
      LookScreen.Server s = new LookScreen.Server();
      s.name = "Pack " + sha1.substring(0, 8);
      File f = PackStore.beside(this.session.rec.dir.getAbsoluteFile().getParentFile()).file(sha1);
      s.there = f != null && f.isFile();
      if (!s.there) {
         return s;
      } else {
         try (ZipFile zip = new ZipFile(f)) {
            s.damaged = zip.size() == 0;
         } catch (IOException var12) {
            s.damaged = true;
            return s;
         }

         C_14485255 pack = new C_14485255(f);

         try {
            C_75889634 meta = (C_75889634)pack.m_02779181(this.repo.f_97268967, "pack");
            String text = meta == null ? "" : meta.m_83877040().m_42269114().split("\n", 2)[0];
            if (!plain(text).trim().isEmpty()) {
               s.name = text;
            }
         } catch (Exception var10) {
         }

         try {
            s.image = pack.m_56983715();
         } catch (Exception var9) {
         }

         try {
            pack.close();
         } catch (Exception var8) {
         }

         return s;
      }
   }

   private static String plain(String s) {
      String p = C_49122968.m_43649046(s);
      return p == null ? "" : p;
   }

   @Override
   protected String title() {
      return "Packs and shaders";
   }

   @Override
   protected int maxWidth() {
      return 1000;
   }

   @Override
   protected void build() {
      this.headerButtons.clear();
      this.footerLeft.clear();
      this.footerRight.clear();
      String query = this.headerField == null ? "" : this.headerField.text;
      this.headerField = new MenuKit.Field("Search packs", "search");
      this.headerField.set(query);
      this.headerField.onChange = s -> this.rebuild();
      this.recorded = new MenuKit.Btn("As recorded", "rotate-ccw", 1, this::asRecorded);
      this.footerLeft.add(this.recorded);
      this.footerLeft.add(new MenuKit.Btn("As in my game now", "package", 1, () -> this.change(() -> this.list.own(ReplayPacks.names()))));
      this.footerLeft.add(new MenuKit.Btn("Open pack folder", "folder-open", 1, () -> MenuKit.openFolder(this.repo.m_08141491())));
      this.footerRight.add(new MenuKit.Btn("Done", "check", 0, this::onBack));
      this.shaders = new MenuKit.Btn("Choose shaders", "chevron-right", 1, () -> this.f_78495264.m_52715402(new ShadersScreen(this)));
      this.rebuild();
   }

   @Override
   protected void layout() {
      float w = (this.cw - 16) * 0.64F;
      this.scroll.bounds(this.cx, this.cy + 36, w, this.ch - 36);
      this.shaders.at(this.cx + w + 32.0F, this.cy + 36 + 92, this.cw - w - 48.0F, 34.0F);
   }

   private void rebuild() {
      String q = this.headerField.text.trim().toLowerCase(Locale.ROOT);
      Map<String, LookScreen.Card> old = new HashMap<>();

      for (LookScreen.Card c : this.cards) {
         old.put(c.item.kind() + c.item.id(), c);
      }

      this.cards.clear();
      List<LookChoice.Item> items = this.list.items();
      float y = 0.0F;

      for (int i = items.size() - 1; i >= 0; i--) {
         LookChoice.Item item = items.get(i);
         if (q.isEmpty() || plain(this.name(item)).toLowerCase(Locale.ROOT).contains(q)) {
            LookScreen.Card c = new LookScreen.Card(item);
            LookScreen.Card was = old.get(item.kind() + item.id());
            if (was != null) {
               c.on = was.on;
               c.hover = was.hover;
            }

            c.y = y;
            y += 66.0F;
            this.cards.add(c);
         }
      }

      this.scroll.content = Math.max(0.0F, y - 6.0F);
   }

   private String name(LookChoice.Item item) {
      return item.kind() == LookChoice.Kind.OWN
         ? item.id()
         : (this.servers.containsKey(item.id()) ? this.servers.get(item.id()).name : "Pack " + item.id().substring(0, 8));
   }

   private String trouble(LookChoice.Item item) {
      if (item.kind() == LookChoice.Kind.OWN) {
         return this.entries.containsKey(item.id()) ? null : (new File(this.repo.m_08141491(), item.id()).exists() ? "Damaged" : "Missing");
      } else {
         LookScreen.Server s = this.servers.get(item.id());
         return s != null && s.there ? (s.damaged ? "Damaged" : null) : "Missing";
      }
   }

   private void change(Runnable r) {
      r.run();
      this.changed = true;
      this.rebuild();
   }

   private void move(LookChoice.Item item, int up) {
      int i = 0;

      while (i < this.cards.size() && !this.cards.get(i).item.equals(item)) {
         i++;
      }

      int j = i - up;
      if (i < this.cards.size() && j >= 0 && j < this.cards.size()) {
         List<LookChoice.Item> items = this.list.items();
         int by = items.indexOf(this.cards.get(j).item) - items.indexOf(item);
         this.change(() -> this.list.move(item, by));
      }
   }

   private void asRecorded() {
      this.look.clear();
      this.look.saveLater();
      Shaders.lookChanged();
      this.read();
      this.changed = false;
      this.rebuild();
   }

   private void apply() {
      if (this.changed) {
         this.changed = false;
         this.look.choose(this.list.items(), this.session.recordedPacks(), this.names(), this.session.rec.packs());
      }

      if (!Objects.equals(this.before, this.look.packs())) {
         this.session.packsChosen();
      }
   }

   @Override
   protected void onBack() {
      this.apply();
      this.f_78495264.m_52715402(this.parent);
      this.then.run();
   }

   @Override
   public void m_47002234() {
      super.m_47002234();
      this.textures.free();

      for (LookScreen.Server s : this.servers.values()) {
         s.icon = null;
      }
   }

   private int icon(LookChoice.Item item) {
      if (item.kind() == LookChoice.Kind.OWN) {
         C_53553981 e = this.entries.get(item.id());
         if (e == null) {
            return 0;
         } else {
            C_22168528 loc = ((ResourcePackEntryAccessor)e).aetheris$getIcon();
            if (loc == null) {
               e.m_02283218(this.f_78495264.m_65924382());
               loc = ((ResourcePackEntryAccessor)e).aetheris$getIcon();
            }

            return MenuTextures.glTex(loc);
         }
      } else {
         LookScreen.Server s = this.servers.get(item.id());
         if (s != null && s.image != null) {
            if (s.icon == null) {
               s.icon = this.textures.upload(s.image);
            }

            return MenuTextures.glTex(s.icon);
         } else {
            return 0;
         }
      }
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      this.scroll.update(c.dt);
      this.recorded.enabled = this.changed || !this.look.asRecorded();
      Paint p = c.p;
      p.text("Resource packs", this.scroll.x + 2.0F, this.cy + 14, 13.0F, 1, -1512463);
      p.textRight("Top wins", this.scroll.x + this.scroll.w - 2.0F, this.cy + 14, 11.5F, 0, -9209206);
      p.pushClip(this.scroll.x - 4.0F, this.scroll.y, this.scroll.w + 8.0F, this.scroll.h);

      for (LookScreen.Card card : this.cards) {
         float y = this.scroll.y + card.y - this.scroll.offset;
         if (y <= this.scroll.y + this.scroll.h && y + 60.0F >= this.scroll.y) {
            this.drawCard(c, card, y);
         }
      }

      if (this.cards.isEmpty()) {
         p.textCentre(
            this.headerField.text.trim().isEmpty() ? "Put packs in the pack folder" : "No matching packs",
            this.scroll.x + this.scroll.w / 2.0F,
            this.scroll.y + 40.0F,
            12.5F,
            0,
            -9209206
         );
      }

      p.popClip();
      this.scroll.drawBar(c);
      this.drawShaders(c);
   }

   private static float arrowsX(MenuKit.Scroll s) {
      return s.x + s.w - 72.0F;
   }

   private static float switchX(MenuKit.Scroll s) {
      return s.x + s.w - 48.0F;
   }

   private static float whenX(MenuKit.Scroll s) {
      return arrowsX(s) - 18.0F - 124.0F;
   }

   private void drawCard(Widgets.Ctx c, LookScreen.Card card, float y) {
      Paint p = c.p;
      LookChoice.Item item = card.item;
      MenuKit.Scroll s = this.scroll;
      boolean over = s.contains(c.mouseX, c.mouseY) && c.mouseY >= y && c.mouseY < y + 60.0F;
      card.hover = Anim.approach(card.hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
      card.on = Anim.approach(card.on, item.on() ? 1.0F : 0.0F, c.dt, 18.0F);
      card(c, s.x, y, s.w, 60.0F, card.hover, false);
      int icon = this.icon(item);
      if (icon != 0) {
         p.image(icon, s.x + 8.0F, y + 8.0F, 44.0F, 44.0F, 0.0F, 0.0F, 1.0F, 1.0F, item.on() ? -1 : -2130706433);
      } else {
         p.round(s.x + 8.0F, y + 8.0F, 44.0F, 44.0F, 6.0F, -14670803);
         p.icon("layers", s.x + 30.0F, y + 30.0F, 18.0F, -9209206);
      }

      boolean server = item.kind() == LookChoice.Kind.SERVER;
      boolean when = server && item.on();
      float tx = s.x + 62.0F;
      float room = (when ? whenX(s) : arrowsX(s) - 14.0F) - 8.0F - tx;
      MenuKit.mcText(p, MenuKit.mcFit(this.name(item), room, 11.0F), tx, y + 10.0F, 11.0F, item.on() ? -1 : -6250336, false);
      float px = tx;
      if (server) {
         px = tx + (pill(p, "Server pack", tx, y + 40.0F, -6511694) + 6.0F);
      }

      String trouble = this.trouble(item);
      if (trouble != null) {
         pill(p, trouble, px, y + 40.0F, -867219);
      } else if (!server) {
         String note = otherVersion(this.entries.get(item.id()));
         String desc = note != null ? C_49122968.f_33915063 + note : this.entries.get(item.id()).m_29195402();
         List<String> lines = this.f_78495264.f_21497584.m_99776868(desc == null ? "" : desc, MenuKit.mcPixels(room, 10.0F));

         for (int i = 0; i < Math.min(2, lines.size()); i++) {
            MenuKit.mcText(p, lines.get(i), tx, y + 25.0F + i * 12, 10.0F, -8355712, false);
         }
      }

      if (when) {
         float bx = whenX(s);
         boolean hot = over && c.mouseX >= bx && c.mouseX < bx + 124.0F && Math.abs(c.mouseY - (y + 30.0F)) < 14.0F;
         p.round(bx, y + 16.0F, 124.0F, 28.0F, 7.0F, hot ? -14209994 : -14670803);
         p.textCentre(item.whole() ? "Whole recording" : "When recorded", bx + 62.0F, y + 30.0F, 11.5F, 1, item.whole() ? -8285953 : -6511694);
      }

      if (over) {
         this.arrow(c, "chevron-up", arrowsX(s), y + 16.0F, this.cards.indexOf(card) > 0);
         this.arrow(c, "chevron-down", arrowsX(s), y + 60.0F - 16.0F, this.cards.indexOf(card) < this.cards.size() - 1);
      }

      Widgets.drawSwitch(p, switchX(s), y + 20.0F, card.on, card.hover);
   }

   private static String otherVersion(C_53553981 e) {
      C_75889634 about = ((ResourcePackEntryAccessor)e).aetheris$getMetadata();
      int format = about == null ? 1 : about.m_10498517();
      return format == 1 ? null : "Made for " + (format > 1 ? "a newer" : "an older") + " version";
   }

   private static float pill(Paint p, String text, float x, float cy, int color) {
      float w = p.width(text, 10.5F, 1) + 14.0F;
      p.round(x, cy - 9.0F, w, 18.0F, 9.0F, -14670803);
      p.text(text, x + 7.0F, cy, 10.5F, 1, color);
      return w;
   }

   private void arrow(Widgets.Ctx c, String icon, float cxp, float cyp, boolean enabled) {
      Paint p = c.p;
      boolean over = enabled && Math.abs(c.mouseX - cxp) < 12.0F && Math.abs(c.mouseY - cyp) < 12.0F;
      if (over) {
         p.round(cxp - 12.0F, cyp - 12.0F, 24.0F, 24.0F, 6.0F, -14209994);
      }

      p.icon(icon, cxp, cyp, 15.0F, !enabled ? Colors.alpha(-9209206, 0.4F) : (over ? -1512463 : -6511694));
   }

   private void drawShaders(Widgets.Ctx c) {
      Paint p = c.p;
      float x = this.scroll.x + this.scroll.w + 16.0F;
      float w = this.cx + this.cw - x;
      float y = this.cy + 36;
      p.text("Shaders", x + 2.0F, this.cy + 14, 13.0F, 1, -1512463);
      boolean can = Shaders.supported();
      card(c, x, y, w, 142.0F, 0.0F, false);
      String pack = Shaders.selected();
      p.text(p.fit(pack.isEmpty() ? "Off" : pack, w - 32.0F, 14.0F, 1), x + 16.0F, y + 24.0F, 14.0F, 1, can ? -1512463 : -9209206);
      String state = !can
         ? Shaders.unsupported()
         : (!pack.isEmpty() && !Shaders.status.isEmpty() ? Shaders.status : (this.look.shader() == null ? "As for playing" : "For this recording"));
      text(p, state, x + 16.0F, y + 48.0F, w - 32.0F, 2, can ? -6511694 : -867219);
      this.shaders.enabled = can;
      this.shaders.draw(c);
      String mine = "The choice belongs to this recording, also for its videos. Your packs and shaders for playing stay as they are.";
      String all = mine + "\n \nPacks of the server are on while the server had them on. Set one to Whole recording to have it all the time.";
      int most = (int)((this.cy + this.ch - (y + 160.0F)) / 17.0F);
      text(p, MenuKit.lines(p, all, w - 4.0F).size() <= most ? all : mine, x + 2.0F, y + 168.0F, w - 4.0F, most, -9209206);
   }

   private static void text(Paint p, String text, float x, float y, float room, int most, int color) {
      List<String> lines = MenuKit.lines(p, text, room);

      for (int i = 0; i < Math.min(most, lines.size()); i++) {
         p.text(lines.get(i), x, y + i * 17, 12.0F, 0, color);
      }
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      if (!this.shaders.click(mx, my, button) && !this.scroll.mouseDown(mx, my)) {
         if (button == 0 && this.scroll.contains(mx, my)) {
            for (LookScreen.Card card : this.cards) {
               float y = this.scroll.y + card.y - this.scroll.offset;
               if (!(my < y) && !(my >= y + 60.0F)) {
                  LookChoice.Item item = card.item;
                  float bx = whenX(this.scroll);
                  if (Math.abs(mx - arrowsX(this.scroll)) < 12.0F) {
                     this.move(item, my < y + 30.0F ? 1 : -1);
                  } else if (item.kind() == LookChoice.Kind.SERVER && item.on() && mx >= bx && mx < bx + 124.0F) {
                     this.change(() -> this.list.whole(item, !item.whole()));
                  } else {
                     this.change(() -> this.list.toggle(item));
                  }

                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return true;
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
      if (key != 28 && key != 156) {
         return false;
      } else {
         this.onBack();
         return true;
      }
   }

   public List<LookChoice.Item> testItems() {
      List<LookChoice.Item> out = new ArrayList<>();

      for (LookScreen.Card c : this.cards) {
         out.add(c.item);
      }

      return out;
   }

   public boolean testClick(String id, String what) {
      for (LookScreen.Card card : this.cards) {
         if (card.item.id().equals(id)) {
            float x = what.equals("switch") ? switchX(this.scroll) + 10.0F : (what.equals("when") ? whenX(this.scroll) + 10.0F : arrowsX(this.scroll));
            float y = this.scroll.y + card.y - this.scroll.offset + (what.equals("up") ? 16 : (what.equals("down") ? 44 : 30));
            return this.contentClick((int)x, (int)y, 0);
         }
      }

      return false;
   }

   public boolean testButton(String label) {
      List<MenuKit.Btn> all = new ArrayList<>(this.footerLeft);
      all.addAll(this.footerRight);
      all.add(this.shaders);

      for (MenuKit.Btn b : all) {
         if (b.label.equals(label)) {
            return b.click((int)(b.x + b.w / 2.0F), (int)(b.y + b.h / 2.0F), 0);
         }
      }

      return false;
   }

   private static final class Card {
      final LookChoice.Item item;
      float y;
      float hover;
      float on;

      Card(LookChoice.Item item) {
         this.item = item;
         this.on = item.on() ? 1.0F : 0.0F;
      }
   }

   private static final class Server {
      boolean there;
      boolean damaged;
      String name = "";
      BufferedImage image;
      C_66554568 icon;
   }
}
