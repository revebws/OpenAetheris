package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.account.SkinTextures;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Mouse;

public final class MainMenuAccounts {
   private static final int MARGIN = 12;
   private static final int CHIP_W = 236;
   private static final int CHIP_H = 38;
   private static final int BUTTON_H = 34;
   private static final int PANEL_W = 380;
   private static final int PAD = 8;
   private static final int SPACE = 6;
   private static final Minecraft mc = Minecraft.m_20213497();
   private static final Widgets.Ctx ctx = new Widgets.Ctx();
   private static final RowList list = new RowList();
   private static AccountPages pages;
   private static C_85740840 owner;
   private static boolean open;
   private static int built = Integer.MIN_VALUE;
   private static long lastNanos = System.nanoTime();
   private static float openT;
   private static float chipHover;
   private static float uiScale = 1.0F;
   private static int ownW = 1;
   private static int ownH = 1;
   private static final MainMenuAccounts.Link[] LINKS = Stream.of(
         new MainMenuAccounts.Link("Skin", "shirt", menu -> new SkinScreen(menu, pages())),
         new MainMenuAccounts.Link("Recordings", "film", menu -> new AetherisScreen(menu, AetherisScreen.Page.RECORDINGS)),
         new MainMenuAccounts.Link("Client", "sliders-horizontal", AetherisScreen::new)
      )
      .filter(l -> true)
      .toArray(MainMenuAccounts.Link[]::new);

   private MainMenuAccounts() {
   }

   private static int links() {
      return owner instanceof TitleScreen ? 1 : LINKS.length;
   }

   private static AccountPages pages() {
      if (pages == null) {
         pages = new AccountPages();
      }

      return pages;
   }

   public static void init(C_85740840 menu) {
      if (menu != owner) {
         owner = menu;
         open = false;
         openT = 0.0F;
         list.blurAll();
      }

      measure();
   }

   private static void measure() {
      uiScale = ScaledScreen.scaleFor(mc.f_31800787, mc.f_74192110);
      ownW = (int)Math.ceil(mc.f_31800787 / uiScale);
      ownH = (int)Math.ceil(mc.f_74192110 / uiScale);
   }

   private static int panelY() {
      return 56;
   }

   private static int panelW() {
      return Math.min(380, ownW - 24);
   }

   private static int panelH() {
      int room = ownH - panelY() - links() * 40 - 12;
      return Math.max(60, Math.min(list.contentHeight() + 16, room));
   }

   private static float linkY(int i) {
      return 56.0F + openT * (panelH() + 6) + i * 40;
   }

   private static boolean inChip(int x, int y) {
      return x >= 12 && x < 248 && y >= 12 && y < 50;
   }

   private static int linkAt(int x, int y) {
      for (int i = 0; i < links(); i++) {
         float top = linkY(i);
         if (x >= 12 && x < 248 && y >= top && y < top + 34.0F) {
            return i;
         }
      }

      return -1;
   }

   private static boolean inPanel(int x, int y) {
      return open && x >= 12 && x < 12 + panelW() && y >= panelY() && y < panelY() + panelH();
   }

   private static void rebuild() {
      AccountPages ap = pages();
      if (ap.version() != built) {
         List<Widgets.Widget> rows = new ArrayList<>();
         ap.buildAccounts(rows);
         list.set(rows, built != Integer.MIN_VALUE);
         built = ap.version();
      }
   }

   private static void setOpen(boolean value) {
      open = value;
      if (open) {
         built = Integer.MIN_VALUE;
         rebuild();
      } else {
         list.blurAll();
      }
   }

   public static void draw(C_85740840 menu) {
      if (menu != owner) {
         init(menu);
      }

      measure();
      if (open) {
         rebuild();
      }

      long now = System.nanoTime();
      float dt = Math.min(0.1F, (float)(now - lastNanos) / 1.0E9F);
      lastNanos = now;
      int mx = ScaledScreen.virtualMouseX >= 0 ? ScaledScreen.virtualMouseX : Mouse.getX();
      int my = ScaledScreen.virtualMouseY >= 0 ? ScaledScreen.virtualMouseY : Mouse.getY();
      mx = mx * ownW / mc.f_31800787;
      my = ownH - my * ownH / mc.f_74192110 - 1;
      openT = Anim.approach(openT, open ? 1.0F : 0.0F, dt, 16.0F);
      if (Math.abs(openT - (open ? 1.0F : 0.0F)) < 0.01F) {
         openT = open ? 1.0F : 0.0F;
      }

      int hudFactor = new ScaledResolution(mc).m_51467571();
      float k = uiScale / hudFactor;
      GlStateManager.pushMatrix();
      GlStateManager.scale(k, k, 1.0F);
      Paint p = Paint.get();
      p.begin(uiScale);
      ctx.p = p;
      ctx.dt = dt;
      ctx.mouseX = mx;
      ctx.mouseY = my;
      ctx.now = now;
      drawChip(p, dt, mx, my);
      if (openT > 0.01F) {
         int px = 12;
         int py = panelY();
         int pw = panelW();
         int ph = panelH();
         p.setAlpha(openT);
         p.setOffset(0.0F, (1.0F - openT) * -8.0F);
         p.shadow(px, py, pw, ph, 12.0F, 24.0F, -1711276032);
         p.round(px, py, pw, ph, 12.0F, -99873261);
         p.stroke(px, py, pw, ph, 12.0F, 1.0F, 620756991);
         list.bounds(px + 8, py + 8, pw - 16, ph - 16);
         list.draw(ctx, open && inPanel(mx, my), -99873261);
         p.setOffset(0.0F, 0.0F);
         p.setAlpha(1.0F);
      }

      int under = linkAt(mx, my);

      for (int i = 0; i < links(); i++) {
         drawLink(p, LINKS[i], linkY(i), i == under, dt);
      }

      p.flush();
      GlStateManager.popMatrix();
      Draw.endOverlay();
   }

   private static void drawChip(Paint p, float dt, int mx, int my) {
      int x = 12;
      int y = 12;
      chipHover = Anim.approach(chipHover, inChip(mx, my) ? 1.0F : 0.0F, dt, 18.0F);
      p.shadow(x, y, 236.0F, 38.0F, 10.0F, 14.0F, 1610612736);
      p.round(x, y, 236.0F, 38.0F, 10.0F, Colors.mix(-15394785, -14209994, Math.max(chipHover, openT * 0.6F)));
      p.stroke(x, y, 236.0F, 38.0F, 10.0F, 1.0F, open ? Colors.alpha(-9667073, 0.8F) : 620756991);
      float cy = y + 19.0F;
      p.round(x + 8, cy - 12.0F, 24.0F, 24.0F, 6.0F, -14670803);
      AccountPages.head(p, SkinTextures.session(), x + 10, cy - 10.0F, 20.0F, -1);
      String name = mc.m_69521290().m_46001946();
      p.text(p.fit(name, 160.0F, 13.5F, 1), x + 42, cy, 13.5F, 1, -1512463);
      p.icon(open ? "chevron-up" : "chevron-down", x + 236 - 20, cy, 15.0F, Colors.mix(-6511694, -1512463, chipHover));
   }

   private static void drawLink(Paint p, MainMenuAccounts.Link link, float y, boolean under, float dt) {
      int x = 12;
      link.hover = Anim.approach(link.hover, under ? 1.0F : 0.0F, dt, 18.0F);
      p.shadow(x, y, 236.0F, 34.0F, 10.0F, 14.0F, 1610612736);
      p.round(x, y, 236.0F, 34.0F, 10.0F, Colors.mix(-15394785, -14209994, link.hover));
      p.stroke(x, y, 236.0F, 34.0F, 10.0F, 1.0F, 620756991);
      float cy = y + 17.0F;
      p.icon(link.icon, x + 20, cy, 15.0F, -1512463);
      p.text(link.label, x + 42, cy, 13.0F, 1, -1512463);
      p.icon("chevron-right", x + 236 - 20, cy, 15.0F, Colors.mix(-9209206, -1512463, link.hover));
   }

   private static int ownX(C_85740840 menu, int vanillaX) {
      return vanillaX * ownW / Math.max(1, menu.f_05230747);
   }

   private static int ownY(C_85740840 menu, int vanillaY) {
      return vanillaY * ownH / Math.max(1, menu.f_07021018);
   }

   public static boolean mouseClicked(C_85740840 menu, int vanillaX, int vanillaY, int button) {
      measure();
      int x = ownX(menu, vanillaX);
      int y = ownY(menu, vanillaY);
      if (inChip(x, y)) {
         if (button == 0) {
            setOpen(!open);
         }

         return true;
      } else {
         int link = linkAt(x, y);
         if (link >= 0) {
            if (button == 0) {
               setOpen(false);
               mc.m_52715402(LINKS[link].opens.apply(menu));
            }

            return true;
         } else if (inPanel(x, y)) {
            list.bounds(20, panelY() + 8, panelW() - 16, panelH() - 16);
            list.mouseDown(x, y, button);
            return true;
         } else {
            if (open) {
               setOpen(false);
            }

            return false;
         }
      }
   }

   public static void mouseReleased() {
      list.mouseUp();
   }

   public static void wheel(int delta) {
      if (open) {
         list.wheel(delta);
      }
   }

   public static boolean keyTyped(char ch, int key) {
      if (!open) {
         return false;
      } else if (list.keyTyped(ch, key)) {
         return true;
      } else if (key == 1) {
         setOpen(false);
         return true;
      } else {
         return false;
      }
   }

   public static void closed() {
      list.blurAll();
   }

   public static boolean isOpen() {
      return open;
   }

   public static int[] chipPoint(C_85740840 menu) {
      return vanilla(menu, 130, 31);
   }

   public static int[] linkPoint(C_85740840 menu, String label) {
      for (int i = 0; i < links(); i++) {
         if (LINKS[i].label.equals(label)) {
            return vanilla(menu, 130, Math.round(linkY(i) + 17.0F));
         }
      }

      return null;
   }

   public static int[] usePoint(C_85740840 menu, String name) {
      AccountPages.AccountRow r = pages().accountRow(name);
      return r != null && list.rows().contains(r) ? vanilla(menu, r.usePoint()[0], r.usePoint()[1]) : null;
   }

   public static int[] removePoint(C_85740840 menu, String name) {
      AccountPages.AccountRow r = pages().accountRow(name);
      return r != null && list.rows().contains(r) ? vanilla(menu, r.removePoint()[0], r.removePoint()[1]) : null;
   }

   public static void addOfflineAccount(String name) {
      pages().offlineRow().submit(name);
   }

   private static int[] vanilla(C_85740840 menu, int x, int y) {
      measure();
      return new int[]{(int)Math.ceil((x + 0.5) * menu.f_05230747 / ownW), (int)Math.ceil((y + 0.5) * menu.f_07021018 / ownH)};
   }

   private static final class Link {
      final String label;
      final String icon;
      final UnaryOperator<C_85740840> opens;
      float hover;

      Link(String label, String icon, UnaryOperator<C_85740840> opens) {
         this.label = label;
         this.icon = icon;
         this.opens = opens;
      }
   }
}
