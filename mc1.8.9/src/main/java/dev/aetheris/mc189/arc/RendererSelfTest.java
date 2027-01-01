package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.PerfConfig;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import org.lwjgl.opengl.Display;

final class RendererSelfTest {
   private static final long SECOND = 1000000000L;
   private static final int SW_SHOWMINNOACTIVE = 7;
   private static final int SW_RESTORE = 9;
   private final Minecraft mc;
   private final ArcRenderer arc;
   private final File out;
   private final List<String> report = new ArrayList<>();
   private int passed;
   private int failed;
   private long readyAt;
   private long waitUntil;
   private int step;
   private boolean done;
   private long sLoops;
   private long sOwned;
   private long sRendered;
   private long sCounted;
   private long sSkipped;
   private int aheadAtMinimise;
   private long sPresents;
   private long sSwaps;
   private long sGl;
   private ArcStats sStats;
   private File shot;
   private int windowedW;
   private int windowedH;
   private final String renderer = ArcFrame.rendererName();
   private final String api = ArcFrame.apiName();
   private final HurtTestScene scene;
   private boolean hurtEntities;
   private boolean hurtPlayer;
   private BufferedImage imgEmpty;
   private BufferedImage imgEntities;
   private long sDropped;
   private long sOverlay;
   private long sDamageLoops;
   private long sEntityInstances;
   private double overlayEntities;
   private int thirdPersonBefore;
   private C_88708284[] armourBefore;
   private String lastDamage = "";

   RendererSelfTest(Minecraft mc, ArcRenderer arc) {
      this.mc = mc;
      this.arc = arc;
      String o = PerfConfig.string("aetheris.arcframe.out");
      this.out = o != null && !o.isEmpty() ? new File(o) : new File(mc.f_25803373, "aetheris/d3d11");
      this.out.mkdirs();
      this.scene = new HurtTestScene(mc);
   }

   private void check(String name, boolean ok, String detail) {
      if (ok) {
         this.passed++;
      } else {
         this.failed++;
      }

      String line = (ok ? "PASS " : "FAIL ") + name + (detail != null && !detail.isEmpty() ? " [" + detail + "]" : "");
      this.report.add(line);
      AetherisClient.LOGGER.info("[d3d11-test] {}", line);
   }

   private void note(String text) {
      this.report.add("NOTE " + text);
      AetherisClient.LOGGER.info("[d3d11-test] {}", text);
   }

   private void snap() {
      this.sLoops = ArcFrame.loopFrames;
      this.sOwned = ArcFrame.ownedLoops;
      this.sRendered = ArcFrame.framesRendered;
      this.sCounted = ArcFrame.framesCounted;
      this.sSkipped = ArcFrame.framesSkipped;
      this.sPresents = ArcFrame.presents;
      this.sSwaps = ArcFrame.glSwapsDone;
      this.sGl = ArcFrame.glCalls;
      this.sStats = this.arc.stats();
   }

   private String rates() {
      return String.format(
         Locale.ROOT,
         "loops %d, ARC frames %d, rendered %d, confirmed %d, skipped %d, presents %d, GL swaps %d, GL calls %d",
         ArcFrame.loopFrames - this.sLoops,
         ArcFrame.ownedLoops - this.sOwned,
         ArcFrame.framesRendered - this.sRendered,
         ArcFrame.framesCounted - this.sCounted,
         ArcFrame.framesSkipped - this.sSkipped,
         ArcFrame.presents - this.sPresents,
         ArcFrame.glSwapsDone - this.sSwaps,
         ArcFrame.glCalls - this.sGl
      );
   }

   void tick() {
      if (!this.done) {
         long now = System.nanoTime();
         if (this.mc.f_26407825 == null || this.mc.f_28396371 == null) {
            this.readyAt = 0L;
         } else if (this.readyAt == 0L) {
            this.readyAt = now;
         } else {
            if (this.hurtEntities) {
               this.scene.hurtAll();
            }

            if (this.hurtPlayer) {
               this.mc.f_28396371.m_48967522((byte)2);
            }

            if (now - this.readyAt >= 5000000000L && now >= this.waitUntil) {
               try {
                  this.run(now);
               } catch (RuntimeException var4) {
                  this.check("self-test step " + this.step + " ran", false, var4.toString());
                  this.finish();
               }
            }
         }
      }
   }

   private void run(long now) {
      long hwnd = D3d11Probe.gameHwnd();
      switch (this.step++) {
         case 0:
            this.mc.m_52715402(null);
            this.check("the frames are ARC's " + this.api + " backend's", this.renderer.equals(this.arc.backendId()), this.arc.backendId());
            this.snap();
            this.waitUntil = now + 1000000000L;
            break;
         case 1: {
            long loops = ArcFrame.loopFrames - this.sLoops;
            long owned = ArcFrame.ownedLoops - this.sOwned;
            long rendered = ArcFrame.framesRendered - this.sRendered;
            long counted = ArcFrame.framesCounted - this.sCounted;
            this.check("every loop iteration is an ARC frame", loops > 0L && owned >= loops - 1L, this.rates());
            this.check(
               "frames are counted once the GPU confirmed them (never more than rendered)",
               counted > 0L && ArcFrame.framesCounted <= ArcFrame.framesRendered,
               counted + " of " + rendered
            );
            this.check("frames are presented", ArcFrame.presents - this.sPresents > 0L, ArcFrame.presents - this.sPresents + " presents");
            this.check("GL never swaps", ArcFrame.glSwapsDone - this.sSwaps == 0L, ArcFrame.glSwapsSkipped + " swaps skipped in all");
            long gl = ArcFrame.glCalls - this.sGl;
            this.check(
               "GL is not called in the frames (at most 1 call per 100 loops)",
               gl * 100L <= loops,
               gl + " calls in " + loops + " loops; callers " + ArcFrame.glCallerSummary()
            );
            ArcStats s = this.arc.stats();
            this.check("the terrain pass draws", s.terrainPasses > this.sStats.terrainPasses, s.terrainPasses - this.sStats.terrainPasses + " passes");
            this.mc.m_52715402(new C_55401126());
            this.snap();
            this.waitUntil = now + 1000000000L;
            break;
         }
         case 2: {
            long loops = ArcFrame.loopFrames - this.sLoops;
            long owned = ArcFrame.ownedLoops - this.sOwned;
            ArcStats s = this.arc.stats();
            this.check("with a screen open every loop is still an ARC frame", this.mc.f_70816363 != null && loops > 0L && owned >= loops - 1L, this.rates());
            this.check(
               "with a screen open the world is still drawn (terrain pass)",
               s.terrainPasses - this.sStats.terrainPasses >= loops / 2L,
               s.terrainPasses - this.sStats.terrainPasses + " terrain passes in " + loops + " loops"
            );
            this.check("with a screen open GL never swaps", ArcFrame.glSwapsDone - this.sSwaps == 0L, "");
            this.mc.m_52715402(null);
            this.shot = new File(new File(this.mc.f_25803373, "screenshots"), this.renderer + "-test.png");
            if (this.shot.exists()) {
               this.shot.delete();
            }

            ArcFrame.lastShotWritten = null;
            C_51413985.m_82944719(this.mc.f_25803373, this.shot.getName(), this.mc.f_31800787, this.mc.f_74192110, this.mc.m_17688331());
            this.waitUntil = now + 2000000000L;
            break;
         }
         case 3:
            File w = ArcFrame.lastShotWritten;
            boolean written = w != null && w.getAbsoluteFile().equals(this.shot.getAbsoluteFile()) && this.shot.isFile();
            String detail = written ? "" : "not written: " + ArcFrame.lastShotError;
            if (written) {
               try {
                  BufferedImage img = ImageIO.read(this.shot);
                  int c = img.getRGB(img.getWidth() / 2, img.getHeight() / 2) & 16777215;
                  detail = img.getWidth()
                     + "x"
                     + img.getHeight()
                     + " (client "
                     + Display.getWidth()
                     + "x"
                     + Display.getHeight()
                     + "), centre #"
                     + String.format("%06X", c);
                  written = img.getWidth() == Display.getWidth() && img.getHeight() == Display.getHeight() && c != 0;
               } catch (IOException var17) {
                  written = false;
                  detail = var17.toString();
               }
            }

            this.check("F2 (ScreenShotHelper.saveScreenshot) writes the " + this.api + " image at the client size", written, detail);
            this.windowedW = this.mc.f_31800787;
            this.windowedH = this.mc.f_74192110;
            this.mc.m_87006267();
            this.snap();
            this.waitUntil = now + 1000000000L;
            break;
         case 4:
            int dw = Display.getDesktopDisplayMode().getWidth();
            int dh = Display.getDesktopDisplayMode().getHeight();
            this.check(
               "F11: borderless fullscreen (vanilla's fullscreen flag and option set, the window covers the monitor)",
               this.mc.m_57789599() && this.mc.f_58088711.f_68731069 && this.mc.f_31800787 == dw && this.mc.f_74192110 == dh,
               this.mc.f_31800787 + "x" + this.mc.f_74192110 + ", desktop " + dw + "x" + dh + ", same window " + (D3d11Probe.gameHwnd() == hwnd)
            );
            this.check(
               "F11: frames go on (rendered, confirmed, presented)",
               ArcFrame.framesCounted - this.sCounted > 0L && ArcFrame.presents - this.sPresents > 0L,
               this.rates()
            );
            this.mc.m_87006267();
            this.snap();
            this.waitUntil = now + 1000000000L;
            break;
         case 5:
            this.check(
               "F11 again: windowed, the size before (the OS may clamp it to the work area)",
               !this.mc.m_57789599()
                  && !this.mc.f_58088711.f_68731069
                  && this.mc.f_31800787 == this.windowedW
                  && Math.abs(this.mc.f_74192110 - this.windowedH) <= 40,
               this.mc.f_31800787 + "x" + this.mc.f_74192110 + " (before " + this.windowedW + "x" + this.windowedH + ")"
            );
            this.check("F11 again: frames go on", ArcFrame.framesCounted - this.sCounted > 0L && ArcFrame.presents - this.sPresents > 0L, this.rates());
            this.aheadAtMinimise = ArcFrame.framesAheadLimit();
            boolean shown = this.arc.windowShow(hwnd, 7);
            this.snap();
            this.note("minimised: ShowWindow " + shown);
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         case 6: {
            long counted = ArcFrame.framesCounted - this.sCounted;
            long skipped = ArcFrame.framesSkipped - this.sSkipped;
            this.check(
               "minimised: frames are skipped and not counted",
               skipped > 0L && (this.aheadAtMinimise == 0 || counted <= this.aheadAtMinimise + 1),
               this.rates() + ", frames ahead " + this.aheadAtMinimise
            );
            long loops = ArcFrame.loopFrames - this.sLoops;
            this.check("minimised: the loop idles (under 1,000 loops/s, no busy spin)", loops < 1500L, loops + " loops in 1.5 s");
            this.arc.windowShow(hwnd, 9);
            this.snap();
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         }
         case 7:
            this.check(
               "restored: frames are counted and presented again",
               ArcFrame.framesCounted - this.sCounted > 0L && ArcFrame.presents - this.sPresents > 0L,
               this.rates()
            );
            long fg = this.arc.foregroundWindow();
            this.check(
               "restored: the game window has the focus (not ARC's child)",
               fg == hwnd && Display.isActive(),
               String.format("foreground %X, game %X, Display.isActive %s", fg, hwnd, Display.isActive())
            );
            this.windowedW = Display.getWidth();
            this.windowedH = Display.getHeight();
            boolean resized = this.arc.windowResize(hwnd, 1100, 700);
            this.note("resize to 1100x700 (outer): " + resized);
            this.snap();
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         case 8:
            int w_304 = Display.getWidth();
            int h = Display.getHeight();
            this.check(
               "resized: vanilla follows the new client size",
               (w_304 != this.windowedW || h != this.windowedH) && this.mc.f_31800787 == w_304 && this.mc.f_74192110 == h,
               w_304 + "x" + h + " (before " + this.windowedW + "x" + this.windowedH + "), vanilla " + this.mc.f_31800787 + "x" + this.mc.f_74192110
            );
            this.check("resized: frames go on", ArcFrame.framesCounted - this.sCounted > 0L && ArcFrame.presents - this.sPresents > 0L, this.rates());
            this.shot = new File(new File(this.mc.f_25803373, "screenshots"), this.renderer + "-test-resized.png");
            if (this.shot.exists()) {
               this.shot.delete();
            }

            ArcFrame.lastShotWritten = null;
            C_51413985.m_82944719(this.mc.f_25803373, this.shot.getName(), this.mc.f_31800787, this.mc.f_74192110, this.mc.m_17688331());
            this.waitUntil = now + 2000000000L;
            break;
         case 9:
            File w_322 = ArcFrame.lastShotWritten;
            boolean ok = w_322 != null && w_322.getAbsoluteFile().equals(this.shot.getAbsoluteFile()) && this.shot.isFile();
            String detail_324 = ok ? "" : "not written: " + ArcFrame.lastShotError;
            if (ok) {
               try {
                  BufferedImage img = ImageIO.read(this.shot);
                  detail_324 = img.getWidth() + "x" + img.getHeight() + " (client " + Display.getWidth() + "x" + Display.getHeight() + ")";
                  ok = img.getWidth() == Display.getWidth() && img.getHeight() == Display.getHeight();
               } catch (IOException var16) {
                  ok = false;
                  detail_324 = var16.toString();
               }
            }

            this.check("resized: the " + this.api + " frame (scene target) follows the client size (F2 image)", ok, detail_324);
            this.note(
               String.format(
                  Locale.ROOT,
                  "compat since start: dropped %d, approximated %d, clears %d, copies %d, loading-screen frames %d",
                  CompatRecorder.droppedTotal(),
                  CompatRecorder.approximatedTotal(),
                  CompatRecorder.clearsTotal(),
                  CompatRecorder.copiesTotal(),
                  ArcFrame.loadingFrames
               )
            );
            this.shot = this.shoot(this.renderer + "-test-hurt-0-empty.png");
            this.waitUntil = now + 2000000000L;
            break;
         case 10:
            this.imgEmpty = this.written(this.shot);
            this.scene.spawnRow(4.0, 1.5, 1.0, "cow", "zombie", "flashing-creeper");
            this.note("damage: cow, zombie and a flashing creeper 4 blocks ahead (client-side entities)");
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         case 11:
            this.shot = this.shoot(this.renderer + "-test-hurt-1-entities.png");
            this.waitUntil = now + 2000000000L;
            break;
         case 12:
            this.imgEntities = this.written(this.shot);
            this.hurtEntities = true;
            this.scene.hurtAll();
            this.snapDamage();
            this.waitUntil = now + 1000000000L;
            break;
         case 13:
            this.shot = this.shoot(this.renderer + "-test-hurt-2-entities-hurt.png");
            this.waitUntil = now + 2000000000L;
            break;
         case 14: {
            BufferedImage hurt = this.written(this.shot);
            double overlay = this.damageRates("entities hurt");
            this.overlayEntities = overlay;
            this.check(
               "damage: no draw dropped while mobs are hurt (the hurt flash's texture unit 2 used to drop them)",
               CompatRecorder.droppedTotal() == this.sDropped,
               this.damageDetail()
            );
            this.check(
               "damage: the hurt cow and the flashing creeper are drawn by the compat pass with setBrightness's overlay", overlay >= 2.0, this.damageDetail()
            );
            this.checkPixels(this.imgEmpty, this.imgEntities, hurt);
            this.hurtPlayer = true;
            this.mc.f_28396371.m_48967522((byte)2);
            this.snapDamage();
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         }
         case 15:
            this.damageRates("player hurt, first person");
            this.check(
               "damage: player hurt (first person): no draw dropped, frames go on, the hurt mobs still drawn",
               CompatRecorder.droppedTotal() == this.sDropped && ArcFrame.framesCounted - this.sCounted > 0L && this.damageOverlayPerFrame() >= 2.0,
               this.damageDetail()
            );
            this.shot = this.shoot(this.renderer + "-test-hurt-3-player-first-person.png");
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         case 16:
            this.written(this.shot);
            this.thirdPersonBefore = this.mc.f_58088711.f_33865429;
            this.mc.f_58088711.f_33865429 = 1;
            this.armourBefore = (C_88708284[])this.mc.f_28396371.f_29439708.f_52412003.clone();
            this.mc.f_28396371.f_29439708.f_52412003[2] = HurtTestScene.enchanted(C_97448347.f_28179182);
            this.mc.f_28396371.f_29439708.f_52412003[3] = HurtTestScene.enchanted(C_97448347.f_79843933);
            this.snapDamage();
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         case 17: {
            double overlay = this.damageRates("player hurt, third person, enchanted armour");
            this.check(
               "damage: player hurt in third person (enchanted armour): no draw dropped, the player is drawn with the overlay too",
               CompatRecorder.droppedTotal() == this.sDropped && overlay > this.overlayEntities + 0.5,
               this.damageDetail() + String.format(Locale.ROOT, " (mobs alone %.1f overlay draws/frame)", this.overlayEntities)
            );
            this.shot = this.shoot(this.renderer + "-test-hurt-4-player-third-person.png");
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         }
         case 18:
            this.written(this.shot);
            this.mc.f_58088711.f_33865429 = this.thirdPersonBefore;
            System.arraycopy(this.armourBefore, 0, this.mc.f_28396371.f_29439708.f_52412003, 0, this.armourBefore.length);
            this.scene.burning(true);
            this.snapDamage();
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         case 19: {
            double overlay = this.damageRates("mobs burning and hurt");
            this.check(
               "damage: burning hurt mobs: no draw dropped, all three drawn with the overlay (zombie included)",
               CompatRecorder.droppedTotal() == this.sDropped && overlay > this.overlayEntities + 0.5,
               this.damageDetail() + String.format(Locale.ROOT, " (not burning %.1f overlay draws/frame)", this.overlayEntities)
            );
            this.shot = this.shoot(this.renderer + "-test-hurt-5-burning.png");
            this.waitUntil = now + 1000000000L + 500000000L;
            break;
         }
         case 20:
            this.written(this.shot);
            this.hurtEntities = false;
            this.hurtPlayer = false;
            this.scene.removeAll();
            this.finish();
            break;
         default:
            this.finish();
      }
   }

   private File shoot(String name) {
      File f = new File(new File(this.mc.f_25803373, "screenshots"), name);
      if (f.exists()) {
         f.delete();
      }

      ArcFrame.lastShotWritten = null;
      C_51413985.m_82944719(this.mc.f_25803373, f.getName(), this.mc.f_31800787, this.mc.f_74192110, this.mc.m_17688331());
      return f;
   }

   private BufferedImage written(File f) {
      File w = ArcFrame.lastShotWritten;
      if (w != null && w.getAbsoluteFile().equals(f.getAbsoluteFile()) && f.isFile()) {
         try {
            return ImageIO.read(f);
         } catch (IOException var4) {
            this.note("F2 image unreadable: " + var4);
            return null;
         }
      } else {
         this.note("F2 image not written: " + f.getName() + " " + ArcFrame.lastShotError);
         return null;
      }
   }

   private void snapDamage() {
      this.sDropped = CompatRecorder.droppedTotal();
      this.sOverlay = CompatRecorder.overlayDrawsTotal();
      this.sDamageLoops = ArcFrame.ownedLoops;
      this.sCounted = ArcFrame.framesCounted;
      this.sEntityInstances = this.arc.stats().entityInstances;
   }

   private double damageOverlayPerFrame() {
      return (double)(CompatRecorder.overlayDrawsTotal() - this.sOverlay) / Math.max(1L, ArcFrame.ownedLoops - this.sDamageLoops);
   }

   private double damageRates(String what) {
      long loops = Math.max(1L, ArcFrame.ownedLoops - this.sDamageLoops);
      double overlay = this.damageOverlayPerFrame();
      this.lastDamage = String.format(
         Locale.ROOT,
         "%s: %d frames, dropped %d (%s), %.1f overlay draws/frame, %.1f ARC entity instances/frame, approximated %d since start",
         what,
         loops,
         CompatRecorder.droppedTotal() - this.sDropped,
         CompatRecorder.lastDroppedByScope(),
         overlay,
         (double)(this.arc.stats().entityInstances - this.sEntityInstances) / loops,
         CompatRecorder.approximatedTotal()
      );
      this.note(this.lastDamage);
      return overlay;
   }

   private String damageDetail() {
      return this.lastDamage;
   }

   private void checkPixels(BufferedImage empty, BufferedImage entities, BufferedImage hurt) {
      if (empty != null
         && entities != null
         && hurt != null
         && empty.getWidth() == hurt.getWidth()
         && entities.getWidth() == hurt.getWidth()
         && empty.getHeight() == hurt.getHeight()) {
         int w = hurt.getWidth();
         int h = hurt.getHeight();
         String[] names = new String[]{"cow (compat)", "zombie (arcentity)", "flashing creeper (compat)"};
         int[] mask = new int[3];
         int[] still = new int[3];
         double[] redA = new double[3];
         double[] redB = new double[3];
         int edge = w * 8 / 100;

         for (int y = h / 6; y < h * 5 / 6; y++) {
            for (int x = w / 5; x < w * 4 / 5; x++) {
               int e = empty.getRGB(x, y);
               int a = entities.getRGB(x, y);
               if (delta(a, e) > 48) {
                  int bin = x < w / 2 - edge ? 0 : (x > w / 2 + edge ? 2 : 1);
                  int b = hurt.getRGB(x, y);
                  mask[bin]++;
                  if (delta(b, e) > 48) {
                     still[bin]++;
                  }

                  redA[bin] += (a >> 16 & 0xFF) - (a >> 8 & 0xFF);
                  redB[bin] += (b >> 16 & 0xFF) - (b >> 8 & 0xFF);
               }
            }
         }

         StringBuilder d = new StringBuilder();
         boolean drawn = true;
         boolean present = true;
         boolean redder = true;

         for (int i = 0; i < 3; i++) {
            int m = Math.max(1, mask[i]);
            double shift = (redB[i] - redA[i]) / m;
            d.append(
               String.format(
                  Locale.ROOT, "%s%s: %d px, %.0f%% still drawn hurt, red-green %+.1f", i > 0 ? "; " : "", names[i], mask[i], 100.0 * still[i] / m, shift
               )
            );
            drawn &= mask[i] >= 200;
            present &= still[i] >= 0.8 * m;
            redder &= shift >= 10.0;
         }

         this.check("damage: the three entities are drawn (F2, against the image without them)", drawn, d.toString());
         this.check("damage: hurt, each entity is still drawn (F2: at least 80% of its pixels)", present, d.toString());
         this.check("damage: hurt, each entity turns red (F2: red minus green up by 10 or more)", redder, d.toString());
      } else {
         this.check("damage: F2 images of the entities, not hurt and hurt", false, "missing or different sizes");
      }
   }

   private static int delta(int p, int q) {
      int dr = Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF));
      int dg = Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF));
      int db = Math.abs((p & 0xFF) - (q & 0xFF));
      return Math.max(dr, Math.max(dg, db));
   }

   private void finish() {
      this.done = true;
      this.report
         .add(
            0,
            String.format(
               Locale.ROOT,
               "%s renderer self-test: %d passed, %d failed (%.1f s)",
               this.renderer,
               this.passed,
               this.failed,
               (System.nanoTime() - this.readyAt) / 1.0E9
            )
         );
      this.report.add(1, "NOTE ARC: " + this.arc.describe());
      File f = new File(this.out, this.renderer + "-test.txt");

      try {
         Files.write(f.toPath(), this.report, StandardCharsets.UTF_8);
      } catch (IOException var3) {
         AetherisClient.LOGGER.warn("[d3d11-test] could not write {}: {}", f, var3.toString());
      }

      AetherisClient.LOGGER.info("[d3d11-test] RESULT {} passed, {} failed -> {}", this.passed, this.failed, f);
      this.mc.m_12353564();
   }
}
