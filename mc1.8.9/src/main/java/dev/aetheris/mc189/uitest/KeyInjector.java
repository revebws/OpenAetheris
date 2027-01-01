package dev.aetheris.mc189.uitest;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import org.lwjgl.input.Keyboard;

public final class KeyInjector {
   private static final int WM_KEYDOWN = 256;
   private static final int WM_KEYUP = 257;
   private static final int SYS = 4;
   private static final int VK_MENU = 18;
   private static Method sendMessage;
   private static Field currentDisplay;
   private static Field hwndField;
   private static String error;
   private static final int WM_CHAR = 258;
   private static final int WM_MOUSEMOVE = 512;
   private static final int WM_MOUSEWHEEL = 522;
   private static final int WM_LBUTTONDOWN = 513;
   private static final int WM_LBUTTONUP = 514;
   private static final int WM_RBUTTONDOWN = 516;
   private static final int WM_RBUTTONUP = 517;
   private static final int WM_XBUTTONDOWN = 523;
   private static final int WM_XBUTTONUP = 524;
   public static final int MK_LBUTTON = 1;
   public static final int MK_RBUTTON = 2;
   public static final int MK_SHIFT = 4;
   public static final int MK_CONTROL = 8;
   private static final int MK_XBUTTON1 = 32;
   private static final int MK_XBUTTON2 = 64;
   static long releasedNanos;

   private KeyInjector() {
   }

   public static boolean available() {
      return error == null && hwnd() != 0L;
   }

   public static String error() {
      return error != null ? error : (hwnd() == 0L ? "no LWJGL Windows display" : "");
   }

   static long hwnd() {
      if (error != null) {
         return 0L;
      } else {
         try {
            Object display = currentDisplay.get(null);
            return display == null ? 0L : hwndField.getLong(display);
         } catch (Throwable var1) {
            return 0L;
         }
      }
   }

   private static int[] win32(int lwjglKey) {
      switch (lwjglKey) {
         case 1:
            return new int[]{27, 1, 0};
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 10:
            return new int[]{49 + lwjglKey - 2, lwjglKey, 0};
         case 14:
            return new int[]{8, 14, 0};
         case 15:
            return new int[]{9, 15, 0};
         case 17:
            return new int[]{87, 17, 0};
         case 19:
            return new int[]{82, 19, 0};
         case 29:
            return new int[]{17, 29, 0};
         case 34:
            return new int[]{71, 34, 0};
         case 42:
            return new int[]{16, 42, 0};
         case 54:
            return new int[]{16, 54, 0};
         case 56:
            return new int[]{18, 56, 0};
         case 59:
         case 60:
         case 61:
         case 62:
         case 63:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
            return new int[]{112 + lwjglKey - 59, lwjglKey, 0};
         case 87:
            return new int[]{122, 87, 0};
         case 88:
            return new int[]{123, 88, 0};
         case 157:
            return new int[]{17, 29, 1};
         case 199:
            return new int[]{36, 71, 1};
         case 205:
            return new int[]{39, 77, 1};
         case 207:
            return new int[]{35, 79, 1};
         case 210:
            return new int[]{45, 82, 1};
         default:
            String name = Keyboard.getKeyName(lwjglKey);
            return name != null && name.length() == 1 && name.charAt(0) >= 'A' && name.charAt(0) <= 'Z' ? new int[]{name.charAt(0), lwjglKey, 0} : null;
      }
   }

   public static boolean supports(int lwjglKey) {
      return win32(lwjglKey) != null;
   }

   public static void down(int lwjglKey) {
      send(lwjglKey, false);
   }

   public static void up(int lwjglKey) {
      send(lwjglKey, true);
   }

   public static void repeat(int lwjglKey) {
      int[] k = win32(lwjglKey);
      message(256, k[0], 1L | (long)k[1] << 16 | (long)k[2] << 24 | 1073741824L);
   }

   public static void tap(int lwjglKey) {
      send(lwjglKey, false);
      send(lwjglKey, true);
   }

   static void holding(int lwjglKey, Runnable what) {
      ByteBuffer keys;
      try {
         Field f = Keyboard.class.getDeclaredField("keyDownBuffer");
         f.setAccessible(true);
         keys = (ByteBuffer)f.get(null);
      } catch (ReflectiveOperationException var8) {
         throw new IllegalStateException(var8);
      }

      byte was = keys.get(lwjglKey);
      keys.put(lwjglKey, (byte)1);

      try {
         what.run();
      } finally {
         keys.put(lwjglKey, was);
      }
   }

   private static void send(int lwjglKey, boolean up) {
      int[] k = win32(lwjglKey);
      if (k == null) {
         throw new IllegalArgumentException("no Win32 mapping for LWJGL key " + lwjglKey);
      } else {
         long h = hwnd();
         if (h == 0L) {
            throw new IllegalStateException("key injection unavailable: " + error());
         } else {
            long lParam = 1L | (long)k[1] << 16 | (long)k[2] << 24 | (up ? 3221225472L : 0L);

            try {
               sendMessage.invoke(null, h, (long)((up ? 257 : 256) + (k[0] == 18 ? 4 : 0)), (long)k[0], lParam);
            } catch (Exception var8) {
               throw new IllegalStateException("SendMessage failed", var8);
            }
         }
      }
   }

   public static void key(int virtualKey, int scanCode, boolean up) {
      message(up ? 257 : 256, virtualKey, 1L | (long)scanCode << 16 | (up ? 3221225472L : 0L));
   }

   public static void character(char c) {
      message(258, c, 1L);
   }

   public static void sideButton(int which, boolean down, int held) {
      int self = which == 1 ? 32 : 64;
      long wParam = (long)which << 16 | (held | (down ? self : 0));
      message(down ? 523 : 524, wParam, 0L);
   }

   public static void mouseMove(int x, int y) {
      message(512, 0L, (long)(y & 65535) << 16 | x & 65535);
   }

   public static void rightClick() {
      message(516, 2L, 0L);
      message(517, 0L, 0L);
   }

   public static void leftClick() {
      message(513, 1L, 0L);
      message(514, 0L, 0L);
   }

   public static void leftButton(boolean down) {
      message(down ? 513 : 514, down ? 1L : 0L, 0L);
   }

   public static void wheel(int notches) {
      message(522, (long)(notches * 120 & 65535) << 16, 0L);
   }

   private static void message(int msg, long wParam, long lParam) {
      if (msg == 514 || msg == 517 || msg == 524) {
         releasedNanos = System.nanoTime();
      }

      long h = hwnd();
      if (h == 0L) {
         throw new IllegalStateException("mouse injection unavailable: " + error());
      } else {
         try {
            sendMessage.invoke(null, h, (long)msg, wParam, lParam);
         } catch (Exception var8) {
            throw new IllegalStateException("SendMessage failed", var8);
         }
      }
   }

   static {
      try {
         Class<?> wd = Class.forName("org.lwjgl.opengl.WindowsDisplay");
         sendMessage = wd.getDeclaredMethod("sendMessage", long.class, long.class, long.class, long.class);
         sendMessage.setAccessible(true);
         currentDisplay = wd.getDeclaredField("current_display");
         currentDisplay.setAccessible(true);
         hwndField = wd.getDeclaredField("hwnd");
         hwndField.setAccessible(true);
      } catch (Throwable var1) {
         error = var1.toString();
      }
   }
}
