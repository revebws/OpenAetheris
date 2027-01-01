package dev.aetheris.mc1710.perf.text;

import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_43718703;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class TextBatchCheck {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final boolean ENABLED = Boolean.getBoolean("aetheris.diag.textCheck");
   private static final String[] LINES = new String[]{
      "The quick brown fox jumps over the lazy dog 0123456789 !?#%&",
      "§aGreen §bAqua §cRed §dPink §eYellow §fWhite §0Black §1Navy §9Blue",
      "§lBold §oItalic §nUnderline§r §mStrike§r §l§oBoth§r plain",
      "§6[§eVIP§6] §7Player§f: hello §n§mboth lines§r end",
      "Ωλ 中文 日本語 ÄÖÜ é ñ ß ☃",
      "Mixed §cred §lbold§r and 中文 §nunder中§r end"
   };
   private static int frames;
   private static boolean done;

   private TextBatchCheck() {
   }

   public static void afterHud(Minecraft mc) {
      if (ENABLED && !done && mc.f_26407825 != null && mc.f_70816363 == null && ++frames >= 300) {
         done = true;
         C_23014920 font = mc.f_21497584;
         int scale = new C_43718703(mc, mc.f_31800787, mc.f_74192110).m_51467571();
         int boxW = 330;
         int boxH = 3 * LINES.length * 10 + 4;
         int pxW = Math.min(boxW * scale, mc.f_31800787);
         int pxH = Math.min(boxH * scale, mc.f_74192110);
         long drawsBefore = TextBatch.draws;
         byte[] vanilla = draw(mc, font, true, boxW, boxH, pxW, pxH);
         long vanillaDraws = TextBatch.draws - drawsBefore;
         byte[] batched = draw(mc, font, false, boxW, boxH, pxW, pxH);
         long batchedDraws = TextBatch.draws - drawsBefore - vanillaDraws;
         TextBatch.abOff = false;
         int text = 0;

         for (int i = 0; i < vanilla.length; i += 4) {
            if ((vanilla[i] & 255) != 24 || (vanilla[i + 1] & 255) != 24 || (vanilla[i + 2] & 255) != 24) {
               text++;
            }
         }

         int differ = 0;
         int maxDelta = 0;

         for (int ix = 0; ix < vanilla.length; ix += 4) {
            int d = 0;

            for (int c = 0; c < 3; c++) {
               d = Math.max(d, Math.abs((vanilla[ix + c] & 255) - (batched[ix + c] & 255)));
            }

            if (d > 0) {
               differ++;
               maxDelta = Math.max(maxDelta, d);
            }
         }

         LOGGER.info(
            "[textbatch] check: {} strings x 3, {} of {} pixels differ (max {}); {} pixels of text, batched draws {} (vanilla pass {})",
            LINES.length,
            differ,
            pxW * pxH,
            maxDelta,
            text,
            batchedDraws,
            vanillaDraws
         );
      }
   }

   private static byte[] draw(Minecraft mc, C_23014920 font, boolean vanilla, int boxW, int boxH, int pxW, int pxH) {
      TextBatch.abOff = vanilla;
      C_29058632.m_57734177(0, 0, boxW, boxH, -15198184);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      int y = 2;

      for (String line : LINES) {
         font.m_27673420(line, 2, y, 16777215);
         y += 10;
      }

      for (String line : LINES) {
         font.m_72964882(line, 2, y, -2130735040);
         y += 10;
      }

      boolean unicode = font.m_04045367();
      font.m_00844622(true);

      try {
         for (String line : LINES) {
            font.m_27673420(line, 2, y, 14737663);
            y += 10;
         }
      } finally {
         font.m_00844622(unicode);
      }

      ByteBuffer var20 = BufferUtils.createByteBuffer(pxW * pxH * 4);
      GL11.glReadPixels(0, mc.f_74192110 - pxH, pxW, pxH, 6408, 5121, var20);
      byte[] var23 = new byte[pxW * pxH * 4];
      var20.get(var23);
      return var23;
   }
}
