package dev.aetheris.mc189.fixes;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_44659182;
import org.apache.logging.log4j.LogManager;

public final class ServerLookup {
   private static final ThreadLocal<ServerLookup> READING = new ThreadLocal<>();
   private boolean leftOut;

   public C_44659182 read(Supplier<C_44659182> read) {
      READING.set(this);

      C_44659182 var2;
      try {
         var2 = read.get();
      } finally {
         READING.remove();
      }

      return var2;
   }

   public boolean leftOut() {
      return this.leftOut;
   }

   public static boolean leaveOut() {
      ServerLookup reading = READING.get();
      if (reading == null) {
         return false;
      } else {
         reading.leftOut = true;
         return true;
      }
   }

   public static void ask(Supplier<C_44659182> read, C_44659182 asItIs, Consumer<Runnable> client, Consumer<C_44659182> then) {
      away(() -> {
         C_44659182[] address = new C_44659182[]{asItIs};

         try {
            address[0] = read.get();
         } finally {
            client.accept(() -> then.accept(address[0]));
         }
      });
   }

   public static void away(Runnable question) {
      Thread t = new Thread(() -> {
         try {
            question.run();
         } catch (Error | RuntimeException var2) {
            LogManager.getLogger("aetheris").warn("Could not ask for the address of a server", var2);
         }
      }, "Aetheris server lookup");
      t.setDaemon(true);
      t.start();
   }
}
