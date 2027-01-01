package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.AetherisClient;
import net.minecraft.unmapped.C_85740840;

public final class FontTestScreen extends C_85740840 {
   private static final boolean FONT_BENCH = Boolean.getBoolean("aetheris.fontbench");
   private int benchFrames;
   private long benchStart;
   private static final String[] LINES = new String[]{
      "Plain text: The quick brown fox jumps over the lazy dog 0123456789",
      "§cRed §aGreen §9Blue §eYellow §dMagenta §bAqua §7Gray §0Black §fWhite",
      "§lBold §oItalic §nUnderline §mStrike §l§o§n§mAll§r back to normal",
      "§6Gold §lbold gold §r§5Purple §ritalic-reset §zunknown-code §",
      "Obfuscated: §kabcdefghijklmnop§r (fixed seed) and §a§kgreen noise§r!",
      "Unicode: äöüß ÀÉÎÕÜ Łódź Привет αβγδ ░▒▓ │─",
      "CJK: 日本語のテキスト 中文字 한글 (mixed pages)",
      "Turkish dotted I: İstanbul §cred İ §ablue",
      "Spaces   and   gaps    §r   trailing space "
   };

   @Override
   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      if (FONT_BENCH) {
         this.benchFrame();
      }

      int y = 10;

      for (boolean shadow : new boolean[]{true, false}) {
         for (String line : LINES) {
            this.f_11884601.f_86442698.setSeed(12345L);
            if (shadow) {
               this.f_11884601.m_27673420(line, 8.0F, y, 16777215);
            } else {
               this.f_11884601.m_72964882(line, 8, y, 16769184);
            }

            y += 11;
         }

         y += 6;
      }

      String sample = "Wrapped §cred§r text that is long enough to need several lines to fit in a narrow column";
      this.f_11884601.f_86442698.setSeed(1L);
      this.f_11884601.m_09678249(sample, 8, y, 160, 16777215);
      this.m_62884682(this.f_11884601, "width=" + this.f_11884601.m_09235706(LINES[2]) + "/" + this.f_11884601.m_09235706(LINES[5]), 200, y, 5635925);
      this.m_50067982(this.f_11884601, "centered §bstring", this.f_05230747 / 2, y + 30, 16777215);
      this.f_11884601.m_27673420("half transparent", 400.0F, 20.0F, -2130706433);
      this.f_11884601.m_72964882("(40% alpha, no shadow)", 400, 32, 1728022596);
   }

   private void benchFrame() {
      int f = ++this.benchFrames;
      if (f == 20) {
         this.benchStart = System.nanoTime();
      } else if (f == 110) {
         double ms = (System.nanoTime() - this.benchStart) / 1000000.0 / 90.0;
         AetherisClient.LOGGER.info("[fontbench] {} ms per frame with 30x text (mean of 90 frames)", String.format("%.3f", ms));
      }

      for (int rep = 0; rep < 30; rep++) {
         for (int i = 0; i < LINES.length; i++) {
            this.f_11884601.m_27673420(LINES[i], 8 + rep, 4 + i * 10, 16777215);
         }
      }
   }
}
