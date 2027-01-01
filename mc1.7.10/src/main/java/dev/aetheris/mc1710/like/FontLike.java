package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_23014920;
import org.lwjgl.opengl.GL11;

public interface FontLike {
   default int drawString(String text, float x, float y, int color, boolean shadow) {
      int ix = (int)Math.floor(x);
      int iy = (int)Math.floor(y);
      boolean between = x != ix || y != iy;
      if (between) {
         GL11.glPushMatrix();
         GL11.glTranslatef(x - ix, y - iy, 0.0F);
      }

      int end = ((C_23014920)this).m_11445413(text, ix, iy, color, shadow);
      if (between) {
         GL11.glPopMatrix();
      }

      return end;
   }

   default int drawStringWithShadow(String text, float x, float y, int color) {
      return this.drawString(text, x, y, color, true);
   }
}
