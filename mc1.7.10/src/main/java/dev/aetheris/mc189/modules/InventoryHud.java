package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.HudIcons;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class InventoryHud extends PvpHud {
   private static final int COLUMNS = 9;
   private static final int SLOT = 18;
   private static final int HOTBAR = 9;
   private static final int HOTBAR_GAP = 3;
   private static final float[] ICON_X = new float[36];
   private static final float[] ICON_Y = new float[36];
   private final BooleanSetting hotbar = this.add(new BooleanSetting("hotbar", "Show hotbar", false));
   private final BooleanSetting slots = this.add(new BooleanSetting("slots", "Slot backgrounds", true));
   private final ColorSetting slotColor = this.add(new ColorSetting("slotColor", "Slot color", 620756991, true)).visibleWhen(this.slots::get);
   private final BooleanSetting amounts = this.add(new BooleanSetting("amounts", "Show amounts", true));
   private final BooleanSetting durability = this.add(new BooleanSetting("durability", "Durability bars", true));
   private final BooleanSetting glint = this.add(new BooleanSetting("glint", "Enchantment glint", true));
   private final BooleanSetting hideEmpty = this.add(new BooleanSetting("hideEmpty", "Hide when empty", false));
   private final C_88708284[] items = new C_88708284[36];
   private final int[] sizes = new int[36];
   private final String[] texts = new String[36];
   private boolean any;
   private C_88708284[] examples;

   InventoryHud() {
      super("inventory", "Inventory", "Show the items of your own inventory.", Anchor.BOTTOM_RIGHT, -0.01F, -0.12F);
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.any = false;
      C_88708284[] own = player.f_29439708.f_35249023;

      for (int i = 0; i < this.items.length; i++) {
         C_88708284 stack = own[i];
         this.take(i, stack != null && stack.f_60602012 > 0 ? stack : null);
         this.any = this.any | (stack != null && (i >= 9 || this.hotbar.get()));
      }
   }

   private void take(int i, C_88708284 stack) {
      this.items[i] = stack;
      int size = stack == null ? 0 : stack.f_60602012;
      if (this.sizes[i] != size) {
         this.sizes[i] = size;
         this.texts[i] = size > 1 ? Integer.toString(size) : null;
      }
   }

   @Override
   void clearSession() {
      super.clearSession();
      Arrays.fill(this.items, null);
      Arrays.fill(this.sizes, 0);
      Arrays.fill(this.texts, null);
   }

   @Override
   boolean hasContent() {
      return this.any || !this.hideEmpty.get();
   }

   private void example() {
      if (this.examples == null) {
         this.examples = new C_88708284[]{
            new C_88708284(C_53524147.f_06064716, 64),
            new C_88708284(C_97448347.f_75193511, 6),
            new C_88708284(C_97448347.f_77023302, 3),
            new C_88708284(C_97448347.f_80605201, 32),
            new C_88708284(C_97448347.f_33874951, 24),
            new C_88708284(C_97448347.f_77243835, 1, 90)
         };
      }

      int[] at = new int[]{0, 2, 4, 9, 13, 20};

      for (int i = 0; i < at.length; i++) {
         this.take(9 + at[i], this.examples[i]);
      }
   }

   @Override
   public void update(HudCanvas canvas) {
      if (isEditorPreview() && (!this.ready || !this.any)) {
         this.example();
      }

      this.getElement().setSize(170.0F, 54 + (this.hotbar.get() ? 21 : 0) + 8);
   }

   private static float left(int i) {
      return 4 + i % 9 * 18;
   }

   private static float top(int i) {
      return 4 + (i < 9 ? 57 : (i / 9 - 1) * 18);
   }

   @Override
   void drawContent(HudCanvas canvas) {
      int first = this.hotbar.get() ? 0 : 9;
      if (this.slots.get()) {
         int color = this.slotColor.get();
         boolean together = !HudIcons.apart;
         if (together) {
            canvas.beginRects();
         }

         for (int i = first; i < this.items.length; i++) {
            canvas.fillRect(left(i) + 0.5F, top(i) + 0.5F, left(i) + 18.0F - 0.5F, top(i) + 18.0F - 0.5F, color);
         }

         if (together) {
            canvas.endRects();
         }
      }

      HudIcons.items(canvas, this.items, first, ICON_X, ICON_Y, this.glint.get());

      for (int i = first; i < this.items.length; i++) {
         C_88708284 stack = this.items[i];
         if (stack != null) {
            if (this.durability.get() && stack.m_39273794()) {
               float rest = 1.0F - (float)stack.m_30227787() / stack.m_74550539();
               canvas.fillRect(left(i) + 3.0F, top(i) + 14.0F, left(i) + 16.0F, top(i) + 16.0F, -16777216);
               canvas.fillRect(left(i) + 3.0F, top(i) + 14.0F, left(i) + 3.0F + 13.0F * rest, top(i) + 15.0F, wear(rest));
            }

            if (this.amounts.get() && this.texts[i] != null) {
               this.text(canvas, this.texts[i], left(i) + 18.0F - canvas.textWidth(this.texts[i]), top(i) + 10.0F, this.textColor.get());
            }
         }
      }
   }

   private static int wear(float rest) {
      int red = Math.min(255, Math.round((1.0F - rest) * 510.0F));
      int green = Math.min(255, Math.round(rest * 510.0F));
      return 0xFF000000 | red << 16 | green << 8;
   }

   static {
      for (int i = 0; i < 36; i++) {
         ICON_X[i] = left(i) + 1.0F;
         ICON_Y[i] = top(i) + 1.0F;
      }
   }
}
