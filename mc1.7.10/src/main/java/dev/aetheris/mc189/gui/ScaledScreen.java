package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.ui.MenuSurface;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public abstract class ScaledScreen extends C_85740840 {
   protected int hudW;
   protected int hudH;
   protected int hudFactor = 1;
   protected float uiScale = 1.0F;
   public static int virtualMouseX = -1;
   public static int virtualMouseY = -1;

   public static float scaleFor(int displayWidth, int displayHeight) {
      float normal = MenuSurface.scaleFor(displayWidth, displayHeight);
      AetherisCore core = AetherisCore.get();
      float size = core == null ? 1.0F : core.modules.client.menuSize.get().factor;
      return size == 1.0F ? normal : Math.max(0.85F, Math.min(normal * size, Math.min(displayWidth / 640.0F, displayHeight / 400.0F)));
   }

   protected final float sizeFactor() {
      return this.uiScale / MenuSurface.scaleFor(this.f_78495264.f_31800787, this.f_78495264.f_74192110);
   }

   public static void sizeChanged() {
      Minecraft mc = Minecraft.m_20213497();
      if (mc.f_70816363 instanceof ScaledScreen) {
         ScaledResolution screen = new ScaledResolution(mc);
         mc.f_70816363.onResize(mc, screen.m_39119333(), screen.m_16103615());
      }
   }

   @Override
   public void m_55923303(Minecraft mc, int scaledW, int scaledH) {
      this.hudW = scaledW;
      this.hudH = scaledH;
      this.hudFactor = new ScaledResolution(mc).m_51467571();
      this.uiScale = scaleFor(mc.f_31800787, mc.f_74192110);
      int w = (int)Math.ceil(mc.f_31800787 / this.uiScale);
      int h = (int)Math.ceil(mc.f_74192110 / this.uiScale);
      super.m_55923303(mc, w, h);
   }

   public final float getUiScale() {
      return this.uiScale;
   }

   public final int getHudWidth() {
      return this.hudW;
   }

   public final int getHudHeight() {
      return this.hudH;
   }

   public final int getHudFactor() {
      return this.hudFactor;
   }

   public final int physXOfHud(float hudX) {
      return Math.round(hudX * this.hudFactor);
   }

   public final int physYOfHud(float hudY) {
      return this.physFromTop(Math.round(hudY * this.hudFactor));
   }

   @Override
   public final void m_93956703(int vanillaMouseX, int vanillaMouseY, float partialTicks) {
      int ex = virtualMouseX >= 0 ? virtualMouseX : Mouse.getX();
      int ey = virtualMouseY >= 0 ? virtualMouseY : Mouse.getY();
      float k = this.uiScale / this.hudFactor;
      GlStateManager.pushMatrix();
      GlStateManager.scale(k, k, 1.0F);
      this.render(this.uiX(ex), this.uiY(ey), partialTicks);
      GlStateManager.popMatrix();
   }

   protected abstract void render(int var1, int var2, float var3);

   protected boolean showsMark() {
      return true;
   }

   protected void markObstacles(List<float[]> out) {
   }

   protected final void beginScissor(float x, float y, float w, float h) {
      int px = Math.round(x * this.uiScale);
      int pyTop = Math.round(y * this.uiScale);
      int pw = Math.round(w * this.uiScale);
      int ph = Math.round(h * this.uiScale);
      GL11.glEnable(3089);
      GL11.glScissor(px, this.f_78495264.f_74192110 - pyTop - ph, pw, ph);
   }

   protected final void endScissor() {
      GL11.glDisable(3089);
   }

   public final int uiX(int physX) {
      return physX * this.f_05230747 / this.f_78495264.f_31800787;
   }

   public final int uiY(int physY) {
      return this.f_07021018 - physY * this.f_07021018 / this.f_78495264.f_74192110 - 1;
   }

   public final int physXOfUi(int uiX) {
      return (int)Math.ceil((double)uiX * this.f_78495264.f_31800787 / this.f_05230747);
   }

   public final int physYOfUi(int uiY) {
      return (int)Math.ceil((double)(this.f_07021018 - 1 - uiY) * this.f_78495264.f_74192110 / this.f_07021018);
   }

   public final int physFromTop(int physYTop) {
      return this.f_78495264.f_74192110 - 1 - physYTop;
   }

   @Override
   public void m_29921564() {
      super.m_29921564();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) {
         this.onWheel(this.uiX(Mouse.getEventX()), this.uiY(Mouse.getEventY()), wheel);
      }
   }

   protected void onWheel(int mouseX, int mouseY, int delta) {
   }

   public final void injectMouseDown(int physX, int physY, int button) {
      this.m_23755539(this.uiX(physX), this.uiY(physY), button);
   }

   public final void injectMouseMove(int physX, int physY, int button) {
      this.m_52921597(this.uiX(physX), this.uiY(physY), button, 0L);
   }

   public final void injectMouseUp(int physX, int physY, int button) {
      this.m_47537840(this.uiX(physX), this.uiY(physY), button);
   }

   public final void injectWheel(int physX, int physY, int delta) {
      this.onWheel(this.uiX(physX), this.uiY(physY), delta);
   }

   public final void injectKey(char c, int key) {
      this.m_29116903(c, key);
   }
}
