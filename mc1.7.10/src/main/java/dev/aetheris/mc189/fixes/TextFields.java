package dev.aetheris.mc189.fixes;

import net.minecraft.unmapped.C_16178213;

public final class TextFields {
   private TextFields() {
   }

   public static void carryOver(C_16178213 before, C_16178213 now) {
      int cursor = before.m_54957687();
      int selection = before.m_41953874();
      now.m_31911570(before.m_79292215());
      now.m_52969659(cursor);
      now.m_58527884(selection);
   }
}
