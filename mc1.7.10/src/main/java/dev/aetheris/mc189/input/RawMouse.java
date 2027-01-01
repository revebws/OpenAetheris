package dev.aetheris.mc189.input;

import dev.aetheris.arc.api.ArcRawInput;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.input.RawLook;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.uitest.RawInputTest;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.Display;

public final class RawMouse {
   private static final RawLook LOOK = new RawLook();
   private static ArcRawInput raw;
   private static RawInputTest test;
   private static String state = "not started";
   private static boolean systemScale;
   private static boolean taken;
   private static boolean lwjglMoved;
   private static boolean asked;
   public static boolean testInactive;
   public static boolean testNobodyAsks;
   public static long rawFrames;

   private RawMouse() {
   }

   public static boolean requested() {
      return !"false".equalsIgnoreCase(System.getProperty("aetheris.rawinput", "true").trim());
   }

   public static void start(Minecraft mc) {
      test = RawInputTest.createIfRequested(mc);
      if (raw == null) {
         if (!requested()) {
            off("off (-Daetheris.rawinput=false)");
         } else {
            int feature = Runtime.version().feature();
            if (feature < 22) {
               off("Java " + feature + " has no FFM (needs 22+)");
            } else {
               String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
               if (!os.startsWith("windows") && !os.startsWith("linux")) {
                  off(os + " is neither Windows nor Linux");
               } else {
                  String dll = System.getProperty("aetheris.arc.dll");
                  Path override = dll != null && !dll.isEmpty() ? Path.of(dll) : null;
                  int flags = "false".equalsIgnoreCase(System.getProperty("aetheris.rawinput.hold")) ? 2 : 0;

                  try {
                     Class<?> f = Class.forName("dev.aetheris.arc.ArcRawInputFactory", true, RawMouse.class.getClassLoader());
                     raw = (ArcRawInput)f.getMethod("start", Path.class, int.class).invoke(null, override, flags);
                  } catch (InvocationTargetException var7) {
                     off("unavailable: " + var7.getCause());
                     return;
                  } catch (Throwable var8) {
                     off("unavailable: " + var8);
                     return;
                  }

                  state = "on";
                  AetherisClient.LOGGER.info("[rawinput] on: {}", raw.describe());
               }
            }
         }
      }
   }

   private static void off(String why) {
      state = "vanilla (" + why + ")";
      AetherisClient.LOGGER.info("[rawinput] {}: vanilla mouse input", why);
   }

   public static String state() {
      return state;
   }

   public static ArcRawInput raw() {
      return raw;
   }

   public static void loop(Minecraft mc) {
      if (test != null) {
         test.frame();
      }

      if (raw != null) {
         boolean looking = mc.f_92501186 && !testInactive && Display.isActive();
         if (looking != LOOK.on()) {
            if (looking) {
               grab();
            } else {
               ungrab();
            }
         } else if (looking) {
            if (asked) {
               LOOK.asked();
            } else if (LOOK.unasked(raw.packets() + raw.injectedPackets())) {
               giveUp("another part of the game reads the mouse itself");
               return;
            }

            if (raw.repairs() >= 3) {
               LOOK.giveUp();
               giveUp("another part of the game keeps taking the mouse's packets");
            }
         }

         asked = false;
      }
   }

   public static void grab() {
      if (raw != null && !testInactive) {
         raw.look(LOOK.begin());
         taken = false;
      }
   }

   public static void ungrab() {
      if (raw != null && LOOK.on()) {
         LOOK.end();
         raw.look(0);
      }
   }

   private static boolean unscaled() {
      AetherisCore core = AetherisCore.get();
      return core == null || core.modules.client.rawInput.get();
   }

   public static int x(int lwjgl) {
      if (raw != null && LOOK.on() && !testNobodyAsks) {
         take();
         taken = true;
         asked = true;
         lwjglMoved = lwjgl != 0;
         rawFrames++;
         int x = LOOK.takeX();
         return lwjglMoved && LOOK.touch(raw.packets(), raw.refusedPackets()) ? lwjgl : x;
      } else {
         return lwjgl;
      }
   }

   public static int y(int lwjgl) {
      if (raw != null && LOOK.on() && !testNobodyAsks) {
         if (!taken) {
            take();
         }

         taken = false;
         int y = LOOK.takeY();
         if (lwjgl != 0 || lwjglMoved) {
            if (LOOK.touch(raw.packets(), raw.refusedPackets())) {
               return lwjgl;
            }

            if (LOOK.lwjglMoved(raw.packets())) {
               giveUp("no packets while LWJGL saw the mouse move");
               return lwjgl;
            }
         }

         return y;
      } else {
         return lwjgl;
      }
   }

   private static void take() {
      ArcRawInput r = raw;
      if (systemScale == unscaled()) {
         systemScale = !systemScale;
         r.systemScale(systemScale);
      }

      if (r.look() == LOOK.number()) {
         LOOK.add(r.take());
      }
   }

   private static void giveUp(String why) {
      ArcRawInput r = raw;
      raw = null;
      state = "vanilla (" + why + ")";
      AetherisClient.LOGGER.warn("[rawinput] {} ({}): vanilla mouse input", why, r.describe());
      r.stop();
   }
}
