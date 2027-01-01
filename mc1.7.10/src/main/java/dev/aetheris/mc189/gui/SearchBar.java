package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.features.ContainerSearch;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.ui.SlotSearch;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_88708284;
import org.lwjgl.input.Keyboard;

public final class SearchBar {
   private static final int HINT = -7697782;
   private static final long TICK_NANOS = 50000000L;
   private final C_46053237 menu;
   private final SlotSearch<C_88708284> search;
   private C_16178213 field;
   private C_23014920 font;
   private int left;
   private int top;
   private boolean pressed;
   private int down = -1;
   private long tick;

   public SearchBar(C_46053237 menu) {
      this.menu = menu;
      this.search = new SlotSearch<>(menu.f_84566804.size(), ContainerSearch::text);
   }

   public void create(C_23014920 font) {
      String typed = this.field == null ? "" : this.field.m_79292215();
      boolean focused = this.field == null ? Features.CONTAINER_SEARCH.focus.get() : this.field.m_88884748();
      this.font = font;
      this.field = Game.textField(font, 0, 0, 88, 12);
      this.field.m_59977312(64);
      this.field.m_31911570(typed);
      this.field.m_43135179(false);
      this.focus(focused);
   }

   private void focus(boolean on) {
      if (on != this.field.m_88884748()) {
         this.field.m_15958311(on);
         this.down = -1;
      }

      Keyboard.enableRepeatEvents(on);
   }

   public void closed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void drawMarks() {
      if (!this.search.isEmpty()) {
         GlStateManager.disableDepth();
         this.mark();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableDepth();
      }
   }

   public void drawField(int left, int top, int width) {
      this.left = left;
      this.top = top;
      this.field.f_62122459 = ContainerSearch.fieldX(width, top) + 1;
      this.field.f_90267608 = ContainerSearch.fieldY(top) + 1;
      GlStateManager.disableDepth();
      long now = System.nanoTime() / 50000000L;
      if (now != this.tick) {
         this.tick = now;
         this.field.m_85307449();
      }

      this.field.m_79863681(!this.search.isEmpty() && this.search.matches() <= 0 ? -38037 : -2039584);
      this.field.m_30049367();
      if (this.field.m_79292215().isEmpty() && !this.field.m_88884748()) {
         this.font.m_27673420("Search", this.field.f_62122459 + 4, this.field.f_90267608 + 2, -7697782);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableDepth();
   }

   private void mark() {
      ContainerSearch module = Features.CONTAINER_SEARCH;
      boolean frame = module.frame.get();
      boolean shade = module.shade.get();
      int frameColor = module.frameColor.get();
      int shadeColor = module.shadeColor.get();
      List<C_12356698> slots = this.menu.f_84566804;
      WorldRenderer out = Tessellator.getInstance().getWorldRenderer();
      boolean any = false;
      int i = 0;

      for (int n = Math.min(this.search.slots(), slots.size()); i < n; i++) {
         C_12356698 slot = slots.get(i);
         C_88708284 stack = slot.m_15897130() ? slot.m_96527510() : null;
         boolean fits = this.search.look(i, stack);
         if (stack != null && (fits ? frame : shade)) {
            if (!any) {
               any = true;
               out.begin(7, DefaultVertexFormats.POSITION_COLOR);
            }

            int x = slot.f_95205544;
            int y = slot.f_40293340;
            if (fits) {
               rect(out, x - 1, y - 1, x + 17, y, frameColor);
               rect(out, x - 1, y + 16, x + 17, y + 17, frameColor);
               rect(out, x - 1, y, x, y + 16, frameColor);
               rect(out, x + 16, y, x + 17, y + 16, frameColor);
            } else {
               rect(out, x, y, x + 16, y + 16, shadeColor);
            }
         }
      }

      if (any) {
         GlStateManager.enableBlend();
         GlStateManager.disableTexture2D();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         Tessellator.getInstance().draw();
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
      }
   }

   private static void rect(WorldRenderer out, int x0, int y0, int x1, int y1, int argb) {
      int a = argb >>> 24;
      int r = argb >> 16 & 0xFF;
      int g = argb >> 8 & 0xFF;
      int b = argb & 0xFF;
      out.pos(x0, y1, 0.0).color(r, g, b, a).endVertex();
      out.pos(x1, y1, 0.0).color(r, g, b, a).endVertex();
      out.pos(x1, y0, 0.0).color(r, g, b, a).endVertex();
      out.pos(x0, y0, 0.0).color(r, g, b, a).endVertex();
   }

   public boolean key(char typed, int key) {
      if (ChatTools.searchKey(key)) {
         this.focus(true);
         this.field.m_20525393();
         this.field.m_58527884(0);
         return true;
      } else if (this.field.m_88884748() && key != 1) {
         if (!Keyboard.isRepeatEvent()) {
            this.down = key;
         } else if (key != this.down) {
            return true;
         }

         if (key != 28 && key != 156 && key != 15) {
            this.field.m_47314154(typed, key);
            this.search.type(this.field.m_79292215());
         } else {
            this.focus(false);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean click(int mouseX, int mouseY, int button) {
      int x = mouseX - this.left;
      int y = mouseY - this.top;
      this.pressed = x >= this.field.f_62122459 - 1
         && x < this.field.f_62122459 - 1 + 90
         && y >= this.field.f_90267608 - 1
         && y < this.field.f_90267608 - 1 + 14;
      if (this.pressed) {
         this.focus(true);
         this.field.m_27301372(x, y, button);
      } else if (this.field.m_88884748()) {
         this.focus(false);
      }

      return this.pressed;
   }

   public boolean drag() {
      return this.pressed;
   }

   public boolean release() {
      boolean ours = this.pressed;
      this.pressed = false;
      return ours;
   }

   public int matches() {
      return this.search.matches();
   }

   public C_16178213 field() {
      return this.field;
   }

   public int[] fieldPoint() {
      return new int[]{this.left + this.field.f_62122459 + 45, this.top + this.field.f_90267608 + 7 - 1};
   }

   public interface Searched {
      SearchBar aetheris$search();
   }
}
