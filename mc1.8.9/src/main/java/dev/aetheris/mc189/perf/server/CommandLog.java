package dev.aetheris.mc189.perf.server;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.message.SimpleMessage;

public final class CommandLog {
   private static final String CALLED = "org.apache.logging.log4j.spi.AbstractLogger";
   private static final ArrayBlockingQueue<CommandLog.Line> LINES = new ArrayBlockingQueue<>(4096);
   private static Thread writer;
   private static volatile boolean off;

   private CommandLog() {
   }

   public static boolean later(Logger logger, String text) {
      if (!off && logger instanceof org.apache.logging.log4j.core.Logger own) {
         if (!logger.isInfoEnabled()) {
            return true;
         } else {
            try {
               LogEvent event = new Log4jLogEvent(
                  logger.getName(),
                  null,
                  "org.apache.logging.log4j.spi.AbstractLogger",
                  Level.INFO,
                  new SimpleMessage(text),
                  null,
                  ThreadContext.getImmutableContext(),
                  ThreadContext.getImmutableStack(),
                  Thread.currentThread().getName(),
                  null,
                  System.currentTimeMillis()
               );
               start();
               return LINES.offer(new CommandLog.Line(own, event), 1L, TimeUnit.SECONDS);
            } catch (InterruptedException var4) {
               Thread.currentThread().interrupt();
               return false;
            } catch (LinkageError var5) {
               off = true;
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private static synchronized void start() {
      if (writer == null) {
         writer = new Thread(CommandLog::run, "Aetheris Command Log");
         writer.setDaemon(true);
         writer.start();
      }
   }

   private static void run() {
      while (true) {
         try {
            LINES.take().write();
         } catch (InterruptedException var1) {
         } catch (LinkageError | Exception var2) {
            off = true;
            LogManager.getLogger("Aetheris").warn("A command's line in the log could not be written", var2);
         }
      }
   }

   private record Line(org.apache.logging.log4j.core.Logger logger, LogEvent event) {
      void write() {
         this.logger.getContext().getConfiguration().getLoggerConfig(this.logger.getName()).log(this.event);
      }
   }
}
