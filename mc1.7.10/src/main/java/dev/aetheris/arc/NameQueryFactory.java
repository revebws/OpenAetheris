package dev.aetheris.arc;

import dev.aetheris.system.NameQuery;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public final class NameQueryFactory {
   private static final short SRV = 33;
   private static final int OPTIONS = 6144;
   private static final int FREE_LIST = 1;
   private static final int NEXT = 0;
   private static final int TYPE = 16;
   private static final int LENGTH = 18;
   private static final int FLAGS = 20;
   private static final int HEAD_BYTES = 32;
   private static final int SERVER = 32;
   private static final int PRIORITY = 40;
   private static final int WEIGHT = 42;
   private static final int PORT = 44;
   private static final int SRV_BYTES = 16;
   private static final int SECTION = 3;
   private static final int ANSWER = 1;
   private static final int MAX_RECORDS = 1000;
   private static final int MAX_NAME = 254;
   private static final MethodHandle QUERY = bind(
      "DnsQuery_W",
      FunctionDescriptor.of(
         ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_SHORT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS
      )
   );
   private static final MethodHandle FREE = bind("DnsRecordListFree", FunctionDescriptor.ofVoid(ValueLayout.ADDRESS, ValueLayout.JAVA_INT));

   private NameQueryFactory() {
   }

   public static NameQuery open() {
      return ValueLayout.ADDRESS.byteSize() == 8L ? NameQueryFactory::ask : null;
   }

   private static MethodHandle bind(String name, FunctionDescriptor type) {
      MemorySegment symbol = SymbolLookup.libraryLookup("dnsapi", Arena.global())
         .find(name)
         .orElseThrow(() -> new UnsatisfiedLinkError("dnsapi lacks " + name));
      return Linker.nativeLinker().downcallHandle(symbol, type);
   }

   private static String ask(String name) {
      if (name.indexOf(0) >= 0) {
         return null;
      } else {
         try {
            String var5;
            try (Arena a = Arena.ofConfined()) {
               MemorySegment records = a.allocate(ValueLayout.ADDRESS);
               int status = (int)QUERY.invokeExact(
                  (MemorySegment)a.allocateFrom(ValueLayout.JAVA_CHAR, (name + "\u0000").toCharArray()),
                  (short)33,
                  (int)6144,
                  (MemorySegment)MemorySegment.NULL,
                  (MemorySegment)records,
                  (MemorySegment)MemorySegment.NULL
               );
               MemorySegment list = records.get(ValueLayout.ADDRESS, 0L);

               try {
                  var5 = status == 0 ? first(list) : null;
               } finally {
                  if (list.address() != 0L) {
                     FREE.invokeExact((MemorySegment)list, (int)1);
                  }
               }
            }

            return var5;
         } catch (Error | RuntimeException var15) {
            throw var15;
         } catch (Throwable var16) {
            throw new IllegalStateException(var16);
         }
      }
   }

   static String first(MemorySegment list) {
      MemorySegment record = list;

      for (int i = 0; i < 1000 && record.address() != 0L; i++) {
         MemorySegment head = record.reinterpret(32L);
         if (head.get(ValueLayout.JAVA_SHORT, 16L) == 33
            && (head.get(ValueLayout.JAVA_INT, 20L) & 3) == 1
            && Short.toUnsignedInt(head.get(ValueLayout.JAVA_SHORT, 18L)) >= 16) {
            String server = server(record.reinterpret(48L));
            if (server != null) {
               return server;
            }
         }

         record = head.get(ValueLayout.ADDRESS, 0L);
      }

      return null;
   }

   private static String server(MemorySegment record) {
      String name = name(record.get(ValueLayout.ADDRESS, 32L));
      return name == null ? null : number(record, 40) + " " + number(record, 42) + " " + number(record, 44) + " " + name + ".";
   }

   private static int number(MemorySegment record, int at) {
      return Short.toUnsignedInt(record.get(ValueLayout.JAVA_SHORT, (long)at));
   }

   private static String name(MemorySegment at) {
      if (at.address() == 0L) {
         return null;
      } else {
         MemorySegment text = at.reinterpret(510L);
         StringBuilder name = new StringBuilder();

         for (int i = 0; i <= 254; i++) {
            char c = text.get(ValueLayout.JAVA_CHAR_UNALIGNED, i * 2L);
            if (c == 0) {
               int end = name.length() - 1;
               return end >= 0 && name.charAt(end) == '.' ? name.substring(0, end) : name.toString();
            }

            if (c <= ' ' || c > '~') {
               return null;
            }

            name.append(c);
         }

         return null;
      }
   }
}
