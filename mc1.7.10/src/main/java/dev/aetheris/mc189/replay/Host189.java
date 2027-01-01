package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.replay.RecBuf;
import dev.aetheris.replay.RecIn;
import dev.aetheris.replay.ReplayHost;
import java.io.File;
import java.io.IOException;
import net.minecraft.client.Minecraft;

public final class Host189 extends ReplayHost {
   @Override
   public File gameDir() {
      return Minecraft.m_20213497().f_25803373;
   }

   @Override
   public String minecraft() {
      return "1.7.10";
   }

   @Override
   public int protocol() {
      return 5;
   }

   @Override
   public ReplayHost.Moving moving() {
      return new MovingBorder();
   }

   @Override
   public void info(String message) {
      AetherisClient.LOGGER.info(message);
   }

   @Override
   public void warn(String message, Throwable why) {
      AetherisClient.LOGGER.warn(message, why);
   }

   @Override
   public void tick(RecIn in, RecBuf out) throws IOException {
      PlayerState s = new PlayerState();
      s.read(in);
      if (out != null) {
         s.write(out);
      }
   }
}
