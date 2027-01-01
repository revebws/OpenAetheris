package dev.aetheris.mc189.fixes;

import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import org.lwjgl.input.Mouse;

public final class MenuCursor {
   static final long NEXT = 500000000L;
   private static final MenuCursor CURSOR = new MenuCursor();
   private boolean known;
   private long at;
   private int x;
   private int y;

   public static void closing(C_85740840 open) {
      if (serverWindow(open)) {
         CURSOR.closed(Mouse.getX(), Mouse.getY(), System.nanoTime());
      }
   }

   public static int[] opening(C_85740840 next, int width, int height) {
      return CURSOR.opened(serverWindow(next), width, height, System.nanoTime());
   }

   private static boolean serverWindow(C_85740840 s) {
      return s instanceof C_87711245 && !(s instanceof C_85589673) && !(s instanceof C_70699216);
   }

   void closed(int cursorX, int cursorY, long now) {
      this.known = true;
      this.x = cursorX;
      this.y = cursorY;
      this.at = now;
   }

   int[] opened(boolean serverWindow, int width, int height, long now) {
      boolean there = this.known && serverWindow && now - this.at <= 500000000L && this.x >= 0 && this.y >= 0 && this.x < width && this.y < height;
      this.known = false;
      return there ? new int[]{this.x, this.y} : null;
   }
}
