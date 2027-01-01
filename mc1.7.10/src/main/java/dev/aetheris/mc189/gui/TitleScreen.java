package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_43588014;
import net.minecraft.unmapped.C_79360482;
import net.minecraft.unmapped.C_80955943;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_88528069;
import net.minecraft.unmapped.C_95462098;
import org.lwjgl.input.Mouse;

public final class TitleScreen extends C_95462098 {
   private static final long OPEN_NS = 420000000L;
   private static final int COLUMN = 320;
   private final Widgets.Ctx ctx = new Widgets.Ctx();
   private final List<MenuKit.Btn> main = new ArrayList<>();
   private final List<MenuKit.Btn> corner = new ArrayList<>();
   private float uiScale = 1.0F;
   private long lastNanos = System.nanoTime();
   private final long opened = System.nanoTime();
   private float logoY;

   @Override
   public void m_55923303(Minecraft mc, int scaledW, int scaledH) {
      this.uiScale = ScaledScreen.scaleFor(mc.f_31800787, mc.f_74192110);
      super.m_55923303(mc, (int)Math.ceil(mc.f_31800787 / this.uiScale), (int)Math.ceil(mc.f_74192110 / this.uiScale));
   }

   @Override
   public void m_41805697() {
      this.main.clear();
      this.corner.clear();
      this.main.add(new MenuKit.Btn("Singleplayer", "user", 1, () -> this.f_78495264.m_52715402(new C_43588014(this))));
      this.main.add(new MenuKit.Btn("Multiplayer", "users", 1, () -> this.f_78495264.m_52715402(new C_84978437(this))));
      this.main.add(new MenuKit.Btn("Recordings", "film", 1, () -> this.f_78495264.m_52715402(new AetherisScreen(this, AetherisScreen.Page.RECORDINGS))));
      this.main.add(new MenuKit.Btn("Options", "settings-2", 1, () -> this.f_78495264.m_52715402(new C_88528069(this, this.f_78495264.f_58088711))));
      this.main.add(new MenuKit.Btn("Client", "sliders-horizontal", 1, () -> this.f_78495264.m_52715402(AetherisScreen.reopen(this))));
      MenuKit.Btn packs = new MenuKit.Btn("", "layers", 2, () -> this.f_78495264.m_52715402(new C_80955943(this)));
      packs.tip = "Resource packs";
      MenuKit.Btn language = new MenuKit.Btn(
         "", "languages", 2, () -> this.f_78495264.m_52715402(new C_79360482(this, this.f_78495264.f_58088711, this.f_78495264.m_38958848()))
      );
      language.tip = "Language";
      MenuKit.Btn quit = new MenuKit.Btn("", "power", 2, this.f_78495264::m_12353564);
      quit.tip = "Quit game";
      this.corner.add(packs);
      this.corner.add(language);
      this.corner.add(quit);
      this.layout();
      MainMenuAccounts.init(this);
   }

   private void layout() {
      int rows = this.main.size() - 2;
      float total = 94 + rows * 54 + 44;
      float top = Math.max(110.0F, (this.f_07021018 - total) / 2.0F - 20.0F);
      this.logoY = top;
      float x = (this.f_05230747 - 320) / 2.0F;
      float y = top + 64.0F + 30.0F;

      for (int i = 0; i < rows; i++) {
         this.main.get(i).at(x, y, 320.0F, 44.0F);
         y += 54.0F;
      }

      float half = 155.0F;
      this.main.get(rows).at(x, y, half, 44.0F);
      this.main.get(rows + 1).at(x + half + 10.0F, y, half, 44.0F);
      float cx = this.f_05230747 - 16 - 38;

      for (int i = this.corner.size() - 1; i >= 0; i--) {
         this.corner.get(i).at(cx, 16.0F, 38.0F, 38.0F);
         cx -= 44.0F;
      }
   }

   @Override
   public void m_53520780() {
      Panorama.tick();
      if (!MenuSwap.title()) {
         this.f_78495264.m_52715402(new C_95462098());
      }
   }

   @Override
   public boolean m_94022149() {
      return false;
   }

   @Override
   public void m_93956703(int vanillaMouseX, int vanillaMouseY, float partialTicks) {
      int ex = ScaledScreen.virtualMouseX >= 0 ? ScaledScreen.virtualMouseX : Mouse.getX();
      int ey = ScaledScreen.virtualMouseY >= 0 ? ScaledScreen.virtualMouseY : Mouse.getY();
      int mx = ex * this.f_05230747 / this.f_78495264.f_31800787;
      int my = this.f_07021018 - ey * this.f_07021018 / this.f_78495264.f_74192110 - 1;
      float k = this.uiScale / new ScaledResolution(this.f_78495264).m_51467571();
      GlStateManager.pushMatrix();
      GlStateManager.scale(k, k, 1.0F);
      this.render(mx, my, partialTicks);
      GlStateManager.popMatrix();
      MainMenuAccounts.draw(this);
   }

   private void render(int mx, int my, float partialTicks) {
      long now = System.nanoTime();
      float dt = Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
      this.lastNanos = now;
      Panorama.drawTitle(this.f_78495264, mx, my, partialTicks, this.f_05230747, this.f_07021018, -1727526386);
      float ink = Panorama.bright();
      Paint p = Paint.get();
      p.begin(this.uiScale);
      this.ctx.p = p;
      this.ctx.dt = dt;
      this.ctx.now = now;
      this.ctx.mouseX = MainMenuAccounts.isOpen() ? -10000 : mx;
      this.ctx.mouseY = my;
      float t = Math.min(1.0F, (float)(now - this.opened) / 4.2E8F);
      int low = Math.round(140.0F * Panorama.shaded()) << 24 | 527381;
      p.gradient(0.0F, this.f_07021018 - 84, this.f_05230747, 84.0F, 527381, 527381, low, low);
      float logoT = Widgets.ease(Math.min(1.0F, t * 1.6F));
      p.setAlpha(logoT);
      p.setOffset(0.0F, (1.0F - logoT) * 12.0F);
      float word = p.width("Aetheris", 34.0F, 1);
      float lx = (this.f_05230747 - (72.0F + word)) / 2.0F;
      p.logo(lx, this.logoY, 56.0F, Colors.mix(-5983489, -11903008, ink), Colors.mix(-9929729, -13680204, ink));
      p.text("Aetheris", lx + 72.0F, this.logoY + 30.0F, 34.0F, 1, Colors.mix(-1512463, -16051422, ink));

      for (int i = 0; i < this.main.size(); i++) {
         float bt = Widgets.ease(Math.max(0.0F, Math.min(1.0F, (t - 0.12F - i * 0.06F) * 2.2F)));
         p.setAlpha(bt);
         p.setOffset(0.0F, (1.0F - bt) * 10.0F);
         this.main.get(i).draw(this.ctx);
      }

      p.setOffset(0.0F, 0.0F);
      p.setAlpha(Widgets.ease(t));
      MenuKit.Btn tipFor = null;

      for (MenuKit.Btn b : this.corner) {
         b.ink = ink;
         b.draw(this.ctx);
         if (b.contains(this.ctx.mouseX, this.ctx.mouseY)) {
            tipFor = b;
         }
      }

      p.text("Aetheris " + AetherisClient.VERSION + "   Minecraft 1.8.9", 16.0F, this.f_07021018 - 16, 11.5F, 0, -6511694);
      p.textRight("Copyright Mojang AB. Do not distribute!", this.f_05230747 - 16, this.f_07021018 - 16, 11.5F, 0, -6511694);
      if (tipFor != null && tipFor.tip != null) {
         float tw = p.width(tipFor.tip, 11.5F, 0) + 20.0F;
         float tx = Math.min(this.f_05230747 - 12 - tw, tipFor.x + tipFor.w / 2.0F - tw / 2.0F);
         float ty = tipFor.y + tipFor.h + 8.0F;
         p.round(tx, ty, tw, 26.0F, 7.0F, -14670803);
         p.stroke(tx, ty, tw, 26.0F, 7.0F, 1.0F, 620756991);
         p.text(tipFor.tip, tx + 10.0F, ty + 13.0F, 11.5F, 0, -1512463);
      }

      p.setAlpha(1.0F);
      p.flush();
      Draw.endOverlay();
   }

   @Override
   protected void m_23755539(int mx, int my, int button) {
      if (!MainMenuAccounts.mouseClicked(this, mx, my, button)) {
         for (MenuKit.Btn b : this.main) {
            if (b.click(mx, my, button)) {
               return;
            }
         }

         for (MenuKit.Btn bx : this.corner) {
            if (bx.click(mx, my, button)) {
               return;
            }
         }
      }
   }

   @Override
   protected void m_29116903(char ch, int key) {
      MainMenuAccounts.keyTyped(ch, key);
   }

   @Override
   protected void m_30778170(C_85125467 button) {
   }

   public int[] buttonPoint(String label) {
      for (MenuKit.Btn b : this.main) {
         if (b.label.equals(label)) {
            return new int[]{Math.round(b.x + b.w / 2.0F), Math.round(b.y + b.h / 2.0F)};
         }
      }

      return null;
   }
}
