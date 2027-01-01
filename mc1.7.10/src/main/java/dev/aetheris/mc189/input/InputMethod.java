package dev.aetheris.mc189.input;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.D3d11Probe;
import dev.aetheris.system.WindowsCalls;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_67645866;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;

public final class InputMethod {
   private static final long SEEN_NS = 300000000L;
   private static final WindowsCalls WINDOWS = WindowsCalls.open();
   private static boolean broken;
   private static long window;
   private static boolean on = true;
   private static long fieldAt = System.nanoTime() - 300000000L;
   private static long keyAt = fieldAt;

   private InputMethod() {
   }

   public static void field() {
      fieldAt = System.nanoTime();
   }

   public static void key() {
      keyAt = System.nanoTime();
   }

   public static void tick(Minecraft mc) {
      long hwnd = WINDOWS != null && !broken ? D3d11Probe.gameHwnd() : 0L;
      if (hwnd != 0L) {
         if (hwnd != window) {
            window = hwnd;
            on = true;
         }

         long now = System.nanoTime();
         AetherisCore core = AetherisClient.core();
         boolean want = core == null
            || !core.modules.client.inputMethodForTyping.get()
            || typing(mc.f_70816363, now - fieldAt < 300000000L, now - keyAt < 300000000L);
         if (want != on) {
            on = want;

            try {
               WINDOWS.inputMethod(hwnd, want);
            } catch (LinkageError | RuntimeException var8) {
               broken = true;
               AetherisClient.LOGGER.warn("[input] The input method stays as it is: {}", var8.toString());
            }
         }
      }
   }

   static boolean typing(C_85740840 screen, boolean field, boolean key) {
      if (screen == null || key) {
         return false;
      } else {
         return screen instanceof C_67645866 controls ? field && controls.f_46607866 == null : field || !(screen instanceof C_87711245);
      }
   }

   public static boolean isOn() {
      return on;
   }
}
