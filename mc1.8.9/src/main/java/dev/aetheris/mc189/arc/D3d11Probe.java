package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcWindowProbe;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.diag.FrameProf;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.PauseScreen;
import dev.aetheris.mc189.mixin.GuiScreenAccessor;
import dev.aetheris.mc189.perf.PerfConfig;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.LWJGLUtil;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public final class D3d11Probe {
   public static final boolean REQUESTED = "d3d11-probe".equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim());
   private static final boolean HALF = "half".equalsIgnoreCase(System.getProperty("aetheris.d3d11probe.cover", "full"));
   private static final boolean STOP_PARENT_SWAP = "stop".equalsIgnoreCase(System.getProperty("aetheris.d3d11probe.parentswap", "keep"));
   private static final boolean F11_BORDERLESS = !"vanilla".equalsIgnoreCase(System.getProperty("aetheris.d3d11probe.f11", "borderless"));
   private static final String TEST = System.getProperty("aetheris.d3d11probe.test", "false").trim().toLowerCase(Locale.ROOT);
   private static final int SKIP_GL_AFTER_TICKS = Integer.getInteger("aetheris.d3d11probe.skipgl", 0);
   private static int worldTicks;
   private static final int BACKGROUND = -15715268;
   private static Minecraft mc;
   private static ArcWindowProbe probe;
   private static ArcHud hud;
   private static D3d11Probe.ProbeTest test;
   private static Field currentDisplay;
   private static Field hwndField;
   private static Method x11Window;
   static long loopFrames;
   static long glSwaps;
   static long glSwapsSkipped;
   static long lastLoopNanos;
   static long maxLoopGapNanos;
   private static long lastPresentFlags;
   private static boolean borderless;
   static boolean allowVanillaFullscreen;
   private static long secStart;
   private static long secLoop;
   private static long secSwaps;
   private static long secSkippedSwaps;
   private static long[] secStats;
   private static final List<String> lines = new ArrayList<>();
   private static C_43718703 scaled;
   private static int scaledW = -1;
   private static int scaledH = -1;
   private static int scaledGui = -1;

   private D3d11Probe() {
   }

   public static boolean active() {
      return probe != null;
   }

   static ArcWindowProbe probe() {
      return probe;
   }

   public static void init(Minecraft minecraft) {
      if (REQUESTED && probe == null) {
         mc = minecraft;
         int feature = Runtime.version().feature();
         if (feature < 22) {
            AetherisClient.LOGGER.warn("[d3d11probe] Java {} has no FFM (needs 22+): probe off", feature);
         } else {
            long hwnd = gameHwnd();
            if (hwnd == 0L) {
               AetherisClient.LOGGER.warn("[d3d11probe] no LWJGL Windows display: probe off");
            } else {
               String dll = System.getProperty("aetheris.arc.dll");
               Path override = dll != null && !dll.isEmpty() ? Path.of(dll) : null;
               Consumer<String> log = sx -> AetherisClient.LOGGER.info(sx);

               try {
                  Class<?> f = Class.forName("dev.aetheris.arc.ArcProbeFactory", true, D3d11Probe.class.getClassLoader());
                  probe = (ArcWindowProbe)f.getMethod("open", Path.class, long.class, int.class, Consumer.class)
                     .invoke(null, override, hwnd, HALF ? 1 : 0, log);
               } catch (InvocationTargetException var9) {
                  AetherisClient.LOGGER.warn("[d3d11probe] unavailable: {}", String.valueOf(var9.getCause()));
                  return;
               } catch (Throwable var10) {
                  AetherisClient.LOGGER.warn("[d3d11probe] unavailable: {}", var10.toString());
                  return;
               }

               try {
                  hud = new ArcHud(mc, probe.renderer(), false);
               } catch (RuntimeException var8) {
                  AetherisClient.LOGGER.warn("[d3d11probe] HUD unavailable ({}): background only", var8.toString());
               }

               long[] s = probe.stats();
               AetherisClient.LOGGER.info("[d3d11probe] {}", probe.describe());
               AetherisClient.LOGGER
                  .info(
                     "[d3d11probe] window: parent client {}x{}, dpi {}, thread DPI awareness {} ({}), parent style 0x{} ex 0x{}; cover {}, parent swap {}, F11 {}",
                     s[12],
                     s[13],
                     s[14],
                     s[15],
                     awarenessName(s[15]),
                     Long.toHexString(s[16]),
                     Long.toHexString(s[17]),
                     HALF ? "left half" : "whole client area",
                     STOP_PARENT_SWAP ? "stop" : "keep",
                     F11_BORDERLESS ? "borderless" : "vanilla"
                  );
               if (!"false".equals(TEST)) {
                  test = new D3d11Probe.ProbeTest(mc, "capture".equals(TEST));
               }

               secStart = System.nanoTime();
               secStats = s;
            }
         }
      }
   }

   static String awarenessName(long v) {
      switch ((int)v) {
         case 0:
            return "unaware";
         case 1:
            return "system aware";
         case 2:
            return "per monitor";
         case 3:
            return "per monitor v2";
         default:
            return "unknown";
      }
   }

   public static void frame() {
      ArcWindowProbe p = probe;
      if (p != null) {
         long now = System.nanoTime();
         if (lastLoopNanos != 0L) {
            maxLoopGapNanos = Math.max(maxLoopGapNanos, now - lastLoopNanos);
         }

         lastLoopNanos = now;
         loopFrames++;
         if (FrameProf.ON) {
            FrameProf.start("d3d11probe.frame");
         }

         draw(p);
         lastPresentFlags = p.present(gameHwnd());
         if (FrameProf.ON) {
            FrameProf.end();
         }

         if (now - secStart >= 1000000000L) {
            logSecond(now);
         }
      }
   }

   private static void draw(ArcWindowProbe p) {
      C_43718703 sr = childResolution();
      float w = (float)sr.m_31221441();
      float h = (float)sr.m_98453558();
      ArcRenderer r = p.renderer();
      if (r.uiBegin(w, h, 0, 0)) {
         r.uiRect(0.0F, 0.0F, w, h, -15715268);
         float x = (float)(loopFrames % 480L) / 480.0F * (w - 24.0F);
         r.uiRect(x, h - 8.0F, x + 24.0F, h - 3.0F, -1);
         r.uiEnd();
      }

      if (hud != null) {
         hud.render(AetherisClient.core().modules.getHudModules(), sr, lines);
      }
   }

   private static C_43718703 childResolution() {
      int w = HALF ? Math.max(1, mc.f_31800787 / 2) : mc.f_31800787;
      if (scaled == null || scaledW != w || scaledH != mc.f_74192110 || scaledGui != mc.f_58088711.f_16434998) {
         int real = mc.f_31800787;
         mc.f_31800787 = w;

         try {
            scaled = new C_43718703(mc);
         } finally {
            mc.f_31800787 = real;
         }

         scaledW = w;
         scaledH = mc.f_74192110;
         scaledGui = mc.f_58088711.f_16434998;
      }

      return scaled;
   }

   private static void logSecond(long now) {
      long[] s = probe.stats();
      long[] o = secStats;
      double secs = (now - secStart) / 1.0E9;
      long presents = s[1] - o[1];
      long skipped = s[2] - o[2];
      double presentUs = presents > 0L ? (s[3] - o[3]) / 1000.0 / presents : 0.0;
      long frames = s[0] - o[0];
      double frameUs = frames > 0L ? (s[4] - o[4]) / 1000.0 / frames : 0.0;
      double waitUs = frames > 0L ? (s[5] - o[5]) / 1000.0 / frames : 0.0;
      long loop = loopFrames - secLoop;
      long swaps = glSwaps - secSwaps;
      long skippedSwaps = glSwapsSkipped - secSkippedSwaps;
      AetherisClient.LOGGER
         .info(
            String.format(
               Locale.ROOT,
               "[d3d11probe] sec %.2f: loop frames %d, d3d11 presents %d (skipped %d), present %.1f us avg / %.1f us max, probe frame %.1f us avg (latency wait %.1f), GL swaps %d (skipped %d), child %dx%d, window %dx%d, flags %d",
               secs,
               loop,
               presents,
               skipped,
               presentUs,
               s[21] / 1000.0,
               frameUs,
               waitUs,
               swaps,
               skippedSwaps,
               s[10],
               s[11],
               s[12],
               s[13],
               lastPresentFlags
            )
         );
      lines.clear();
      lines.add("Aetheris D3D11 window probe (M3 step 0)");
      lines.add(
         String.format(
            Locale.ROOT,
            "game loop %d/s  D3D11 presents %d/s  GL swaps %d/s%s",
            Math.round(loop / secs),
            Math.round(presents / secs),
            Math.round(swaps / secs),
            STOP_PARENT_SWAP ? " (parent swap stopped)" : ""
         )
      );
      lines.add(String.format(Locale.ROOT, "present %.1f us avg  %.1f us max  child %dx%d  dpi %d", presentUs, s[21] / 1000.0, s[10], s[11], s[14]));
      probe.resetMax();
      secStats = s;
      secStart = now;
      secLoop = loopFrames;
      secSwaps = glSwaps;
      secSkippedSwaps = glSwapsSkipped;
   }

   public static boolean skipGlSwap() {
      if (probe != null && STOP_PARENT_SWAP) {
         glSwapsSkipped++;
         return true;
      } else {
         glSwaps++;
         return false;
      }
   }

   public static boolean toggleFullscreen() {
      if (probe != null && F11_BORDERLESS && !allowVanillaFullscreen) {
         borderless = !borderless;
         int r = probe.windowOp(1, borderless ? 1 : 0, 0);
         AetherisClient.LOGGER.info("[d3d11probe] borderless {} ({})", borderless ? "on" : "off", r);
         return true;
      } else {
         return false;
      }
   }

   static boolean borderless() {
      return borderless;
   }

   public static void tick() {
      if (test != null && probe != null) {
         test.tick();
      }

      if (SKIP_GL_AFTER_TICKS > 0 && probe != null && mc.f_26407825 != null && ++worldTicks == SKIP_GL_AFTER_TICKS) {
         mc.f_96786561 = true;
         AetherisClient.LOGGER.info("[d3d11probe] skipgl: vanilla world and GUI rendering is off from now on; loop frames are no game frames (not FPS)");
      }
   }

   public static void shutdown() {
      ArcWindowProbe p = probe;
      probe = null;
      if (p != null) {
         long[] s = p.stats();
         AetherisClient.LOGGER
            .info(
               "[d3d11probe] closing: {} frames, {} presents, {} skipped, {} reattaches, {} child resizes, {} buffer resizes, {} device recreations, GL swaps {} (skipped {})",
               s[0],
               s[1],
               s[2],
               s[6],
               s[7],
               s[8],
               s[9],
               glSwaps,
               glSwapsSkipped
            );
         p.close();
      }
   }

   public static long gameHwnd() {
      try {
         if (LWJGLUtil.getPlatform() == 1) {
            if (x11Window == null) {
               Method m = Class.forName("org.lwjgl.opengl.LinuxDisplay").getDeclaredMethod("getWindow");
               m.setAccessible(true);
               x11Window = m;
            }

            return Display.isCreated() ? (Long)x11Window.invoke(null) : 0L;
         } else {
            if (hwndField == null) {
               Class<?> wd = Class.forName("org.lwjgl.opengl.WindowsDisplay");
               Field cd = wd.getDeclaredField("current_display");
               cd.setAccessible(true);
               Field h = wd.getDeclaredField("hwnd");
               h.setAccessible(true);
               currentDisplay = cd;
               hwndField = h;
            }

            Object display = currentDisplay.get(null);
            return display == null ? 0L : hwndField.getLong(display);
         }
      } catch (Throwable var3) {
         return 0L;
      }
   }

   static final class ProbeTest {
      private final Minecraft mc;
      private final boolean captureOnly;
      private final File out;
      private final List<String> report = new ArrayList<>();
      private int passed;
      private int failed;
      private int readyTicks;
      private int step;
      private int wait;
      private boolean input;
      private int backClip;
      private boolean done;
      private float yaw0;
      private int origW;
      private int origH;
      private int origX;
      private int origY;
      private long[] snap;
      private long loopSnap;
      private long nanoSnap;

      ProbeTest(Minecraft mc, boolean captureOnly) {
         this.mc = mc;
         this.captureOnly = captureOnly;
         String o = System.getProperty("aetheris.d3d11probe.out");
         this.out = o != null && !o.isEmpty() ? new File(o) : new File(mc.f_25803373, "aetheris/d3d11probe");
         this.out.mkdirs();
      }

      private void check(String name, boolean ok, String detail) {
         if (ok) {
            this.passed++;
         } else {
            this.failed++;
         }

         String line = (ok ? "PASS " : "FAIL ") + name + (detail != null && !detail.isEmpty() ? " [" + detail + "]" : "");
         this.report.add(line);
         AetherisClient.LOGGER.info("[d3d11probe-test] {}", line);
      }

      private void note(String text) {
         this.report.add("NOTE " + text);
         AetherisClient.LOGGER.info("[d3d11probe-test] NOTE {}", text);
      }

      private void capture(String name) {
         File f = new File(this.out, name + ".bmp");
         boolean ok = D3d11Probe.probe.capture(f.getAbsolutePath());
         this.note("capture " + f + (ok ? "" : " refused (the game window is not in the foreground) or failed"));
      }

      private long[] stats() {
         return D3d11Probe.probe.stats();
      }

      private static long d(long[] now, long[] then, int i) {
         return now[i] - then[i];
      }

      private int[] buttonCentre(int id) {
         C_85740840 s = this.mc.f_70816363;
         if (s == null) {
            return null;
         } else if (s instanceof PauseScreen pause && id == 4) {
            int[] p = pause.buttonPoint("Back to game");
            return p == null ? null : new int[]{Math.round(p[0] * pause.getUiScale()), Math.round(p[1] * pause.getUiScale())};
         } else {
            for (C_85125467 b : ((GuiScreenAccessor)s).aetheris$getButtonList()) {
               if (b.f_92999450 == id && b.f_59331544) {
                  int scale = new C_43718703(this.mc).m_51467571();
                  return new int[]{(b.f_99054304 + b.m_28570376() / 2) * scale, (b.f_24716782 + 10) * scale};
               }
            }

            return null;
         }
      }

      private void key(int vk) {
         D3d11Probe.probe.windowOp(10, vk, 0);
         D3d11Probe.probe.windowOp(10, vk, 1);
      }

      void tick() {
         if (!this.done) {
            if (this.step == 0) {
               if (this.mc.f_26407825 == null || this.mc.f_28396371 == null || this.mc.f_70816363 != null) {
                  this.readyTicks = 0;
                  return;
               }

               if (++this.readyTicks < 100) {
                  return;
               }
            }

            if (this.wait > 0) {
               this.wait--;
            } else {
               try {
                  this.run();
               } catch (RuntimeException var2) {
                  this.check("step " + this.step + " ran without an exception", false, var2.toString());
                  this.finish();
               }
            }
         }
      }

      private void next(int ticks) {
         this.step++;
         this.wait = ticks;
      }

      private void run() {
         switch (this.step) {
            case 0:
               long[] s = this.stats();
               this.note(
                  String.format(
                     Locale.ROOT,
                     "window: client %dx%d, dpi %d, DPI awareness %s, style 0x%s ex 0x%s, child %dx%d",
                     s[12],
                     s[13],
                     s[14],
                     D3d11Probe.awarenessName(s[15]),
                     Long.toHexString(s[16]),
                     Long.toHexString(s[17]),
                     s[10],
                     s[11]
                  )
               );
               this.check("D3D11 presents arrive in game", s[1] > 100L, "presents " + s[1]);
               if (D3d11Probe.probe.windowOp(12, 0, 0) != 1) {
                  int r = D3d11Probe.probe.windowOp(7, 0, 0);
                  this.note("game window not in the foreground: SetForegroundWindow -> " + r);
                  if (r != 1) {
                     this.note("minimise -> " + D3d11Probe.probe.windowOp(4, 0, 0));
                     this.step = 8;
                     this.wait = 20;
                     return;
                  }
               }

               this.step = 9;
               this.wait = 5;
               return;
            case 1:
               this.input = D3d11Probe.probe.windowOp(12, 0, 0) == 1;
               this.check("the game window is in the foreground (real-input checks need it)", this.input, "");
               if (!this.input) {
                  this.step = 10;
                  return;
               }

               int clip = D3d11Probe.probe.windowOp(13, 0, 0);
               this.check(
                  "cursor grabbed in game with the child over the window (LWJGL grab + OS clip)",
                  this.mc.f_92501186 && Mouse.isGrabbed() && clip == 1,
                  "inGameHasFocus " + this.mc.f_92501186 + ", grabbed " + Mouse.isGrabbed() + ", cursor clip " + clip
               );
               this.yaw0 = this.mc.f_28396371.f_80130373;

               for (int i = 0; i < 5; i++) {
                  D3d11Probe.probe.windowOp(9, 120, 0);
               }

               this.next(10);
               return;
            case 2:
               this.check(
                  "mouse look (relative motion over the child) turns the player",
                  Math.abs(this.mc.f_28396371.f_80130373 - this.yaw0) > 1.0F,
                  String.format(Locale.ROOT, "yaw %.1f -> %.1f", this.yaw0, this.mc.f_28396371.f_80130373)
               );
               this.key(27);
               this.next(10);
               return;
            case 3:
               this.check(
                  "Escape (real key event) opens the pause menu",
                  this.mc.f_70816363 instanceof C_55401126 || this.mc.f_70816363 instanceof PauseScreen,
                  String.valueOf(this.mc.f_70816363)
               );
               int menuClip = D3d11Probe.probe.windowOp(13, 0, 0);
               this.check(
                  "cursor released in the menu (LWJGL + OS clip)",
                  !Mouse.isGrabbed() && menuClip == 0,
                  "grabbed " + Mouse.isGrabbed() + ", cursor clip " + menuClip
               );
               int[] back = this.buttonCentre(4);
               if (back == null) {
                  this.check("Back to Game button found", false, String.valueOf(this.mc.f_70816363));
                  this.step = 5;
                  return;
               }

               int r = D3d11Probe.probe.windowOp(8, back[0], back[1]);
               this.note("click at " + back[0] + "," + back[1] + " -> " + r);
               this.next(10);
               return;
            case 4:
               this.check("real click on Back to Game (over the child) closes the menu", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
               this.check(
                  "cursor grabbed again after the click",
                  this.mc.f_92501186 && Mouse.isGrabbed() && D3d11Probe.probe.windowOp(13, 0, 0) == 1,
                  "grabbed " + Mouse.isGrabbed() + ", cursor clip " + D3d11Probe.probe.windowOp(13, 0, 0)
               );
               this.next(5);
               return;
            case 5:
               this.key(161);
               this.next(10);
               return;
            case 6:
               this.check("menu key (real key event) opens the Aetheris menu", this.mc.f_70816363 instanceof AetherisScreen, String.valueOf(this.mc.f_70816363));
               this.key(27);
               this.next(10);
               return;
            case 7: {
               this.check("Escape closes the Aetheris menu", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
               long[] s_582 = this.stats();
               this.check(
                  "keyboard focus stays on the game window", s_582[19] == 1L && s_582[20] == 0L, "focus on parent " + s_582[19] + ", child got focus " + s_582[20] + "x"
               );
               this.step = 10;
               return;
            }
            case 8:
               this.note("restore -> " + D3d11Probe.probe.windowOp(5, 0, 0) + ", foreground " + D3d11Probe.probe.windowOp(12, 0, 0));
               this.step = 9;
               this.wait = 15;
               return;
            case 9:
               this.capture(D3d11Probe.HALF ? "world-half" : "world");
               if (this.captureOnly) {
                  this.finish();
                  return;
               }

               int cx = this.mc.f_31800787 / 4;
               int cy = this.mc.f_74192110 / 2;
               int hit = D3d11Probe.probe.windowOp(11, cx, cy);
               this.note("WindowFromPoint (game thread) over the child returns " + (hit == 1 ? "the child" : (hit == 2 ? "the game window" : "another window")));
               if (D3d11Probe.probe.windowOp(12, 0, 0) == 1 && !this.mc.f_92501186) {
                  this.note("click to grab the cursor -> " + D3d11Probe.probe.windowOp(8, cx, cy));
               }

               this.step = 1;
               this.wait = 15;
               return;
            case 10:
               this.snap = this.stats();
               this.origW = (int)this.snap[12];
               this.origH = (int)this.snap[13];
               this.origX = Display.getX();
               this.origY = Display.getY();
               this.note("before resize: client " + this.origW + "x" + this.origH + ", game " + this.mc.f_31800787 + "x" + this.mc.f_74192110);
               D3d11Probe.probe.windowOp(2, 1280, 720);
               this.next(20);
               return;
            case 11: {
               long[] s_623 = this.stats();
               this.check(
                  "resize: the game follows (1280x720)", this.mc.f_31800787 == 1280 && this.mc.f_74192110 == 720, this.mc.f_31800787 + "x" + this.mc.f_74192110
               );
               this.check(
                  "resize: the child and its swapchain follow",
                  s_623[10] == (D3d11Probe.HALF ? 640 : 1280) && s_623[11] == 720L && d(s_623, this.snap, 8) >= 1L,
                  s_623[10] + "x" + s_623[11] + ", buffer resizes " + d(s_623, this.snap, 8)
               );
               this.check("resize: presents continue", d(s_623, this.snap, 1) > 50L, "presents " + d(s_623, this.snap, 1));
               this.capture("resized");
               this.snap = s_623;
               D3d11Probe.probe.windowOp(3, this.origX + 80, this.origY + 60);
               this.next(10);
               return;
            }
            case 12: {
               long[] s_640 = this.stats();
               this.check(
                  "move: LWJGL sees the new position",
                  Display.getX() == this.origX + 80 && Display.getY() == this.origY + 60,
                  Display.getX() + "," + Display.getY()
               );
               this.check(
                  "move: presents continue, child size unchanged",
                  d(s_640, this.snap, 1) > 20L && d(s_640, this.snap, 7) == 0L,
                  "presents " + d(s_640, this.snap, 1) + ", child resizes " + d(s_640, this.snap, 7)
               );
               this.capture("moved");
               D3d11Probe.probe.windowOp(3, this.origX, this.origY);
               D3d11Probe.probe.windowOp(2, this.origW, this.origH);
               this.next(20);
               return;
            }
            case 13:
               this.check(
                  "restore size",
                  this.mc.f_31800787 == this.origW && this.mc.f_74192110 == this.origH,
                  this.mc.f_31800787 + "x" + this.mc.f_74192110 + ", expected " + this.origW + "x" + this.origH
               );
               this.snap = this.stats();
               this.mc.m_87006267();
               this.next(30);
               return;
            case 14: {
               long[] s_668 = this.stats();
               int mw = Display.getDesktopDisplayMode().getWidth();
               int mh = Display.getDesktopDisplayMode().getHeight();
               this.check(
                  "F11: borderless window over the monitor",
                  s_668[18] == 1L && s_668[12] == mw && s_668[13] == mh,
                  "client " + s_668[12] + "x" + s_668[13] + ", monitor " + mw + "x" + mh
               );
               this.check("F11: the game follows", this.mc.f_31800787 == mw && this.mc.f_74192110 == mh, this.mc.f_31800787 + "x" + this.mc.f_74192110);
               this.check(
                  "F11: child follows, presents continue, no reattach",
                  s_668[11] == mh && d(s_668, this.snap, 1) > 50L && d(s_668, this.snap, 6) == 0L,
                  "child " + s_668[10] + "x" + s_668[11] + ", presents " + d(s_668, this.snap, 1)
               );
               this.capture("borderless");
               this.mc.m_87006267();
               this.next(30);
               return;
            }
            case 15: {
               long[] s_688 = this.stats();
               this.check(
                  "F11 again: window restored",
                  s_688[18] == 0L && this.mc.f_31800787 == this.origW && this.mc.f_74192110 == this.origH,
                  this.mc.f_31800787 + "x" + this.mc.f_74192110 + ", expected " + this.origW + "x" + this.origH + ", borderless " + s_688[18]
               );
               this.snap = this.stats();
               this.loopSnap = D3d11Probe.loopFrames;
               this.nanoSnap = System.nanoTime();
               D3d11Probe.maxLoopGapNanos = 0L;
               this.check("minimise", D3d11Probe.probe.windowOp(4, 0, 0) >= 0, "");
               this.next(40);
               return;
            }
            case 16: {
               long[] s_703 = this.stats();
               double secs = (System.nanoTime() - this.nanoSnap) / 1.0E9;
               long loops = D3d11Probe.loopFrames - this.loopSnap;
               this.check(
                  "minimised: no presents, frames skipped",
                  d(s_703, this.snap, 1) <= 2L && d(s_703, this.snap, 2) > 0L,
                  "presents " + d(s_703, this.snap, 1) + ", skipped " + d(s_703, this.snap, 2)
               );
               this.check(
                  "minimised: the game loop keeps running without stalls",
                  loops > 20L && D3d11Probe.maxLoopGapNanos < 250000000L,
                  String.format(Locale.ROOT, "%.0f loop frames/s, longest gap %.1f ms", loops / secs, D3d11Probe.maxLoopGapNanos / 1000000.0)
               );
               this.snap = s_703;
               this.check("restore", D3d11Probe.probe.windowOp(5, 0, 0) >= 0, "");
               this.next(30);
               return;
            }
            case 17:
               long[] s_722 = this.stats();
               this.check("restored: presents resume", d(s_722, this.snap, 1) > 50L, "presents " + d(s_722, this.snap, 1));
               this.note("after restore: foreground " + D3d11Probe.probe.windowOp(12, 0, 0) + ", window " + this.mc.f_31800787 + "x" + this.mc.f_74192110);
               this.capture("restored");
               if (D3d11Probe.probe.windowOp(12, 0, 0) != 1) {
                  this.note(
                     "activating click after restore -> "
                        + D3d11Probe.probe.windowOp(8, this.mc.f_31800787 / 4, this.mc.f_74192110 / 2)
                        + ", foreground "
                        + D3d11Probe.probe.windowOp(12, 0, 0)
                  );
               }

               this.snap = s_722;
               this.note("focus away (a window of the probe's own is activated): " + D3d11Probe.probe.windowOp(6, 0, 0));
               this.next(20);
               return;
            case 18: {
               long[] s_740 = this.stats();
               int lostClip = D3d11Probe.probe.windowOp(13, 0, 0);
               this.check(
                  "focus lost: LWJGL reports inactive, OS cursor clip released",
                  !Display.isActive() && lostClip == 0,
                  "active "
                     + Display.isActive()
                     + ", cursor clip "
                     + lostClip
                     + ", Mouse.isGrabbed "
                     + Mouse.isGrabbed()
                     + ", inGameHasFocus "
                     + this.mc.f_92501186
                     + ", pauseOnLostFocus "
                     + this.mc.f_58088711.f_30564865
               );
               this.check("focus lost: presents continue", d(s_740, this.snap, 1) > 20L, "presents " + d(s_740, this.snap, 1));
               this.note("focus back: " + D3d11Probe.probe.windowOp(7, 0, 0));
               this.next(20);
               return;
            }
            case 19:
               this.check("focus back: LWJGL reports active", Display.isActive(), "active " + Display.isActive());
               if (this.mc.f_70816363 == null) {
                  this.note(
                     "foreground after focus back "
                        + D3d11Probe.probe.windowOp(12, 0, 0)
                        + "; click -> "
                        + D3d11Probe.probe.windowOp(8, this.mc.f_31800787 / 4, this.mc.f_74192110 / 2)
                  );
                  this.next(10);
               } else {
                  this.note("a screen is open after focus back (" + this.mc.f_70816363 + "): click skipped");
                  this.step = 21;
               }

               return;
            case 20:
               this.backClip = D3d11Probe.probe.windowOp(13, 0, 0);
               this.check(
                  "focus back: LWJGL still holds the grab",
                  this.mc.f_92501186 && Mouse.isGrabbed(),
                  "inGameHasFocus " + this.mc.f_92501186 + ", grabbed " + Mouse.isGrabbed()
               );
               this.note("focus back: OS cursor clip " + this.backClip);
               this.note("child hidden -> " + D3d11Probe.probe.windowOp(14, 0, 0) + "; focus away -> " + D3d11Probe.probe.windowOp(6, 0, 0));
               this.step = 24;
               this.wait = 20;
               return;
            case 21:
               if (!PerfConfig.bool("aetheris.d3d11probe.test.vanillafs", true)) {
                  this.step = 30;
                  return;
               }

               this.snap = this.stats();
               D3d11Probe.allowVanillaFullscreen = true;
               this.mc.m_87006267();
               D3d11Probe.allowVanillaFullscreen = false;
               this.next(60);
               return;
            case 22: {
               long[] s_802 = this.stats();
               this.check(
                  "LWJGL fullscreen: the probe reattaches to the new window",
                  d(s_802, this.snap, 6) == 1L && s_802[24] != this.snap[24],
                  "reattaches " + d(s_802, this.snap, 6) + ", fullscreen " + this.mc.m_57789599()
               );
               this.check(
                  "LWJGL fullscreen: presents continue at the new size",
                  d(s_802, this.snap, 1) > 50L && s_802[11] == s_802[13],
                  "presents " + d(s_802, this.snap, 1) + ", child " + s_802[10] + "x" + s_802[11] + ", parent " + s_802[12] + "x" + s_802[13]
               );
               this.capture("lwjgl-fullscreen");
               this.snap = s_802;
               D3d11Probe.allowVanillaFullscreen = true;
               this.mc.m_87006267();
               D3d11Probe.allowVanillaFullscreen = false;
               this.next(60);
               return;
            }
            case 23: {
               long[] s_822 = this.stats();
               this.check(
                  "LWJGL fullscreen off: reattached again, presents continue",
                  d(s_822, this.snap, 6) == 1L && d(s_822, this.snap, 1) > 50L,
                  "reattaches " + d(s_822, this.snap, 6) + ", window " + this.mc.f_31800787 + "x" + this.mc.f_74192110
               );
               this.step = 30;
               return;
            }
            case 24:
               this.note(
                  "child hidden, focus lost: active "
                     + Display.isActive()
                     + ", cursor clip "
                     + D3d11Probe.probe.windowOp(13, 0, 0)
                     + "; focus back -> "
                     + D3d11Probe.probe.windowOp(7, 0, 0)
               );
               this.next(20);
               return;
            case 25:
               int hiddenClip = D3d11Probe.probe.windowOp(13, 0, 0);
               this.note("child hidden, focus back: active " + Display.isActive() + ", cursor clip " + hiddenClip);
               this.check(
                  "focus back: the OS cursor clip is the same with and without the child",
                  hiddenClip == this.backClip,
                  "with the child " + this.backClip + ", child hidden " + hiddenClip
               );
               this.note("child shown -> " + D3d11Probe.probe.windowOp(14, 1, 0));
               this.step = 21;
               this.wait = 5;
               return;
            default:
               this.finish();
         }
      }

      private void finish() {
         this.done = true;
         long[] s = this.stats();
         this.report
            .add(
               0,
               String.format(
                  Locale.ROOT,
                  "d3d11probe test: %d passed, %d failed (cover %s, parent swap %s, F11 %s)",
                  this.passed,
                  this.failed,
                  D3d11Probe.HALF ? "half" : "full",
                  D3d11Probe.STOP_PARENT_SWAP ? "stop" : "keep",
                  D3d11Probe.F11_BORDERLESS ? "borderless" : "vanilla"
               )
            );
         this.report
            .add(
               String.format(
                  Locale.ROOT,
                  "totals: %d frames, %d presents, %d skipped, %d reattaches, %d buffer resizes, %d recreations",
                  s[0],
                  s[1],
                  s[2],
                  s[6],
                  s[8],
                  s[9]
               )
            );
         AetherisClient.LOGGER.info("[d3d11probe-test] {}", this.report.get(0));

         try {
            Files.write(new File(this.out, "d3d11probe-test.txt").toPath(), this.report, StandardCharsets.UTF_8);
         } catch (IOException var3) {
            AetherisClient.LOGGER.warn("[d3d11probe-test] could not write the report: {}", var3.toString());
         }

         if (System.getProperty("aetheris.bench") == null) {
            this.mc.m_12353564();
         }
      }
   }
}
