package dev.aetheris.mc189.perf.mesh;

import java.nio.ByteBuffer;

public final class NativeMeshHooks {
   private NativeMeshHooks() {
   }

   public interface Sink {
      void aetheris$appendVertices(ByteBuffer var1, int var2, int var3);
   }

   public interface Task {
      NativeMesh.Worker aetheris$nativeMesh();

      void aetheris$setNativeMesh(NativeMesh.Worker var1);
   }
}
