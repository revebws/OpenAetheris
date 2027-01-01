package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.diag.SoundPlays;
import dev.aetheris.mc189.mixin.SoundHandlerAccessor;
import dev.aetheris.mc189.mixin.SoundManagerAccessor;
import dev.aetheris.mc189.perf.frame.SoundDecode;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03111506;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;

final class SoundChecks {
   private static final String FIRST = "minecraft:sounds/mob/wither/spawn.ogg";
   private static final String STOPPED = "minecraft:sounds/mob/enderdragon/end.ogg";
   private static final String BEHIND = "minecraft:sounds/mob/wither/death.ogg";
   private static final String RESTARTED = "minecraft:sounds/mob/endermen/stare.ogg";
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private long deadline;
   private long longestCall;

   SoundChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.bytes();
      this.t.steps.add(() -> this.t.check("Sounds: opt sounddecode is in use", this.system() instanceof SoundDecode.Host, this.system().getClass().getName()));
      this.firstPlay();
      this.stopDuringDecode();
      this.restartDuringDecode();
   }

   private void bytes() {
      AtomicReference<int[]> result = new AtomicReference<>();
      this.t.steps.add(() -> {
         Thread c = new Thread(() -> result.set(SoundPlays.compare(this.mc.m_08508000())), "Aetheris sound check");
         c.setDaemon(true);
         c.start();
      });
      this.waitFor(() -> result.get() != null, 60000L);
      this.t
         .steps
         .add(
            () -> {
               int[] r = result.get();
               this.t
                  .check(
                     "Sounds: every sound has the library's bytes, whole and in parts",
                     r != null && r[0] > 500 && r[2] == 0,
                     r == null ? "not finished" : r[0] + " files, " + r[1] + " parts, " + r[2] + " different"
                  );

               int half;
               try {
                  half = SoundPlays.decodeHalf("minecraft:sounds/mob/wither/spawn.ogg");
               } catch (IOException var5) {
                  half = -1;
               }

               this.t.check("Sounds: a file that is cut off ends", half > 0, half + " bytes");
            }
         );
   }

   private void firstPlay() {
      this.t
         .steps
         .add(
            () -> {
               boolean fresh = !this.loaded("minecraft:sounds/mob/wither/spawn.ogg");
               this.play("aetheris_first", "minecraft:sounds/mob/wither/spawn.ogg");
               boolean pending = this.pending("aetheris_first", "minecraft:sounds/mob/wither/spawn.ogg");
               this.t
                  .check(
                     "Sounds: a sound call returns while a first sound is decoded, and the sound counts as playing",
                     fresh && pending,
                     String.format(Locale.ROOT, "not decoded before %b, longest call %.2f ms", fresh, this.longestCall / 1000000.0)
                  );
               this.t.waitMillis(500L);
            }
         );
      this.t.steps.add(() -> {
         this.t.check("Sounds: the first sound plays", this.loaded("minecraft:sounds/mob/wither/spawn.ogg") && this.system().playing("aetheris_first"), "");
         this.system().removeSource("aetheris_first");
      });
   }

   private void stopDuringDecode() {
      this.t
         .steps
         .add(
            () -> {
               boolean fresh = !this.loaded("minecraft:sounds/mob/enderdragon/end.ogg") && !this.loaded("minecraft:sounds/mob/wither/death.ogg");
               this.play("aetheris_stopped", "minecraft:sounds/mob/enderdragon/end.ogg");
               this.play("aetheris_behind", "minecraft:sounds/mob/wither/death.ogg");
               boolean pending = this.pending("aetheris_stopped", "minecraft:sounds/mob/enderdragon/end.ogg");
               this.system().stop("aetheris_stopped");
               boolean stopped = !this.system().playing("aetheris_stopped");
               boolean during = !this.loaded("minecraft:sounds/mob/enderdragon/end.ogg");
               boolean behind = this.system().playing("aetheris_behind");
               this.t
                  .check(
                     "Sounds: a stop counts at once while the sound is decoded, for that sound only",
                     fresh && pending && during && stopped && behind,
                     "not decoded before " + fresh + ", stopped during the decode " + during + ", the next one waits " + behind
                  );
               this.t.waitMillis(700L);
            }
         );
      this.t
         .steps
         .add(
            () -> {
               boolean decoded = this.loaded("minecraft:sounds/mob/enderdragon/end.ogg") && this.loaded("minecraft:sounds/mob/wither/death.ogg");
               this.t
                  .check(
                     "Sounds: after the decode the stopped sound is silent and the one behind it plays",
                     decoded && !this.system().playing("aetheris_stopped") && this.system().playing("aetheris_behind"),
                     "decoded " + decoded
                  );
               this.system().removeSource("aetheris_stopped");
               this.system().removeSource("aetheris_behind");
            }
         );
   }

   private void restartDuringDecode() {
      SoundSystem[] old = new SoundSystem[1];
      this.t
         .steps
         .add(
            () -> {
               old[0] = this.system();
               boolean fresh = !this.loaded("minecraft:sounds/mob/endermen/stare.ogg");
               this.play("aetheris_restart", "minecraft:sounds/mob/endermen/stare.ogg");
               boolean pending = this.pending("aetheris_restart", "minecraft:sounds/mob/endermen/stare.ogg");
               long start = System.nanoTime();
               this.manager().m_50071552();
               long ms = (System.nanoTime() - start) / 1000000L;
               this.t
                  .check(
                     "Sounds: the sound system restarts during a decode without waiting for it",
                     fresh && pending && ms < 3000L,
                     "not decoded before " + fresh + ", waiting " + pending + ", shut down in " + ms + " ms"
                  );
            }
         );
      this.waitFor(() -> ((SoundManagerAccessor)this.manager()).aetheris$loaded() && this.system() != old[0], 20000L);
      this.t.steps.add(() -> {
         this.play("aetheris_again", "minecraft:sounds/mob/endermen/stare.ogg");
         this.t.waitMillis(700L);
      });
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Sounds: the new sound system plays the sound",
                     this.system() != old[0] && this.loaded("minecraft:sounds/mob/endermen/stare.ogg") && this.system().playing("aetheris_again"),
                     ""
                  );
               this.system().removeSource("aetheris_again");
            }
         );
   }

   private void waitFor(BooleanSupplier ready, long ms) {
      this.t.steps.add(() -> this.deadline = System.nanoTime() + ms * 1000000L);
      this.t.steps.add(() -> {
         if (!ready.getAsBoolean() && System.nanoTime() < this.deadline) {
            this.t.stepIndex--;
            this.t.waitMillis(100L);
         }
      });
   }

   private void play(String source, String file) {
      SoundSystem s = this.system();
      s.newSource(
         false,
         source,
         SoundPlays.url(file),
         file,
         false,
         (float)this.mc.f_28396371.f_78826675,
         (float)this.mc.f_28396371.f_31030949,
         (float)this.mc.f_28396371.f_97691941,
         2,
         16.0F
      );
      s.setVolume(source, 0.01F);
      s.play(source);
   }

   private boolean pending(String source, String file) {
      this.longestCall = 0L;
      long end = System.nanoTime() + 2000000000L;

      while (System.nanoTime() < end) {
         long start = System.nanoTime();
         boolean playing = this.system().playing(source);
         this.longestCall = Math.max(this.longestCall, System.nanoTime() - start);
         if (playing || this.loaded(file)) {
            return playing && !this.loaded(file);
         }

         Thread.yield();
      }

      return false;
   }

   private boolean loaded(String file) {
      synchronized (SoundSystemConfig.THREAD_SYNC) {
         return this.system() instanceof SoundDecode.Host && ((SoundDecode.Host)this.system()).soundLoaded(file);
      }
   }

   private C_03111506 manager() {
      return ((SoundHandlerAccessor)this.mc.m_08508000()).aetheris$manager();
   }

   private SoundSystem system() {
      try {
         for (Field f : C_03111506.class.getDeclaredFields()) {
            if (SoundSystem.class.isAssignableFrom(f.getType())) {
               f.setAccessible(true);
               return (SoundSystem)f.get(this.manager());
            }
         }
      } catch (IllegalAccessException var5) {
         throw new IllegalStateException(var5);
      }

      throw new IllegalStateException("no sound system");
   }
}
