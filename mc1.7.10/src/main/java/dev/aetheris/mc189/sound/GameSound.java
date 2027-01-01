package dev.aetheris.mc189.sound;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.diag.SoundLoad;
import dev.aetheris.mc189.perf.LwjglCheck;
import dev.aetheris.system.WindowsCalls;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.IntBuffer;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import net.minecraft.unmapped.C_53396390;
import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALCdevice;
import org.lwjgl.openal.OpenALException;
import paulscode.sound.Library;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;

public final class GameSound implements SoundSystemHost {
   private static final int CHANNELS = Integer.getInteger("aetheris.sound.channels", 0);
   private static final int ALC_CONNECTED = 787;
   private static boolean handingOver;
   public static volatile String testOutput;
   public static volatile boolean testGone;
   public static volatile boolean testClosed;
   public static volatile boolean testHang;
   public static volatile int testTries;
   public static volatile int testUnloads;
   private static boolean firstLook;
   private final GameSound.Manager manager;
   private final IntBuffer number = BufferUtils.createIntBuffer(1);
   private ALCdevice asked;
   private boolean tells;

   private GameSound(GameSound.Manager manager) {
      this.manager = manager;
   }

   public static SoundDevice watch(GameSound.Manager manager) {
      if (CHANNELS > 0) {
         SoundSystemConfig.setNumberNormalChannels(Math.min(CHANNELS, 247));
      }

      String lwjgl = LwjglCheck.foreign();
      if (lwjgl != null) {
         AetherisClient.LOGGER.info("[sound] The sound does not follow the device: {}", lwjgl);
         return null;
      } else {
         WindowsCalls windows = WindowsCalls.open();
         return windows == null ? null : new SoundDevice(new GameSound(manager), () -> {
            String test = testOutput;
            return test != null ? test : output(windows);
         }, GameSound::follows, () -> System.nanoTime() / 1000000L, AetherisClient.LOGGER::info);
      }
   }

   private static boolean follows() {
      AetherisCore core = AetherisClient.core();
      return core == null || core.modules.client.followSoundDevice.get();
   }

   public static boolean handingOver() {
      return handingOver;
   }

   public static boolean plays() {
      if (!AL.isCreated()) {
         return false;
      } else if (SoundSystem.currentLibrary() != Library.class) {
         return true;
      } else {
         AL.destroy();
         return false;
      }
   }

   private static String output(WindowsCalls windows) {
      if (SoundLoad.EACH != 0 && !firstLook) {
         firstLook = true;
         ThreadMXBean threads = ManagementFactory.getThreadMXBean();
         long cpu = threads.getCurrentThreadCpuTime();
         long from = System.nanoTime();
         String device = windows.soundOutput();
         long took = System.nanoTime() - from;
         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[soundload] first look at the default device: %.1f ms, %.1f ms of CPU",
                  took / 1000000.0,
                  (threads.getCurrentThreadCpuTime() - cpu) / 1000000.0
               )
            );
         return device;
      } else {
         return windows.soundOutput();
      }
   }

   @Override
   public boolean loaded() {
      return this.manager.aetheris$running();
   }

   @Override
   public boolean connected() {
      if (testGone) {
         testGone = false;
         return false;
      } else {
         ALCdevice device = AL.getDevice();
         if (device == null) {
            return true;
         } else {
            try {
               if (device != this.asked) {
                  this.asked = device;
                  this.tells = ALC10.alcIsExtensionPresent(device, "ALC_EXT_disconnect");
               }

               if (!this.tells) {
                  return true;
               } else {
                  this.number.put(0, 1);
                  ALC10.alcGetInteger(device, 787, this.number);
                  return this.number.get(0) != 0;
               }
            } catch (OpenALException var3) {
               this.tells = false;
               return true;
            }
         }
      }
   }

   @Override
   public void unload(Consumer<Runnable> cleanup) {
      testUnloads++;
      handingOver = true;

      try {
         this.manager.aetheris$unload(cleanup);
      } finally {
         handingOver = false;
      }
   }

   @Override
   public void load() {
      this.manager.aetheris$load();
   }

   @Override
   public boolean opens() {
      testTries++;

      try {
         OpenAlContext.create();
      } catch (LWJGLException var2) {
         return false;
      }

      while (testHang) {
         LockSupport.parkNanos(1000000L);
      }

      AL.destroy();
      return !testClosed;
   }

   @Override
   public boolean wanted() {
      return this.manager.aetheris$master() > 0.0F;
   }

   public static Map<C_53396390, Integer> toKeep(Iterable<C_53396390> playing, Map<C_53396390, Integer> delayed, int now) {
      Map<C_53396390, Integer> keep = new LinkedHashMap<>();

      for (C_53396390 s : playing) {
         if (s.m_45462145()) {
            keep.put(s, 0);
         }
      }

      for (Entry<C_53396390, Integer> e : delayed.entrySet()) {
         keep.put(e.getKey(), Math.max(1, e.getValue() - now));
      }

      return keep;
   }

   public interface Manager {
      boolean aetheris$running();

      float aetheris$master();

      void aetheris$unload(Consumer<Runnable> var1);

      void aetheris$load();

      void aetheris$close();
   }
}
