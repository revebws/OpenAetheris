package dev.aetheris.mc189.features;

import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_91543234;

public final class Reconnect {
   public static final int BUTTON = 7302;
   public static final String LABEL = "Reconnect";
   private static C_91543234 last;

   private Reconnect() {
   }

   public static void connecting(C_91543234 server) {
      last = server;
   }

   static void tick(Minecraft mc) {
      if (last != null && (Replay.active() || mc.m_16222516() || mc.isConnectedToRealms())) {
         last = null;
      }
   }

   public static boolean possible() {
      return last != null && last.f_01631523 != null && !last.f_01631523.isEmpty();
   }

   public static void connect(Minecraft mc, C_85740840 parent) {
      if (possible()) {
         mc.m_52715402(new C_43496149(parent, mc, last));
      }
   }
}
