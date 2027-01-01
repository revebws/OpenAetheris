package dev.aetheris.mc189.video;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.D3d11Probe;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.system.WindowsCalls;
import java.io.File;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import org.lwjgl.LWJGLException;
import org.lwjgl.LWJGLUtil;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

public final class BorderlessWindow {
   private static final String UNDECORATED = "org.lwjgl.opengl.Window.undecorated";
   private static final String STARTED_WITH = System.getProperty("org.lwjgl.opengl.Window.undecorated");
   private static final boolean LINUX = LWJGLUtil.getPlatform() == 1;
   private static boolean active;
   private static int windowedWidth;
   private static int windowedHeight;
   private static int windowedX = -1;
   private static int windowedY = -1;

   private BorderlessWindow() {
   }

   public static boolean active() {
      return active;
   }

   public static boolean wanted() {
      if (LINUX) {
         return false;
      } else {
         AetherisCore core = AetherisClient.core();
         return core == null
            ? wantedAtStart(Minecraft.m_20213497().f_25803373)
            : core.modules.video.fullscreenMode.get() == VideoSettings.FullscreenMode.BORDERLESS;
      }
   }

   public static boolean arcAtStart() {
      return Opt.arcFullRequested() || probeRequested();
   }

   public static boolean arcNow() {
      return Opt.arcFrameRequested() && ArcFrame.full() || probeRequested();
   }

   private static boolean probeRequested() {
      return "d3d11-probe".equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim());
   }

   public static boolean wantedAtStart(File gameDir) {
      File file = new File(gameDir, "aetheris/config.json");
      if (!LINUX && file.isFile()) {
         try {
            boolean var5;
            try (Reader r = new InputStreamReader(Files.newInputStream(file.toPath()), StandardCharsets.UTF_8)) {
               JsonElement root = new JsonParser().parse(r);
               JsonElement mode = member(member(member(root, "video"), "settings"), "fullscreenMode");
               var5 = mode != null && mode.isJsonPrimitive() && VideoSettings.FullscreenMode.BORDERLESS.name().equals(mode.getAsString());
            }

            return var5;
         } catch (Exception var8) {
            AetherisClient.LOGGER.warn("Could not read the fullscreen mode from {}: {}", file, var8.toString());
            return false;
         }
      } else {
         return false;
      }
   }

   private static JsonElement member(JsonElement e, String name) {
      return e != null && e.isJsonObject() ? ((JsonObject)e).get(name) : null;
   }

   public static int[] atStart(int windowedW, int windowedH) throws LWJGLException {
      DisplayMode desk = Display.getDesktopDisplayMode();
      windowedWidth = windowedW;
      windowedHeight = windowedH;
      windowedX = -1;
      windowedY = -1;
      System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
      Display.setLocation(0, 0);
      Display.setDisplayMode(new DisplayMode(desk.getWidth(), desk.getHeight()));
      active = true;
      AetherisClient.LOGGER.info("Borderless fullscreen at start: {}x{}", desk.getWidth(), desk.getHeight());
      return new int[]{desk.getWidth(), desk.getHeight()};
   }

   public static int[] monitor() {
      DisplayMode desk = Display.getDesktopDisplayMode();
      int[] of = null;
      WindowsCalls windows = WindowsCalls.open();
      if (windows != null) {
         try {
            of = windows.monitorOf(D3d11Probe.gameHwnd());
         } catch (LinkageError | RuntimeException var4) {
            AetherisClient.LOGGER.warn("The main monitor is used: {}", var4.toString());
         }
      }

      return place(of, desk.getWidth(), desk.getHeight());
   }

   static int[] place(int[] monitor, int mainW, int mainH) {
      boolean another = monitor != null && (monitor[0] != 0 || monitor[1] != 0) && monitor[2] > 0 && monitor[3] > 0;
      return another ? monitor : new int[]{0, 0, mainW, mainH};
   }

   public static int[] set(boolean on, int currentW, int currentH) throws LWJGLException {
      if (on) {
         int[] m = monitor();
         windowedWidth = currentW;
         windowedHeight = currentH;
         windowedX = Display.getX();
         windowedY = Display.getY();
         Display.setResizable(false);
         System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
         Display.setLocation(m[0], m[1]);
         Display.setDisplayMode(new DisplayMode(m[2], m[3]));
         active = true;
         AetherisClient.LOGGER.info("Borderless fullscreen on: {}x{} at {}, {}", m[2], m[3], m[0], m[1]);
         return new int[]{m[2], m[3]};
      } else {
         if (STARTED_WITH == null) {
            System.clearProperty("org.lwjgl.opengl.Window.undecorated");
         } else {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", STARTED_WITH);
         }

         int w = Math.max(1, windowedWidth);
         int h = Math.max(1, windowedHeight);
         Display.setLocation(windowedX, windowedY);
         Display.setDisplayMode(new DisplayMode(w, h));
         Display.setResizable(true);
         active = false;
         AetherisClient.LOGGER.info("Borderless fullscreen off: {}x{}", w, h);
         return new int[]{w, h};
      }
   }
}
