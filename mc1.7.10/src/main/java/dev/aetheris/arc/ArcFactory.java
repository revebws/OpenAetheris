package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcOptions;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.EntityStream;
import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;

public final class ArcFactory {
   public static final String TWELVE = "1";

   private ArcFactory() {
   }

   public static ArcRenderer create(ArcOptions options) throws Throwable {
      Path root = options.nativeRoot != null ? options.nativeRoot : defaultNativeRoot();
      Path dll = NativeLoader.locate(options.dllOverride, root);
      ArcNative.bind(NativeLoader.open(dll));
      options.info.accept("[arc] loaded " + dll);
      int flags = (options.gpuTimers ? 1 : 0)
         | (options.forceGl33 ? 2 : 0)
         | (options.debugLabels ? 4 : 0)
         | (options.noQueryBuffer ? 8 : 0)
         | (options.terrain ? 16 : 0)
         | (options.noIndirect ? 32 : 0)
         | (options.entity ? 64 : 0)
         | (options.entity && options.d3d11 && EntityStream.REQUESTED ? 256 : 0)
         | ((options.d3d11 || options.vulkan) && options.childWindow ? 128 : 0)
         | (options.d3d11 && !options.vulkan && options.async && ArcNative.D.FRAME_FLAGS != null ? 512 : 0)
         | (options.compat ? 65536 : 0);
      if ((options.d3d11 || options.vulkan) && options.nativeWindow == 0L) {
         throw new IllegalArgumentException("the D3D11 / Vulkan backends need ArcOptions.nativeWindow");
      } else {
         int backend = options.vulkan ? 2 : (!options.d3d11 ? 1 : (options.d3d12 ? 4 : 3));

         ArcRuntime var9;
         try (Arena arena = Arena.ofConfined()) {
            MemorySegment info = arena.allocate(ArcNative.INIT_INFO);
            info.set(ValueLayout.JAVA_INT, 0L, (int)ArcNative.INIT_INFO.byteSize());
            info.set(ValueLayout.JAVA_INT, 4L, 6);
            info.set(ValueLayout.JAVA_INT, 8L, backend);
            info.set(ValueLayout.JAVA_LONG, 32L, backend != 1 ? options.nativeWindow : 0L);
            info.set(ValueLayout.JAVA_INT, 12L, flags);
            info.set(ValueLayout.JAVA_INT, 16L, options.framesInFlight);
            info.set(ValueLayout.JAVA_INT, 20L, options.compat ? 4194304 : (options.terrain ? 2097152 : 0));
            info.set(ValueLayout.JAVA_INT, 24L, options.compat ? 8388608 : (options.entity ? 4194304 : 0));
            info.set(ValueLayout.JAVA_INT, 28L, Math.max(0, options.terrainPageMib));
            MemorySegment ring = arena.allocate(ArcNative.RING_INFO);
            int r = (int)ArcNative.H.INIT.invokeExact((MemorySegment)info, (MemorySegment)ring);
            if (r != 0) {
               throw new IllegalStateException("arc_init failed (" + r + "): " + ArcNative.string(ArcNative.H.LAST_ERROR));
            }

            var9 = new ArcRuntime(ring, options);
         }

         return var9;
      }
   }

   public static String d3d11Unavailable(ArcOptions options) {
      return probe(options, "arc_d3d11_probe", "D3D11");
   }

   public static String d3d12Unavailable(ArcOptions options) {
      return probe(options, "arc_d3d12_probe", "D3D12");
   }

   public static String vkUnavailable(ArcOptions options) {
      return probe(options, "arc_vk_device_probe", "Vulkan");
   }

   public static String[] automatic(ArcOptions options) throws Exception {
      return new ArcFactory.Question(open(options), "arc_auto_prepare").call();
   }

   private static String probe(ArcOptions options, String symbol, String api) {
      try {
         String[] answer = new ArcFactory.Question(open(options), symbol).call();
         options.info.accept("[arc] " + api + " probe: " + answer[1]);
         return answer[0];
      } catch (Throwable var4) {
         return "ARC DLL unavailable: " + var4;
      }
   }

   public static List<Callable<String[]>> early(ArcOptions options, String asked, boolean keep) throws Exception {
      SymbolLookup lib = open(options);

      String symbol = switch (asked) {
         case "auto" -> "arc_auto_prepare";
         case "d3d12" -> keep && lib.find("arc_d3d12_prepare").isPresent() ? "arc_d3d12_prepare" : "arc_d3d12_probe";
         default -> keep && lib.find("arc_d3d11_prepare").isPresent() ? "arc_d3d11_prepare" : "arc_d3d11_probe";
      };
      ArcFactory.Question openGl = new ArcFactory.Question(lib, "arc_opengl_warm");
      return Arrays.asList(new ArcFactory.Question(lib, symbol), openGl.probe != null && "windows-x64".equals(NativeLoader.PLATFORM) ? openGl : null);
   }

   private static SymbolLookup open(ArcOptions options) throws IOException {
      Path root = options.nativeRoot != null ? options.nativeRoot : defaultNativeRoot();
      return NativeLoader.open(NativeLoader.locate(options.dllOverride, root));
   }

   static Path defaultNativeRoot() {
      if ("linux-x64".equals(NativeLoader.PLATFORM)) {
         String cache = System.getenv("XDG_CACHE_HOME");
         return cache != null && cache.startsWith("/") ? Path.of(cache, "aetheris") : Path.of(System.getProperty("user.home"), ".cache", "aetheris");
      } else {
         String local = System.getenv("LOCALAPPDATA");
         Path usual = local != null && !local.isEmpty() ? Path.of(local, "aetheris") : Path.of(System.getProperty("user.home"), ".aetheris");
         return nativeRoot(usual, Path.of(System.getProperty("user.dir"), "aetheris"), System.getProperty("sun.jnu.encoding"));
      }
   }

   static Path nativeRoot(Path usual, Path inGameFolder, String encoding) {
      CharsetEncoder encoder;
      try {
         encoder = Charset.forName(encoding).newEncoder();
      } catch (UnsupportedOperationException | IllegalArgumentException var5) {
         return usual;
      }

      return !encoder.canEncode(usual.toString()) && encoder.canEncode(inGameFolder.toString()) ? inGameFolder : usual;
   }

   private static final class Question implements Callable<String[]> {
      private final MethodHandle probe;
      private final String missing;

      Question(SymbolLookup lib, String symbol) {
         MemorySegment fn = lib.find(symbol).orElse(null);
         this.missing = "ARC DLL without " + symbol;
         this.probe = fn == null
            ? null
            : Linker.nativeLinker().downcallHandle(fn, FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT));
      }

      public String[] call() throws Exception {
         if (this.probe == null) {
            return new String[]{this.missing, this.missing, "-1"};
         } else {
            try {
               String[] var6;
               try (Arena arena = Arena.ofConfined()) {
                  MemorySegment text = arena.allocate(512L);
                  int r = (int)this.probe.invokeExact((MemorySegment)text, (int)512);
                  String s = text.getString(0L);
                  String code = Integer.toString(r);
                  var6 = new String[]{r >= 0 ? null : s, r >= 0 ? s : s.concat(" (").concat(code).concat(")"), code};
               }

               return var6;
            } catch (Error | Exception var9) {
               throw var9;
            } catch (Throwable var10) {
               throw new IllegalStateException(var10);
            }
         }
      }
   }
}
