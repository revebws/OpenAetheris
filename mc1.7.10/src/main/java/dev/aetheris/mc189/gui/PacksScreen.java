package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.mixin.ResourcePackEntryAccessor;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_53553981;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_85740840;

public final class PacksScreen extends MenuScreen {
   static final int PACK_FORMAT = 1;
   private static final int CARD_H = 60;
   private static final int GAP = 6;
   private static final int HEAD = 36;
   private static final int WARN = -867219;
   private final C_02398648 repo;
   private final List<C_53553981> available = new ArrayList<>();
   private final List<C_53553981> chosen = new ArrayList<>();
   private final MenuKit.Scroll left = new MenuKit.Scroll();
   private final MenuKit.Scroll right = new MenuKit.Scroll();
   private final MenuTextures textures = new MenuTextures();
   private C_66554568 defaultIcon;
   private boolean changed;
   private final List<PacksScreen.Card> leftCards = new ArrayList<>();
   private final List<PacksScreen.Card> rightCards = new ArrayList<>();
   private Object lastClicked;
   private long lastClick;

   public PacksScreen(C_85740840 parent) {
      super(parent);
      this.repo = Minecraft.m_20213497().m_21067396();
      this.repo.m_62580839();
      List<C_53553981> all = new ArrayList<>(this.repo.m_08797075());
      all.removeAll(this.repo.m_23972443());
      this.available.addAll(all);
      List<C_53553981> on = new ArrayList<>(this.repo.m_23972443());
      Collections.reverse(on);
      this.chosen.addAll(on);
   }

   @Override
   protected String title() {
      return "Resource packs";
   }

   @Override
   protected int maxWidth() {
      return 1100;
   }

   @Override
   protected void build() {
      this.headerButtons.clear();
      this.footerLeft.clear();
      this.footerRight.clear();
      String query = this.headerField == null ? "" : this.headerField.text;
      this.headerField = new MenuKit.Field("Search packs", "search");
      this.headerField.set(query);
      this.headerField.onChange = s -> this.rebuildCards();
      this.footerLeft.add(new MenuKit.Btn("Open pack folder", "folder-open", 1, () -> MenuKit.openFolder(this.repo.m_08141491())));
      this.footerLeft.add(new MenuKit.Btn("Pack maker", "wand-sparkles", 1, () -> this.f_78495264.m_52715402(new PackMakerScreen(this))));
      this.footerRight.add(new MenuKit.Btn("Done", "check", 0, this::onBack));
      this.rebuildCards();
   }

   @Override
   protected void layout() {
      float colW = (this.cw - 16) / 2.0F;
      this.left.bounds(this.cx, this.cy + 36, colW, this.ch - 36);
      this.right.bounds(this.cx + colW + 16.0F, this.cy + 36, colW, this.ch - 36);
   }

   private void rebuildCards() {
      String q = this.headerField == null ? "" : this.headerField.text.trim().toLowerCase(Locale.ROOT);
      this.leftCards.clear();
      this.rightCards.clear();
      float y = 0.0F;

      for (C_53553981 e : this.available) {
         if (q.isEmpty() || plain(e.m_46157105()).toLowerCase(Locale.ROOT).contains(q) || plain(e.m_29195402()).toLowerCase(Locale.ROOT).contains(q)) {
            PacksScreen.Card c = new PacksScreen.Card(e);
            c.y = y;
            y += 66.0F;
            this.leftCards.add(c);
         }
      }

      this.left.content = Math.max(0.0F, y - 6.0F);
      y = 0.0F;

      for (C_53553981 ex : this.chosen) {
         PacksScreen.Card c = new PacksScreen.Card(ex);
         c.y = y;
         y += 66.0F;
         this.rightCards.add(c);
      }

      PacksScreen.Card def = new PacksScreen.Card(null);
      def.y = y;
      this.rightCards.add(def);
      this.right.content = y + 60.0F;
   }

   private static String plain(String s) {
      String p = C_49122968.m_43649046(s);
      return p == null ? "" : p;
   }

   private void add(C_53553981 e) {
      if (e.m_91401341() != 1) {
         MenuKit.Modal m = new MenuKit.Modal("Different version");
         m.message = "\""
            + plain(e.m_46157105())
            + "\" was made for "
            + (e.m_91401341() > 1 ? "a newer" : "an older")
            + " version of Minecraft and may not look right.";
         m.onCancel = this::closeModal;
         m.button("Cancel", 2, this::closeModal);
         m.button("Use anyway", 0, () -> {
            this.closeModal();
            this.doAdd(e);
         });
         this.showModal(m);
      } else {
         this.doAdd(e);
      }
   }

   private void doAdd(C_53553981 e) {
      this.available.remove(e);
      this.chosen.add(0, e);
      this.changed = true;
      this.rebuildCards();
   }

   private void remove(C_53553981 e) {
      this.chosen.remove(e);
      this.available.add(0, e);
      this.changed = true;
      this.rebuildCards();
   }

   private void shift(C_53553981 e, int by) {
      int i = this.chosen.indexOf(e);
      int j = i + by;
      if (i >= 0 && j >= 0 && j < this.chosen.size()) {
         Collections.swap(this.chosen, i, j);
         this.changed = true;
         this.rebuildCards();
      }
   }

   private void apply() {
      if (this.changed) {
         this.changed = false;
         List<C_53553981> list = new ArrayList<>(this.chosen);
         Collections.reverse(list);
         this.repo.m_59621098(list);
         this.f_78495264.f_58088711.f_07752680.clear();
         List<String> incompatible = Game.incompatiblePacks(this.f_78495264);
         incompatible.clear();

         for (C_53553981 e : list) {
            this.f_78495264.f_58088711.f_07752680.add(e.m_46157105());
            if (e.m_91401341() != 1) {
               incompatible.add(e.m_46157105());
            }
         }

         this.f_78495264.f_58088711.m_18664673();
         this.f_78495264.m_16950819();
      }
   }

   @Override
   protected void onBack() {
      this.apply();
      this.f_78495264.m_52715402(this.parent);
   }

   @Override
   public void m_47002234() {
      super.m_47002234();
      this.textures.free();
      this.defaultIcon = null;
   }

   private int icon(C_53553981 e) {
      if (e == null) {
         if (this.defaultIcon == null) {
            try {
               BufferedImage img = this.repo.f_03305748.m_56983715();
               if (img != null) {
                  this.defaultIcon = this.textures.upload(img);
               }
            } catch (Exception var3) {
            }
         }

         return MenuTextures.glTex(this.defaultIcon);
      } else {
         C_22168528 loc = ((ResourcePackEntryAccessor)e).aetheris$getIcon();
         if (loc == null) {
            e.m_02283218(this.f_78495264.m_65924382());
            loc = ((ResourcePackEntryAccessor)e).aetheris$getIcon();
         }

         return MenuTextures.glTex(loc);
      }
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      this.left.update(c.dt);
      this.right.update(c.dt);
      this.drawColumn(c, this.left, this.leftCards, "Available", this.available.size(), false);
      this.drawColumn(c, this.right, this.rightCards, "Selected", this.chosen.size(), true);
   }

   private void drawColumn(Widgets.Ctx c, MenuKit.Scroll s, List<PacksScreen.Card> cards, String title, int count, boolean selected) {
      Paint p = c.p;
      p.text(title, s.x + 2.0F, this.cy + 14, 13.0F, 1, -1512463);
      float tw = p.width(title, 13.0F, 1);
      p.text(String.valueOf(count), s.x + tw + 10.0F, this.cy + 14, 12.0F, 0, -9209206);
      if (selected) {
         p.textRight("Top wins", s.x + s.w - 2.0F, this.cy + 14, 11.5F, 0, -9209206);
      }

      p.pushClip(s.x - 4.0F, s.y, s.w + 8.0F, s.h);

      for (PacksScreen.Card card : cards) {
         float y = s.y + card.y - s.offset;
         if (!(y > s.y + s.h) && !(y + 60.0F < s.y)) {
            this.drawCard(c, s, card, y, selected);
         }
      }

      if (cards.isEmpty()) {
         boolean searched = this.headerField != null && !this.headerField.text.trim().isEmpty();
         p.textCentre(searched ? "No matching packs" : "Put packs in the pack folder", s.x + s.w / 2.0F, s.y + 40.0F, 12.5F, 0, -9209206);
      }

      p.popClip();
      s.drawBar(c);
   }

   private void drawCard(Widgets.Ctx c, MenuKit.Scroll s, PacksScreen.Card card, float y, boolean selected) {
      Paint p = c.p;
      boolean over = s.contains(c.mouseX, c.mouseY) && c.mouseY >= y && c.mouseY < y + 60.0F;
      card.hover = Anim.approach(card.hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
      card(c, s.x, y, s.w, 60.0F, card.hover, false);
      float ix = s.x + 8.0F;
      float iy = y + 8.0F;
      p.image(this.icon(card.entry), ix, iy, 44.0F, 44.0F, 0.0F, 0.0F, 1.0F, 1.0F, -1);
      boolean overIcon = over && card.entry != null && c.mouseX >= ix && c.mouseX < ix + 44.0F && c.mouseY >= iy && c.mouseY < iy + 44.0F;
      if (overIcon) {
         p.rect(ix, iy, 44.0F, 44.0F, -1610612736);
         p.icon(selected ? "arrow-left" : "arrow-right", ix + 22.0F, iy + 22.0F, 20.0F, -1512463);
      }

      float tx = s.x + 62.0F;
      float room = s.w - 62.0F - (selected && card.entry != null && over ? 56 : 12);
      String name = card.entry == null ? "Default" : card.entry.m_46157105();
      String desc = card.entry == null ? "The default look of Minecraft" : card.entry.m_29195402();
      int format = card.entry == null ? 1 : card.entry.m_91401341();
      MenuKit.mcText(p, MenuKit.mcFit(name, room, 11.0F), tx, y + 10.0F, 11.0F, -1, false);
      if (format != 1) {
         MenuKit.mcText(
            p,
            MenuKit.mcFit(C_49122968.f_33915063 + "Made for " + (format > 1 ? "a newer" : "an older") + " version", room, 10.0F),
            tx,
            y + 26.0F,
            10.0F,
            -867219,
            false
         );
      } else {
         int wide = MenuKit.mcPixels(room, 10.0F);
         if (card.lines == null || card.linesFor != wide) {
            card.lines = this.f_78495264.f_21497584.m_99776868(desc == null ? "" : desc, wide);
            card.linesFor = wide;
         }

         List<String> lines = card.lines;

         for (int i = 0; i < Math.min(2, lines.size()); i++) {
            MenuKit.mcText(p, lines.get(i), tx, y + 25.0F + i * 12, 10.0F, -8355712, false);
         }
      }

      if (selected && card.entry != null && over) {
         float bx = s.x + s.w - 30.0F;
         boolean first = this.chosen.indexOf(card.entry) == 0;
         boolean last = this.chosen.indexOf(card.entry) == this.chosen.size() - 1;
         this.arrow(c, "chevron-up", bx, y + 16.0F, !first);
         this.arrow(c, "chevron-down", bx, y + 60.0F - 16.0F, !last);
      }
   }

   private void arrow(Widgets.Ctx c, String icon, float cxp, float cyp, boolean enabled) {
      Paint p = c.p;
      boolean over = enabled && Math.abs(c.mouseX - cxp) < 12.0F && Math.abs(c.mouseY - cyp) < 12.0F;
      if (over) {
         p.round(cxp - 12.0F, cyp - 12.0F, 24.0F, 24.0F, 6.0F, -14209994);
      }

      p.icon(icon, cxp, cyp, 15.0F, !enabled ? Colors.alpha(-9209206, 0.4F) : (over ? -1512463 : -6511694));
   }

   private PacksScreen.Card cardAt(MenuKit.Scroll s, List<PacksScreen.Card> cards, int mx, int my) {
      if (!s.contains(mx, my)) {
         return null;
      } else {
         float y = my - s.y + s.offset;

         for (PacksScreen.Card c : cards) {
            if (y >= c.y && y < c.y + 60.0F) {
               return c;
            }
         }

         return null;
      }
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      if (this.left.mouseDown(mx, my) || this.right.mouseDown(mx, my)) {
         return true;
      } else if (button != 0) {
         return false;
      } else {
         PacksScreen.Card l = this.cardAt(this.left, this.leftCards, mx, my);
         PacksScreen.Card r = this.cardAt(this.right, this.rightCards, mx, my);
         PacksScreen.Card card = l != null ? l : r;
         if (card != null && card.entry != null) {
            MenuKit.Scroll s = l != null ? this.left : this.right;
            float y = s.y + card.y - s.offset;
            if (r != null) {
               float bx = s.x + s.w - 30.0F;
               if (Math.abs(mx - bx) < 12.0F && Math.abs(my - (y + 16.0F)) < 12.0F) {
                  this.shift(card.entry, -1);
                  return true;
               }

               if (Math.abs(mx - bx) < 12.0F && Math.abs(my - (y + 60.0F - 16.0F)) < 12.0F) {
                  this.shift(card.entry, 1);
                  return true;
               }
            }

            boolean onIcon = mx >= s.x + 8.0F && mx < s.x + 52.0F && my >= y + 8.0F && my < y + 52.0F;
            long now = System.currentTimeMillis();
            if (onIcon || this.lastClicked == card.entry && now - this.lastClick < 300L) {
               this.lastClicked = null;
               if (l != null) {
                  this.add(card.entry);
               } else {
                  this.remove(card.entry);
               }

               return true;
            } else {
               this.lastClicked = card.entry;
               this.lastClick = now;
               return true;
            }
         } else {
            return false;
         }
      }
   }

   @Override
   protected void contentDrag(int mx, int my, int button) {
      this.left.mouseDrag(my);
      this.right.mouseDrag(my);
   }

   @Override
   protected void contentRelease(int mx, int my, int button) {
      this.left.mouseUp();
      this.right.mouseUp();
   }

   @Override
   protected void contentWheel(int mx, int my, int delta) {
      if (this.right.contains(mx, my)) {
         this.right.wheel(delta);
      } else {
         this.left.wheel(delta);
      }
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

   void rescan() {
      this.repo.m_62580839();

      for (C_53553981 e : (Iterable<C_53553981>)this.repo.m_08797075()) {
         if (!this.available.contains(e) && !this.chosen.contains(e)) {
            this.available.add(e);
         }
      }

      this.rebuildCards();
   }

   public int availableCount() {
      return this.available.size();
   }

   public int selectedCount() {
      return this.chosen.size();
   }

   public boolean isChanged() {
      return this.changed;
   }

   private static final class Card {
      final C_53553981 entry;
      float y;
      float hover;
      List<String> lines;
      int linesFor;

      Card(C_53553981 entry) {
         this.entry = entry;
      }
   }
}
