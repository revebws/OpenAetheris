package dev.aetheris.mc189.replay;

import dev.aetheris.replay.ReplayHost;

final class MovingBorder implements ReplayHost.Moving {
   @Override
   public void packet(byte[] packet, long time) {
   }

   @Override
   public byte[] at(long time) {
      return null;
   }
}
