package dev.aetheris.mc189.uitest;

import com.google.gson.JsonObject;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.HurtTestScene;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.module.AnimationsModule;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_82837181;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_06007608.C_36868821;

public final class HurtShots {
   private static final String WORLD = "aetheris-hurtshot";
   private static final String TAG = System.getProperty("aetheris.renderer", "opengl").isEmpty() ? "opengl" : System.getProperty("aetheris.renderer", "opengl");
   private final Minecraft mc;
   private final boolean armor = Boolean.getBoolean("aetheris.armorshot");
   private final JsonObject original = new JsonObject();
   private final List<HurtShots.Case> cases = new ArrayList<>();
   private final HurtTestScene scene;
   private HurtShots.Stage stage = HurtShots.Stage.TITLE;
   private long stageStart = System.nanoTime();
   private final long start = System.nanoTime();
   private int caseIndex;
   private int frames;
   private long sDropped;
   private long sOverlay;
   private long sApprox;

   private HurtShots(Minecraft mc) {
      this.mc = mc;
      this.scene = new HurtTestScene(mc);
      this.buildCases();
   }

   public static HurtShots createIfRequested(Minecraft mc) {
      if (!Boolean.getBoolean("aetheris.hurtshot") && !Boolean.getBoolean("aetheris.armorshot")) {
         return null;
      } else {
         AetherisClient.LOGGER.info("[hurtshot] damage screenshots ({})", TAG);
         return new HurtShots(mc);
      }
   }

   private C_82837181 timer() {
      return ((MinecraftAccessor)this.mc).aetheris$timer();
   }

   private void to(HurtShots.Stage s) {
      this.stage = s;
      this.stageStart = System.nanoTime();
      this.frames = 0;
   }

   private long stageMillis() {
      return (System.nanoTime() - this.stageStart) / 1000000L;
   }

   private void command(String c) {
      this.mc.f_28396371.m_83442988(c);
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

   private void hurtPlayer() {
      this.mc.f_28396371.m_48967522((byte)2);
      this.mc.f_28396371.f_51635995 = 8;
   }

   private void buildCases() {
      HurtShots.Action none = () -> {};
      if (!this.armor) {
         this.cases.add(new HurtShots.Case("mobs", () -> {
            this.look(0.0F);
            this.scene.spawnRow(6.0, 1.3, 1.62, "cow", "zombie", "creeper", "flashing-creeper", "player", "player-enchanted", "armour-stand");
         }, none));
         this.cases.add(new HurtShots.Case("mobs-hurt", none, this.scene::hurtAll));
         this.cases.add(new HurtShots.Case("mobs-burning-hurt", none, () -> {
            this.scene.burning(true);
            this.scene.hurtAll();
         }));
         this.cases.add(new HurtShots.Case("player-hurt-first-person", () -> {
            this.scene.burning(false);
            this.mc.f_28396371.f_29439708.f_35249023[0] = new C_88708284(C_97448347.f_77207181);
            this.mc.f_28396371.f_29439708.f_13682807 = 0;
         }, this::hurtPlayer));
         this.cases.add(new HurtShots.Case("player-hurt-third-person-enchanted", () -> {
            this.mc.f_58088711.f_33865429 = 1;
            this.mc.f_28396371.f_29439708.f_52412003[2] = HurtTestScene.enchanted(C_97448347.f_28179182);
            this.mc.f_28396371.f_29439708.f_52412003[3] = HurtTestScene.enchanted(C_97448347.f_79843933);
         }, this::hurtPlayer));
         this.cases
            .add(new HurtShots.Case("player-hurt-third-person-plain", () -> Arrays.fill(this.mc.f_28396371.f_29439708.f_52412003, null), this::hurtPlayer));
      } else {
         AnimationsModule options = AetherisCore.get().animations;
         options.save(this.original);

         for (String mode : List.of("off", "on", "no-tint")) {
            for (int tick : new int[]{0, 10, 5, 1, -1}) {
               this.cases.add(new HurtShots.Case("armor-" + mode + "-" + tick, none, () -> {
                  if (this.scene.entities().isEmpty()) {
                     this.scene.spawnRow(2.6, 1.25, 1.62, "player", "player", "player");
                     int index = 0;

                     for (C_42232651 e : this.scene.entities()) {
                        C_40996800 player = (C_40996800)e;
                        int slot = 1;

                        for (C_97645581 item : List.of(C_97448347.f_26066323, C_97448347.f_96083412, C_97448347.f_28179182, C_97448347.f_79843933)) {
                           player.m_37260269(slot++, index == 1 ? HurtTestScene.enchanted(item) : new C_88708284(item));
                        }

                        player.m_37260269(0, new C_88708284(C_97448347.f_77207181));
                        if (index == 2) {
                           player.m_22136189(true);
                        }

                        index++;
                     }
                  }

                  this.look(14.0F);
                  options.setEnabled(!mode.equals("off"));
                  options.damage.set(!mode.equals("no-tint"));

                  for (C_42232651 e : this.scene.entities()) {
                     C_40996800 player = (C_40996800)e;
                     if (tick == 10) {
                        player.m_48967522((byte)2);
                     }

                     player.f_51635995 = Math.max(0, tick);
                     player.f_41909716 = 68;
                     player.f_18020014 = player.f_47083104 = 0.55F;
                     player.f_00715684 = 4.0F;
                     player.f_19026405 = player.f_67244135 = 0.3F;
                  }
               }));
            }
         }
      }
   }

   public void afterRender() {
      if (this.stage != HurtShots.Stage.DONE) {
         if ((System.nanoTime() - this.start) / 1000000000L > 180L) {
            AetherisClient.LOGGER.error("[hurtshot] timed out in stage {} case {}", this.stage, this.caseIndex);
            this.finish();
         } else {
            this.frames++;
            switch (this.stage) {
               case TITLE:
                  if (this.mc.f_70816363 instanceof C_95462098 && this.stageMillis() > 1000L) {
                     this.mc.f_58088711.f_30564865 = false;
                     this.mc.f_58088711.f_06955029 = false;
                     this.mc.f_58088711.f_16743685 = false;
                     this.mc.f_58088711.f_33865429 = 0;
                     this.mc.m_98129977().m_45678673("aetheris-hurtshot");
                     C_06007608 ws = new C_06007608(4242L, C_36868821.f_41548459, false, false, C_61837504.f_74160535).m_53339308();
                     this.to(HurtShots.Stage.LOADING);
                     this.mc.m_16362034("aetheris-hurtshot", "aetheris-hurtshot", ws);
                  }
                  break;
               case LOADING:
                  if (this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null && this.stageMillis() > 5000L) {
                     this.command("/gamerule doDaylightCycle false");
                     this.command("/gamerule doMobSpawning false");
                     this.command("/gamerule doFireTick false");
                     this.command("/time set 6000");
                     this.command("/weather clear 1000000");
                     this.to(HurtShots.Stage.PREPARE);
                  }
                  break;
               case PREPARE:
                  if (this.stageMillis() > 3000L) {
                     this.look(0.0F);
                     this.to(HurtShots.Stage.SETUP);
                  }
                  break;
               case SETUP:
                  if (this.frames == 1) {
                     this.mc.f_28235293.m_20387035().m_41669221();
                     this.cases.get(this.caseIndex).setup.run();
                  }

                  if (this.stageMillis() > (this.armor && this.caseIndex > 0 ? 0L : 1000L)) {
                     this.look(0.0F);
                     C_82837181 t = this.timer();
                     t.f_18308006 = 0.0F;
                     t.f_15357361 = 0.0F;
                     CompatRecorder.stoppedClock = Minecraft.m_55160953();
                     this.cases.get(this.caseIndex).frozen.run();
                     this.to(HurtShots.Stage.FROZEN);
                  }
                  break;
               case FROZEN:
                  if (this.frames == 2) {
                     this.sDropped = CompatRecorder.droppedTotal();
                     this.sOverlay = CompatRecorder.overlayDrawsTotal();
                     this.sApprox = CompatRecorder.approximatedTotal();
                  }

                  if (this.frames >= 6) {
                     String name = "hurtshot-" + TAG + "-" + this.cases.get(this.caseIndex).name + ".png";
                     File f = new File(new File(this.mc.f_25803373, "screenshots"), name);
                     if (f.exists()) {
                        f.delete();
                     }

                     AetherisClient.LOGGER
                        .info(
                           String.format(
                              Locale.ROOT,
                              "[hurtshot] %s: %d frames: compat dropped %d, overlay draws %d, approximated %d",
                              this.cases.get(this.caseIndex).name,
                              this.frames - 2,
                              CompatRecorder.droppedTotal() - this.sDropped,
                              CompatRecorder.overlayDrawsTotal() - this.sOverlay,
                              CompatRecorder.approximatedTotal() - this.sApprox
                           )
                        );
                     C_51413985.m_82944719(this.mc.f_25803373, name, this.mc.f_31800787, this.mc.f_74192110, this.mc.m_17688331());
                     this.to(HurtShots.Stage.SHOT);
                  }
                  break;
               case SHOT:
                  if (this.stageMillis() > (this.armor ? 260L : 1500L)) {
                     if (!this.armor) {
                        this.timer().f_18308006 = 1.0F;
                     }

                     CompatRecorder.stoppedClock = -1L;
                     this.caseIndex++;
                     if (this.caseIndex >= this.cases.size()) {
                        this.finish();
                     } else {
                        this.to(HurtShots.Stage.SETUP);
                     }
                  }
            }
         }
      }
   }

   private void finish() {
      this.stage = HurtShots.Stage.DONE;
      this.timer().f_18308006 = 1.0F;
      CompatRecorder.stoppedClock = -1L;
      this.scene.removeAll();
      if (this.armor) {
         AetherisCore.get().animations.load(this.original);
      }

      AetherisClient.LOGGER.info("[hurtshot] done: {} cases", this.caseIndex);
      this.mc.m_12353564();
   }

   private interface Action {
      void run();
   }

   private static final class Case {
      final String name;
      final HurtShots.Action setup;
      final HurtShots.Action frozen;

      Case(String name, HurtShots.Action setup, HurtShots.Action frozen) {
         this.name = name;
         this.setup = setup;
         this.frozen = frozen;
      }
   }

   private static enum Stage {
      TITLE,
      LOADING,
      PREPARE,
      SETUP,
      FROZEN,
      SHOT,
      DONE;
   }
}
