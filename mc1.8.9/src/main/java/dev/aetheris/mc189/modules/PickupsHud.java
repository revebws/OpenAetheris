package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.HudIcons;
import dev.aetheris.mc189.replay.ReplayClock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_09553359;
import net.minecraft.unmapped.C_43616774;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class PickupsHud extends PvpHud {
   private static final int ICON = 16;
   private static final int LINE = 18;
   private static final long FADE = 300L;
   private static final int ARRIVING = 20;
   private final BooleanSetting gained = this.add(new BooleanSetting("gained", "Items gained", true));
   private final BooleanSetting lost = this.add(new BooleanSetting("lost", "Items lost", true));
   private final SliderSetting duration = this.add(new SliderSetting("duration", "Show for", 3.0, 1.0, 10.0, 0.5).suffix(" s"))
      .describe("More of the same item adds to its line and starts the time again.");
   private final SliderSetting lines = this.add(new SliderSetting("lines", "Most lines", 5.0, 1.0, 10.0, 1.0));
   private final BooleanSetting icons = this.add(new BooleanSetting("icons", "Icons", true));
   private final BooleanSetting names = this.add(new BooleanSetting("names", "Names", true));
   private final BooleanSetting newestBelow = this.add(new BooleanSetting("newestBelow", "Newest line at the bottom", false));
   private final ColorSetting gainedColor = this.add(new ColorSetting("gainedColor", "Gained color", -8660849, false)).visibleWhen(this.gained::get);
   private final ColorSetting lostColor = this.add(new ColorSetting("lostColor", "Lost color", -1019528, false)).visibleWhen(this.lost::get);
   private final ItemLedger<C_88708284> ledger = new ItemLedger<>();
   private final ItemLedger.Change<C_88708284> change = this::changed;
   private final List<PickupsHud.Line> shown = new ArrayList<>();
   private List<PickupsHud.Line> examples;
   private List<PickupsHud.Line> drawn = this.shown;
   private long now;
   private int arriving = 20;

   PickupsHud() {
      super("itempickups", "Item Pickups", "Show what came into your inventory and what left it.", Anchor.BOTTOM_RIGHT, -0.01F, -0.2F);
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.count(player.f_29439708);
      this.add(player.f_29439708.m_54140007());
      if (player.f_67740326 instanceof C_09553359 own) {
         this.count(own.f_82848554);
      }

      this.now = ReplayClock.millis();
      if (player.m_09697920() <= 0.0F) {
         this.arriving = 20;
      }

      this.ledger.close(this.arriving > 0 ? null : this.change);
      this.arriving = Math.max(0, this.arriving - 1);
   }

   private void count(C_43616774 from) {
      int i = 0;

      for (int n = from.m_54518913(); i < n; i++) {
         this.add(from.m_87969967(i));
      }
   }

   private void add(C_88708284 stack) {
      if (stack != null && stack.f_60602012 > 0 && stack.m_23235460() != null) {
         this.ledger.add(stack.m_23235460(), kind(stack), stack, stack.f_60602012);
      }
   }

   private static int kind(C_88708284 stack) {
      return stack.m_23235460().m_92292422() ? 0 : stack.m_21098843();
   }

   private void changed(C_88708284 stack, int amount) {
      if ((amount > 0 ? this.gained : this.lost).get()) {
         PickupsHud.Line line = null;

         for (int i = 0; i < this.shown.size() && line == null; i++) {
            PickupsHud.Line l = this.shown.get(i);
            if (l.amount > 0 == amount > 0 && l.icon.m_23235460() == stack.m_23235460() && kind(l.icon) == kind(stack) && l.until > this.now) {
               line = this.shown.remove(i);
            }
         }

         if (line == null) {
            line = line(stack.m_73216943(), 0);
         }

         line.amount += amount;
         line.number = (line.amount > 0 ? "+" : "") + line.amount;
         line.until = this.now + (long)(this.duration.get() * 1000.0);
         this.shown.add(0, line);

         while (this.shown.size() > this.lines.getInt()) {
            this.shown.remove(this.shown.size() - 1);
         }
      }
   }

   private static PickupsHud.Line line(C_88708284 icon, int amount) {
      PickupsHud.Line l = new PickupsHud.Line();
      icon.f_60602012 = 1;
      l.icon = icon;
      l.name = plain(icon.m_33380262());
      l.amount = amount;
      l.number = (amount > 0 ? "+" : "") + amount;
      l.until = Long.MAX_VALUE;
      return l;
   }

   @Override
   void clearSession() {
      super.clearSession();
      this.shown.clear();
      this.arriving = 20;
      this.ledger.close(null);
   }

   @Override
   boolean hasContent() {
      return !this.shown.isEmpty();
   }

   @Override
   public void update(HudCanvas canvas) {
      this.now = ReplayClock.millis();

      for (int i = this.shown.size() - 1; i >= 0; i--) {
         if (this.shown.get(i).until <= this.now) {
            this.shown.remove(i);
         }
      }

      this.drawn = this.shown;
      if (isEditorPreview() && this.shown.isEmpty()) {
         if (this.examples == null) {
            this.examples = List.of(
               line(new C_88708284(C_97448347.f_80605201), 3), line(new C_88708284(C_97448347.f_38743102), 1), line(new C_88708284(C_97448347.f_75193511), -1)
            );
         }

         this.drawn = this.examples;
      }

      float width = 0.0F;

      for (int ix = 0; ix < this.drawn.size(); ix++) {
         PickupsHud.Line l = this.drawn.get(ix);
         width = Math.max(width, (float)(canvas.textWidth(l.number) + (this.names.get() ? 4 + canvas.textWidth(l.name) : 0)));
      }

      this.getElement()
         .setSize(width + (this.icons.get() ? 19 : 0) + 8.0F, Math.max(1, this.drawn.size()) * this.height(canvas) - (this.icons.get() ? 2 : 2) + 8.0F);
   }

   private float height(HudCanvas canvas) {
      return this.icons.get() ? 18.0F : canvas.fontHeight() + 2;
   }

   @Override
   void drawContent(HudCanvas canvas) {
      float height = this.height(canvas);
      float x = 4 + (this.icons.get() ? 19 : 0);
      float textY = this.icons.get() ? (16 - canvas.fontHeight()) / 2.0F + 1.0F : 0.0F;
      int i = 0;

      for (int n = this.drawn.size(); i < n; i++) {
         PickupsHud.Line l = this.drawn.get(this.newestBelow.get() ? n - 1 - i : i);
         float y = 4.0F + i * height;
         long left = l.until - this.now;
         int alpha = left >= 300L ? 255 : (int)Math.max(8L, left * 255L / 300L);
         if (this.icons.get() && alpha > 100) {
            HudIcons.item(canvas, l.icon, x - 16.0F - 3.0F, y, 16.0F, false);
         }

         this.text(canvas, l.number, x, y + textY, fade((l.amount > 0 ? this.gainedColor : this.lostColor).get(), alpha));
         if (this.names.get()) {
            this.text(canvas, l.name, x + canvas.textWidth(l.number) + 4.0F, y + textY, fade(this.textColor.get(), alpha));
         }
      }
   }

   private static int fade(int color, int alpha) {
      return color & 16777215 | alpha << 24;
   }

   String log() {
      StringBuilder out = new StringBuilder();

      for (PickupsHud.Line l : this.shown) {
         out.append(out.length() == 0 ? "" : ", ").append(l.number).append(' ').append(l.name);
      }

      return out.toString();
   }

   private static final class Line {
      C_88708284 icon;
      String name;
      int amount;
      String number;
      long until;
   }
}
