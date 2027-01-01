package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcGlsl;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

public final class ArcGlslFactory {
   static final String FILE_NAME = NativeLoader.fileName("aetheris_glsl");
   static final String RESOURCE = NativeLoader.resource(FILE_NAME);
   static final int ABI = 2;

   private ArcGlslFactory() {
   }

   public static ArcGlsl open(Path dllOverride) throws Throwable {
      Path dll = NativeLoader.locate(dllOverride, ArcFactory.defaultNativeRoot(), RESOURCE, FILE_NAME);
      ArcGlslFactory.Impl impl = new ArcGlslFactory.Impl(NativeLoader.open(dll), dll);
      int abi = (int)impl.abi.invokeExact();
      if (abi != 2) {
         throw new IllegalStateException(FILE_NAME + " ABI " + abi + ", expected 2");
      } else {
         return impl;
      }
   }

   private static final class Impl implements ArcGlsl {
      private static final Linker LINKER = Linker.nativeLinker();
      private static final long P_VERTEX = 0L;
      private static final long P_GEOMETRY = 8L;
      private static final long P_FRAGMENT = 16L;
      private static final long P_NAME = 24L;
      private static final long P_KIND = 32L;
      private static final long P_FLAGS = 36L;
      private static final long PROGRAM_BYTES = 40L;
      private static final long R_STATUS = 0L;
      private static final long R_LOG = 8L;
      private static final long R_INFO = 16L;
      private static final long R_DXBC = 48L;
      private static final long R_DXBC_SIZE = 72L;
      private static final long R_LINE_DXBC = 96L;
      private static final long R_LINE_DXBC_SIZE = 104L;
      private static final long RESULT_BYTES = 112L;
      final MethodHandle abi;
      final MethodHandle compile;
      final MethodHandle free;
      private final Path dll;
      private volatile String identity;

      Impl(SymbolLookup lib, Path dll) {
         this.dll = dll;
         this.abi = handle(lib, "aet_glsl_abi", FunctionDescriptor.of(ValueLayout.JAVA_INT));
         this.compile = handle(lib, "aet_glsl_compile", FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS));
         this.free = handle(lib, "aet_glsl_free", FunctionDescriptor.ofVoid(ValueLayout.ADDRESS));
      }

      private static MethodHandle handle(SymbolLookup lib, String name, FunctionDescriptor fd) {
         MemorySegment symbol = lib.find(name).orElseThrow(() -> new UnsatisfiedLinkError(ArcGlslFactory.FILE_NAME + " lacks " + name));
         return LINKER.downcallHandle(symbol, fd);
      }

      @Override
      public ArcGlsl.Result compile(ArcGlsl.Program p) {
         ArcGlsl.Result var13;
         try (Arena arena = Arena.ofConfined()) {
            MemorySegment prog = arena.allocate(40L, 8L);
            prog.set(ValueLayout.ADDRESS, 0L, str(arena, p.vertex));
            prog.set(ValueLayout.ADDRESS, 8L, str(arena, p.geometry));
            prog.set(ValueLayout.ADDRESS, 16L, str(arena, p.fragment));
            prog.set(ValueLayout.ADDRESS, 24L, str(arena, p.name));
            prog.set(ValueLayout.JAVA_INT, 32L, p.kind);
            prog.set(ValueLayout.JAVA_INT, 36L, p.flags);

            MemorySegment r;
            try {
               r = (MemorySegment)this.compile.invokeExact((MemorySegment)prog);
            } catch (Throwable var25) {
               return new ArcGlsl.Result(-3, "aet_glsl_compile failed: " + var25, "", null, null, null);
            }

            if (r.address() == 0L) {
               return new ArcGlsl.Result(-3, "aet_glsl_compile returned nothing", "", null, null, null);
            }

            try {
               MemorySegment res = r.reinterpret(112L);
               int status = res.get(ValueLayout.JAVA_INT, 0L);
               String log = cstr(res.get(ValueLayout.ADDRESS, 8L));
               String info = cstr(res.get(ValueLayout.ADDRESS, 16L));
               byte[][] code = new byte[3][];

               for (int s = 0; s < 3; s++) {
                  MemorySegment ptr = res.get(ValueLayout.ADDRESS, 48L + 8L * s);
                  int size = res.get(ValueLayout.JAVA_INT, 72L + 4L * s);
                  if (ptr.address() != 0L && size > 0) {
                     code[s] = ptr.reinterpret(size).toArray(ValueLayout.JAVA_BYTE);
                  }
               }

               MemorySegment linePtr = res.get(ValueLayout.ADDRESS, 96L);
               int lineSize = res.get(ValueLayout.JAVA_INT, 104L);
               byte[] line = linePtr.address() != 0L && lineSize > 0 ? linePtr.reinterpret(lineSize).toArray(ValueLayout.JAVA_BYTE) : null;
               var13 = new ArcGlsl.Result(status, log, info, code[0], code[1], code[2], line);
            } finally {
               try {
                  this.free.invokeExact((MemorySegment)r);
               } catch (Throwable var24) {
               }
            }
         }

         return var13;
      }

      private static MemorySegment str(Arena arena, String s) {
         return s == null ? MemorySegment.NULL : arena.allocateFrom(s);
      }

      private static String cstr(MemorySegment p) {
         return p.address() == 0L ? "" : p.reinterpret(Long.MAX_VALUE).getString(0L);
      }

      @Override
      public String describe() {
         return ArcGlslFactory.FILE_NAME + " ABI 2 (" + this.dll + ")";
      }

      @Override
      public String identity() {
         String id = this.identity;
         if (id == null) {
            try {
               byte[] h = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(this.dll));
               StringBuilder sb = new StringBuilder(ArcGlslFactory.FILE_NAME + " ABI 2 ");

               for (byte b : h) {
                  sb.append(Character.forDigit(b >> 4 & 15, 16)).append(Character.forDigit(b & 15, 16));
               }

               id = sb.toString();
            } catch (Exception var8) {
               id = this.describe() + " " + System.nanoTime();
            }

            this.identity = id;
         }

         return id;
      }
   }
}
