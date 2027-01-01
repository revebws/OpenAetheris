package dev.aetheris.mc189.input;

import dev.aetheris.mc189.AetherisClient;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class WaitingInput {
   public static final boolean ON = !"false".equalsIgnoreCase(System.getProperty("aetheris.quickinput"));
   static final int MOUSE_STATE = 1;
   static final int MOUSE_X = 2;
   static final int MOUSE_Y = 6;
   static final int MOUSE_WHEEL = 10;
   static final int MOUSE_TIME = 14;
   static final int KEY_STATE = 4;
   static final int KEY_CHARACTER = 5;
   static final int KEY_TIME = 9;
   static final int KEY_REPEAT = 17;
   static final int FULL = 25;
   private static final int MOST = 64;
   private static final Field MOUSE = buffer(Mouse.class);
   private static final Field KEYS = buffer(Keyboard.class);
   static final int[] mouseFrame = new int[64];
   static final int[] keyFrame = new int[64];
   private static int mouseKnown;
   private static int keysKnown;
   private static int frame;
   private static int number;
   private static int keyNumber;

   private WaitingInput() {
   }

   public static void number(ByteBuffer event) {
      if (ON) {
         int size = event.remaining();
         int at = event.position();
         if (size == 22) {
            event.putLong(at + 14, event.getLong(at + 14) + next());
         } else if (size == 18) {
            event.putLong(at + 9, event.getLong(at + 9) + keyNumber);
         }
      }
   }

   public static void keyArrived() {
      keyNumber = next();
   }

   private static int next() {
      return number = (number + 1) % 1000000;
   }

   private static Field buffer(Class<?> device) {
      try {
         Field f = device.getDeclaredField("readBuffer");
         f.setAccessible(true);
         return f;
      } catch (RuntimeException | ReflectiveOperationException var2) {
         AetherisClient.LOGGER.info("[input] {}: keys and wheel as in the unmodified game", var2.toString());
         return null;
      }
   }

   static ByteBuffer mouse() {
      return get(MOUSE);
   }

   static ByteBuffer keys() {
      return get(KEYS);
   }

   private static ByteBuffer get(Field f) {
      try {
         return ON && f != null ? (ByteBuffer)f.get(null) : null;
      } catch (IllegalAccessException var2) {
         return null;
      }
   }

   public static void frame() {
      ByteBuffer mouse = mouse();
      ByteBuffer keys = keys();
      if (mouse != null && keys != null) {
         frame++;
         mouseKnown = arrived(mouse.remaining() / 22, mouseKnown, mouseFrame);
         keysKnown = arrived(keys.remaining() / 18, keysKnown, keyFrame);
         if (mouseKnown > 25) {
            mouseKnown = joinMoves(mouse, mouseFrame, Mouse.isGrabbed());
         }
      }
   }

   private static int arrived(int waiting, int known, int[] frames) {
      waiting = Math.min(waiting, 64);

      for (int i = known; i < waiting; i++) {
         frames[i] = frame;
      }

      return waiting;
   }

   public static void tickEnd() {
      ByteBuffer mouse = mouse();
      ByteBuffer keys = keys();
      if (mouse != null && keys != null) {
         mouseKnown = taken(mouse.remaining() / 22, mouseKnown, mouseFrame);
         keysKnown = taken(keys.remaining() / 18, keysKnown, keyFrame);
      }
   }

   private static int taken(int waiting, int known, int[] frames) {
      if (waiting >= known) {
         return known;
      } else {
         System.arraycopy(frames, known - waiting, frames, 0, waiting);
         return waiting;
      }
   }

   static int joinMoves(ByteBuffer events, int[] frames, boolean relative) {
      int size = 22;
      int start = events.position();
      int count = events.remaining() / size;
      int tail = events.remaining() % size;
      int to = 0;
      boolean joined = false;

      for (int from = 0; from < count; from++) {
         int at = start + from * size;
         joined = !joined && from + 1 < count && isMove(events, at) && isMove(events, at + size);
         if (joined) {
            if (relative) {
               events.putInt(at + size + 2, events.getInt(at + size + 2) + events.getInt(at + 2));
               events.putInt(at + size + 6, events.getInt(at + size + 6) + events.getInt(at + 6));
            }
         } else {
            if (to != from) {
               move(events, at, start + to * size, size);
               frames[to] = frames[from];
            }

            to++;
         }
      }

      move(events, start + count * size, start + to * size, tail);
      events.limit(start + to * size + tail);
      return to;
   }

   private static boolean isMove(ByteBuffer events, int at) {
      return events.get(at) == -1 && events.getInt(at + 10) == 0;
   }

   private static void move(ByteBuffer b, int from, int to, int bytes) {
      for (int i = 0; i < bytes && from != to; i++) {
         b.put(to + i, b.get(from + i));
      }
   }
}
