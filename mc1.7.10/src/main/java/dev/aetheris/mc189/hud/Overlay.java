package dev.aetheris.mc189.hud;

import com.google.gson.JsonObject;
import dev.aetheris.core.Module;
import dev.aetheris.hud.GuiScales;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudItem;
import dev.aetheris.hud.OverlayLayout;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.MountBars;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.mixin.GuiIngameTextAccessor;
import dev.aetheris.module.GuiScaleModule;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97595263;

public final class Overlay {
   public static final OverlayLayout LAYOUT = new OverlayLayout();
   public static final Overlay.Hotbar HOTBAR = new Overlay.Hotbar("hotbar");
   private static final int[] NO_POINTS = new int[0];
   public static final Overlay.Part SCOREBOARD = new Overlay.Part("scoreboard", "Scoreboard") {
      private static final int EXAMPLE_LINES = 6;
      private int measuredTick = -1;
      private int textWidth;
      private int lines;

      @Override
      void measure(Minecraft mc, int sw, int sh) {
         C_30593188 o = Overlay.objective(mc);
         int tick = mc.f_28235293.m_76131799();
         if (o == null) {
            this.textWidth = 90;
            this.lines = 6;
            this.measuredTick = -1;
         } else if (tick != this.measuredTick) {
            this.measuredTick = tick;
            this.read(mc.f_21497584, o);
         }

         this.w = this.textWidth + 4;
         this.h = this.lines * 9 + 10;
         this.x = sw - this.textWidth - 5;
         this.y = sh / 2 + this.lines * 9 / 3 - this.h;
      }

      private void read(C_23014920 font, C_30593188 o) {
         C_73166169 board = o.m_41012787();
         List<C_25287165> scores = Overlay.shownScores(o);
         boolean numbers = Features.SCOREBOARD.numbers(Overlay.points(scores));
         this.textWidth = font.m_09235706(o.m_42112106());
         this.lines = scores.size();

         for (C_25287165 s : scores) {
            String text = C_97595263.m_12027240(board.m_42132668(s.m_94164059()), s.m_94164059());
            this.textWidth = Math.max(this.textWidth, font.m_09235706(numbers ? text + ": " + C_49122968.f_40250287 + s.m_68168285() : text));
         }
      }

      @Override
      public boolean isHudEnabled() {
         return Features.SCOREBOARD.shown();
      }

      @Override
      public Module settings() {
         return Features.SCOREBOARD;
      }

      @Override
      boolean shows(Minecraft mc) {
         return Overlay.objective(mc) != null;
      }

      @Override
      public void draw(HudCanvas canvas) {
         if (!this.shows(Minecraft.m_20213497())) {
            canvas.fillRect(0.0F, 0.0F, this.w, 9.0F, Features.SCOREBOARD.background(1610612736));
            canvas.fillRect(0.0F, 9.0F, this.w, this.h, Features.SCOREBOARD.background(1342177280));
            canvas.drawText("Scoreboard", (this.w - canvas.textWidth("Scoreboard")) / 2.0F, 1.0F, -1, false);

            for (int i = 0; i < 6; i++) {
               canvas.drawText("Line " + (i + 1), 2.0F, 10 + i * 9, -1, false);
            }
         }
      }
   };
   public static final Overlay.Part CHAT = new Overlay.Part("chat", "Chat") {
      @Override
      void measure(Minecraft mc, int sw, int sh) {
         C_51094326 chat = mc.f_28235293.m_20387035();
         float scale = chat.m_22474860();
         this.w = (C_45510667.m_16134950(chat.m_55446995() / scale) + 4) * scale;
         this.h = C_51094326.m_58267544(mc.f_58088711.f_23133486) / 9 * 9 * scale;
         this.x = 2.0F;
         this.y = sh - 28.0F - this.h;
      }

      @Override
      float homeY() {
         return this.y - Overlay.chatLift(Minecraft.m_20213497());
      }

      @Override
      public Module settings() {
         return Features.CHAT;
      }

      @Override
      boolean shows(Minecraft mc) {
         return false;
      }

      @Override
      public void draw(HudCanvas canvas) {
         canvas.fillRect(0.0F, 0.0F, this.w, this.h, 805306368);
      }
   };
   public static final Overlay.Part ACTION_BAR = new Overlay.Part("actionbar", "Action bar") {
      @Override
      void measure(Minecraft mc, int sw, int sh) {
         int width = mc.f_21497584.m_09235706(this.shows(mc) ? Overlay.text(mc).aetheris$actionBar() : "Action bar");
         this.w = Math.max(2, width);
         this.h = 9.0F;
         this.x = sw / 2 - width / 2;
         this.y = sh - 72.0F;
      }

      @Override
      float homeY() {
         return this.y - Overlay.actionBarLift(Minecraft.m_20213497());
      }

      @Override
      boolean shows(Minecraft mc) {
         return Overlay.text(mc).aetheris$actionBarTicks() > 0;
      }

      @Override
      public void draw(HudCanvas canvas) {
         if (!this.shows(Minecraft.m_20213497())) {
            canvas.drawText("Action bar", 0.0F, 0.0F, -1, false);
         }
      }
   };
   public static final Overlay.Part TITLE = new Overlay.Part("title", "Title") {
      @Override
      void measure(Minecraft mc, int sw, int sh) {
         boolean on = this.shows(mc);
         C_23014920 font = mc.f_21497584;
         float k = Features.TITLES.scale(1.0F);
         int title = font.m_09235706(on ? Game.title(mc) : "Title");
         int subtitle = font.m_09235706(on ? Game.subtitle(mc) : "Subtitle");
         this.w = Math.max(20.0F, Math.max(title * Features.TITLES.scale(4.0F, title, sw), subtitle * Features.TITLES.scale(2.0F, subtitle, sw)));
         this.h = 68.0F * k;
         this.x = Features.TITLES.x(sw / 2, sw) - this.w / 2.0F;
         this.y = Features.TITLES.y(sh / 2, sh) - 40.0F * k;
      }

      @Override
      public boolean isHudEnabled() {
         return Features.TITLES.title() || Features.TITLES.subtitle();
      }

      @Override
      public Module settings() {
         return Features.TITLES;
      }

      @Override
      boolean shows(Minecraft mc) {
         return Game.titleTicks(mc) > 0;
      }

      @Override
      public void draw(HudCanvas canvas) {
         if (!this.shows(Minecraft.m_20213497())) {
            float k = Features.TITLES.scale(1.0F);
            if (Features.TITLES.title()) {
               this.line(canvas, "Title", 4.0F * k, 0.0F);
            }

            if (Features.TITLES.subtitle()) {
               this.line(canvas, "Subtitle", 2.0F * k, 50.0F * k);
            }
         }
      }

      private void line(HudCanvas canvas, String text, float scale, float top) {
         GlStateManager.pushMatrix();
         GlStateManager.translate(this.w / 2.0F, top, 0.0F);
         GlStateManager.scale(scale, scale, 1.0F);
         canvas.drawText(text, -canvas.textWidth(text) / 2.0F, 0.0F, -1862270977, true);
         GlStateManager.popMatrix();
      }
   };
   public static final List<Overlay.Part> PARTS = List.of(HOTBAR, ACTION_BAR, SCOREBOARD, CHAT);

   private static List<C_25287165> shownScores(C_30593188 o) {
      return Game.sidebarRows(o.m_41012787().m_58722273(o));
   }

   private static int[] points(List<C_25287165> scores) {
      int[] points = new int[scores.size()];

      for (int i = 0; i < points.length; i++) {
         points[i] = scores.get(i).m_68168285();
      }

      return points;
   }

   public static boolean sidebarNumbers(C_30593188 o) {
      return Features.SCOREBOARD.numbers(Features.SCOREBOARD.keepsScores() ? points(shownScores(o)) : NO_POINTS);
   }

   private Overlay() {
   }

   private static GuiIngameTextAccessor text(Minecraft mc) {
      return (GuiIngameTextAccessor)mc.f_28235293;
   }

   private static C_30593188 objective(Minecraft mc) {
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         C_73166169 board = mc.f_26407825.m_63054104();
         C_97595263 team = board.m_42132668(mc.f_28396371.m_98997855());
         C_30593188 own = team == null ? null : Game.sidebar(board, team);
         return own != null ? own : board.m_63794212(1);
      } else {
         return null;
      }
   }

   public static float actionBarLift(Minecraft mc) {
      boolean bars = mc.f_17639899 == null || mc.f_17639899.m_20190380();
      return ACTION_BAR.isMoved() ? 0.0F : HOTBAR.lift(mc, bars ? 59.0F + MountBars.textsUp(mc) : 45.0F, 59.0F);
   }

   public static float chatLift(Minecraft mc) {
      if (CHAT.isMoved()) {
         return 0.0F;
      } else {
         float lift = HOTBAR.lift(mc, 22.0F, 22.0F);
         if (lift == 0.0F) {
            return 0.0F;
         } else {
            C_51094326 chat = mc.f_28235293.m_20387035();
            int sw = AetherisClient.hud().resolution(mc).m_39119333();
            return sw / 2 - 91.0F * Features.GUI_SCALE.hotbarRatio() < 2 + chat.m_55446995() + 4.0F * chat.m_22474860() ? lift : 0.0F;
         }
      }
   }

   public static float chatShift(Minecraft mc) {
      C_51094326 chat = mc.f_28235293.m_20387035();
      HudElement e = CHAT.getElement();
      float sh = AetherisClient.hud().resolution(mc).m_16103615();
      float tall = chat.m_81289727() * 9 * chat.m_22474860() * e.getScale();
      return Math.max(0.0F, Math.min(tall, sh - 16.0F) - (e.top(sh) + e.scaledHeight()));
   }

   public static int chatMouseX(Minecraft mc, int mouseX) {
      if (!CHAT.isMoved()) {
         return mouseX;
      } else {
         ScaledResolution screen = AetherisClient.hud().resolution(mc);
         HudElement e = CHAT.getElement();
         float at = (float)mouseX / screen.m_51467571() - e.left(screen.m_39119333());
         return Math.round((at / e.getScale() + CHAT.x) * screen.m_51467571());
      }
   }

   public static int chatMouseY(Minecraft mc, int mouseY) {
      ScaledResolution screen = AetherisClient.hud().resolution(mc);
      if (!CHAT.isMoved()) {
         return mouseY - Math.round(chatLift(mc) * screen.m_51467571());
      } else {
         HudElement e = CHAT.getElement();
         float sh = screen.m_16103615();
         float at = sh - (float)mouseY / screen.m_51467571() - chatShift(mc) - e.top(sh);
         return Math.round((sh - (at / e.getScale() + CHAT.y)) * screen.m_51467571());
      }
   }

   public static class Hotbar extends Overlay.Part {
      private static final float WIDTH = 182.0F;
      private static final float TALL = 49.0F;
      private static final float SLOTS = 22.0F;
      private static final C_22168528 WIDGETS = new C_22168528("textures/gui/widgets.png");
      private float homeX;
      private float homeY;
      private float size = 1.0F;
      private int screenW;
      private int screenH;
      private int windowW;
      private int windowH;

      Hotbar(String id) {
         super(id, "Hotbar", false);
      }

      GuiScaleModule scales() {
         return Features.GUI_SCALE;
      }

      @Override
      void measure(Minecraft mc, int sw, int sh) {
         this.measure(sw, sh, mc.f_17639899 == null || mc.f_17639899.m_20190380(), mc.f_31800787, mc.f_74192110);
      }

      final void measure(int sw, int sh, boolean bars, int width, int height) {
         this.screenW = sw;
         this.screenH = sh;
         this.windowW = width;
         this.windowH = height;
         this.w = 182.0F;
         this.h = bars ? 49.0F : 22.0F;
         this.x = sw / 2 - 91;
         this.y = sh - this.h;
         this.settle();
      }

      private void settle() {
         GuiScaleModule scales = this.scales();
         this.homeX = this.x;
         this.homeY = this.y;
         this.size = 1.0F;
         if (scales.isEnabled()) {
            double game = scales.gameScale();
            double s = scales.hotbar.scale();
            if (s != game) {
               this.size = (float)(s / game);
               this.homeX = (float)((GuiScales.hotbarMiddle(this.windowW, s) - 91.0 * s) / game);
               this.homeY = (float)((GuiScales.hotbarBottom(this.windowH, s) - this.h * s) / game);
            }
         }
      }

      @Override
      float homeX() {
         return this.homeX;
      }

      @Override
      float homeY() {
         return this.homeY;
      }

      @Override
      float size() {
         return this.size;
      }

      @Override
      void fit(HudElement e) {
         super.fit(e);
         e.followScale(this.size);
      }

      @Override
      boolean scaled(HudElement e) {
         return false;
      }

      @Override
      boolean shows(Minecraft mc) {
         return mc.f_26407825 != null;
      }

      @Override
      public void draw(HudCanvas canvas) {
         Minecraft mc = Minecraft.m_20213497();
         if (!this.shows(mc)) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            int slots = 27;
            mc.m_65924382().m_69671809(WIDGETS);
            mc.f_28235293.m_66359748(0, slots, 0, 0, 182, 22);
            mc.f_28235293.m_66359748(-1, slots - 1, 0, 22, 24, 22);
            mc.m_65924382().m_69671809(C_29058632.f_01232700);
            mc.f_28235293.m_66359748(0, slots - 7, 0, 64, 182, 5);

            for (int i = 0; i < 10; i++) {
               for (int full = 0; full <= 36; full += 36) {
                  mc.f_28235293.m_66359748(i * 8, slots - 17, 16 + full, 0, 9, 9);
                  mc.f_28235293.m_66359748(173 - i * 8, slots - 17, 16 + full, 27, 9, 9);
               }
            }
         }
      }

      @Override
      public Module settings() {
         return this.scales();
      }

      @Override
      public String label() {
         return this.scales().isEnabled() ? super.label() + "  " + this.scales().getName() + " on" : super.label();
      }

      @Override
      public boolean growsInPlace() {
         return !this.isMoved();
      }

      @Override
      public void dragCorner(float toX, float toY) {
         float middle = this.homeX + this.w * this.size / 2.0F;
         float bottom = this.homeY + this.h * this.size;
         this.setScale(Math.max(Math.abs(toX - middle) / (this.w / 2.0F), (bottom - toY) / this.h));
      }

      @Override
      public void setScale(float scale) {
         this.scales().setHotbarRatio(scale);
         this.resized();
      }

      @Override
      public void stepScale(int direction, boolean fine) {
         this.scales().stepHotbar(direction, fine);
         this.resized();
      }

      private void resized() {
         this.settle();
         this.follow(this.screenW, this.screenH);
      }

      @Override
      public void resetLayout() {
         this.scales().resetHotbar();
         super.resetLayout();
      }

      @Override
      public JsonObject savePlace() {
         JsonObject place = super.savePlace();
         place.remove("scale");
         JsonObject scales = new JsonObject();
         this.scales().save(scales);
         scales.remove("favorite");
         place.add("guiScale", scales);
         return place;
      }

      @Override
      public void restorePlace(JsonObject place) {
         this.scales().apply(place.getAsJsonObject("guiScale"));
         super.restorePlace(place);
      }

      public boolean beginPart() {
         if (!this.isMoved() && !this.scales().isEnabled()) {
            return false;
         } else {
            Minecraft mc = Minecraft.m_20213497();
            ScaledResolution screen = AetherisClient.hud().resolution(mc);
            this.measure(mc, screen.m_39119333(), screen.m_16103615());
            float left = this.homeX;
            float top = this.homeY;
            if (this.isMoved()) {
               HudElement e = this.getElement();
               this.fit(e);
               left = e.left(screen.m_39119333());
               top = e.top(screen.m_16103615());
            } else if (this.size == 1.0F) {
               return false;
            }

            GlStateManager.matrixMode(5889);
            GlStateManager.pushMatrix();
            int pixels = screen.m_51467571();
            float in = (float)GuiScales.inward(this.size * pixels) / pixels;
            GlStateManager.translate(left - this.size * this.x - in, top - this.size * this.y - in, 0.0F);
            GlStateManager.scale(this.size, this.size, 1.0F);
            GlStateManager.matrixMode(5888);
            return true;
         }
      }

      public void endPart() {
         GlStateManager.matrixMode(5889);
         GlStateManager.popMatrix();
         GlStateManager.matrixMode(5888);
      }

      private float lift(Minecraft mc, float reach, float above) {
         float up = this.isMoved() ? 0.0F : reach * this.scales().hotbarRatio() - above;
         if (up <= 0.0F) {
            return 0.0F;
         } else {
            int pixels = AetherisClient.hud().resolution(mc).m_51467571();
            return (float)Math.ceil(up * pixels) / pixels;
         }
      }
   }

   public abstract static class Part implements HudItem {
      private final String name;
      private final OverlayLayout.Part layout;
      protected float x;
      protected float y;
      protected float w = 1.0F;
      protected float h = 1.0F;
      private float setLeft = Float.NaN;
      private float setTop = Float.NaN;
      private int setWidth;
      private int setHeight;
      private int setRevision;

      Part(String id, String name) {
         this(id, name, true);
      }

      Part(String id, String name, boolean sized) {
         this.layout = Overlay.LAYOUT.add(id, sized);
         this.name = name;
      }

      @Override
      public final String getName() {
         return this.name;
      }

      @Override
      public final HudElement getElement() {
         return this.layout.getElement();
      }

      public final boolean isMoved() {
         return this.layout.isMoved();
      }

      abstract void measure(Minecraft var1, int var2, int var3);

      float homeX() {
         return this.x;
      }

      float homeY() {
         return this.y;
      }

      float size() {
         return 1.0F;
      }

      abstract boolean shows(Minecraft var1);

      @Override
      public boolean isHudEnabled() {
         return true;
      }

      @Override
      public Module settings() {
         return null;
      }

      @Override
      public final boolean attracts() {
         return this.isMoved();
      }

      public final float[] place(Minecraft mc, int sw, int sh) {
         this.measure(mc, sw, sh);
         if (!this.layout.isMoved()) {
            return new float[]{this.homeX(), this.homeY(), this.w * this.size(), this.h * this.size()};
         } else {
            HudElement e = this.getElement();
            this.fit(e);
            return new float[]{e.left(sw), e.top(sh), e.scaledWidth(), e.scaledHeight()};
         }
      }

      @Override
      public final void update(HudCanvas canvas) {
         Minecraft mc = Minecraft.m_20213497();
         ScaledResolution screen = AetherisClient.hud().resolution(mc);
         int sw = screen.m_39119333();
         int sh = screen.m_16103615();
         this.measure(mc, sw, sh);
         this.follow(sw, sh);
      }

      void fit(HudElement e) {
         e.setSize(this.w, this.h);
      }

      final void follow(int sw, int sh) {
         HudElement e = this.getElement();
         if (this.setRevision != Overlay.LAYOUT.revision()) {
            this.setRevision = Overlay.LAYOUT.revision();
            this.forget();
         }

         boolean resized = sw != this.setWidth || sh != this.setHeight;
         if (!this.layout.isMoved()
            && !resized
            && !Float.isNaN(this.setTop)
            && (Math.abs(e.left(sw) - this.setLeft) > 0.01F || Math.abs(e.top(sh) - this.setTop) > 0.01F || this.scaled(e))) {
            this.layout.setMoved(true);
         }

         this.fit(e);
         if (!this.layout.isMoved()) {
            e.reset();
            e.followScale(this.size());
            e.placeAt(this.homeX(), this.homeY(), sw, sh);
            this.setLeft = e.left(sw);
            this.setTop = e.top(sh);
            this.setWidth = sw;
            this.setHeight = sh;
         }
      }

      boolean scaled(HudElement e) {
         return e.getScale() != 1.0F;
      }

      public final void forget() {
         this.setLeft = this.setTop = Float.NaN;
      }

      @Override
      public final void layoutChanged() {
         this.update(null);
         Overlay.LAYOUT.changed();
      }

      @Override
      public void resetLayout() {
         this.toGame();
      }

      private void toGame() {
         this.layout.setMoved(false);
         this.forget();
         Overlay.LAYOUT.changed();
      }

      @Override
      public JsonObject savePlace() {
         JsonObject place = this.layout.isMoved() ? HudItem.super.savePlace() : new JsonObject();
         place.addProperty("moved", this.layout.isMoved());
         return place;
      }

      @Override
      public void restorePlace(JsonObject place) {
         if (!place.get("moved").getAsBoolean()) {
            this.toGame();
         } else {
            this.getElement().load(place);
            this.layout.setMoved(true);
            Overlay.LAYOUT.changed();
         }
      }

      public final void begin(float originX, float originY) {
         GlStateManager.pushMatrix();
         this.map(originX, originY, originX, originY);
      }

      public final void end() {
         GlStateManager.popMatrix();
      }

      public final void place(float px, float py) {
         this.map(px, py, 0.0F, 0.0F);
      }

      private void map(float px, float py, float originX, float originY) {
         Minecraft mc = Minecraft.m_20213497();
         ScaledResolution screen = AetherisClient.hud().resolution(mc);
         this.measure(mc, screen.m_39119333(), screen.m_16103615());
         HudElement e = this.getElement();
         this.fit(e);
         float s = e.getScale();
         GlStateManager.translate(e.left(screen.m_39119333()) + s * (px - this.x) - originX, e.top(screen.m_16103615()) + s * (py - this.y) - originY, 0.0F);
         GlStateManager.scale(s, s, 1.0F);
      }
   }
}
