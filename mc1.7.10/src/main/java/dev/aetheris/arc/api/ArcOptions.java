package dev.aetheris.arc.api;

import java.nio.file.Path;
import java.util.function.Consumer;

public final class ArcOptions {
   public boolean gpuTimers;
   public boolean forceGl33;
   public boolean debugLabels;
   public boolean noQueryBuffer;
   public boolean terrain;
   public boolean noIndirect;
   public int terrainPageMib;
   public boolean entity;
   public boolean compat;
   public int framesInFlight = 3;
   public boolean d3d11;
   public boolean d3d12;
   public boolean vulkan;
   public boolean async;
   public boolean childWindow;
   public long nativeWindow;
   public Path dllOverride;
   public Path nativeRoot;
   public Consumer<String> info = s -> {};
   public Consumer<String> warn = s -> {};
}
