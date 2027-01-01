package dev.aetheris.mc189.replay;

import dev.aetheris.replay.ReplayHost;
import io.netty.buffer.Unpooled;
import net.minecraft.unmapped.C_04635774;

final class MovingBorder implements ReplayHost.Moving {
   private static final int ID = 68;
   private static final int SET_SIZE = 0;
   private static final int LERP_SIZE = 1;
   private static final int INITIALIZE = 3;
   private double from;
   private double to;
   private long began;
   private long millis;

   @Override
   public void packet(byte[] packet, long time) {
      if (packet.length != 0 && packet[0] == 68) {
         C_04635774 b = new C_04635774(Unpooled.wrappedBuffer(packet));

         try {
            b.m_28964917();
            int action = b.m_28964917();
            if (action == 0) {
               this.millis = 0L;
            } else if (action == 1 || action == 3) {
               if (action == 3) {
                  b.skipBytes(16);
               }

               this.from = b.readDouble();
               this.to = b.readDouble();
               this.millis = Math.max(0L, b.m_87457565());
               this.began = time;
            }
         } catch (RuntimeException var6) {
            this.millis = 0L;
         }
      }
   }

   @Override
   public byte[] at(long time) {
      if (this.millis == 0L) {
         return null;
      } else {
         long gone = Math.max(0L, (time - this.began) / 1000000L);
         C_04635774 b = new C_04635774(Unpooled.buffer(32));
         b.m_33842999(68);
         if (gone >= this.millis) {
            b.m_33842999(0);
            b.writeDouble(this.to);
         } else {
            b.m_33842999(1);
            b.writeDouble(this.from + (this.to - this.from) * gone / this.millis);
            b.writeDouble(this.to);
            b.m_39158407(this.millis - gone);
         }

         byte[] out = new byte[b.readableBytes()];
         b.readBytes(out);
         return out;
      }
   }
}
