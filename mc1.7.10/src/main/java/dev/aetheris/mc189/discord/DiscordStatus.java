package dev.aetheris.mc189.discord;

import com.google.gson.JsonObject;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.replay.Replay;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_91543234;

public final class DiscordStatus {
   private static final String APP_ID = "1581698437001257012";
   private static final int OP_HANDSHAKE = 0;
   private static final int OP_FRAME = 1;
   private static final int OP_CLOSE = 2;
   private static final long RETRY_NANOS = 20000000000L;
   private static final Object LOCK = new Object();
   private static String wanted;
   private static boolean changed;
   private static Thread worker;
   private static long startUnix;
   private static boolean showServer;
   private static int ticks;
   private static int nonce;

   private DiscordStatus() {
   }

   public static void start() {
      if (Boolean.getBoolean("aetheris.discord")) {
         showServer = !"false".equalsIgnoreCase(System.getProperty("aetheris.discord.server", "true").trim());
         startUnix = System.currentTimeMillis() / 1000L;
         worker = new Thread(DiscordStatus::run, "Aetheris Discord");
         worker.setDaemon(true);
         worker.start();
      }
   }

   public static void tick(Minecraft mc) {
      if (worker != null && ++ticks % 20 == 1) {
         String s = where(mc, showServer);
         synchronized (LOCK) {
            if (!s.equals(wanted)) {
               wanted = s;
               changed = true;
               LOCK.notifyAll();
            }
         }
      }
   }

   public static String where(Minecraft mc, boolean showServer) {
      if (Replay.active()) {
         return "Watching a recording";
      } else if (mc.f_26407825 == null) {
         return "In the menus";
      } else if (mc.m_16222516()) {
         return "Singleplayer";
      } else {
         C_91543234 d = mc.m_73689431();
         SocketAddress to = mc.m_55181026() == null ? null : mc.m_55181026().m_35397109().m_13069039();
         return onServer(d == null ? null : d.f_01631523, to instanceof InetSocketAddress i ? i.getAddress() : null, showServer && !mc.f_58088711.f_39380965);
      }
   }

   static String onServer(String typed, InetAddress connected, boolean show) {
      String address = show ? PublicAddress.of(typed, connected) : null;
      return address != null ? "Playing on " + address : "Multiplayer";
   }

   private static void run() {
      DiscordPipe pipe = null;
      String shown = null;
      long nextTry = 0L;

      while (true) {
         String want;
         try {
            synchronized (LOCK) {
               while (!changed && (pipe != null || System.nanoTime() < nextTry)) {
                  long ms = pipe != null ? 0L : Math.max(1L, (nextTry - System.nanoTime()) / 1000000L);
                  LOCK.wait(ms);
               }

               changed = false;
               want = wanted;
            }
         } catch (InterruptedException var10) {
            return;
         }

         if (want != null && (!want.equals(shown) || pipe == null)) {
            try {
               if (pipe == null) {
                  pipe = connect();
                  if (pipe == null) {
                     nextTry = System.nanoTime() + 20000000000L;
                     continue;
                  }

                  shown = null;
                  AetherisClient.LOGGER.info("[discord] connected");
               }

               send(pipe, 1, activity(want));
               receive(pipe);
               shown = want;
            } catch (IOException var11) {
               close(pipe);
               pipe = null;
               shown = null;
               nextTry = System.nanoTime() + 20000000000L;
            }
         }
      }
   }

   private static DiscordPipe connect() {
      for (String name : DiscordPipe.names()) {
         DiscordPipe f;
         try {
            f = DiscordPipe.open(name);
         } catch (IOException var5) {
            continue;
         }

         try {
            JsonObject hello = new JsonObject();
            hello.addProperty("v", 1);
            hello.addProperty("client_id", "1581698437001257012");
            send(f, 0, hello.toString());
            if (receive(f) == 1) {
               return f;
            }
         } catch (IOException var4) {
         }

         close(f);
      }

      return null;
   }

   private static String activity(String state) {
      JsonObject assets = new JsonObject();
      assets.addProperty("large_image", "logo");
      assets.addProperty("large_text", "Aetheris " + AetherisClient.VERSION);
      JsonObject time = new JsonObject();
      time.addProperty("start", startUnix);
      JsonObject activity = new JsonObject();
      activity.addProperty("details", "Minecraft 1.8.9");
      activity.addProperty("state", state);
      activity.add("timestamps", time);
      activity.add("assets", assets);
      JsonObject args = new JsonObject();
      args.addProperty("pid", ProcessHandle.current().pid());
      args.add("activity", activity);
      JsonObject cmd = new JsonObject();
      cmd.addProperty("cmd", "SET_ACTIVITY");
      cmd.add("args", args);
      cmd.addProperty("nonce", Integer.toString(++nonce));
      return cmd.toString();
   }

   private static void send(DiscordPipe f, int op, String json) throws IOException {
      byte[] body = json.getBytes(StandardCharsets.UTF_8);
      ByteBuffer b = ByteBuffer.allocate(8 + body.length).order(ByteOrder.LITTLE_ENDIAN);
      b.putInt(op).putInt(body.length).put(body);
      f.write(b.array());
   }

   private static int receive(DiscordPipe f) throws IOException {
      byte[] head = new byte[8];
      f.readFully(head);
      ByteBuffer h = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN);
      int op = h.getInt();
      int length = h.getInt();
      if (length >= 0 && length <= 1048576) {
         f.readFully(new byte[length]);
         if (op == 2) {
            throw new EOFException("closed by Discord");
         } else {
            return op;
         }
      } else {
         throw new IOException("bad frame length " + length);
      }
   }

   private static void close(DiscordPipe f) {
      if (f != null) {
         try {
            f.close();
         } catch (IOException var2) {
         }
      }
   }
}
