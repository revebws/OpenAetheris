package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.mixin.GuiIngameTextAccessor;
import dev.aetheris.replay.RecBuf;
import dev.aetheris.replay.RecIn;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import net.minecraft.client.Minecraft;

final class ChatAge {
   static final int SHOWN = 200;
   private static final String CHANNEL = "AE|Chat";
   private static final int PLUGIN_MESSAGE = 63;

   private ChatAge() {
   }

   static byte[] message(int ticks) {
      return new RecBuf(16).var(63).str("AE|Chat").var(Math.max(0, ticks)).copy();
   }

   static int read(byte[] packet) throws IOException {
      RecIn in = new RecIn(new ByteArrayInputStream(packet));
      return in.var() == 63 && in.str().equals("AE|Chat") ? Math.min(Math.max(0, in.var()), 200) : -1;
   }

   static void aged(Minecraft mc, int age, Runnable line) {
      if (age == 0) {
         line.run();
      } else {
         GuiIngameTextAccessor clock = (GuiIngameTextAccessor)mc.f_28235293;
         int now = mc.f_28235293.m_76131799();
         clock.aetheris$ticks(now - age);

         try {
            line.run();
         } finally {
            clock.aetheris$ticks(now);
         }
      }
   }
}
