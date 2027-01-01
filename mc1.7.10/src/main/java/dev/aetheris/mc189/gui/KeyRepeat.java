package dev.aetheris.mc189.gui;

import dev.aetheris.ui.RepeatRule;
import org.lwjgl.input.Keyboard;

final class KeyRepeat {
   private final RepeatRule rule = new RepeatRule();

   void start() {
      Keyboard.enableRepeatEvents(true);
   }

   void stop() {
      Keyboard.enableRepeatEvents(false);
      this.rule.clicked();
   }

   void clicked() {
      this.rule.clicked();
   }

   boolean ignores(char c, int key, boolean writing) {
      return this.rule.ignores(Keyboard.isRepeatEvent(), c, key, writing);
   }
}
