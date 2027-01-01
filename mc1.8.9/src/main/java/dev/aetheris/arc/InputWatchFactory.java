package dev.aetheris.arc;

import dev.aetheris.system.InputWatch;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public final class InputWatchFactory {
   private InputWatchFactory() {
   }

   public static InputWatch open() {
      return new InputWatchFactory.Impl();
   }

   private static final class Impl implements InputWatch {
      private static final int KEYEVENTF_KEYUP = 2;
      private static final int IACE_DEFAULT = 16;
      private static final int GCS_COMPSTR = 8;
      private final MethodHandle tick = bind("kernel32", "GetTickCount", FunctionDescriptor.of(ValueLayout.JAVA_INT));
      private final MethodHandle lastInput = bind("user32", "GetLastInputInfo", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
      private final MethodHandle front = bind("user32", "GetForegroundWindow", FunctionDescriptor.of(ValueLayout.JAVA_LONG));
      private final MethodHandle key = bind(
         "user32", "keybd_event", FunctionDescriptor.ofVoid(ValueLayout.JAVA_BYTE, ValueLayout.JAVA_BYTE, ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG)
      );
      private final MethodHandle context = bind("imm32", "ImmGetContext", FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG));
      private final MethodHandle release = bind(
         "imm32", "ImmReleaseContext", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG)
      );
      private final MethodHandle associate = bind(
         "imm32", "ImmAssociateContextEx", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT)
      );
      private final MethodHandle isOpen = bind("imm32", "ImmGetOpenStatus", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG));
      private final MethodHandle setOpen = bind(
         "imm32", "ImmSetOpenStatus", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT)
      );
      private final MethodHandle mode = bind(
         "imm32", "ImmGetConversionStatus", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.ADDRESS)
      );
      private final MethodHandle setMode = bind(
         "imm32", "ImmSetConversionStatus", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
      );
      private final MethodHandle composition = bind(
         "imm32",
         "ImmGetCompositionStringW",
         FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
      );

      private static MethodHandle bind(String library, String name, FunctionDescriptor type) {
         return Linker.nativeLinker()
            .downcallHandle(
               SymbolLookup.libraryLookup(library, Arena.global()).find(name).orElseThrow(() -> new UnsatisfiedLinkError(library + " lacks " + name)), type
            );
      }

      @Override
      public int tick() {
         try {
            return (int)this.tick.invokeExact();
         } catch (Throwable var2) {
            throw failed(var2);
         }
      }

      @Override
      public int lastInput() {
         try {
            int var3;
            try (Arena a = Arena.ofConfined()) {
               MemorySegment info = a.allocate(8L, 4L);
               info.set(ValueLayout.JAVA_INT, 0L, 8);
               if ((int)this.lastInput.invokeExact((MemorySegment)info) == 0) {
                  throw new IllegalStateException("GetLastInputInfo does not answer");
               }

               var3 = info.get(ValueLayout.JAVA_INT, 4L);
            }

            return var3;
         } catch (Throwable var6) {
            throw failed(var6);
         }
      }

      @Override
      public long front() {
         try {
            return (long)this.front.invokeExact();
         } catch (Throwable var2) {
            throw failed(var2);
         }
      }

      @Override
      public void key(int virtualKey, int scanCode, boolean up) {
         try {
            this.key.invokeExact((byte)((byte)virtualKey), (byte)((byte)scanCode), (int)(up ? 2 : 0), (long)0L);
         } catch (Throwable var5) {
            throw failed(var5);
         }
      }

      @Override
      public int[] inputMethod(long window) {
         try {
            int[] var7;
            try (Arena a = Arena.ofConfined()) {
               long c = (long)this.context.invokeExact((long)window);
               if (c == 0L) {
                  return null;
               }

               try {
                  MemorySegment how = a.allocate(8L, 4L);
                  if ((int)this.mode.invokeExact((long)c, (MemorySegment)how, (MemorySegment)how.asSlice(4L)) == 0) {
                     return null;
                  }

                  var7 = new int[]{(int)this.isOpen.invokeExact((long)c) != 0 ? 1 : 0, how.get(ValueLayout.JAVA_INT, 0L), how.get(ValueLayout.JAVA_INT, 4L)};
               } finally {
                  int var10 = (int)this.release.invokeExact((long)window, (long)c);
               }
            }

            return var7;
         } catch (Throwable var18) {
            throw failed(var18);
         }
      }

      @Override
      public boolean inputMethod(long window, int[] state) {
         try {
            long c = (long)this.context.invokeExact((long)window);
            boolean none = c == 0L;
            if (none) {
               int given = (int)this.associate.invokeExact((long)window, (long)0L, (int)16);
               c = (long)this.context.invokeExact((long)window);
            }

            if (c == 0L) {
               return false;
            } else {
               boolean var9;
               try {
                  int a = (int)this.setMode.invokeExact((long)c, (int)state[1], (int)state[2]);
                  int b = (int)this.setOpen.invokeExact((long)c, (int)state[0]);
                  var9 = a != 0 && b != 0;
               } finally {
                  int done = (int)this.release.invokeExact((long)window, (long)c);
                  if (none) {
                     int var14 = (int)this.associate.invokeExact((long)window, (long)0L, (int)0);
                  }
               }

               return var9;
            }
         } catch (Throwable var18) {
            throw failed(var18);
         }
      }

      @Override
      public boolean composing(long window) {
         try {
            long c = (long)this.context.invokeExact((long)window);
            if (c == 0L) {
               return false;
            } else {
               boolean var5;
               try {
                  var5 = (int)this.composition.invokeExact((long)c, (int)8, (MemorySegment)MemorySegment.NULL, (int)0) > 0;
               } finally {
                  int var8 = (int)this.release.invokeExact((long)window, (long)c);
               }

               return var5;
            }
         } catch (Throwable var12) {
            throw failed(var12);
         }
      }

      private static RuntimeException failed(Throwable t) {
         if (t instanceof Error e) {
            throw e;
         } else {
            return (RuntimeException)(t instanceof RuntimeException r ? r : new IllegalStateException(t));
         }
      }
   }
}
