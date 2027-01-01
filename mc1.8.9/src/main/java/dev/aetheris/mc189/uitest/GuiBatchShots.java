package dev.aetheris.mc189.uitest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.bench.FontTestScreen;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.mc189.mixin.WorldInfoAccessor;
import dev.aetheris.mc189.perf.font.GlyphBatch;
import dev.aetheris.mc189.perf.gui.GuiBatch;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntPredicate;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_44722841;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_82837181;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class GuiBatchShots {
   private static final String WORLD = "aetheris-guishot";
   private static final int MAX_ATTEMPTS = 8;
   private final Minecraft mc;
   private final List<GuiBatchShots.Case> cases = new ArrayList<>();
   private final JsonArray results = new JsonArray();
   private final long start = System.nanoTime();
   private GuiBatchShots.Stage stage = GuiBatchShots.Stage.TITLE;
   private long stageStart = System.nanoTime();
   private int caseIndex;
   private int phaseIndex;
   private int tickTarget;
   private int settle;
   private int captureStep;
   private int attempts;
   private int[] offA;
   private int[] on;
   private int drawsOff;
   private int drawsOn;
   private int quadsOn;
   private int quadsOff;
   private int failures;
   private int passes;
   private IntBuffer pixelBuffer;
   private int capW;
   private int capH;
   private int fbW;
   private int fbH;
   private C_44722841 horse;
   private C_32594356 water;
   private float savedScale;
   private float savedLeft;
   private float savedTop;
   private final boolean decor;
   private long decorMark;
   private boolean capturePending;
   private int captureWait;
   private final int[] captureSize = new int[2];
   private final List<Integer> labelIds = new ArrayList<>();

   private GuiBatchShots(Minecraft mc, boolean decor) {
      this.mc = mc;
      this.decor = decor;
      if (decor) {
         this.buildDecorationCases();
      } else {
         this.buildCases();
      }
   }

   public static GuiBatchShots createIfRequested(Minecraft mc) {
      String mode = System.getProperty("aetheris.guishot");
      if (!"true".equals(mode) && !"decor".equals(mode)) {
         return null;
      } else {
         boolean decor = "decor".equals(mode);
         AetherisClient.LOGGER.info("[guishot] {} on/off screenshot test enabled", decor ? "text decoration" : "GUI batch");
         return new GuiBatchShots(mc, decor);
      }
   }

   private void setSwitch(boolean on) {
      if (this.decor) {
         GlyphBatch.decorations = on;
      } else {
         GuiBatch.enabled = on;
      }
   }

   private int decorationQuads() {
      long now = GlyphBatch.decorationQuads;
      int n = (int)(now - this.decorMark);
      this.decorMark = now;
      return n;
   }

   private void buildDecorationCases() {
      GuiBatchShots.Action none = () -> {};
      this.cases.add(new GuiBatchShots.Case("21-font-test-screen", () -> {
         this.baseline();
         this.mc.m_52715402(new FontTestScreen());
      }, 0, null, none, () -> this.mc.m_52715402(null), 1));
      this.cases
         .add(
            new GuiBatchShots.Case(
               "22-chat",
               () -> {
                  this.baseline();
                  String[] lines = new String[]{
                     "§nUnderlined§r plain §mstruck§r plain",
                     "§e§l§nBold yellow underline§r §c§m§oitalic struck red",
                     "§b§nLeaderboard Settings§r and §a1. §7§nSomeone§7 - §e42"
                  };

                  for (String line : lines) {
                     this.mc.f_28235293.m_20387035().m_01836522(new C_69136080(line));
                  }
               },
               3,
               null,
               none,
               none,
               1
            )
         );
      this.cases
         .add(
            new GuiBatchShots.Case(
               "23-name-tags",
               () -> {
                  this.baseline();
                  C_40996800 p = this.mc.f_28396371;
                  p.f_80130373 = p.f_74900774 = 0.0F;
                  p.f_03549461 = p.f_45219594 = 0.0F;
                  String[] names = new String[]{
                     "§b§l§nDaily Final Kills§r", "§e13,923. §7§nSomeone§7 - §r§e5§r", "§mStrike§r §nUnder§r §6§l§m§nBoth", "§aplain label without decorations"
                  };

                  for (int i = 0; i < names.length; i++) {
                     C_32974152 stand = new C_32974152(this.mc.f_26407825, p.f_78826675 - 1.5 + i, p.f_31030949 + 0.4 * i, p.f_97691941 + 4.0 + i * 0.7);
                     stand.m_73397844(true);
                     stand.m_19867908(names[i]);
                     stand.m_52786997(true);
                     int id = -424200 - i;
                     this.mc.f_26407825.m_34714727(id, stand);
                     this.labelIds.add(id);
                  }
               },
               12,
               null,
               none,
               () -> {
                  for (int id : this.labelIds) {
                     this.mc.f_26407825.m_89704395(id);
                  }

                  this.labelIds.clear();
               },
               1
            )
         );
   }

   private C_82837181 timer() {
      return ((MinecraftAccessor)this.mc).aetheris$timer();
   }

   private int counter() {
      return this.mc.f_28235293.m_76131799();
   }

   private void to(GuiBatchShots.Stage s) {
      this.stage = s;
      this.stageStart = System.nanoTime();
   }

   private long stageMillis() {
      return (System.nanoTime() - this.stageStart) / 1000000L;
   }

   private void baseline() {
      C_40996800 p = this.mc.f_28396371;

      for (C_30281404 e : new ArrayList<>(p.m_90679760())) {
         p.m_21027143(e.m_18765928());
      }

      p.m_40441167(20.0F);
      p.m_47703696(0.0F);
      p.f_02385719 = 0;
      p.m_78327552().m_22865361(20);
      p.m_78327552().m_27439668(5.0F);
      p.f_48390255 = 0;
      p.f_61630801 = 0.0F;
      Arrays.fill(p.f_29439708.f_52412003, null);
      ((WorldInfoAccessor)this.mc.f_26407825.m_67440400()).aetheris$setHardcore(false);
   }

   private void hotbar() {
      C_40996800 p = this.mc.f_28396371;
      p.f_29439708.f_35249023[0] = new C_88708284(C_97448347.f_77207181);
      p.f_29439708.f_35249023[1] = new C_88708284(C_97448347.f_09748618);
      p.f_29439708.f_35249023[2] = new C_88708284(C_53524147.f_57569845, 64);
      p.f_29439708.f_35249023[3] = new C_88708284(C_97448347.f_75193511, 5);
      p.f_29439708.f_35249023[4] = new C_88708284(C_97448347.f_77023302, 16);
      p.f_29439708.f_35249023[7] = new C_88708284(C_97448347.f_13410684);
      p.f_29439708.f_13682807 = 4;
   }

   private void buildCases() {
      GuiBatchShots.Action none = () -> {};
      this.cases.add(new GuiBatchShots.Case("01-default", this::baseline, 3, null, none, none, 1));
      this.cases.add(new GuiBatchShots.Case("02-armour-xp-hotbar", () -> {
         this.baseline();
         this.hotbar();
         C_40996800 p = this.mc.f_28396371;
         p.f_29439708.f_52412003[0] = new C_88708284(C_97448347.f_93923235);
         p.f_29439708.f_52412003[2] = new C_88708284(C_97448347.f_28179182);
         p.f_29439708.f_52412003[3] = new C_88708284(C_97448347.f_03425956);
         p.f_48390255 = 37;
         p.f_61630801 = 0.62F;
         p.m_40441167(17.0F);
         p.m_78327552().m_22865361(15);
      }, 3, null, none, none, 1));
      this.cases.add(new GuiBatchShots.Case("03-low-health-jitter", () -> {
         this.baseline();
         this.mc.f_28396371.m_40441167(3.0F);
      }, 3, null, none, none, 3));
      this.cases.add(new GuiBatchShots.Case("04-regen-wave", () -> {
         this.baseline();
         this.mc.f_28396371.m_40441167(13.0F);
         this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_20427533.f_00979005, 20000, 1));
      }, 3, null, none, none, 3));
      this.cases.add(new GuiBatchShots.Case("05-hardcore", () -> {
         this.baseline();
         this.mc.f_28396371.m_40441167(11.0F);
         ((WorldInfoAccessor)this.mc.f_26407825.m_67440400()).aetheris$setHardcore(true);
      }, 3, null, none, () -> ((WorldInfoAccessor)this.mc.f_26407825.m_67440400()).aetheris$setHardcore(false), 1));
      this.cases.add(new GuiBatchShots.Case("06-poison", () -> {
         this.baseline();
         this.mc.f_28396371.m_40441167(9.0F);
         this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_28356883.f_00979005, 20000, 0));
      }, 3, null, none, none, 1));
      this.cases.add(new GuiBatchShots.Case("07-wither", () -> {
         this.baseline();
         this.mc.f_28396371.m_40441167(4.0F);
         this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_30018412.f_00979005, 20000, 0));
      }, 3, null, none, none, 2));
      this.cases.add(new GuiBatchShots.Case("08-absorption", () -> {
         this.baseline();
         this.mc.f_28396371.m_40441167(15.0F);
         this.mc.f_28396371.m_47703696(13.0F);
         this.mc.f_28396371.f_29439708.f_52412003[2] = new C_88708284(C_97448347.f_58688586);
      }, 3, null, none, none, 1));
      this.cases.add(new GuiBatchShots.Case("09-heart-flash", () -> {
         this.baseline();
         this.mc.f_28396371.m_40441167(8.0F);
      }, 30, null, () -> {
         this.mc.f_28396371.f_02385719 = 10;
         this.mc.f_28396371.m_40441167(14.0F);
      }, () -> this.mc.f_28396371.f_02385719 = 0, 1));
      this.cases.add(new GuiBatchShots.Case("10-hunger", () -> {
         this.baseline();
         this.mc.f_28396371.m_78327552().m_22865361(11);
         this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_62712340.f_00979005, 20000, 0));
      }, 3, null, none, none, 1));
      this.cases.add(new GuiBatchShots.Case("11-food-jitter", () -> {
         this.baseline();
         this.mc.f_28396371.m_78327552().m_22865361(3);
         this.mc.f_28396371.m_78327552().m_27439668(0.0F);
      }, 2, c -> c % 10 == 0, none, none, 2));
      this.cases.add(new GuiBatchShots.Case("12-air", () -> {
         this.baseline();
         C_40996800 p = this.mc.f_28396371;
         this.water = new C_32594356(p.f_78826675, p.f_31030949 + p.m_75246573(), p.f_97691941);
         this.mc.f_26407825.m_19433688(this.water, C_53524147.f_21368115.m_52891069());
      }, 10, null, () -> this.mc.f_28396371.m_69485795(152), () -> {
         if (this.water != null) {
            this.mc.f_26407825.m_19433688(this.water, C_53524147.f_11276734.m_52891069());
            this.water = null;
         }
      }, 1));
      this.cases.add(new GuiBatchShots.Case("13-mount-health", () -> {
         this.baseline();
         this.hotbar();
      }, 3, null, () -> {
         C_40996800 p = this.mc.f_28396371;
         this.horse = new C_44722841(this.mc.f_26407825);
         this.horse.m_70517412(p.f_78826675, p.f_31030949, p.f_97691941);
         this.horse.m_40441167(37.0F);
         p.f_03824457 = this.horse;
      }, () -> {
         this.mc.f_28396371.f_03824457 = null;
         this.horse = null;
      }, 1));
      this.cases.add(new GuiBatchShots.Case("14-hud-editor-moved-resized", () -> {
         this.baseline();
         this.hotbar();
         this.mc.f_28396371.m_40441167(12.0F);
         this.mc.m_52715402(new HudEditorScreen(null));
      }, 5, null, () -> {
         HudModule m = AetherisCore.get().modules.getHudModules().get(0);
         HudElement e = m.getElement();
         C_43718703 sr = new C_43718703(this.mc);
         float sw = sr.m_39119333();
         float sh = sr.m_16103615();
         this.savedScale = e.getScale();
         this.savedLeft = e.left(sw);
         this.savedTop = e.top(sh);
         e.placeAt(sw * 0.4F, sh * 0.3F, sw, sh);
         e.setScaleKeepingTopLeft(1.75F, sw, sh);
      }, () -> {
         HudModule m = AetherisCore.get().modules.getHudModules().get(0);
         HudElement e = m.getElement();
         C_43718703 sr = new C_43718703(this.mc);
         e.setScaleKeepingTopLeft(this.savedScale, sr.m_39119333(), sr.m_16103615());
         e.placeAt(this.savedLeft, this.savedTop, sr.m_39119333(), sr.m_16103615());
         this.mc.m_52715402(null);
      }, 1));
   }

   public void afterRender() {
      if (this.stage != GuiBatchShots.Stage.DONE) {
         if ((System.nanoTime() - this.start) / 1000000000L > 300L) {
            AetherisClient.LOGGER.error("[guishot] timed out in stage {} case {}", this.stage, this.caseIndex);
            this.failures++;
            this.finish();
         } else {
            switch (this.stage) {
               case TITLE:
                  if (this.mc.f_70816363 instanceof C_95462098 && this.stageMillis() > 1000L) {
                     this.mc.f_58088711.f_30564865 = false;
                     this.mc.f_58088711.f_06955029 = false;
                     this.mc.f_58088711.f_16743685 = false;
                     this.mc.m_98129977().m_45678673("aetheris-guishot");
                     C_06007608 ws = new C_06007608(4242L, C_36868821.f_41548459, false, false, C_61837504.f_74160535).m_53339308();
                     this.to(GuiBatchShots.Stage.LOADING);
                     this.mc.m_16362034("aetheris-guishot", "aetheris-guishot", ws);
                  }
                  break;
               case LOADING:
                  if (this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null && this.stageMillis() > 5000L) {
                     this.mc.f_28396371.m_83442988("/gamerule naturalRegeneration false");
                     this.mc.f_28396371.m_83442988("/gamerule doDaylightCycle false");
                     this.mc.f_28396371.m_83442988("/gamerule doMobSpawning false");
                     this.mc.f_28396371.m_83442988("/time set 6000");
                     this.mc.f_28396371.m_83442988("/difficulty 1");
                     this.to(GuiBatchShots.Stage.PREPARE);
                  }
                  break;
               case PREPARE:
                  if (this.stageMillis() > 2000L) {
                     this.mc.f_28235293.m_20387035().m_41669221();
                     AetherisClient.LOGGER.info("[guishot] world ready, {} states", this.cases.size());
                     this.to(GuiBatchShots.Stage.SETUP);
                  }
                  break;
               case SETUP: {
                  GuiBatchShots.Case c = this.cases.get(this.caseIndex);
                  this.mc.f_28235293.m_20387035().m_41669221();
                  this.mc.f_28396371.f_03549461 = 90.0F;
                  this.mc.f_28396371.f_45219594 = 90.0F;
                  c.setup.run();
                  this.tickTarget = this.counter() + c.ticks;
                  this.phaseIndex = 0;
                  this.to(GuiBatchShots.Stage.TICKS);
                  break;
               }
               case TICKS:
                  if (this.counter() >= this.tickTarget) {
                     this.tickTarget = this.counter();
                     this.to(GuiBatchShots.Stage.PHASE);
                  }
                  break;
               case PHASE: {
                  GuiBatchShots.Case c = this.cases.get(this.caseIndex);
                  if (c.phase == null || c.phase.test(this.counter()) || this.counter() - this.tickTarget > 60) {
                     this.timer().f_18308006 = 0.0F;
                     this.settle = 3;
                     this.to(GuiBatchShots.Stage.FROZEN);
                  }
                  break;
               }
               case FROZEN:
                  if (this.settle == 3) {
                     this.cases.get(this.caseIndex).frozen.run();
                  }

                  if (--this.settle <= 0) {
                     this.captureStep = 0;
                     this.attempts = 0;
                     this.to(GuiBatchShots.Stage.CAPTURE);
                  }
                  break;
               case CAPTURE:
                  this.capture();
                  break;
               case NEXT: {
                  GuiBatchShots.Case c = this.cases.get(this.caseIndex);
                  if (this.counter() >= this.tickTarget) {
                     if (this.phaseIndex + 1 < c.phases) {
                        this.phaseIndex++;
                        this.timer().f_18308006 = 0.0F;
                        this.settle = 2;
                        this.to(GuiBatchShots.Stage.FROZEN);
                     } else {
                        this.caseIndex++;
                        if (this.caseIndex >= this.cases.size()) {
                           this.finish();
                        } else {
                           this.to(GuiBatchShots.Stage.SETUP);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void capture() {
      switch (this.captureStep) {
         case 0:
            this.setSwitch(false);
            this.decorationQuads();
            this.captureWait = 2;
            this.captureStep = 1;
            return;
         case 1:
            this.offA = this.read();
            if (this.offA == null) {
               return;
            }

            this.drawsOff = GuiBatch.lastOverlayDraws();
            this.quadsOff = this.decor ? this.decorationQuads() : GuiBatch.lastBatchedQuads();
            this.setSwitch(true);
            this.captureWait = 2;
            this.captureStep = 2;
            return;
         case 2:
            this.on = this.read();
            if (this.on == null) {
               return;
            }

            this.drawsOn = GuiBatch.lastOverlayDraws();
            this.quadsOn = this.decor ? this.decorationQuads() : GuiBatch.lastBatchedQuads();
            this.setSwitch(false);
            this.captureWait = 2;
            this.captureStep = 3;
            return;
         default:
            int[] offB = this.read();
            if (offB != null) {
               this.setSwitch(true);
               this.attempts++;
               boolean stable = Arrays.equals(this.offA, offB);
               if (!stable && this.attempts < 8) {
                  this.captureStep = 0;
               } else {
                  int unstable = 0;
                  int maskedDiff = 0;
                  int neither = 0;
                  int unstableMax = 0;
                  int i = 0;

                  for (; i < this.on.length; i++) {
                     if (this.offA[i] != offB[i]) {
                        unstable++;
                        unstableMax = Math.max(unstableMax, channelDelta(this.offA[i], offB[i]));
                        if (this.on[i] != this.offA[i] && this.on[i] != offB[i]) {
                           neither++;
                        }
                     } else if (this.on[i] != this.offA[i]) {
                        maskedDiff++;
                     }
                  }

                  GuiBatchShots.Case c = this.cases.get(this.caseIndex);
                  String name = c.name + (c.phases > 1 ? "-p" + (this.phaseIndex + 1) : "");
                  int diff = 0;
                  int x0 = Integer.MAX_VALUE;
                  int y0 = Integer.MAX_VALUE;
                  int x1 = -1;
                  int y1 = -1;

                  for (int ix = 0; ix < this.on.length; ix++) {
                     if (this.on[ix] != this.offA[ix]) {
                        diff++;
                        int x = ix % this.capW;
                        int y = ix / this.capW;
                        x0 = Math.min(x0, x);
                        y0 = Math.min(y0, y);
                        x1 = Math.max(x1, x);
                        y1 = Math.max(y1, y);
                     }
                  }

                  boolean pass = (stable ? diff == 0 : maskedDiff == 0) && this.quadsOn > 0 && this.quadsOff == 0;
                  if (pass) {
                     this.passes++;
                  } else {
                     this.failures++;
                  }

                  JsonObject r = new JsonObject();
                  r.addProperty("state", name);
                  r.addProperty("pass", pass);
                  r.addProperty("stable", stable);
                  r.addProperty("attempts", this.attempts);
                  r.addProperty("diff_pixels", diff);
                  if (!stable) {
                     r.addProperty("unstable_pixels_off_vs_off", unstable);
                     r.addProperty("unstable_max_channel_delta", unstableMax);
                     r.addProperty("unstable_pixels_on_matches_neither_off", neither);
                     r.addProperty("diff_pixels_where_off_frames_agree", maskedDiff);
                  }

                  if (diff > 0) {
                     r.addProperty("diff_bbox", x0 + "," + y0 + "-" + x1 + "," + y1 + " (texture rows from the bottom)");
                  }

                  r.addProperty("pixels", this.on.length);
                  r.addProperty("tess_draws_off", this.drawsOff);
                  r.addProperty("tess_draws_on", this.drawsOn);
                  r.addProperty("batched_quads_on", this.quadsOn);
                  r.addProperty("gui_counter", this.counter());
                  this.results.add(r);
                  AetherisClient.LOGGER
                     .info(
                        "[guishot] {} {}: {} differing pixels of {}, stable={} (attempts {}{}), overlay tessellator draws off {} / on {}, batched quads {}",
                        pass ? "PASS" : "FAIL",
                        name,
                        diff,
                        this.on.length,
                        stable,
                        this.attempts,
                        stable
                           ? ""
                           : "; off/off changed " + unstable + " (max channel delta " + unstableMax + "), on/off differ where off/off agree: " + maskedDiff,
                        this.drawsOff,
                        this.drawsOn,
                        this.quadsOn
                     );
                  this.save(this.offA, "guishot-" + name + "-off.png");
                  this.save(this.on, "guishot-" + name + "-on.png");
                  if (diff > 0) {
                     int[] d = new int[this.on.length];

                     for (int ixx = 0; ixx < this.on.length; ixx++) {
                        d[ixx] = this.offA[ixx] != offB[ixx] ? -16711681 : (this.on[ixx] != this.offA[ixx] ? -65281 : (this.offA[ixx] & 16711422) >>> 1);
                     }

                     this.save(d, "guishot-" + name + "-diff.png");
                  }

                  if (this.phaseIndex + 1 >= c.phases) {
                     c.teardown.run();
                  }

                  this.timer().f_18308006 = 1.0F;
                  this.tickTarget = this.counter() + 1;
                  this.to(GuiBatchShots.Stage.NEXT);
               }
            }
      }
   }

   private static int channelDelta(int a, int b) {
      int m = 0;

      for (int s = 0; s <= 16; s += 8) {
         m = Math.max(m, Math.abs((a >>> s & 0xFF) - (b >>> s & 0xFF)));
      }

      return m;
   }

   private int[] read() {
      if (!ArcFrame.full()) {
         return this.readGl();
      } else if (!this.capturePending) {
         if (this.captureWait-- <= 0 && ArcFrame.requestCapture()) {
            this.capturePending = true;
            return null;
         } else {
            return null;
         }
      } else {
         int[] top = ArcFrame.takeCapture(this.captureSize);
         if (top == null) {
            return null;
         } else {
            this.capturePending = false;
            int w = this.captureSize[0];
            int h = this.captureSize[1];
            int[] px = new int[w * h];

            for (int y = 0; y < h; y++) {
               System.arraycopy(top, (h - 1 - y) * w, px, y * w, w);
            }

            this.capW = this.fbW = w;
            this.capH = this.fbH = h;
            return px;
         }
      }
   }

   private int[] readGl() {
      C_06196994 fb = this.mc.m_17688331();
      boolean fbo = C_16155876.m_16091954();
      int w = fbo ? fb.f_30707394 : this.mc.f_31800787;
      int h = fbo ? fb.f_78498832 : this.mc.f_74192110;
      if (this.pixelBuffer == null || this.pixelBuffer.capacity() < w * h) {
         this.pixelBuffer = BufferUtils.createIntBuffer(w * h);
      }

      this.capW = w;
      this.capH = h;
      this.fbW = fbo ? fb.f_18064323 : w;
      this.fbH = fbo ? fb.f_76989541 : h;
      GL11.glPixelStorei(3333, 1);
      this.pixelBuffer.clear();
      if (fbo) {
         C_37925375.m_20466433(fb.f_20238287);
         GL11.glGetTexImage(3553, 0, 32993, 33639, this.pixelBuffer);
      } else {
         GL11.glReadPixels(0, 0, w, h, 32993, 33639, this.pixelBuffer);
      }

      int[] px = new int[w * h];
      this.pixelBuffer.get(px);
      return px;
   }

   private void save(int[] px, String fileName) {
      BufferedImage img = new BufferedImage(this.fbW, this.fbH, 1);

      for (int y = 0; y < this.fbH; y++) {
         int row = this.fbH - 1 - y;

         for (int x = 0; x < this.fbW; x++) {
            img.setRGB(x, y, px[row * this.capW + x]);
         }
      }

      File dir = new File(this.mc.f_25803373, "screenshots");

      try {
         Files.createDirectories(dir.toPath());
         ImageIO.write(img, "png", new File(dir, fileName));
      } catch (IOException var7) {
         AetherisClient.LOGGER.error("[guishot] cannot write " + fileName, var7);
      }
   }

   private void finish() {
      this.to(GuiBatchShots.Stage.DONE);
      this.timer().f_18308006 = 1.0F;
      this.setSwitch(true);
      JsonObject o = new JsonObject();
      o.addProperty("switch", this.decor ? "text decorations" : "GUI batch");
      o.addProperty("passed", this.passes);
      o.addProperty("failed", this.failures);
      o.addProperty("capture", this.capW + "x" + this.capH + " texture, " + this.fbW + "x" + this.fbH + " framebuffer");
      o.add("states", this.results);
      File out = new File(this.mc.f_25803373, "aetheris/guishot.json");

      try {
         Files.createDirectories(out.getParentFile().toPath());

         try (Writer w = Files.newBufferedWriter(out.toPath(), StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)o, w);
         }
      } catch (IOException var8) {
         AetherisClient.LOGGER.error("[guishot] cannot write " + out, var8);
      }

      AetherisClient.LOGGER.info("[guishot] done: {} passed, {} failed ({})", this.passes, this.failures, out);
      this.mc.m_12353564();
   }

   private interface Action {
      void run();
   }

   private static final class Case {
      final String name;
      final GuiBatchShots.Action setup;
      final int ticks;
      final IntPredicate phase;
      final GuiBatchShots.Action frozen;
      final GuiBatchShots.Action teardown;
      final int phases;

      Case(String name, GuiBatchShots.Action setup, int ticks, IntPredicate phase, GuiBatchShots.Action frozen, GuiBatchShots.Action teardown, int phases) {
         this.name = name;
         this.setup = setup;
         this.ticks = ticks;
         this.phase = phase;
         this.frozen = frozen;
         this.teardown = teardown;
         this.phases = phases;
      }
   }

   private static enum Stage {
      TITLE,
      LOADING,
      PREPARE,
      SETUP,
      TICKS,
      PHASE,
      FROZEN,
      CAPTURE,
      NEXT,
      DONE;
   }
}
