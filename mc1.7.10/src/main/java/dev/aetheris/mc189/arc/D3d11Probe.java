package dev.aetheris.mc189.arc;

import java.lang.reflect.Field;
import org.lwjgl.LWJGLUtil;

public final class D3d11Probe {
   private static Field display;
   private static Field handle;

   private D3d11Probe() {
   }

   public static long gameHwnd() {
      if (LWJGLUtil.getPlatform() != 3) {
         return 0L;
      } else {
         try {
            if (handle == null) {
               Class<?> type = Class.forName("org.lwjgl.opengl.WindowsDisplay");
               display = type.getDeclaredField("current_display");
               display.setAccessible(true);
               Field f = type.getDeclaredField("hwnd");
               f.setAccessible(true);
               handle = f;
            }

            Object now = display.get(null);
            return now == null ? 0L : handle.getLong(now);
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var2) {
            return 0L;
         }
      }
   }
}
