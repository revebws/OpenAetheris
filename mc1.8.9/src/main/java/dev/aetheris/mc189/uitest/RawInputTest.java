package dev.aetheris.mc189.uitest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.arc.api.ArcRawInput;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.input.RawLook;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.input.RawMouse;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public final class RawInputTest {
   private static final String WORLD = "aetheris-rawinputtest";
   private static final String FRONT = System.getProperty("aetheris.rawinput.test.front", "");
   private static final int ROUNDS = 60;
   private final Minecraft mc;
   private final File outFile;
   private final List<Runnable> steps = new ArrayList<>();
   private final List<RawInputTest.Result> results = new ArrayList<>();
   private final long startNanos = System.nanoTime();
   private RawInputTest.State state = RawInputTest.State.WAIT_TITLE;
   private long stateNanos = System.nanoTime();
   private int stepIndex;
   private int waitFrames;
   private float sensitivity;
   private boolean invert;
   private boolean smooth;
   private boolean pauseOnLostFocus;
   private final boolean rawInputWas;
   private float yaw0;
   private float pitch0;
   private long absolute0;
   private long rawFrames0;
   private int scaled;
   private RawInputTest.Hand hand;
   private int wrongRounds;
   private long roundCounts;
   private String firstWrong = "";
   private Process front;
   private long waitUntil;
   private ArcRawInput given;
   private long window;
   private long watched;
   private long lastLoose;
   private int watchedFrames;
   private int heldFromFrame;
   private int losses;
   private boolean wasHeld;

   private RawInputTest(Minecraft mc) {
      this.mc = mc;
      this.outFile = new File(mc.f_25803373, "aetheris/rawinputtest.json");
      this.rawInputWas = AetherisCore.get().modules.client.rawInput.get();
      rawInput(true);
      this.buildSteps();
   }

   public static RawInputTest createIfRequested(Minecraft mc) {
      if (!Boolean.getBoolean("aetheris.rawinput.test")) {
         return null;
      } else {
         AetherisClient.LOGGER.info("[rawinputtest] raw input self-test enabled");
         return new RawInputTest(mc);
      }
   }

   public void frame() {
      if (this.state != RawInputTest.State.DONE) {
         long now = System.nanoTime();
         if (now - this.startNanos > 240000000000L) {
            this.check("test finished in time", false, "timed out in state " + this.state + " step " + this.stepIndex);
            this.finish();
         } else {
            long inState = (now - this.stateNanos) / 1000000L;
            switch (this.state) {
               case WAIT_TITLE:
                  if (this.mc.f_70816363 instanceof C_95462098 && inState >= 1000L) {
                     this.sensitivity = this.mc.f_58088711.f_92231362;
                     this.invert = this.mc.f_58088711.f_86849288;
                     this.smooth = this.mc.f_58088711.f_49392766;
                     this.pauseOnLostFocus = this.mc.f_58088711.f_30564865;
                     this.mc.f_58088711.f_30564865 = false;
                     this.mc.m_98129977().m_45678673("aetheris-rawinputtest");
                     C_06007608 ws = new C_06007608(4243L, C_36868821.f_11202516, false, false, C_61837504.f_74160535);
                     this.enter(RawInputTest.State.WORLD_LOADING);
                     this.mc.m_16362034("aetheris-rawinputtest", "aetheris-rawinputtest", ws);
                  }
                  break;
               case WORLD_LOADING:
                  if (this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null && inState >= 4000L) {
                     this.enter(RawInputTest.State.RUNNING);
                     AetherisClient.LOGGER.info("[rawinputtest] world ready, starting");
                  }
                  break;
               case RUNNING:
                  if (this.waitFrames > 0) {
                     this.waitFrames--;
                     return;
                  }

                  if (this.stepIndex >= this.steps.size()) {
                     this.finish();
                     return;
                  }

                  try {
                     this.steps.get(this.stepIndex++).run();
                  } catch (Throwable var6) {
                     AetherisClient.LOGGER.error("[rawinputtest] step " + this.stepIndex + " threw", var6);
                     this.check("step " + this.stepIndex + " ran without exception", false, var6.toString());
                  }
            }
         }
      }
   }

   private void enter(RawInputTest.State s) {
      this.state = s;
      this.stateNanos = System.nanoTime();
   }

   private void buildSteps() {
      this.steps.add(() -> {
         ArcRawInput r = RawMouse.raw();
         if (!RawMouse.requested()) {
            this.nothingRegistered();
            this.finish();
         } else {
            String renderer = ArcFrame.full() ? ArcFrame.rendererName() : "opengl";
            this.check("raw input is on (" + renderer + ")", r != null, RawMouse.state());
            if (r == null) {
               this.finish();
            } else {
               this.check("input thread running", r.running(), r.describe());
            }
         }
      });
      this.steps.add(() -> {
         boolean active = Display.isActive();
         this.check("game window active (needed for the in-game checks)", active, "Display.isActive " + active);
         if (!active) {
            this.finish();
         } else {
            this.mc.f_58088711.f_92231362 = 0.5F;
            this.mc.f_58088711.f_86849288 = false;
            this.mc.f_58088711.f_49392766 = false;
            C_57778754 p = this.mc.f_28396371;
            p.f_80130373 = p.f_74900774 = 0.0F;
            p.f_03549461 = p.f_45219594 = 0.0F;
            this.mc.m_57091929();
            this.rawFrames0 = RawMouse.rawFrames;
            this.waitFrames = 5;
         }
      });
      this.steps
         .add(
            () -> {
               ArcRawInput r = RawMouse.raw();
               this.check(
                  "in game: mouse grabbed",
                  this.mc.f_92501186 && Mouse.isGrabbed() && this.mc.f_70816363 == null,
                  "inGameHasFocus " + this.mc.f_92501186 + ", grabbed " + Mouse.isGrabbed()
               );
               int reg = r.registration();
               this.check(
                  "GetRegisteredRawInputDevices: mouse -> the input thread's window", reg == 1 && r.look() != 0, "registration " + reg + ", look " + r.look()
               );
               this.remember();
               this.inject(120, 0);
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "120 counts right -> MouseHelper.deltaX 120",
                  this.mc.f_50256989.f_95796491 == 120 && this.mc.f_50256989.f_78011092 == 0,
                  this.deltas() + realPackets()
               );
               this.check(
                  "view turned 18.00 degrees right (120 x 0.15 at sensitivity 50%)",
                  near(this.yaw() - this.yaw0, 18.0F) && near(this.pitch() - this.pitch0, 0.0F),
                  this.turned()
               );
               this.remember();
               this.inject(-7, 20);
               this.inject(7, 30);
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "two packets of one frame add up -> MouseHelper.deltaY -50 (LWJGL: y up)",
                  this.mc.f_50256989.f_95796491 == 0 && this.mc.f_50256989.f_78011092 == -50,
                  this.deltas() + realPackets()
               );
               this.check("view turned 7.50 degrees down", near(this.pitch() - this.pitch0, 7.5F) && near(this.yaw() - this.yaw0, 0.0F), this.turned());
               this.check(
                  "raw motion replaced LWJGL's in game", RawMouse.rawFrames > this.rawFrames0, "raw frames " + this.rawFrames0 + " -> " + RawMouse.rawFrames
               );
               this.remember();
               this.inject(500, 500);
               this.mc.m_52715402(new C_63704535());
               this.inject(300, 0);
               ArcRawInput r = RawMouse.raw();
               this.check(
                  "a screen opens: the look ends, the mouse stays registered",
                  r.look() == 0 && r.registration() == 1 && !this.mc.f_92501186,
                  "look " + r.look() + ", registration " + r.registration() + ", inGameHasFocus " + this.mc.f_92501186
               );
               this.waitFrames = 3;
            }
         );
      this.steps.add(() -> {
         this.inject(300, -300);
         this.mc.m_52715402(null);
         this.waitFrames = 3;
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "screen closed: mouse grabbed again",
                  this.mc.f_92501186 && Mouse.isGrabbed(),
                  "inGameHasFocus " + this.mc.f_92501186 + ", grabbed " + Mouse.isGrabbed()
               );
               this.check(
                  "no jump after closing a screen", near(this.yaw() - this.yaw0, 0.0F) && near(this.pitch() - this.pitch0, 0.0F), this.turned() + realPackets()
               );
               this.mc.m_52715402(new C_63704535());
               this.mc.m_52715402(null);
               this.inject(20, 0);
               this.waitFrames = 3;
            }
         );
      this.steps.add(() -> {
         this.check("motion after the grab counts from the first count on", near(this.yaw() - this.yaw0, 3.0F), this.turned() + realPackets());
         this.remember();
         RawMouse.testInactive = true;
         this.waitFrames = 3;
      });
      this.steps.add(() -> {
         this.inject(200, 100);
         this.waitFrames = 3;
      });
      this.steps.add(() -> {
         this.inject(200, 100);
         RawMouse.testInactive = false;
         this.waitFrames = 3;
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "no jump after a focus change", near(this.yaw() - this.yaw0, 0.0F) && near(this.pitch() - this.pitch0, 0.0F), this.turned() + realPackets()
               );
               this.check("and the mouse is still registered", RawMouse.raw().registration() == 1, RawMouse.raw().describe());
               this.absolute0 = RawMouse.raw().absolutePackets();
               this.position(30000, 30000);
               this.waitFrames = 2;
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "the first position of a tablet does not turn the view",
                  near(this.yaw() - this.yaw0, 0.0F) && near(this.pitch() - this.pitch0, 0.0F),
                  this.turned() + realPackets()
               );
               this.remember();
               this.position(30000 + 655350 / screenWidth(), 30000);
            }
         );
      this.steps
         .add(
            () -> {
               int x = this.mc.f_50256989.f_95796491;
               this.check(
                  "the next one turns it by the way between them (10 pixels)",
                  x >= 9 && x <= 11 && near(this.yaw() - this.yaw0, x * 0.15F),
                  this.deltas() + ", " + this.turned() + realPackets()
               );
               this.remember();
               this.position(60000, 5000);
            }
         );
      this.steps.add(() -> {
         this.check("a tablet's jump does not", near(this.yaw() - this.yaw0, 0.0F) && near(this.pitch() - this.pitch0, 0.0F), this.turned() + realPackets());
         this.check("the positions were seen as such", RawMouse.raw().absolutePackets() == this.absolute0 + 3L, RawMouse.raw().describe());
         this.remember();
         rawInput(false);
      });
      this.steps.add(() -> this.inject(32, 0));
      this.steps.add(() -> {
         this.scaled = this.mc.f_50256989.f_95796491;
         this.check("Raw Mouse Input off: Windows' pointer speed and acceleration", this.scaled > 0, "32 counts -> " + this.deltas() + realPackets());
         rawInput(true);
      });
      this.steps.add(() -> {
         this.inject(-120, 0);
         this.remember();
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "Raw Mouse Input on again: the device's counts",
                  this.mc.f_50256989.f_95796491 == -120 && near(this.yaw() - this.yaw0, -18.0F),
                  this.deltas() + ", " + this.turned()
               );
               ArcRawInput r = RawMouse.raw();
               int reg = r.registration();
               this.check("registration still ours at the end", reg == 1 && r.running(), r.describe());
            }
         );
      this.addHandSteps();
      this.steps
         .add(
            () -> {
               ArcRawInput r = RawMouse.raw();
               RawLook scratch = new RawLook();
               scratch.begin();
               long sink = 0L;
               double best = Double.MAX_VALUE;

               for (int round = 0; round < 5; round++) {
                  int n = 200000;
                  long t0 = System.nanoTime();

                  for (int i = 0; i < n; i++) {
                     if (!this.mc.f_92501186 || RawMouse.testInactive || !Display.isActive()) {
                        sink++;
                     }

                     if (r.look() != 0) {
                        scratch.add(r.take());
                     }

                     sink += scratch.takeX() + scratch.takeY();
                  }

                  best = Math.min(best, (double)(System.nanoTime() - t0) / n);
               }

               this.check(
                  "per-frame work under 1 us (CPU time, not FPS)",
                  best < 1000.0,
                  String.format("%.1f ns per frame (best of 5 x 200,000), sink %d", best, sink & 1L)
               );
            }
         );
      this.steps.add(() -> {
         this.given = RawMouse.raw();
         RawMouse.testNobodyAsks = true;
         this.hand = new RawInputTest.Hand(this.given);
         this.hand.start();
         this.waitUntil = System.nanoTime() + 3000000000L;
      });
      this.steps
         .add(
            () -> {
               if (RawMouse.raw() != null && System.nanoTime() < this.waitUntil) {
                  this.stepIndex--;
               } else {
                  RawMouse.testNobodyAsks = false;
                  this.hand.stopped = true;
                  this.check(
                     "a mod reads the mouse itself: raw input is given up and leaves nothing behind",
                     RawMouse.raw() == null && !this.given.running() && this.given.registration() == 0 && this.given.cursor() != 1,
                     RawMouse.state() + ", " + this.given.describe()
                  );
               }
            }
         );
   }

   private void addHandSteps() {
      this.steps.add(() -> {
         this.mc.m_52715402(new C_63704535());
         this.hand = new RawInputTest.Hand(RawMouse.raw());
         this.hand.start();
      });
      this.rounds("60 screens opened and closed under a fast hand", 60);
      this.steps.add(() -> {
         this.mc.m_52715402(null);
         this.watchCursor();
      });
      this.steps.add(() -> {
         if (!this.watching()) {
            this.check("a screen closes: the cursor is held on one pixel within 100 ms and stays so while the hand moves", this.heldSoon(), this.held());
            long t0 = System.nanoTime();
            this.mc.m_52715402(new C_63704535());
            this.freeWithin("a screen opens: the cursor is free", t0, 50);
            this.mc.m_52715402(null);
            this.waitFrames = 1;
         }
      });
      this.steps.add(this::grabAndLetGo);
      this.steps
         .add(
            () -> {
               if (!this.watching()) {
                  ArcRawInput r = RawMouse.raw();
                  int before = r.cursor();
                  long t0 = System.nanoTime();
                  long[] window = new long[]{-1L};
                  long[] free = new long[]{-1L};
                  boolean[] again = new boolean[]{false};
                  Thread watch = new Thread(() -> {
                     while (System.nanoTime() - t0 < 4900000000L) {
                        int cursor = r.cursor();
                        long t = System.nanoTime() - t0;
                        if (cursor != 1 && window[0] < 0L) {
                           window[0] = t;
                        }

                        if (cursor == 0 && free[0] < 0L) {
                           free[0] = t;
                        }

                        again[0] |= cursor == 1 && window[0] >= 0L || cursor != 0 && free[0] >= 0L;

                        try {
                           Thread.sleep(1L);
                        } catch (InterruptedException var10x) {
                           return;
                        }
                     }
                  }, "aetheris-rawinputtest-watch");
                  watch.start();

                  try {
                     Thread.sleep(5000L);
                     watch.join(1000L);
                  } catch (InterruptedException var10) {
                     Thread.currentThread().interrupt();
                  }

                  this.check(
                     "the game hangs for 5 s: the cursor has the window after half a second, is free after three and stays free",
                     before == 1 && window[0] >= 400000000L && window[0] < 700000000L && free[0] >= 0L && free[0] < 3300000000L && !again[0],
                     "cursor "
                        + before
                        + " before, the window's after "
                        + window[0] / 1000000L
                        + " ms, free after "
                        + free[0] / 1000000L
                        + " ms, held again "
                        + again[0]
                  );
                  this.watchCursor();
               }
            }
         );
      this.steps.add(() -> {
         if (!this.watching()) {
            this.check("the game goes on: the cursor is held again within 100 ms", this.heldSoon(), this.held());
            this.switchFullscreen();
         }
      });
      this.steps
         .add(
            () -> {
               if (!this.watching()) {
                  this.check(
                     "fullscreen: the cursor is held within 100 ms and stays so, the mouse is registered",
                     this.mc.m_57789599() && this.heldSoon() && RawMouse.raw().registration() == 1,
                     this.fullscreen()
                  );
                  long t0 = System.nanoTime();
                  this.mc.m_52715402(new C_63704535());
                  this.freeWithin("fullscreen, a screen opens: the cursor is free", t0, 50);
               }
            }
         );
      this.rounds("fullscreen, 10 screens under a fast hand", 10);
      this.steps.add(() -> {
         this.mc.m_52715402(null);
         this.switchFullscreen();
      });
      this.steps
         .add(
            () -> {
               if (!this.watching()) {
                  this.check(
                     "back in the window: the cursor is held within 100 ms and stays so, the mouse is registered",
                     !this.mc.m_57789599() && this.heldSoon() && RawMouse.raw().registration() == 1,
                     this.fullscreen()
                  );
                  this.grabTime();
               }
            }
         );
      if (!FRONT.isEmpty()) {
         this.steps.add(() -> {
            this.mc.m_52715402(null);

            try {
               this.front = new ProcessBuilder(FRONT, "--front", "-").start();
            } catch (IOException var2) {
               this.check("another program comes to the front", false, var2.toString());
            }

            this.waitUntil = System.nanoTime() + 5000000000L;
         });
         this.steps.add(this::waitForFront);
      }

      this.steps
         .add(
            () -> {
               this.hand.stopped = true;
               this.mc.m_52715402(new C_63704535());
               this.check(
                  "the hand is gone, a screen is open: the cursor is free",
                  RawMouse.raw().settle(1000) && RawMouse.raw().cursor() == 0,
                  "cursor " + RawMouse.raw().cursor()
               );
               this.mc.m_52715402(null);
               this.waitFrames = 3;
            }
         );
   }

   private void waitForFront() {
      if (this.front != null) {
         if (Display.isActive()) {
            if (System.nanoTime() < this.waitUntil) {
               this.stepIndex--;
            } else {
               this.check("another program comes to the front", false, "the game's window stayed active");
            }
         } else {
            long t0 = System.nanoTime();
            this.freeWithin("another program is in front: the cursor is free there", t0, 100);
            boolean held = false;

            while (System.nanoTime() - t0 < 1000000000L) {
               held |= RawMouse.raw().cursor() != 0;
               Thread.onSpinWait();
            }

            this.check("and stays free, though the hand moves on", !held, "cursor " + RawMouse.raw().cursor());

            try {
               this.front.waitFor(10L, TimeUnit.SECONDS);
            } catch (InterruptedException var5) {
               Thread.currentThread().interrupt();
            }

            this.waitFrames = 30;
         }
      }
   }

   private void rounds(String name, int rounds) {
      for (int i = 0; i < rounds; i++) {
         int round = i;
         this.steps.add(() -> {
            this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
            this.mc.m_52715402(null);
            this.waitFrames = round % 7;
         });
         this.steps.add(() -> {
            this.roundCounts = this.hand.rest();
            this.waitFrames = 1;
         });
         this.steps.add(() -> {
            long view = Math.round(this.yaw() / 0.15);
            if ((view != this.roundCounts || !this.mc.f_92501186) && this.wrongRounds++ == 0) {
               this.firstWrong = ", first in round " + round + ": packets " + this.roundCounts + ", view " + view;
            }

            this.hand.goOn();
            this.mc.m_52715402(new C_63704535());
            if (round % 5 == 0) {
               this.mc.m_52715402(null);
               this.mc.m_52715402(new C_63704535());
            }

            this.waitFrames = round % 3;
         });
      }

      this.steps
         .add(
            () -> {
               this.check(
                  name + ": the view got exactly the counts since each grab",
                  this.wrongRounds == 0,
                  this.wrongRounds + " of " + rounds + " rounds wrong" + this.firstWrong + realPackets()
               );
               this.wrongRounds = 0;
               this.firstWrong = "";
            }
         );
   }

   private void grabAndLetGo() {
      ArcRawInput r = RawMouse.raw();
      int caught = 0;
      int held = 0;

      for (int i = 0; i < 300; i++) {
         long t0 = System.nanoTime();

         while (r.cursor() != 1 && System.nanoTime() - t0 < 200000000L) {
            r.take();
         }

         held += r.cursor() == 1 ? 1 : 0;
         this.mc.f_50256989.m_53328103();
         long t1 = System.nanoTime();

         while (System.nanoTime() - t1 < 3000000L) {
            Thread.onSpinWait();
         }

         caught += r.cursor() != 0 ? 1 : 0;
         this.mc.f_50256989.m_40457858();
      }

      this.check(
         "300 grabs and ungrabs under the hand: the cursor is free after every one",
         held == 300 && caught == 0,
         "held before " + held + " of 300, not free 3 ms after " + caught
      );
      this.watchCursor();
   }

   private void freeWithin(String name, long since, int millis) {
      ArcRawInput r = RawMouse.raw();

      while (r.cursor() != 0 && System.nanoTime() - since < 1000000000L) {
         Thread.onSpinWait();
      }

      long t = System.nanoTime() - since;
      this.check(
         name + " within " + millis + " ms", r.cursor() == 0 && t < millis * 1000000L, String.format("cursor %d after %.2f ms", r.cursor(), t / 1000000.0)
      );
   }

   private void switchFullscreen() {
      this.window = KeyInjector.hwnd();
      this.mc.m_87006267();
      this.watchCursor();
   }

   private void watchCursor() {
      this.watched = System.nanoTime();
      this.watchedFrames = 0;
      this.heldFromFrame = 0;
      this.losses = 0;
      this.wasHeld = false;
      this.lastLoose = 0L;
   }

   private boolean watching() {
      long t = System.nanoTime() - this.watched;
      if (t > 500000000L) {
         return false;
      } else {
         boolean held = RawMouse.raw().cursor() == 1;
         this.watchedFrames++;
         if (!held) {
            this.heldFromFrame = this.watchedFrames;
            this.losses = this.losses + (this.wasHeld ? 1 : 0);
            this.lastLoose = t;
         }

         this.wasHeld = held;
         this.stepIndex--;
         return true;
      }
   }

   private boolean heldSoon() {
      return RawMouse.raw().cursor() == 1 && this.lastLoose < 100000000L;
   }

   private String held() {
      return String.format(
         "cursor %d, held for good after %.1f ms and %d of %d frames, lost again %d times",
         RawMouse.raw().cursor(),
         this.lastLoose / 1000000.0,
         this.heldFromFrame,
         this.watchedFrames,
         this.losses
      );
   }

   private String fullscreen() {
      return "fullscreen "
         + this.mc.m_57789599()
         + ", "
         + this.held()
         + ", active "
         + Display.isActive()
         + (KeyInjector.hwnd() == this.window ? ", same window as before, " : ", the window was made again, ")
         + RawMouse.raw().describe();
   }

   private void nothingRegistered() {
      int registration;
      String detail;
      try {
         String dll = System.getProperty("aetheris.arc.dll", "");
         ArcRawInput r = (ArcRawInput)Class.forName("dev.aetheris.arc.ArcRawInputFactory", true, RawMouse.class.getClassLoader())
            .getMethod("start", Path.class, int.class)
            .invoke(null, dll.isEmpty() ? null : Path.of(dll), 3);
         registration = r.registration();
         detail = r.describe();
         r.stop();
      } catch (ReflectiveOperationException var5) {
         registration = -1;
         detail = var5.toString();
      }

      this.check(
         "-Daetheris.rawinput=false: not started, no mouse registration in the process",
         RawMouse.raw() == null && registration == 0,
         RawMouse.state() + ", " + detail
      );
   }

   private void grabTime() {
      int n = 300;
      long[] whole = new long[n];
      long[] ours = new long[n];

      for (int i = 0; i < n; i++) {
         long t0 = System.nanoTime();
         this.mc.f_50256989.m_53328103();
         this.mc.f_50256989.m_40457858();
         long t1 = System.nanoTime();
         RawMouse.ungrab();
         RawMouse.grab();
         long t2 = System.nanoTime();
         whole[i] = t1 - t0;
         ours[i] = t2 - t1;
      }

      Arrays.sort(whole);
      Arrays.sort(ours);
      this.check(
         "a grab and an ungrab: ours under 1 ms (CPU time, not FPS)",
         ours[n - 1] < 1000000L,
         String.format(
            "ungrab and grab, median / worst of %d: whole %.1f / %.1f us, ours alone %.1f / %.1f us",
            n,
            whole[n / 2] / 1000.0,
            whole[n - 1] / 1000.0,
            ours[n / 2] / 1000.0,
            ours[n - 1] / 1000.0
         )
      );
   }

   private void position(int x, int y) {
      RawMouse.raw().inject(1, x, y);
      this.settle();
   }

   private static int screenWidth() {
      return Display.getDesktopDisplayMode().getWidth();
   }

   private static void rawInput(boolean on) {
      AetherisCore.get().modules.client.rawInput.set(on);
   }

   private void settle() {
      if (!RawMouse.raw().settle(1000)) {
         this.check("the input thread handled a packet within a second", false, RawMouse.raw().describe());
      }
   }

   private void inject(int dx, int dy) {
      RawMouse.raw().inject(0, dx, dy);
      this.settle();
   }

   private void remember() {
      this.yaw0 = this.yaw();
      this.pitch0 = this.pitch();
   }

   private float yaw() {
      return this.mc.f_28396371.f_80130373;
   }

   private float pitch() {
      return this.mc.f_28396371.f_03549461;
   }

   private String deltas() {
      return "deltaX " + this.mc.f_50256989.f_95796491 + ", deltaY " + this.mc.f_50256989.f_78011092;
   }

   private String turned() {
      return String.format("yaw %+.3f, pitch %+.3f", this.yaw() - this.yaw0, this.pitch() - this.pitch0);
   }

   private static String realPackets() {
      long n = RawMouse.raw() == null ? 0L : RawMouse.raw().packets();
      return n == 0L ? "" : " (real WM_INPUT packets so far: " + n + ")";
   }

   private static boolean near(float a, float b) {
      return Math.abs(a - b) < 0.001F;
   }

   private void check(String name, boolean ok, String detail) {
      RawInputTest.Result r = new RawInputTest.Result();
      r.name = name;
      r.pass = ok;
      r.detail = detail;
      this.results.add(r);
      AetherisClient.LOGGER.info("[rawinputtest] {} {} - {}", ok ? "PASS" : "FAIL", name, detail);
   }

   private void finish() {
      if (this.state != RawInputTest.State.DONE) {
         this.state = RawInputTest.State.DONE;
         RawMouse.testInactive = false;
         RawMouse.testNobodyAsks = false;
         if (this.hand != null) {
            this.hand.stopped = true;
         }

         rawInput(this.rawInputWas);
         if (this.sensitivity > 0.0F) {
            this.mc.f_58088711.f_92231362 = this.sensitivity;
            this.mc.f_58088711.f_86849288 = this.invert;
            this.mc.f_58088711.f_49392766 = this.smooth;
            this.mc.f_58088711.f_30564865 = this.pauseOnLostFocus;
         }

         int pass = 0;
         int fail = 0;
         JsonArray arr = new JsonArray();

         for (RawInputTest.Result r : this.results) {
            if (r.pass) {
               pass++;
            } else {
               fail++;
            }

            JsonObject o = new JsonObject();
            o.addProperty("name", r.name);
            o.addProperty("result", r.pass ? "PASS" : "FAIL");
            o.addProperty("detail", r.detail);
            arr.add(o);
         }

         JsonObject root = new JsonObject();
         root.addProperty("passed", pass);
         root.addProperty("failed", fail);
         root.addProperty("renderer", ArcFrame.full() ? ArcFrame.rendererName() : "opengl");
         root.addProperty("rawinput", RawMouse.state());
         root.add("checks", arr);

         try {
            Files.createDirectories(this.outFile.getParentFile().toPath());

            try (Writer w = Files.newBufferedWriter(this.outFile.toPath(), StandardCharsets.UTF_8)) {
               Gson gson = new GsonBuilder().setPrettyPrinting().create();
               gson.toJson((JsonElement)root, w);
            }
         } catch (Exception var10) {
            AetherisClient.LOGGER.error("[rawinputtest] could not write report", var10);
         }

         AetherisClient.LOGGER.info("[rawinputtest] RESULT {} passed, {} failed -> {}", pass, fail, this.outFile);
         int exitCode = fail == 0 ? 0 : 3;
         this.mc.m_12353564();
         new Thread(() -> {
            try {
               Thread.sleep(15000L);
            } catch (InterruptedException var2x) {
            }

            Runtime.getRuntime().halt(exitCode);
         }, "aetheris-rawinputtest-exit").start();
      }
   }

   private static final class Hand extends Thread {
      private final ArcRawInput raw;
      private volatile boolean stopped;
      private boolean resting;
      private int look = -1;
      private long counts;

      Hand(ArcRawInput raw) {
         super("aetheris-rawinputtest-hand");
         this.raw = raw;
         this.setDaemon(true);
      }

      @Override
      public void run() {
         for (int i = 0; !this.stopped; i++) {
            synchronized (this) {
               if (!this.resting) {
                  this.send(1 + i % 23, i % 2 == 0 ? 3 : -3);
                  this.send(1 + i % 11, 0);
               }
            }

            try {
               Thread.sleep(1L);
            } catch (InterruptedException var4) {
               return;
            }
         }
      }

      private void send(int dx, int dy) {
         int n;
         try {
            n = this.raw.inject(0, dx, dy);
         } catch (IllegalStateException var5) {
            this.stopped = true;
            return;
         }

         if (n != this.look) {
            this.look = n;
            this.counts = 0L;
         }

         this.counts += dx;
      }

      synchronized long rest() {
         this.resting = true;
         this.raw.settle(1000);
         return this.look == this.raw.look() ? this.counts : 0L;
      }

      synchronized void goOn() {
         this.resting = false;
      }
   }

   private static final class Result {
      String name;
      boolean pass;
      String detail;
   }

   private static enum State {
      WAIT_TITLE,
      WORLD_LOADING,
      RUNNING,
      DONE;
   }
}
