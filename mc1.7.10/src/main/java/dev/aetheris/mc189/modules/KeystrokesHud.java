package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.gui.Draw;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplayClock;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_76792751;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

final class KeystrokesHud extends PvpHud {
   private static final int W = 0;
   private static final int A = 1;
   private static final int S = 2;
   private static final int D = 3;
   private static final int ATTACK = 4;
   private static final int USE = 5;
   private static final int JUMP = 6;
   private static final int SPRINT = 7;
   private static final int SNEAK = 8;
   private static final int[] REPLAY_KEYS = new int[]{1, 2, 4, 8, 16, 32, 64, 128, 256};
   private static final String[] ACTIONS = new String[]{"Up", "Left", "Down", "Right", "Attack", "Use", "Jump", "Sprint", "Sneak"};
   private static final String[] DEFAULT_KEYS = new String[]{"W", "A", "S", "D", "LMB", "RMB", "Space", "Ctrl", "Shift"};
   private final BooleanSetting movement = this.add(new BooleanSetting("movement", "Movement keys", true));
   private final BooleanSetting arrows = this.add(new BooleanSetting("arrows", "Use arrows", false)).visibleWhen(this.movement::get);
   private final BooleanSetting combat = this.add(new BooleanSetting("combat", "Attack and use", true));
   private final EnumSetting<KeystrokesHud.Clicks> clicks = this.add(new EnumSetting<>("clicks", "Click display", KeystrokesHud.Clicks.KEYS))
      .describe("Follows your bindings. Keyboard presses are shown as KPS.")
      .visibleWhen(this.combat::get);
   private final BooleanSetting jump = this.add(new BooleanSetting("jump", "Jump", true));
   private final BooleanSetting jumpBar = this.add(new BooleanSetting("jumpBar", "Space bar symbol", true)).visibleWhen(this.jump::get);
   private final BooleanSetting modifiers = this.add(new BooleanSetting("modifiers", "Sprint and sneak", false));
   private final BooleanSetting actionLabels = this.add(new BooleanSetting("actionLabels", "Use action names", false))
      .visibleWhen(
         () -> this.movement.get() && !this.arrows.get()
            || this.combat.get() && this.clicks.get() != KeystrokesHud.Clicks.CPS
            || this.jump.get() && !this.jumpBar.get()
            || this.modifiers.get()
      );
   private final SliderSetting size = this.add(new SliderSetting("size", "Key size", 14.0, 12.0, 30.0, 1.0).suffix(" px"));
   private final SliderSetting spacing = this.add(new SliderSetting("spacing", "Key spacing", 2.0, 0.0, 6.0, 1.0).suffix(" px"));
   private final SliderSetting fade = this.add(new SliderSetting("fade", "Release fade", 100.0, 0.0, 1000.0, 10.0).suffix(" ms"));
   private final ColorSetting pressedColor = this.add(new ColorSetting("pressedColor", "Pressed text", -6433281, false));
   private final BooleanSetting pressedFill = this.add(new BooleanSetting("pressedFill", "Fill pressed keys", true))
      .describe("Gives a key another background while it is down, also when Background is off.");
   private final ColorSetting pressedBackground = this.add(new ColorSetting("pressedBackground", "Pressed background", -619559314, true))
      .visibleWhen(this.pressedFill::get);
   private final boolean[] pressed = new boolean[DEFAULT_KEYS.length];
   private final boolean[] tapped = new boolean[DEFAULT_KEYS.length];
   private final long[] released = new long[DEFAULT_KEYS.length];
   private final String[] names = (String[])DEFAULT_KEYS.clone();
   private final int[] observedCode = new int[DEFAULT_KEYS.length];
   private final ClicksHud.ClickWindow[] windows = new ClicksHud.ClickWindow[]{new ClicksHud.ClickWindow(), new ClicksHud.ClickWindow()};
   private final int[] counts = new int[]{-1, -1};
   private final String[] counters = new String[2];
   private String[] shown;
   private int keyWidth;
   private int gridWidth;
   private int keyHeight;
   private int mouseHeight;
   private int jumpHeight;
   private int gap;
   private long now;

   KeystrokesHud() {
      super("keystrokes", "Keystrokes", "Shows your bound keys, mouse buttons and clicks per second.", Anchor.MIDDLE_LEFT, 0.249F, 0.0F);
      Arrays.fill(this.observedCode, Integer.MIN_VALUE);
   }

   @Override
   boolean drawBackground() {
      return false;
   }

   @Override
   boolean hasContent() {
      return this.movement.get() || this.combat.get() || this.jump.get() || this.modifiers.get();
   }

   @Override
   void clearSession() {
      super.clearSession();
      Arrays.fill(this.pressed, false);
      Arrays.fill(this.tapped, false);
      Arrays.fill(this.released, 0L);
      Arrays.fill(this.counts, -1);
      this.windows[0].clear();
      this.windows[1].clear();
   }

   void record(int button) {
      this.onKeyPress(button - 100);
   }

   void onKeyPress(int code) {
      for (int i = 0; i < this.observedCode.length; i++) {
         if (code != 0 && code == this.observedCode[i]) {
            this.tapped[i] = true;
            if (i == 4 || i == 5) {
               this.windows[i - 4].add(ReplayClock.nanos());
            }
         }
      }
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      C_76792751 settings = mc.f_58088711;
      boolean focused = Replay.active() ? Replay.inGame() : mc.f_70816363 == null && mc.f_92501186;
      long time = ReplayClock.nanos();
      this.sampleKey(0, settings.f_15607202, focused, time);
      this.sampleKey(1, settings.f_20678369, focused, time);
      this.sampleKey(2, settings.f_46759128, focused, time);
      this.sampleKey(3, settings.f_25268871, focused, time);
      this.sampleKey(4, settings.f_16700522, focused, time);
      this.sampleKey(5, settings.f_49149367, focused, time);
      this.sampleKey(6, settings.f_94470987, focused, time);
      this.sampleKey(7, settings.f_50204069, focused, time);
      this.sampleKey(8, settings.f_89071996, focused, time);
   }

   private void sampleKey(int key, C_23708450 binding, boolean focused, long time) {
      int code = binding.m_31350030();
      if (this.observedCode[key] != code) {
         this.observedCode[key] = code;
         this.pressed[key] = this.tapped[key] = false;
         this.released[key] = 0L;
         if (key == 4 || key == 5) {
            this.windows[key - 4].clear();
            this.counts[key - 4] = -1;
         }
         String name = switch (code) {
            case -100 -> "LMB";
            case -99 -> "RMB";
            case -98 -> "MMB";
            case 0 -> "--";
            case 28 -> "Enter";
            case 29 -> "Ctrl";
            case 42 -> "Shift";
            case 54 -> "RShift";
            case 56 -> "Alt";
            case 57 -> "Space";
            case 58 -> "Caps";
            case 157 -> "RCtrl";
            case 184 -> "RAlt";
            case 201 -> "PgUp";
            case 209 -> "PgDn";
            default -> code < 0 ? "M" + (code + 101) : C_76792751.m_24794391(code);
         };
         this.names[key] = name != null && !name.isEmpty() ? name : "--";
      }

      boolean down = focused && (Replay.active() ? Replay.keyDown(REPLAY_KEYS[key]) : isDown(binding, code));
      if (!focused || down) {
         this.released[key] = 0L;
      } else if (this.pressed[key] || this.tapped[key]) {
         this.released[key] = time;
      }

      this.pressed[key] = down;
      this.tapped[key] = false;
   }

   private static boolean isDown(C_23708450 binding, int code) {
      if (code < 0) {
         int button = code + 100;
         return Mouse.isCreated() && button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
      } else {
         return code >= 256 ? binding.m_70603120() : code > 0 && Keyboard.isCreated() && Keyboard.isKeyDown(code);
      }
   }

   private void updateCounter(int button) {
      int count = this.ready && !isEditorPreview() ? this.windows[button].count(this.now) : (button == 0 ? 8 : 3);
      if (count != this.counts[button]) {
         this.counts[button] = count;
         int code = this.ready ? this.observedCode[button + 4] : button - 100;
         this.counters[button] = code == 0 ? "--" : count + (code > 0 ? " KPS" : " CPS");
      }
   }

   @Override
   public void update(HudCanvas canvas) {
      this.now = ReplayClock.nanos();
      this.shown = this.actionLabels.get() ? ACTIONS : (this.ready ? this.names : DEFAULT_KEYS);
      this.gap = this.spacing.getInt();
      this.keyHeight = Math.max(this.size.getInt(), canvas.fontHeight() + 3);
      this.keyWidth = this.keyHeight;
      if (this.movement.get() && !this.arrows.get()) {
         for (int i = 0; i <= 3; i++) {
            this.keyWidth = Math.max(this.keyWidth, canvas.textWidth(this.shown[i]) + 4);
         }
      }

      this.gridWidth = 3 * this.keyWidth + 2 * this.gap;
      int height = this.movement.get() ? 2 * (this.keyHeight + this.gap) : 0;
      if (this.combat.get()) {
         int width = this.clicks.get() == KeystrokesHud.Clicks.CPS ? 0 : this.pairWidth(canvas, 4, 5);
         this.mouseHeight = this.keyHeight;
         if (this.clicks.get() != KeystrokesHud.Clicks.KEYS) {
            this.updateCounter(0);
            this.updateCounter(1);
            width = Math.max(width, canvas.textWidth("00 CPS"));
            width = Math.max(width, Math.max(canvas.textWidth(this.counters[0]), canvas.textWidth(this.counters[1])));
            if (this.clicks.get() == KeystrokesHud.Clicks.BOTH) {
               this.mouseHeight = Math.max(this.keyHeight, 2 * canvas.fontHeight() + 4);
            }
         }

         this.gridWidth = Math.max(this.gridWidth, 2 * (width + 4) + this.gap);
         height += this.mouseHeight + this.gap;
      }

      if (this.jump.get()) {
         this.jumpHeight = this.jumpBar.get() ? Math.max(8, this.keyHeight * 2 / 3) : this.keyHeight;
         if (!this.jumpBar.get()) {
            this.gridWidth = Math.max(this.gridWidth, canvas.textWidth(this.shown[6]) + 4);
         }

         height += this.jumpHeight + this.gap;
      }

      if (this.modifiers.get()) {
         this.gridWidth = Math.max(this.gridWidth, 2 * (this.pairWidth(canvas, 7, 8) + 4) + this.gap);
         height += this.keyHeight + this.gap;
      }

      this.keyWidth = (this.gridWidth - 2 * this.gap + 2) / 3;
      this.gridWidth = 3 * this.keyWidth + 2 * this.gap;
      if (height == 0) {
         this.getElement().setSize(canvas.textWidth(this.getName()), canvas.fontHeight());
      } else {
         this.getElement().setSize(this.gridWidth, height - this.gap);
      }
   }

   private int pairWidth(HudCanvas canvas, int first, int second) {
      return Math.max(canvas.textWidth(this.shown[first]), canvas.textWidth(this.shown[second]));
   }

   @Override
   void drawContent(HudCanvas canvas) {
      if (!this.hasContent()) {
         this.text(canvas, this.getName(), 0.0F, 0.0F, this.textColor.get());
      } else {
         int y = 0;
         if (this.movement.get()) {
            int step = this.keyWidth + this.gap;
            this.key(canvas, 0, step, y, this.keyWidth, this.keyHeight);
            y += this.keyHeight + this.gap;
            this.key(canvas, 1, 0, y, this.keyWidth, this.keyHeight);
            this.key(canvas, 2, step, y, this.keyWidth, this.keyHeight);
            this.key(canvas, 3, 2 * step, y, this.keyWidth, this.keyHeight);
            y += this.keyHeight + this.gap;
         }

         if (this.combat.get()) {
            this.pair(canvas, 4, 5, y, this.mouseHeight);
            y += this.mouseHeight + this.gap;
         }

         if (this.jump.get()) {
            this.key(canvas, 6, 0, y, this.gridWidth, this.jumpHeight);
            y += this.jumpHeight + this.gap;
         }

         if (this.modifiers.get()) {
            this.pair(canvas, 7, 8, y, this.keyHeight);
         }
      }
   }

   private void pair(HudCanvas canvas, int first, int second, int y, int height) {
      int half = (this.gridWidth - this.gap) / 2;
      this.key(canvas, first, 0, y, half, height);
      this.key(canvas, second, half + this.gap, y, this.gridWidth - half - this.gap, height);
   }

   private float highlight(int index) {
      if (!isEditorPreview()) {
         if (this.pressed[index]) {
            return 1.0F;
         } else if (this.released[index] != 0L && this.fade.get() != 0.0) {
            float remaining = 1.0F - (float)(this.now - this.released[index]) / (this.fade.getFloat() * 1000000.0F);
            if (remaining <= 0.0F) {
               this.released[index] = 0L;
               return 0.0F;
            } else {
               return remaining;
            }
         } else {
            return 0.0F;
         }
      } else {
         return index != 0 && index != 4 ? 0.0F : 1.0F;
      }
   }

   int fill(float strength) {
      int pressed = this.pressedBackground.get();
      int idle = this.background.get() ? this.backgroundColor.get() : pressed & 16777215;
      return this.pressedFill.get() ? Draw.mix(idle, pressed, strength) : (this.background.get() ? idle : 0);
   }

   private void key(HudCanvas canvas, int index, int x, int y, int width, int height) {
      float strength = this.highlight(index);
      int fill = this.fill(strength);
      if (fill >>> 24 != 0 || this.border.get()) {
         this.drawBox(canvas, x, y, width, height, fill);
      }

      int color = Draw.mix(this.textColor.get(), this.pressedColor.get(), strength);
      float cx = x + width * 0.5F;
      float cy = y + height * 0.5F;
      if ((index > 3 || !this.arrows.get()) && (index != 6 || !this.jumpBar.get())) {
         int line = canvas.fontHeight() + 1;
         float top = cy - (canvas.fontHeight() - 1) * 0.5F;
         if ((index == 4 || index == 5) && this.clicks.get() != KeystrokesHud.Clicks.KEYS) {
            if (this.clicks.get() == KeystrokesHud.Clicks.BOTH) {
               top -= line * 0.5F;
               this.centered(canvas, this.shown[index], cx, top, color);
               top += line;
            }

            this.centered(canvas, this.counters[index - 4], cx, top, color);
         } else {
            this.centered(canvas, this.shown[index], cx, top, color);
         }
      } else {
         canvas.beginRects();

         try {
            if (this.shadow.get()) {
               symbol(canvas, index, cx + 1.0F, cy + 1.0F, width, 0xFF000000 | (color & 16579836) >> 2);
            }

            symbol(canvas, index, cx, cy, width, color);
         } finally {
            canvas.endRects();
         }
      }
   }

   private static void symbol(HudCanvas canvas, int index, float x, float y, int width, int color) {
      if (index == 6) {
         float half = Math.round(width * 0.21F);
         canvas.fillRect(x - half, y - 1.0F, x + half, y + 1.0F, color);
      } else {
         boolean vertical = index == 0 || index == 2;
         int dir = index != 0 && index != 1 ? 1 : -1;

         for (int i = 0; i <= 3; i++) {
            float offset = (3 - i) * dir;
            float dx = vertical ? 0.0F : offset;
            float dy = vertical ? offset : 0.0F;
            float halfW = vertical ? i + 0.5F : 0.5F;
            float halfH = vertical ? 0.5F : i + 0.5F;
            canvas.fillRect(x + dx - halfW, y + dy - halfH, x + dx + halfW, y + dy + halfH, color);
         }

         if (vertical) {
            canvas.fillRect(x - 1.5F, y - 2 * dir - 1.5F, x + 1.5F, y - 2 * dir + 1.5F, color);
         } else {
            canvas.fillRect(x - 2 * dir - 1.5F, y - 1.5F, x - 2 * dir + 1.5F, y + 1.5F, color);
         }
      }
   }

   private static enum Clicks {
      KEYS("Keys"),
      BOTH("Keys + CPS"),
      CPS("CPS only");

      private final String label;

      private Clicks(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
