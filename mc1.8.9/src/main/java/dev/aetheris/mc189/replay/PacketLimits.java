package dev.aetheris.mc189.replay;

import java.io.IOException;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;

final class PacketLimits {
   private PacketLimits() {
   }

   static void read(C_03562565<?> packet, int id, C_04635774 buf) throws IOException {
      C_04635774 look = new C_04635774(buf.duplicate());

      try {
         check(id, look);
      } catch (IndexOutOfBoundsException var6) {
         throw new IOException("the packet ends too early", var6);
      }

      try {
         packet.m_13296744(buf);
      } catch (StackOverflowError | OutOfMemoryError var5) {
         throw new IOException("the packet is too much for the game", var5);
      }
   }

   private static void check(int id, C_04635774 b) throws IOException {
      switch (id) {
         case 19:
            list(b, b.m_28964917(), 1);
            break;
         case 33:
            b.skipBytes(11);
            list(b, b.m_28964917(), 1);
            break;
         case 34:
            b.skipBytes(8);
            list(b, b.m_28964917(), 3);
            break;
         case 38:
            boolean sky = b.readBoolean();
            int n = list(b, b.m_28964917(), 10);
            long bytes = 0L;

            for (int i = 0; i < n; i++) {
               b.skipBytes(8);
               bytes += chunkBytes(Integer.bitCount(b.readUnsignedShort()), sky);
            }

            if (bytes > b.readableBytes()) {
               throw new IOException("chunks of " + bytes + " bytes in " + b.readableBytes());
            }
            break;
         case 39:
            b.skipBytes(16);
            list(b, b.readInt(), 3);
            break;
         case 52:
            b.m_28964917();
            b.skipBytes(1);
            b.skipBytes(3 * list(b, b.m_28964917(), 3));
            if (b.readUnsignedByte() > 0) {
               b.skipBytes(3);
               list(b, b.m_28964917(), 1);
            }
      }
   }

   private static int chunkBytes(int sections, boolean sky) {
      return sections * 4096 * 2 + sections * 2048 * (sky ? 2 : 1) + 256;
   }

   private static int list(C_04635774 b, int n, int bytesEach) throws IOException {
      if (n >= 0 && (long)n * bytesEach <= b.readableBytes()) {
         return n;
      } else {
         throw new IOException("a list of " + n + " in " + b.readableBytes() + " bytes");
      }
   }
}
