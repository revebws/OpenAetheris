package dev.aetheris.mc189.replay;

import java.io.IOException;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;

final class PacketLimits {
   private static final long CHUNK_BYTES = 196864L;
   private static final int MOST_CHUNKS = 256;

   private PacketLimits() {
   }

   static void read(C_03562565 packet, int id, C_04635774 buf) throws IOException {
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
            list(b, b.readByte(), 4);
            break;
         case 33:
            b.skipBytes(13);
            list(b, b.readInt(), 1);
            break;
         case 34:
            b.skipBytes(8);
            list(b, b.readUnsignedShort(), 4);
            list(b, b.readInt(), 1);
            break;
         case 38:
            int n = b.readShort();
            int packed = b.readInt();
            b.skipBytes(1);
            b.skipBytes(list(b, packed, 1));
            list(b, n, 12);
            if (n > 256) {
               throw new IOException(n + " chunks, " + n * 196864L + " bytes");
            }
            break;
         case 39:
            b.skipBytes(16);
            list(b, b.readInt(), 3);
            break;
         case 52:
            b.m_28964917();
            list(b, b.readUnsignedShort(), 1);
      }
   }

   private static int list(C_04635774 b, int n, int bytesEach) throws IOException {
      if (n >= 0 && (long)n * bytesEach <= b.readableBytes()) {
         return n;
      } else {
         throw new IOException("a list of " + n + " in " + b.readableBytes() + " bytes");
      }
   }
}
