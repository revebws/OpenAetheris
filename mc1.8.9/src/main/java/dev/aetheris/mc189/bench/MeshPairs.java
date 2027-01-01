package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.mc189.perf.mesh.NativeMesh;
import dev.aetheris.mc189.perf.mesh.WholeQuads;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_82837181;

public final class MeshPairs {
   public static final boolean ON = Boolean.getBoolean("aetheris.chunkbench.meshpairs");
   private static final boolean WHOLE_QUADS = "wholequads".equals(System.getProperty("aetheris.chunkbench.meshpairs.what"));
   public static volatile boolean serverHold;
   private static final String[][] PLAN = new String[][]{
      {"fancy", "on"}, {"fancy", "off"}, {"fancy", "off2"}, {"fast", "off"}, {"fast", "on"}, {"restore", "on"}
   };
   private static final int MIN_FRAMES = 30;
   private static final long MIN_NANOS = 300000000L;
   private static final int QUIET_FRAMES = 60;
   private static final long TIMEOUT_NANOS = 120000000000L;
   private static String base;
   private static int step = -1;
   private static int phase;
   private static int frames;
   private static int quiet;
   private static long phaseNanos;
   private static float savedSpeed;
   private static boolean savedFancy;
   private static int savedAo;
   private static boolean savedAlt;

   private MeshPairs() {
   }

   static boolean active() {
      return step >= 0;
   }

   static void start(Minecraft mc, String name) {
      base = name;
      step = 0;
      phase = 0;
      C_82837181 t = ((MinecraftAccessor)mc).aetheris$timer();
      savedSpeed = t.f_18308006;
      t.f_18308006 = 0.0F;
      serverHold = true;
      Shaders.benchFreezeTime(true);
      savedFancy = mc.f_58088711.f_76039125;
      savedAo = mc.f_58088711.f_27112824;
      savedAlt = mc.f_58088711.f_14375393;
      AetherisClient.LOGGER.info("[meshpairs] {}: frozen", base);
   }

   static void onFrame(Minecraft mc) {
      if (step >= 0) {
         String[] s = PLAN[step];
         switch (phase) {
            case 0:
               boolean restore = "restore".equals(s[0]);
               boolean fancy = "fancy".equals(s[0]);
               mc.f_58088711.f_76039125 = restore ? savedFancy : fancy;
               mc.f_58088711.f_27112824 = restore ? savedAo : (fancy ? 2 : 0);
               mc.f_58088711.f_14375393 = restore ? savedAlt : fancy;
               benchOff(s[1].startsWith("off"));
               mc.f_48619021.m_12518137();
               frames = 0;
               quiet = 0;
               phaseNanos = System.nanoTime();
               phase = 1;
               break;
            case 1:
               frames++;
               quiet = ChunkLoadProbe.quietNow(mc) ? quiet + 1 : 0;
               mc.f_48619021.m_75387701();
               boolean timedOut = System.nanoTime() - phaseNanos > 120000000000L;
               if (frames >= 30 && quiet >= 60 && System.nanoTime() - phaseNanos >= 300000000L || timedOut) {
                  long ms = (System.nanoTime() - phaseNanos) / 1000000L;
                  if ("restore".equals(s[0])) {
                     AetherisClient.LOGGER.info("[meshpairs] {}: restored in {} ms{}", base, ms, timedOut ? " (TIMEOUT)" : "");
                     finish(mc);
                     return;
                  }

                  String file = base + "-" + s[0] + "-" + s[1] + ".png";
                  C_51413985.m_82944719(mc.f_25803373, file, mc.f_31800787, mc.f_74192110, mc.m_17688331());
                  AetherisClient.LOGGER
                     .info(
                        "[meshpairs] screenshot screenshots/{} (terrain rebuilt in {} ms, {} frames{})",
                        file,
                        ms,
                        frames,
                        timedOut ? ", TIMEOUT: not settled" : ""
                     );
                  frames = 0;
                  phase = 2;
               }
               break;
            case 2:
               frames++;
               if (!ArcFrame.screenshotBusy() && frames >= 3) {
                  step++;
                  phase = 0;
               }
               break;
            default:
               throw new IllegalStateException("phase " + phase);
         }
      }
   }

   private static void benchOff(boolean off) {
      if (WHOLE_QUADS) {
         WholeQuads.benchOff = off;
      } else {
         NativeMesh.benchOff = off;
      }
   }

   private static void finish(Minecraft mc) {
      benchOff(false);
      ((MinecraftAccessor)mc).aetheris$timer().f_18308006 = savedSpeed;
      serverHold = false;
      Shaders.benchFreezeTime(false);
      step = -1;
      AetherisClient.LOGGER.info("[meshpairs] {}: done{}", base, WHOLE_QUADS ? ", moved " + WholeQuads.counts() : "");
   }
}
