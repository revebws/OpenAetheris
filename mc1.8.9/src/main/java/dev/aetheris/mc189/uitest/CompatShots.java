package dev.aetheris.mc189.uitest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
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
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42672517;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_82837181;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88528069;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_93010634;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class CompatShots {
   private static final String WORLD = "aetheris-compatshot";
   private static final int MAX_ATTEMPTS = 8;
   private final Minecraft mc;
   private final List<CompatShots.Case> cases = new ArrayList<>();
   private final JsonArray results = new JsonArray();
   private final long start = System.nanoTime();
   private CompatShots.Stage stage = CompatShots.Stage.TITLE;
   private long stageStart = System.nanoTime();
   private int caseIndex;
   private int tickTarget;
   private int ticksWanted;
   private int settle;
   private int captureStep;
   private int attempts;
   private int[] offA;
   private int[] on;
   private int recordedOn;
   private int glOn;
   private int glOff;
   private int passesOn;
   private String scopesOn = "";
   private String reasonsOn = "";
   private int failures;
   private int passes;
   private IntBuffer pixelBuffer;
   private int capW;
   private int capH;
   private int fbW;
   private int fbH;
   private final List<C_32594356> placed = new ArrayList<>();

   private CompatShots(Minecraft mc) {
      this.mc = mc;
      this.buildCases();
   }

   public static CompatShots createIfRequested(Minecraft mc) {
      if (!Boolean.getBoolean("aetheris.compatshot")) {
         return null;
      } else if (!CompatRecorder.ON) {
         AetherisClient.LOGGER.error("[compatshot] needs -Daetheris.compat=true (and Java 22+)");
         return null;
      } else {
         AetherisClient.LOGGER.info("[compatshot] compat on/off screenshot test enabled");
         return new CompatShots(mc);
      }
   }

   private C_82837181 timer() {
      return ((MinecraftAccessor)this.mc).aetheris$timer();
   }

   private int counter() {
      return this.mc.f_28235293.m_76131799();
   }

   private boolean ticksDone() {
      return this.counter() >= this.tickTarget || this.mc.m_67869219() && this.stageMillis() >= this.ticksWanted * 50L + 250L || this.stageMillis() > 15000L;
   }

   private void to(CompatShots.Stage s) {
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
      p.m_78327552().m_22865361(20);
      p.f_48390255 = 0;
      p.f_61630801 = 0.0F;
      Arrays.fill(p.f_29439708.f_52412003, null);
      Arrays.fill(p.f_29439708.f_35249023, null);
      p.f_29439708.f_13682807 = 0;
      this.mc.f_58088711.f_63869242 = false;
      this.mc.f_58088711.f_33865429 = 0;
      this.look(90.0F);
      C_93010634.f_91711528 = 0;
      C_23708450.m_57566831(this.mc.f_58088711.f_34423269.m_31350030(), false);
   }

   private void look(float pitch) {
      C_40996800 p = this.mc.f_28396371;
      p.f_03549461 = pitch;
      p.f_45219594 = pitch;
      p.f_80130373 = 0.0F;
      p.f_74900774 = 0.0F;
      p.f_50412996 = 0.0F;
      p.f_28781883 = 0.0F;
   }

   private void hotbar() {
      C_40996800 p = this.mc.f_28396371;
      C_88708284 sword = new C_88708284(C_97448347.f_77207181);
      sword.m_46809080(C_24720596.f_73649798, 3);
      p.f_29439708.f_35249023[0] = sword;
      p.f_29439708.f_35249023[1] = new C_88708284(C_97448347.f_09748618);
      p.f_29439708.f_35249023[2] = new C_88708284(C_53524147.f_57569845, 64);
      p.f_29439708.f_35249023[3] = new C_88708284(C_97448347.f_75193511, 5, 1);
      p.f_29439708.f_35249023[4] = new C_88708284(C_97448347.f_77023302, 16);
      p.f_29439708.f_35249023[5] = new C_88708284(C_53524147.f_75048302, 12);
      p.f_29439708.f_35249023[6] = new C_88708284(C_97448347.f_31382395, 1, 16421);
      p.f_29439708.f_35249023[7] = new C_88708284(C_97448347.f_13410684);
      p.f_29439708.f_35249023[8] = new C_88708284(C_53524147.f_00206270);
   }

   private void command(String c) {
      this.mc.f_28396371.m_83442988(c);
   }

   private void place(C_32594356 pos, C_15815210 s) {
      this.mc.f_26407825.m_19433688(pos, s);
      this.placed.add(pos);
   }

   private C_32594356 ahead(int forward, int up, int side) {
      C_32594356 p = new C_32594356(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941);
      return p.m_78204897(side, up, forward);
   }

   private void open(C_85740840 s) {
      this.mc.m_52715402(s);
   }

   private void buildCases() {
      CompatShots.Action none = () -> {};
      this.cases.add(new CompatShots.Case("hud-default", this::baseline, 3, none, none));
      this.cases.add(new CompatShots.Case("hud-hotbar-armour-xp", () -> {
         this.baseline();
         this.hotbar();
         C_40996800 p = this.mc.f_28396371;
         p.f_29439708.f_52412003[2] = new C_88708284(C_97448347.f_28179182);
         p.f_29439708.f_52412003[3] = new C_88708284(C_97448347.f_03425956);
         p.f_48390255 = 37;
         p.f_61630801 = 0.62F;
         p.m_40441167(13.0F);
         p.m_78327552().m_22865361(15);
         p.m_63240372(new C_30281404(C_26934808.f_81493979.f_00979005, 20000, 1));
         p.m_47703696(6.0F);
      }, 3, none, none));
      this.cases.add(new CompatShots.Case("hud-f3", () -> {
         this.baseline();
         this.hotbar();
         this.mc.f_58088711.f_63869242 = true;
      }, 3, none, () -> this.mc.f_58088711.f_63869242 = false));
      this.cases.add(new CompatShots.Case("hud-chat-styles", () -> {
         this.baseline();
         this.mc.f_28235293.m_20387035().m_01836522(new C_69136080("§cRed §aGreen §9Blue §lBold §r§oItalic §r§nUnder§r §mStrike§r §kObfus§r end"));
         this.mc.f_28235293.m_20387035().m_01836522(new C_69136080("Unicode: こんにちは 世界 éè ☃ §eyellow §6gold"));
         this.mc.f_28235293.m_20387035().m_01836522(new C_69136080("The quick brown fox jumps over the lazy dog 0123456789"));
      }, 3, none, () -> this.mc.f_28235293.m_20387035().m_41669221()));
      this.cases.add(new CompatShots.Case("hud-scoreboard-tab", () -> {
         this.baseline();
         this.command("/scoreboard objectives add cs dummy Kills");
         this.command("/scoreboard objectives setdisplay sidebar cs");
         this.command("/scoreboard objectives setdisplay list cs");
         this.command("/scoreboard players set Alice cs 12");
         this.command("/scoreboard players set Bob cs 7");
         this.command("/scoreboard players set " + this.mc.f_28396371.m_98997855() + " cs 3");
      }, 20, () -> C_23708450.m_57566831(this.mc.f_58088711.f_34423269.m_31350030(), true), () -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_34423269.m_31350030(), false);
         this.command("/scoreboard objectives remove cs");
      }));
      this.cases.add(new CompatShots.Case("hud-title-boss", () -> {
         this.baseline();
         this.mc.f_28235293.m_80802341("§6Title text", null, 0, 2000, 0);
         this.mc.f_28235293.m_80802341(null, "§bSubtitle text", 0, 2000, 0);
         this.mc.f_28235293.m_80802341(null, null, 0, 2000, 0);
      }, 5, () -> {
         C_93010634.f_04281774 = "§dWither";
         C_93010634.f_54671275 = 0.6F;
         C_93010634.f_91711528 = 1000000;
         C_93010634.f_77177359 = false;
      }, () -> {
         C_93010634.f_91711528 = 0;
         this.mc.f_28235293.m_80802341(null, null, -1, -1, -1);
         this.mc.f_28235293.m_78505560();
      }));
      this.cases.add(new CompatShots.Case("hand-empty", () -> {
         this.baseline();
         this.look(0.0F);
      }, 5, none, none));
      this.cases.add(new CompatShots.Case("hand-sword-glint", () -> {
         this.baseline();
         this.hotbar();
         this.look(0.0F);
      }, 5, none, none));
      this.cases.add(new CompatShots.Case("hand-block", () -> {
         this.baseline();
         this.hotbar();
         this.mc.f_28396371.f_29439708.f_13682807 = 2;
         this.look(10.0F);
      }, 5, none, none));
      this.cases.add(new CompatShots.Case("sky-noon", () -> {
         this.baseline();
         this.command("/time set 6000");
         this.look(-60.0F);
      }, 10, none, none));
      this.cases.add(new CompatShots.Case("sky-sunset", () -> {
         this.baseline();
         this.command("/time set 12600");
         this.look(-10.0F);
         this.mc.f_28396371.f_80130373 = -90.0F;
         this.mc.f_28396371.f_74900774 = -90.0F;
      }, 10, none, none));
      this.cases.add(new CompatShots.Case("sky-night-stars-moon", () -> {
         this.baseline();
         this.command("/time set 18000");
         this.look(-70.0F);
      }, 10, none, () -> this.command("/time set 6000")));
      this.cases.add(new CompatShots.Case("particles", () -> {
         this.baseline();
         this.look(20.0F);
         this.command("/particle flame ~ ~1 ~4 1 0.5 1 0 60");
         this.command("/particle heart ~ ~1.5 ~4 1 0.5 1 0 10");
         this.command("/particle reddust ~ ~1 ~3 1 0.5 1 0 60");
      }, 2, none, none));
      this.cases.add(new CompatShots.Case("mobs-block-entities", () -> {
         this.baseline();
         this.look(15.0F);
         this.command("/summon Pig ~1 ~ ~5 {NoAI:1}");
         this.command("/summon Cow ~-2 ~ ~6 {NoAI:1}");
         this.command("/summon Creeper ~3 ~ ~7 {NoAI:1}");
         this.command("/summon Zombie ~-1 ~ ~8 {NoAI:1,CustomName:\"Named\",CustomNameVisible:1}");
         this.place(this.ahead(4, 0, 2), C_53524147.f_87574582.m_52891069());
         this.place(this.ahead(4, 0, -2), C_53524147.f_00206270.m_52891069());
         this.place(this.ahead(5, 0, 0), C_53524147.f_27539439.m_52891069());
      }, 20, none, () -> {
         this.command("/kill @e[type=!Player]");

         for (C_32594356 p : this.placed) {
            this.mc.f_26407825.m_31139476(p);
         }

         this.placed.clear();
      }));
      this.cases.add(new CompatShots.Case("weather-rain", () -> {
         this.baseline();
         this.look(0.0F);
         this.command("/weather rain");
      }, 40, none, () -> this.command("/weather clear")));
      this.cases.add(new CompatShots.Case("screen-title-panorama", () -> {
         this.baseline();
         this.open(new C_95462098());
      }, 5, none, () -> this.open(null)));
      this.cases.add(new CompatShots.Case("screen-options", () -> {
         this.baseline();
         this.open(new C_88528069(null, this.mc.f_58088711));
      }, 3, none, () -> this.open(null)));
      this.cases.add(new CompatShots.Case("screen-video-settings", () -> {
         this.baseline();
         this.open(new C_42672517(null, this.mc.f_58088711));
      }, 3, none, () -> this.open(null)));
      this.cases.add(new CompatShots.Case("screen-inventory", () -> {
         this.baseline();
         this.hotbar();
         this.mc.f_28396371.f_29439708.f_52412003[2] = new C_88708284(C_97448347.f_58688586);
         this.open(new C_85589673(this.mc.f_28396371));
      }, 3, none, () -> this.open(null)));
      this.cases.add(new CompatShots.Case("screen-chest", () -> {
         this.baseline();
         this.hotbar();
         C_22967193 chest = new C_22967193("Chest", false, 27);
         chest.m_33431716(0, new C_88708284(C_97448347.f_74174800, 3));
         chest.m_33431716(4, new C_88708284(C_53524147.f_21795054, 10));
         chest.m_33431716(13, new C_88708284(C_97448347.f_14704983));
         chest.m_33431716(26, new C_88708284(C_53524147.f_06064716, 64, 5));
         this.open(new C_80147496(this.mc.f_28396371.f_29439708, chest));
      }, 3, none, () -> this.open(null)));
      this.cases.add(new CompatShots.Case("screen-chat-input", () -> {
         this.baseline();
         this.open(new C_63704535("/gamemode creative"));
      }, 3, none, () -> this.open(null)));
      this.cases.add(new CompatShots.Case("screen-aetheris-menu", () -> {
         this.baseline();
         this.open(new AetherisScreen(null));
      }, 30, none, () -> this.open(null)));
      this.cases.add(new CompatShots.Case("screen-hud-editor", () -> {
         this.baseline();
         this.hotbar();
         this.open(new HudEditorScreen(null));
      }, 5, none, () -> this.open(null)));
   }

   public void afterRender() {
      if (this.stage != CompatShots.Stage.DONE) {
         if ((System.nanoTime() - this.start) / 1000000000L > 240L) {
            AetherisClient.LOGGER.error("[compatshot] timed out in stage {} case {}", this.stage, this.caseIndex);
            this.failures++;
            this.finish();
         } else {
            this.mc.f_21497584.f_86442698.setSeed(4242L);
            switch (this.stage) {
               case TITLE:
                  if (this.mc.f_70816363 instanceof C_95462098 && this.stageMillis() > 1000L) {
                     this.mc.f_58088711.f_30564865 = false;
                     this.mc.f_58088711.f_06955029 = false;
                     this.mc.f_58088711.f_16743685 = false;
                     this.mc.m_98129977().m_45678673("aetheris-compatshot");
                     C_06007608 ws = new C_06007608(4242L, C_36868821.f_41548459, false, false, C_61837504.f_74160535).m_53339308();
                     this.to(CompatShots.Stage.LOADING);
                     this.mc.m_16362034("aetheris-compatshot", "aetheris-compatshot", ws);
                  }
                  break;
               case LOADING:
                  if (this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null && this.stageMillis() > 5000L) {
                     this.command("/gamerule naturalRegeneration false");
                     this.command("/gamerule doDaylightCycle false");
                     this.command("/gamerule doMobSpawning false");
                     this.command("/gamerule doFireTick false");
                     this.command("/time set 6000");
                     this.command("/weather clear 1000000");
                     this.command("/difficulty 1");
                     this.to(CompatShots.Stage.PREPARE);
                  }
                  break;
               case PREPARE:
                  if (this.stageMillis() > 3000L) {
                     this.mc.f_28235293.m_20387035().m_41669221();
                     AetherisClient.LOGGER.info("[compatshot] world ready, {} states", this.cases.size());
                     this.to(CompatShots.Stage.SETUP);
                  }
                  break;
               case SETUP:
                  CompatShots.Case c = this.cases.get(this.caseIndex);
                  this.mc.f_28235293.m_20387035().m_41669221();
                  c.setup.run();
                  this.ticksWanted = c.ticks;
                  this.tickTarget = this.counter() + c.ticks;
                  this.to(CompatShots.Stage.TICKS);
                  break;
               case TICKS:
                  if (this.ticksDone()) {
                     this.mc.f_28235293.m_20387035().m_41669221();
                     if (this.cases.get(this.caseIndex).name.equals("hud-chat-styles")) {
                        this.cases.get(this.caseIndex).setup.run();
                     }

                     this.timer().f_18308006 = 0.0F;
                     CompatRecorder.stoppedClock = Minecraft.m_55160953();
                     this.settle = 3;
                     this.to(CompatShots.Stage.FROZEN);
                  }
                  break;
               case FROZEN:
                  if (this.settle == 3) {
                     this.cases.get(this.caseIndex).frozen.run();
                  }

                  if (--this.settle <= 0) {
                     this.captureStep = 0;
                     this.attempts = 0;
                     this.to(CompatShots.Stage.CAPTURE);
                  }
                  break;
               case CAPTURE:
                  this.capture();
                  break;
               case NEXT:
                  if (this.ticksDone()) {
                     this.caseIndex++;
                     if (this.caseIndex >= this.cases.size()) {
                        this.finish();
                     } else {
                        this.to(CompatShots.Stage.SETUP);
                     }
                  }
            }
         }
      }
   }

   private void capture() {
      switch (this.captureStep) {
         case 0:
            CompatRecorder.enabled = false;
            this.captureStep = 1;
            return;
         case 1:
            this.offA = this.read();
            this.glOff = CompatRecorder.frameGlDraws();
            CompatRecorder.enabled = true;
            CompatRecorder.clearReasons();
            this.captureStep = 2;
            return;
         case 2:
            this.on = this.read();
            this.recordedOn = CompatRecorder.frameRecorded();
            this.glOn = CompatRecorder.frameGlDraws();
            this.passesOn = CompatRecorder.framePasses();
            this.scopesOn = CompatRecorder.frameByScope();
            this.reasonsOn = CompatRecorder.reasons();
            CompatRecorder.enabled = false;
            this.captureStep = 3;
            return;
         default:
            int[] offB = this.read();
            CompatRecorder.enabled = true;
            this.attempts++;
            boolean stable = Arrays.equals(this.offA, offB);
            if (!stable && this.attempts < 8) {
               this.captureStep = 0;
            } else {
               int unstable = 0;
               int maskedDiff = 0;
               int maxDelta = 0;
               int diff = 0;
               int x0 = Integer.MAX_VALUE;
               int y0 = Integer.MAX_VALUE;
               int x1 = -1;
               int y1 = -1;
               int[] deltaHist = new int[4];
               int i = 0;

               for (; i < this.on.length; i++) {
                  if (this.offA[i] != offB[i]) {
                     unstable++;
                  } else if (this.on[i] != this.offA[i]) {
                     maskedDiff++;
                  }

                  if (this.on[i] != this.offA[i]) {
                     diff++;
                     int d = channelDelta(this.on[i], this.offA[i]);
                     maxDelta = Math.max(maxDelta, d);
                     deltaHist[d <= 1 ? 0 : (d <= 3 ? 1 : (d <= 15 ? 2 : 3))]++;
                     int x = i % this.capW;
                     int y = i / this.capW;
                     x0 = Math.min(x0, x);
                     y0 = Math.min(y0, y);
                     x1 = Math.max(x1, x);
                     y1 = Math.max(y1, y);
                  }
               }

               CompatShots.Case c = this.cases.get(this.caseIndex);
               boolean pass = (stable ? diff == 0 : maskedDiff == 0) && this.recordedOn > 0;
               if (pass) {
                  this.passes++;
               } else {
                  this.failures++;
               }

               JsonObject r = new JsonObject();
               r.addProperty("state", c.name);
               r.addProperty("pass", pass);
               r.addProperty("stable", stable);
               r.addProperty("attempts", this.attempts);
               r.addProperty("diff_pixels", diff);
               if (diff > 0) {
                  r.addProperty("diff_bbox", x0 + "," + y0 + "-" + x1 + "," + y1 + " (texture rows from the bottom)");
                  r.addProperty("diff_max_channel_delta", maxDelta);
                  r.addProperty("diff_by_delta", "1: " + deltaHist[0] + ", 2-3: " + deltaHist[1] + ", 4-15: " + deltaHist[2] + ", 16+: " + deltaHist[3]);
               }

               if (!stable) {
                  r.addProperty("unstable_pixels_off_vs_off", unstable);
                  r.addProperty("diff_pixels_where_off_frames_agree", maskedDiff);
               }

               r.addProperty("pixels", this.on.length);
               r.addProperty("recorded_draws_on", this.recordedOn);
               r.addProperty("gl_draws_on", this.glOn);
               r.addProperty("gl_draws_off", this.glOff);
               r.addProperty("compat_passes_on", this.passesOn);
               r.addProperty("recorded_of_all_by_scope_on", this.scopesOn);
               if (!this.reasonsOn.isEmpty()) {
                  r.addProperty("gl_fallbacks_on", this.reasonsOn);
               }

               this.results.add(r);
               AetherisClient.LOGGER
                  .info(
                     "[compatshot] {} {}: {} differing pixels of {} (max delta {}), stable={} (attempts {}), recorded {} draws in {} passes, GL draws on {} / off {}; by scope: {}; GL: {}",
                     pass ? "PASS" : "FAIL",
                     c.name,
                     diff,
                     this.on.length,
                     maxDelta,
                     stable,
                     this.attempts,
                     this.recordedOn,
                     this.passesOn,
                     this.glOn,
                     this.glOff,
                     this.scopesOn,
                     this.reasonsOn
                  );
               this.save(this.offA, "compatshot-" + c.name + "-off.png");
               this.save(this.on, "compatshot-" + c.name + "-on.png");
               if (diff > 0) {
                  int[] d = new int[this.on.length];

                  for (int ix = 0; ix < this.on.length; ix++) {
                     d[ix] = this.offA[ix] != offB[ix] ? -16711681 : (this.on[ix] != this.offA[ix] ? -65281 : (this.offA[ix] & 16711422) >>> 1);
                  }

                  this.save(d, "compatshot-" + c.name + "-diff.png");
               }

               c.teardown.run();
               this.timer().f_18308006 = 1.0F;
               CompatRecorder.stoppedClock = -1L;
               this.ticksWanted = 2;
               this.tickTarget = this.counter() + 2;
               this.to(CompatShots.Stage.NEXT);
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
         AetherisClient.LOGGER.error("[compatshot] cannot write " + fileName, var7);
      }
   }

   private void finish() {
      this.to(CompatShots.Stage.DONE);
      this.timer().f_18308006 = 1.0F;
      CompatRecorder.stoppedClock = -1L;
      CompatRecorder.enabled = true;
      JsonObject o = new JsonObject();
      o.addProperty("passed", this.passes);
      o.addProperty("failed", this.failures);
      o.addProperty("capture", this.capW + "x" + this.capH + " texture, " + this.fbW + "x" + this.fbH + " framebuffer");
      if (!CompatRecorder.matrixReport().isEmpty()) {
         o.addProperty("matrices", CompatRecorder.matrixReport());
         AetherisClient.LOGGER.info("[compatshot] {}", CompatRecorder.matrixReport());
      }

      o.add("states", this.results);
      File out = new File(this.mc.f_25803373, "aetheris/compatshot.json");

      try {
         Files.createDirectories(out.getParentFile().toPath());

         try (Writer w = Files.newBufferedWriter(out.toPath(), StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)o, w);
         }
      } catch (IOException var8) {
         AetherisClient.LOGGER.error("[compatshot] cannot write " + out, var8);
      }

      AetherisClient.LOGGER.info("[compatshot] done: {} passed, {} failed ({})", this.passes, this.failures, out);
      this.mc.m_12353564();
   }

   private interface Action {
      void run();
   }

   private static final class Case {
      final String name;
      final CompatShots.Action setup;
      final int ticks;
      final CompatShots.Action frozen;
      final CompatShots.Action teardown;

      Case(String name, CompatShots.Action setup, int ticks, CompatShots.Action frozen, CompatShots.Action teardown) {
         this.name = name;
         this.setup = setup;
         this.ticks = ticks;
         this.frozen = frozen;
         this.teardown = teardown;
      }
   }

   private static enum Stage {
      TITLE,
      LOADING,
      PREPARE,
      SETUP,
      TICKS,
      FROZEN,
      CAPTURE,
      NEXT,
      DONE;
   }
}
