package dev.aetheris.system;

import java.nio.ByteBuffer;

public interface SharedMemory extends AutoCloseable {
   long letRead(long var1);

   ByteBuffer piece(long var1, int var3);

   @Override
   void close();
}
