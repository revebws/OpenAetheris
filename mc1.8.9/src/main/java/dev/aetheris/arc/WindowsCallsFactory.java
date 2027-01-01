package dev.aetheris.arc;

import dev.aetheris.system.SharedMemory;
import dev.aetheris.system.ShortSleep;
import dev.aetheris.system.WindowsCalls;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public final class WindowsCallsFactory {
   private static final Linker LINKER = Linker.nativeLinker();

   private WindowsCallsFactory() {
   }

   public static WindowsCalls open() {
      return new WindowsCallsFactory.Impl();
   }

   private static MethodHandle bind(String library, String name, FunctionDescriptor type) {
      MemorySegment symbol = SymbolLookup.libraryLookup(library, Arena.global())
         .find(name)
         .orElseThrow(() -> new UnsatisfiedLinkError(library + " lacks " + name));
      return LINKER.downcallHandle(symbol, type);
   }

   private static RuntimeException failed(Throwable t) {
      if (t instanceof Error e) {
         throw e;
      } else {
         return (RuntimeException)(t instanceof RuntimeException r ? r : new IllegalStateException(t));
      }
   }

   private static final class FileOperation {
      static final int BYTES = 56;
      static final int FUNCTION = 8;
      static final int FROM = 16;
      static final int FLAGS = 32;
      static final int ABORTED = 36;
      static final int DELETE = 3;
      static final short TO_THE_BIN = 17492;
      static final MethodHandle RUN = WindowsCallsFactory.bind("shell32", "SHFileOperationW", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
   }

   private static final class Impl implements WindowsCalls {
      @Override
      public String soundOutput() {
         return WindowsCallsFactory.SoundOutput.id();
      }

      @Override
      public boolean inputMethod(long window, boolean on) {
         try {
            return (int)WindowsCallsFactory.InputMethod.ASSOCIATE.invokeExact((long)window, (long)0L, (int)(on ? 16 : 0)) != 0;
         } catch (Throwable var5) {
            throw WindowsCallsFactory.failed(var5);
         }
      }

      @Override
      public int[] monitorOf(long window) {
         try {
            Object left;
            try (Arena a = Arena.ofConfined()) {
               long monitor = (long)WindowsCallsFactory.Monitor.FROM_WINDOW.invokeExact((long)window, (int)2);
               MemorySegment info = a.allocate(40L, 4L);
               info.set(ValueLayout.JAVA_INT, 0L, 40);
               if (monitor != 0L && (int)WindowsCallsFactory.Monitor.INFO.invokeExact((long)monitor, (MemorySegment)info) != 0) {
                  int leftx = info.get(ValueLayout.JAVA_INT, 4L);
                  int top = info.get(ValueLayout.JAVA_INT, 8L);
                  return new int[]{leftx, top, info.get(ValueLayout.JAVA_INT, 12L) - leftx, info.get(ValueLayout.JAVA_INT, 16L) - top};
               }

               left = null;
            }

            return (int[])left;
         } catch (Throwable var12) {
            throw WindowsCallsFactory.failed(var12);
         }
      }

      @Override
      public boolean recycle(String path) {
         try {
            boolean var5;
            try (Arena a = Arena.ofConfined()) {
               MemorySegment files = a.allocateFrom(path + "\u0000", StandardCharsets.UTF_16LE);
               MemorySegment what = a.allocate(56L, 8L);
               what.set(ValueLayout.JAVA_INT, 8L, 3);
               what.set(ValueLayout.ADDRESS, 16L, files);
               what.set(ValueLayout.JAVA_SHORT, 32L, (short)17492);
               var5 = (int)WindowsCallsFactory.FileOperation.RUN.invokeExact((MemorySegment)what) == 0 && what.get(ValueLayout.JAVA_INT, 36L) == 0;
            }

            return var5;
         } catch (Throwable var8) {
            throw WindowsCallsFactory.failed(var8);
         }
      }

      @Override
      public String saveAs(long window, String title, String path, String kind, String extension) {
         try {
            Object var11;
            try (Arena a = Arena.ofConfined()) {
               MemorySegment file = a.allocate(2048L, 2L);
               file.setString(0L, path.length() < 1024 ? path : "", StandardCharsets.UTF_16LE);
               MemorySegment what = a.allocate(152L, 8L);
               what.set(ValueLayout.JAVA_INT, 0L, 152);
               what.set(ValueLayout.JAVA_LONG, 8L, window);
               what.set(ValueLayout.ADDRESS, 24L, a.allocateFrom(kind + "\u0000*." + extension + "\u0000", StandardCharsets.UTF_16LE));
               what.set(ValueLayout.ADDRESS, 48L, file);
               what.set(ValueLayout.JAVA_INT, 56L, 1024);
               what.set(ValueLayout.ADDRESS, 88L, a.allocateFrom(title, StandardCharsets.UTF_16LE));
               what.set(ValueLayout.JAVA_INT, 96L, 526350);
               what.set(ValueLayout.ADDRESS, 104L, a.allocateFrom(extension, StandardCharsets.UTF_16LE));
               if ((int)WindowsCallsFactory.SaveAs.RUN.invokeExact((MemorySegment)what) != 0) {
                  return file.getString(0L, StandardCharsets.UTF_16LE);
               }

               int error = (int)WindowsCallsFactory.SaveAs.ERROR.invokeExact();
               if (error != 0) {
                  throw new IllegalStateException("GetSaveFileNameW: " + Integer.toHexString(error));
               }

               var11 = null;
            }

            return (String)var11;
         } catch (Throwable var14) {
            throw WindowsCallsFactory.failed(var14);
         }
      }

      @Override
      public SharedMemory share(long bytes) {
         try {
            long mapping = (long)WindowsCallsFactory.Section.CREATE
               .invokeExact(
                  (long)-1L, (MemorySegment)MemorySegment.NULL, (int)4, (int)((int)(bytes >>> 32)), (int)((int)bytes), (MemorySegment)MemorySegment.NULL
               );
            if (mapping == 0L) {
               return null;
            } else {
               MemorySegment view = (MemorySegment)WindowsCallsFactory.Section.MAP.invokeExact((long)mapping, (int)2, (int)0, (int)0, (long)bytes);
               if (view.address() == 0L) {
                  int closed = (int)WindowsCallsFactory.Section.CLOSE.invokeExact((long)mapping);
                  return null;
               } else {
                  return new WindowsCallsFactory.Section(mapping, view, bytes);
               }
            }
         } catch (Throwable var7) {
            throw WindowsCallsFactory.failed(var7);
         }
      }

      @Override
      public ShortSleep shortSleep() {
         try {
            long timer = (long)WindowsCallsFactory.Timer.CREATE
               .invokeExact((MemorySegment)MemorySegment.NULL, (MemorySegment)MemorySegment.NULL, (int)2, (int)1048578);
            return timer == 0L ? null : new WindowsCallsFactory.Timer(timer);
         } catch (Throwable var3) {
            throw WindowsCallsFactory.failed(var3);
         }
      }

      @Override
      public void minimise(long window, boolean down) {
         try {
            int t = (int)WindowsCallsFactory.Show.WINDOW.invokeExact((long)window, (int)(down ? 7 : 9));
         } catch (Throwable var5) {
            throw WindowsCallsFactory.failed(var5);
         }
      }
   }

   private static final class InputMethod {
      static final int IACE_DEFAULT = 16;
      static final MethodHandle ASSOCIATE = WindowsCallsFactory.bind(
         "imm32", "ImmAssociateContextEx", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT)
      );
   }

   private static final class Monitor {
      static final int NEAREST = 2;
      static final int INFO_BYTES = 40;
      static final MethodHandle FROM_WINDOW = WindowsCallsFactory.bind(
         "user32", "MonitorFromWindow", FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT)
      );
      static final MethodHandle INFO = WindowsCallsFactory.bind(
         "user32", "GetMonitorInfoW", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.ADDRESS)
      );
   }

   private static final class SaveAs {
      static final int BYTES = 152;
      static final int OWNER = 8;
      static final int FILTER = 24;
      static final int FILE = 48;
      static final int FILE_LENGTH = 56;
      static final int TITLE = 88;
      static final int FLAGS = 96;
      static final int EXTENSION = 104;
      static final int MOST = 1024;
      static final int HOW = 526350;
      static final MethodHandle RUN = WindowsCallsFactory.bind("comdlg32", "GetSaveFileNameW", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
      static final MethodHandle ERROR = WindowsCallsFactory.bind("comdlg32", "CommDlgExtendedError", FunctionDescriptor.of(ValueLayout.JAVA_INT));
   }

   private static final class Section implements SharedMemory {
      static final int PAGE_READWRITE = 4;
      static final int MAP_WRITE = 2;
      static final int MAP_READ = 4;
      static final int DUPLICATE_HANDLES = 64;
      static final MethodHandle CREATE = WindowsCallsFactory.bind(
         "kernel32",
         "CreateFileMappingW",
         FunctionDescriptor.of(
            ValueLayout.JAVA_LONG,
            ValueLayout.JAVA_LONG,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS
         )
      );
      static final MethodHandle MAP = WindowsCallsFactory.bind(
         "kernel32",
         "MapViewOfFile",
         FunctionDescriptor.of(
            ValueLayout.ADDRESS, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG
         )
      );
      static final MethodHandle UNMAP = WindowsCallsFactory.bind(
         "kernel32", "UnmapViewOfFile", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS)
      );
      static final MethodHandle CLOSE = WindowsCallsFactory.bind("kernel32", "CloseHandle", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG));
      static final MethodHandle OPEN_PROCESS = WindowsCallsFactory.bind(
         "kernel32", "OpenProcess", FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
      );
      static final MethodHandle DUPLICATE = WindowsCallsFactory.bind(
         "kernel32",
         "DuplicateHandle",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_LONG,
            ValueLayout.JAVA_LONG,
            ValueLayout.JAVA_LONG,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT
         )
      );
      private final long mapping;
      private final Arena arena = Arena.ofShared();
      private final MemorySegment memory;

      Section(long mapping, MemorySegment view, long bytes) {
         this.mapping = mapping;
         this.memory = view.reinterpret(bytes, this.arena, WindowsCallsFactory.Section::unmap);
      }

      private static void unmap(MemorySegment view) {
         try {
            int t = (int)UNMAP.invokeExact((MemorySegment)view);
         } catch (Throwable var2) {
            throw WindowsCallsFactory.failed(var2);
         }
      }

      @Override
      public long letRead(long pid) {
         try {
            long var8;
            try (Arena a = Arena.ofConfined()) {
               long process = (long)OPEN_PROCESS.invokeExact((int)64, (int)0, (int)((int)pid));
               if (process == 0L) {
                  return 0L;
               }

               try {
                  MemorySegment there = a.allocate(ValueLayout.JAVA_LONG);
                  int done = (int)DUPLICATE.invokeExact((long)-1L, (long)this.mapping, (long)process, (MemorySegment)there, (int)4, (int)0, (int)0);
                  var8 = done == 0 ? 0L : there.get(ValueLayout.JAVA_LONG, 0L);
               } finally {
                  int var12 = (int)CLOSE.invokeExact((long)process);
               }
            }

            return var8;
         } catch (Throwable var20) {
            throw WindowsCallsFactory.failed(var20);
         }
      }

      @Override
      public ByteBuffer piece(long at, int bytes) {
         return this.memory.asSlice(at, bytes).asByteBuffer();
      }

      @Override
      public void close() {
         if (this.arena.scope().isAlive()) {
            this.arena.close();

            try {
               int t = (int)CLOSE.invokeExact((long)this.mapping);
            } catch (Throwable var2) {
               throw WindowsCallsFactory.failed(var2);
            }
         }
      }
   }

   private static final class Show {
      static final int MINIMISE_NO_ACTIVATE = 7;
      static final int RESTORE = 9;
      static final MethodHandle WINDOW = WindowsCallsFactory.bind(
         "user32", "ShowWindow", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT)
      );
   }

   private static final class SoundOutput {
      private static final int NOT_FOUND = -2147023728;
      private static final int CHANGED_MODE = -2147417850;
      private static final MethodHandle INITIALIZE = WindowsCallsFactory.bind(
         "ole32", "CoInitializeEx", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
      );
      private static final MethodHandle CREATE = WindowsCallsFactory.bind(
         "ole32",
         "CoCreateInstance",
         FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS)
      );
      private static final MethodHandle FREE = WindowsCallsFactory.bind("ole32", "CoTaskMemFree", FunctionDescriptor.ofVoid(ValueLayout.ADDRESS));
      private static final MethodHandle RELEASE = WindowsCallsFactory.LINKER.downcallHandle(FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
      private static final MethodHandle DEFAULT_ENDPOINT = WindowsCallsFactory.LINKER
         .downcallHandle(FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
      private static final MethodHandle GET_ID = WindowsCallsFactory.LINKER
         .downcallHandle(FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS));
      private static final ThreadLocal<Boolean> READY = new ThreadLocal<>();
      private static MemorySegment enumerator;

      static synchronized String id() {
         try {
            String var5;
            try (Arena a = Arena.ofConfined()) {
               if (READY.get() == null) {
                  int hr = (int)INITIALIZE.invokeExact((MemorySegment)MemorySegment.NULL, (int)0);
                  if (hr < 0 && hr != -2147417850) {
                     throw new IllegalStateException("CoInitializeEx: " + Integer.toHexString(hr));
                  }

                  READY.set(Boolean.TRUE);
               }

               MemorySegment out = a.allocate(ValueLayout.ADDRESS);
               if (enumerator == null) {
                  check(
                     "CoCreateInstance",
                     (int)CREATE.invokeExact(
                        (MemorySegment)guid(a, -1126300779, 1182590255, 1472478606, 778670482),
                        (MemorySegment)MemorySegment.NULL,
                        (int)1,
                        (MemorySegment)guid(a, -1453955886, 1328911892, -1914812761, -434686282),
                        (MemorySegment)out
                     )
                  );
                  enumerator = out.get(ValueLayout.ADDRESS, 0L);
               }

               int hr = (int)DEFAULT_ENDPOINT.invokeExact((MemorySegment)method(enumerator, 4), (MemorySegment)enumerator, (int)0, (int)1, (MemorySegment)out);
               if (hr == -2147023728) {
                  return "";
               }

               check("GetDefaultAudioEndpoint", hr);
               MemorySegment device = out.get(ValueLayout.ADDRESS, 0L);

               try {
                  check("GetId", (int)GET_ID.invokeExact((MemorySegment)method(device, 5), (MemorySegment)device, (MemorySegment)out));
               } finally {
                  int var6 = (int)RELEASE.invokeExact((MemorySegment)method(device, 2), (MemorySegment)device);
               }

               MemorySegment text = out.get(ValueLayout.ADDRESS, 0L);

               try {
                  var5 = text.reinterpret(Long.MAX_VALUE).getString(0L, StandardCharsets.UTF_16LE);
               } finally {
                  FREE.invokeExact((MemorySegment)text);
               }
            }

            return var5;
         } catch (Throwable var22) {
            throw WindowsCallsFactory.failed(var22);
         }
      }

      private static void check(String call, int hr) {
         if (hr < 0) {
            throw new IllegalStateException(call + ": " + Integer.toHexString(hr));
         }
      }

      private static MemorySegment guid(Arena a, int... words) {
         return a.allocateFrom(ValueLayout.JAVA_INT, words);
      }

      private static MemorySegment method(MemorySegment object, int index) {
         long word = ValueLayout.ADDRESS.byteSize();
         MemorySegment table = object.reinterpret(word).get(ValueLayout.ADDRESS, 0L).reinterpret((index + 1) * word);
         return table.getAtIndex(ValueLayout.ADDRESS, (long)index);
      }
   }

   private static final class Timer implements ShortSleep {
      static final int HIGH_RESOLUTION = 2;
      static final int ACCESS = 1048578;
      static final MethodHandle CREATE = WindowsCallsFactory.bind(
         "kernel32",
         "CreateWaitableTimerExW",
         FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
      );
      static final MethodHandle SET = WindowsCallsFactory.bind(
         "kernel32",
         "SetWaitableTimer",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_LONG,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT
         )
      );
      static final MethodHandle WAIT = WindowsCallsFactory.bind(
         "kernel32", "WaitForSingleObject", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT)
      );
      private final long timer;
      private final MemorySegment due = Arena.ofAuto().allocate(ValueLayout.JAVA_LONG);

      Timer(long timer) {
         this.timer = timer;
      }

      @Override
      public boolean sleep(long nanos) {
         try {
            this.due.set(ValueLayout.JAVA_LONG, 0L, -Math.max(1L, nanos / 100L));
            return (int)SET.invokeExact(
                     (long)this.timer, (MemorySegment)this.due, (int)0, (MemorySegment)MemorySegment.NULL, (MemorySegment)MemorySegment.NULL, (int)0
                  )
                  != 0
               && (int)WAIT.invokeExact((long)this.timer, (int)((int)(nanos / 1000000L) + 100)) == 0;
         } catch (Throwable var4) {
            throw WindowsCallsFactory.failed(var4);
         }
      }
   }
}
