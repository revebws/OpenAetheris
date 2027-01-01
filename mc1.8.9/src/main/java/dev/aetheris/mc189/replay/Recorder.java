package dev.aetheris.mc189.replay;

import com.mojang.authlib.GameProfile;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.mixin.EntityRendererFovAccessor;
import dev.aetheris.mc189.mixin.GuiChatAccessor;
import dev.aetheris.mc189.worldhud.WorldModules;
import dev.aetheris.replay.Notices;
import dev.aetheris.replay.OtherSound;
import dev.aetheris.replay.PackStore;
import dev.aetheris.replay.RecBuf;
import dev.aetheris.replay.RecStream;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import dev.aetheris.replay.ReplayBuffer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.net.InetSocketAddress;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53396390;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_75191757;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_78726810;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87542771;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95231345;
import org.lwjgl.input.Mouse;

public final class Recorder {
   private static final ThreadLocal<byte[]> WIRE = new ThreadLocal<>();
   private static final boolean FORCE_ALWAYS = Boolean.getBoolean("aetheris.record.always");
   private static volatile boolean capture;
   private static volatile boolean armed;
   private static boolean capturedSinceFrame;
   private static Recorder.Session session;
   private static ReplayBuffer<Recorder.Session> buffer;
   private static OtherSound bufferSound;
   private static boolean swept;
   private static boolean saveRequested;
   private static volatile ReplayBuffer.Result lastSave;
   private static volatile long lastSaveShownUntil;
   private static boolean inPacket;
   private static boolean toggleRequested;
   private static boolean bookmarkRequested;
   private static volatile String lastError;
   private static final List<Thread> FINISHING = new CopyOnWriteArrayList<>();
   private static final Notices NOTICES = new Notices();
   private static volatile boolean starredNoticed;
   private static final ArrayDeque<Recorder.TimedPack> BUFFER_PACKS = new ArrayDeque<>();
   private static final int MOST_BUFFER_PACKS = 256;
   private static final Set<String> PUT_ASIDE = new HashSet<>();

   private Recorder() {
   }

   public static boolean isRecording() {
      return session != null;
   }

   public static boolean isWriting() {
      return session != null || buffer != null;
   }

   public static long recordedMillis() {
      Recorder.Session s = session;
      return s == null ? -1L : (s.lastFrame - s.start) / 1000000L;
   }

   public static String lastError() {
      return lastError;
   }

   public static long bufferMillis() {
      ReplayBuffer<Recorder.Session> b = buffer;
      RecordingSettings s = settings();
      return b != null && s != null ? b.reachMillis(keepNanos(s)) : -1L;
   }

   public static String saveNotice() {
      ReplayBuffer.Result r = lastSave;
      if (r == null) {
         return null;
      } else if (!r.done) {
         return "Saving replay...";
      } else {
         long now = System.currentTimeMillis();
         if (lastSaveShownUntil == 0L) {
            lastSaveShownUntil = now + 4000L;
         } else if (now > lastSaveShownUntil) {
            lastSave = null;
            lastSaveShownUntil = 0L;
            return null;
         }

         return r.error != null ? "Replay not saved: " + r.error : "Saved the last " + RecordingIndicator.format(r.millis + 500L) + " as a recording";
      }
   }

   static String notice() {
      String save = saveNotice();
      return save != null ? save : NOTICES.current(System.currentTimeMillis());
   }

   public static int finished() {
      return RecordingStore.finished();
   }

   public static boolean finishing() {
      Recorder.Session s = session;
      return RecordingStore.writing(s == null ? null : s.rec);
   }

   private static void enforceLimit(long limit, File made) {
      RecordingStore.Limit done = RecordingStore.enforceLimit(limit, made);
      if (done.starredFill() && !starredNoticed) {
         starredNoticed = true;
         NOTICES.add("Starred recordings take more space than the storage limit. They are never removed.");
      }

      if (done.packsLeftOut() > 0) {
         packLeftOut(PackStore.Kept.NO_ROOM);
      }
   }

   private static void packLeftOut(PackStore.Kept why) {
      NOTICES.add(switch (why) {
         case NO_ROOM -> "A resource pack of the server does not fit into the storage limit. The recording plays without it.";
         case TOO_LARGE -> "A resource pack of the server is too large to keep. The recording plays without it.";
         default -> "A resource pack of the server could not be kept. The recording plays without it.";
      });
   }

   private static long limitBytes(RecordingSettings s) {
      return s == null ? Long.MAX_VALUE : (long)(s.storage.get() * 1.0737418E9F);
   }

   public static void requestSave() {
      saveRequested = true;
   }

   private static long keepNanos(RecordingSettings s) {
      return (long)(s.bufferSeconds.get() * 1.0E9);
   }

   private static boolean bufferWanted(RecordingSettings s) {
      return s != null && s.buffer.get() && !Replay.active();
   }

   public static boolean isRecordingTo(File dir) {
      return RecordingStore.isRecordingTo(dir);
   }

   private static RecordingSettings settings() {
      AetherisCore core = AetherisCore.get();
      return core == null ? null : core.modules.recording;
   }

   private static String remoteAddress(C_88014908 h) {
      if ((h != null && h.m_35397109() != null ? h.m_35397109().m_13069039() : null) instanceof InetSocketAddress in) {
         return in.getPort() == 25565 ? in.getHostString() : in.getHostString() + ":" + in.getPort();
      } else {
         return "";
      }
   }

   private static RecordingSettings.Mode mode(RecordingSettings s) {
      if (FORCE_ALWAYS) {
         return RecordingSettings.Mode.ALWAYS;
      } else {
         return s == null ? RecordingSettings.Mode.OFF : s.mode.get();
      }
   }

   public static void frameStart() {
      refresh();
      capturedSinceFrame = capture;
   }

   static void refresh() {
      RecordingSettings s = settings();
      RecordingSettings.Mode mode = mode(s);
      boolean replaying = Replay.active();
      boolean keep = bufferWanted(s) || toggleRequested;
      armed = !replaying && (mode != RecordingSettings.Mode.OFF || session != null || keep);
      capture = !replaying && (mode == RecordingSettings.Mode.ALWAYS || session != null || keep);
   }

   public static void requestToggle() {
      toggleRequested = true;
   }

   public static void decoding(ByteBuf in) {
      if (capture) {
         byte[] b = new byte[in.readableBytes()];
         in.getBytes(in.readerIndex(), b);
         WIRE.set(b);
      } else if (WIRE.get() != null) {
         WIRE.remove();
      }
   }

   public static byte[] takeWire() {
      byte[] wire = WIRE.get();
      if (wire != null) {
         WIRE.remove();
      }

      return wire;
   }

   public static Runnable wrap(C_03562565 packet, C_10918870 handler, boolean ofTheGame, Runnable task) {
      byte[] wire = takeWire();
      if (armed && handler instanceof C_88014908 && ofTheGame) {
         C_88014908 net = (C_88014908)handler;
         return () -> applying(packet, wire, task, net);
      } else {
         return task;
      }
   }

   public static void received(C_03562565 packet, byte[] wire, C_10918870 handler, Runnable task) {
      if (armed && handler instanceof C_88014908 net) {
         applying(packet, wire, task, net);
      } else {
         task.run();
      }
   }

   private static void applying(C_03562565 packet, byte[] wire, Runnable task, C_88014908 net) {
      if (session == null && packet instanceof C_47909326) {
         RecordingSettings s = settings();
         Minecraft mc = Minecraft.m_20213497();
         if (s != null && mode(s) == RecordingSettings.Mode.ALWAYS && !Replay.active() && (s.singleplayer.get() || !mc.m_10057689())) {
            start(mc, false, net);
         }
      }

      Recorder.Session s = session;
      ReplayBuffer<Recorder.Session> b = buffer;
      if (s != null || b != null) {
         byte[] bytes = wire != null ? wire : WorldPackets.serialize(packet);
         if (bytes != null) {
            if (s != null) {
               s.packet(bytes);
            }

            if (b != null) {
               b.s.packet(bytes);
            }
         }
      }

      inPacket = true;

      try {
         task.run();
      } finally {
         inPacket = false;
      }
   }

   public static void keyPressed(int code) {
      RecordingSettings s = settings();
      if (s != null && code != 0 && !Replay.active()) {
         if (s.mode.get() == RecordingSettings.Mode.MANUAL && code == s.key.get()) {
            toggleRequested = true;
         }

         if (code == s.bookmarkKey.get()) {
            bookmarkRequested = true;
         }

         if (s.buffer.get() && code == s.bufferKey.get()) {
            saveRequested = true;
         }
      }
   }

   public static void tickEnd(Minecraft mc) {
      if (toggleRequested) {
         if (session != null) {
            toggleRequested = false;
            stop("stopped");
         } else if (mc.f_26407825 == null || mc.f_28396371 == null || Replay.active()) {
            toggleRequested = false;
         } else if (capturedSinceFrame) {
            toggleRequested = false;
            start(mc, true, mc.m_55181026());
         }
      }

      Recorder.Session running = session;
      if (running != null && running.writer.error() != null) {
         if (running.writer.error().equals("the disk is too slow")) {
            NOTICES.add("The disk is too slow for the recording. Saving what was recorded until now...");
         }

         stop("it could not be written");
      }

      bufferTick(mc);
      soundTick();
      boolean bookmark = bookmarkRequested;
      bookmarkRequested = false;
      tickInto(session, mc, bookmark);
      if (session != null) {
         session.pictures = RecordingPictures.tick(mc, session.rec, session.ticks, session.pictures);
      }

      ReplayBuffer<Recorder.Session> b = buffer;
      if (b != null) {
         tickInto(b.s, mc, bookmark);
      }

      if (saveRequested) {
         saveRequested = false;
         saveBuffer(mc);
      }
   }

   private static void tickInto(Recorder.Session s, Minecraft mc, boolean bookmark) {
      if (s != null) {
         int mark = s.buf.size();

         try {
            if (bookmark) {
               s.bookmark();
            }

            C_57778754 p = mc.f_28396371;
            if (p != null && mc.f_26407825 != null && !mc.m_67869219()) {
               s.tick(p);
               C_46053237 open = p.f_25936683;
               s.container(open != null && open.f_66294390 != 0 ? open : p.f_67740326, p.f_29439708);
               C_95231345[] texts = Game.tabTexts(mc);
               if (texts != null) {
                  s.tabList(texts[0], texts[1]);
               }
            }
         } catch (RuntimeException var7) {
            fail(s, mark, var7);
         }
      }
   }

   static void packs(ServerPack now, boolean other) {
      Recorder.Session s = session;
      if (s != null) {
         s.packs(1, now);
         if (other && now != null) {
            now.keep(s.rec, limitBytes(settings()), Recorder::packLeftOut);
         }
      }

      ReplayBuffer<Recorder.Session> b = buffer;
      if (b != null) {
         b.s.packs(1, now);
         if (other) {
            bufferPack(now);
         }
      }
   }

   private static void bufferPack(ServerPack now) {
      BUFFER_PACKS.add(new Recorder.TimedPack(System.nanoTime(), now));
      if (BUFFER_PACKS.size() > 256) {
         BUFFER_PACKS.remove();
      }

      if (now != null && now.passing()) {
         long limit = limitBytes(settings());
         PackStore.later(() -> {
            if (!now.sha1().isEmpty()) {
               PUT_ASIDE.add(now.sha1());
               now.keep(limit);
            }
         });
      }
   }

   private static List<ServerPack> packsSince(long from) {
      List<ServerPack> out = new ArrayList<>();
      Recorder.TimedPack before = null;

      for (Recorder.TimedPack p : BUFFER_PACKS) {
         if (before != null && before.pack != null && p.since - from > 0L) {
            out.add(before.pack);
         }

         before = p;
      }

      if (before != null && before.pack != null) {
         out.add(before.pack);
      }

      return out;
   }

   private static void bufferTick(Minecraft mc) {
      RecordingSettings st = settings();
      boolean want = bufferWanted(st)
         && mc.f_26407825 != null
         && mc.f_28396371 != null
         && mc.m_55181026() != null
         && (st.singleplayer.get() || !mc.m_10057689());
      if (!want) {
         if (buffer != null) {
            dropBuffer();
         }
      } else {
         if (buffer == null) {
            BUFFER_PACKS.clear();
            bufferPack(ServerPack.now());
            Recorder.World world = new Recorder.World(mc);
            buffer = new ReplayBuffer<>(sink -> world.stream = new Recorder.Session(sink), world);
            refresh();
            AetherisClient.LOGGER.info("Replay buffer started, keeping {} s", st.bufferSeconds.get());
         }

         ReplayBuffer<Recorder.Session> b = buffer;

         try {
            b.tick(keepNanos(st));
         } catch (RuntimeException var5) {
            bufferFailed(var5);
         }
      }
   }

   private static void soundTick() {
      if (!swept) {
         swept = true;
         PackStore.later(OtherSound::sweep);
      }

      RecordingSettings st = settings();
      boolean want = st != null && st.otherSound.get();
      if (want || bufferSound != null || session != null && session.sound != null) {
         want &= OtherSound.possible();
         Recorder.Session s = session;
         if (s != null && want && s.sound == null) {
            s.sound = OtherSound.beside(s.rec, Recorder::soundFailed);
         } else if (s != null && !want && s.sound != null) {
            finishing(s.sound::stop, "Aetheris sound end");
         }

         if (want && buffer != null && bufferSound == null) {
            bufferSound = OtherSound.forBuffer(st.bufferSeconds.getInt(), Recorder::soundFailed);
         } else if (bufferSound != null && (!want || buffer == null)) {
            dropSound();
         }
      }
   }

   private static void soundFailed(String why) {
      NOTICES.add("Other apps' sound is not recorded: " + why + ".");
      AetherisClient.LOGGER.warn("Other apps' sound is not recorded: {}", why);
   }

   private static void dropSound() {
      OtherSound sound = bufferSound;
      bufferSound = null;
      if (sound != null) {
         finishing(sound::drop, "Aetheris sound end");
      }
   }

   private static void finishing(Runnable what, String name) {
      Thread t = new Thread(() -> {
         try {
            what.run();
         } finally {
            FINISHING.remove(Thread.currentThread());
         }
      }, name);
      t.setDaemon(true);
      FINISHING.add(t);
      t.start();
   }

   private static void dropBuffer() {
      dropSound();
      ReplayBuffer<Recorder.Session> b = buffer;
      buffer = null;
      if (b != null) {
         b.close();
         PackStore.later(() -> {
            RecordingStore.releasePacks(PUT_ASIDE);
            PUT_ASIDE.clear();
         });
      }

      refresh();
   }

   private static void bufferFailed(Throwable e) {
      AetherisClient.LOGGER.warn("Replay buffer stopped after an error", e);
      dropBuffer();
      lastError = "The replay buffer stopped after an error: " + e;
   }

   private static void saveBuffer(Minecraft mc) {
      ReplayBuffer<Recorder.Session> b = buffer;
      RecordingSettings st = settings();
      if (b != null && st != null) {
         Recording rec = null;

         try {
            rec = describe(mc, RecordingStore.newFolder(System.currentTimeMillis()), mc.m_55181026());
            RecordingStore.opened(rec);
            ReplayBuffer.Result r = b.save(rec, keepNanos(st));
            if (r == null) {
               RecordingStore.closed(rec);
               RecordingStore.deleteFolder(rec.dir);
               r = ReplayBuffer.Result.failed("the buffer is still starting");
            } else {
               RecordingPictures.take(mc, rec);
               long limit = limitBytes(st);

               for (ServerPack p : packsSince(r.from)) {
                  p.keep(rec, limit, Recorder::packLeftOut);
               }

               OtherSound sound = bufferSound;
               long now = System.nanoTime();
               if (sound != null) {
                  sound.hold();
               }

               ReplayBuffer.Result saved = r;
               Recording kept = rec;
               Runnable cleanup = () -> {
                  boolean done = done(saved);
                  if (sound != null) {
                     sound.into(kept, done && saved.error == null ? now : null);
                  }

                  if (done) {
                     enforceLimit(limit, kept.dir);
                  }
               };
               if (sound != null) {
                  finishing(cleanup, "Aetheris recording cleanup");
               } else {
                  Thread t = new Thread(cleanup, "Aetheris recording cleanup");
                  t.setDaemon(true);
                  t.start();
               }
            }

            lastSaveShownUntil = 0L;
            lastSave = r;
            RecordingStore.ensureRoot();
         } catch (RuntimeException var14) {
            if (rec != null) {
               RecordingStore.closed(rec);
               RecordingStore.deleteFolder(rec.dir);
            }

            lastError = "Could not save the replay buffer: " + why(var14);
            AetherisClient.LOGGER.warn("Replay buffer could not be saved", var14);
            lastSaveShownUntil = 0L;
            lastSave = ReplayBuffer.Result.failed(why(var14));
         }
      }
   }

   private static boolean done(ReplayBuffer.Result saving) {
      while (!saving.done) {
         try {
            Thread.sleep(100L);
         } catch (InterruptedException var2) {
            return false;
         }
      }

      return true;
   }

   private static String why(RuntimeException e) {
      return e.getMessage() != null ? e.getMessage() : e.toString();
   }

   private static void fail(Recorder.Session s, int mark, RuntimeException e) {
      if (s.buf.size() >= mark) {
         s.buf.truncate(mark);
      }

      ReplayBuffer<Recorder.Session> b = buffer;
      if (b != null && b.s == s) {
         bufferFailed(e);
      } else {
         AetherisClient.LOGGER.warn("Recording stopped after an error", e);
         if (session == s) {
            stop("error");
         }

         if (lastError == null) {
            lastError = "Recording stopped after an error: " + e;
         }
      }
   }

   public static void frame(Minecraft mc, float partialTicks) {
      frameInto(session, mc, partialTicks);
      ReplayBuffer<Recorder.Session> b = buffer;
      if (b != null) {
         frameInto(b.s, mc, partialTicks);
         if (buffer == b) {
            try {
               b.step();
            } catch (RuntimeException var4) {
               bufferFailed(var4);
            }
         }
      }
   }

   private static void frameInto(Recorder.Session s, Minecraft mc, float partialTicks) {
      if (s != null && mc.f_28396371 != null) {
         int mark = s.buf.size();

         try {
            s.frame(mc, partialTicks);
         } catch (RuntimeException var5) {
            fail(s, mark, var5);
         }
      }
   }

   public static void frameEnds(Minecraft mc) {
      RecordingPictures.frameEnds(mc);
   }

   public static void worldUnloaded() {
      if (session != null) {
         stop("left the world");
      }

      if (buffer != null) {
         dropBuffer();
      }
   }

   public static void shutdown() {
      try {
         closeRecordings();
      } finally {
         if (!Closing.insisted()) {
            ExportJob.awaitFinish(30000L);
         }
      }
   }

   private static void closeRecordings() {
      if (session != null) {
         stop("game closed");
      }

      if (buffer != null) {
         dropBuffer();
      }

      long until = System.nanoTime() + 10000000000L;

      try {
         for (Thread t : FINISHING) {
            t.join(Math.max(1L, (until - System.nanoTime()) / 1000000L));
         }

         while ((RecordingStore.writing(null) || PackStore.busy()) && System.nanoTime() < until) {
            Thread.sleep(5L);
         }
      } catch (InterruptedException var4) {
         Thread.currentThread().interrupt();
      }
   }

   private static boolean local() {
      return (session != null || buffer != null) && !inPacket && Minecraft.m_20213497().m_33616981();
   }

   private static void each(Consumer<RecBuf> write) {
      Recorder.Session s = session;
      if (s != null) {
         write.accept(s.buf);
      }

      ReplayBuffer<Recorder.Session> b = buffer;
      if (b != null) {
         write.accept(b.s.buf);
      }
   }

   public static void localBlock(C_32594356 pos, C_15815210 state) {
      if (local()) {
         each(b -> b.u8(5).i64(pos.m_14165896()).var(Game.stateId(state)));
      }
   }

   public static void localAux(int type, C_32594356 pos, int data) {
      if (local()) {
         each(b -> b.u8(11).var(type).i64(pos.m_14165896()).svar(data));
      }
   }

   public static void attacked(C_42232651 target, double blocks) {
      if (isWriting()) {
         each(b -> attack(b, target, blocks));
      }
   }

   static void attack(RecBuf b, C_42232651 target, double blocks) {
      b.u8(11).var(16724).i64(target.m_27036738()).svar(blocks < 0.0 ? -1 : (int)Math.round(blocks * 1000.0));
   }

   public static void localBreak(int breaker, C_32594356 pos, int progress) {
      Minecraft mc = Minecraft.m_20213497();
      if (local() && mc.f_28396371 != null && breaker == mc.f_28396371.m_27036738()) {
         each(b -> b.u8(7).i64(pos.m_14165896()).svar(progress));
      }
   }

   public static void localHit(C_32594356 pos, C_28786548 side) {
      if (local()) {
         each(b -> b.u8(12).i64(pos.m_14165896()).u8(side.ordinal()));
      }
   }

   public static void localParticle(C_42232651 e, C_53395757 type) {
      if (local() && e != null) {
         each(b -> b.u8(13).var(e.m_27036738()).var(type.m_95688027()));
      }
   }

   public static void click(int button) {
      if ((session != null || buffer != null) && button >= 0 && button < 8) {
         each(b -> b.u8(8).u8(button));
      }
   }

   public static void sound(C_53396390 sound, C_13152511 entry, float volume, float pitch) {
      if (entry != null && !(volume <= 0.0F)) {
         soundInto(session, sound, entry, volume, pitch);
         ReplayBuffer<Recorder.Session> b = buffer;
         if (b != null) {
            soundInto(b.s, sound, entry, volume, pitch);
         }
      }
   }

   private static void soundInto(Recorder.Session s, C_53396390 sound, C_13152511 entry, float volume, float pitch) {
      if (s != null) {
         Minecraft mc = Minecraft.m_20213497();
         int mark = s.buf.size();

         try {
            float distance = 16.0F * Math.max(1.0F, sound.m_92241271());
            s.sound(
               entry.m_23777699().toString(),
               entry.m_61837812(),
               sound.m_45462145(),
               sound.m_25912748(),
               sound.m_37489221(),
               sound.m_34342839(),
               sound.m_85273192().m_36013492(),
               distance,
               volume,
               pitch,
               mc.f_58088711.m_19614245(C_28706180.f_07609830)
            );
         } catch (RuntimeException var8) {
            fail(s, mark, var8);
         }
      }
   }

   private static void start(Minecraft mc, boolean snapshot, C_88014908 net) {
      RecordingSettings settings = settings();
      File dir = null;
      Recorder.Session s = null;

      try {
         long now = System.currentTimeMillis();
         dir = RecordingStore.newFolder(now);
         Recording rec = describe(mc, dir, net);
         rec.saveLater();
         s = new Recorder.Session(rec);
         RecordingStore.opened(rec);
         session = s;
         if (snapshot) {
            long t0 = System.nanoTime();
            List<byte[]> packets = Snapshot.build(mc);
            s.buf.u8(16).u8(1);

            for (byte[] p : packets) {
               s.buf.u8(1).blob(p);
            }

            s.buf.u8(16).u8(0);
            AetherisClient.LOGGER.info("Recording: world snapshot of {} packets in {} ms", packets.size(), (System.nanoTime() - t0) / 1000000L);
         }

         ServerPack pack = ServerPack.now();
         s.packs(1, pack);
         if (pack != null) {
            pack.keep(rec, limitBytes(settings), Recorder::packLeftOut);
         }

         s.flush();
         lastError = null;
         AetherisClient.LOGGER.info("Recording started: {}", dir.getName());
      } catch (RuntimeException var14) {
         session = null;
         lastError = "Could not start recording: " + why(var14);
         NOTICES.add("Recording not started: " + why(var14));
         AetherisClient.LOGGER.warn("Recording could not start", var14);
         if (s != null) {
            s.writer.close(2000L);
            RecordingStore.closed(s.rec);
         }

         if (dir != null && !RecordingStore.deleteFolder(dir)) {
            AetherisClient.LOGGER.warn("Could not remove the unfinished recording folder {}", dir);
         }
      }

      refresh();
      if (settings != null) {
         RecordingStore.ensureRoot();
      }
   }

   private static Recording describe(Minecraft mc, File dir, C_88014908 net) {
      Recording rec = new Recording(dir);
      rec.started = System.currentTimeMillis();
      rec.singleplayer = mc.m_10057689();
      if (rec.singleplayer && mc.m_37046522() != null) {
         rec.name = mc.m_37046522().m_65157856();
      } else if (mc.m_73689431() != null) {
         rec.name = mc.m_73689431().f_20279990;
         rec.address = mc.m_73689431().f_01631523;
      } else {
         String where = remoteAddress(net);
         rec.name = where.isEmpty() ? "Multiplayer" : where;
         rec.address = where;
      }

      rec.player = mc.m_69521290() != null ? mc.m_69521290().m_46001946() : "";
      GameProfile who = net == null ? null : Game.profile(net);
      if (who != null) {
         rec.uuid = who.getId();
      } else if (mc.m_69521290() != null && mc.m_69521290().m_57854410() != null) {
         rec.uuid = mc.m_69521290().m_57854410().getId();
      }

      rec.client = "Aetheris " + AetherisClient.VERSION;
      rec.playtime = WorldModules.playtime();
      rec.attacks = true;
      return rec;
   }

   private static void stop(String why) {
      Recorder.Session s = session;
      session = null;
      refresh();
      if (s != null) {
         try {
            s.flush();
         } catch (RuntimeException var5) {
            AetherisClient.LOGGER.warn("The end of the recording is missing", var5);
         }

         AetherisClient.LOGGER.info("Recording stopped ({}): {} frames, {} ticks", why, s.frames, s.ticks);
         RecordingSettings settings = settings();
         long limit = limitBytes(settings);
         finishing(() -> {
            try {
               if (s.sound != null) {
                  s.sound.stop();
               }

               String error = s.finish();
               if (error != null) {
                  lastError = "Recording stopped because it could not be written: " + error;
                  String notice = s.ended(error);
                  NOTICES.add(notice);
                  AetherisClient.LOGGER.warn("{} ({})", notice, error);
               }
            } finally {
               RecordingStore.closed(s.rec);
            }

            enforceLimit(limit, s.rec.dir);
         }, "Aetheris recording end");
      }
   }

   static int screenKind(C_85740840 gui) {
      if (gui == null) {
         return 0;
      } else if (gui instanceof C_63704535) {
         return 1;
      } else if (gui instanceof C_85589673 || gui instanceof C_70699216) {
         return 2;
      } else if (gui instanceof C_87711245) {
         return 3;
      } else {
         return gui instanceof C_72377497 ? 4 : 5;
      }
   }

   private static int keys(C_76792751 gs) {
      AetherisCore core = AetherisCore.get();
      C_57778754 player = Minecraft.m_20213497().f_28396371;
      return (core != null && core.toggleSprint.isHeld() ? 1024 : 0)
         | (Features.TOGGLE_SNEAK.isHeld() ? 2048 : 0)
         | (player != null && player.f_77844715.f_86452611 ? 4096 : 0)
         | (gs.f_15607202.m_70603120() ? 1 : 0)
         | (gs.f_20678369.m_70603120() ? 2 : 0)
         | (gs.f_46759128.m_70603120() ? 4 : 0)
         | (gs.f_25268871.m_70603120() ? 8 : 0)
         | (gs.f_16700522.m_70603120() ? 16 : 0)
         | (gs.f_49149367.m_70603120() ? 32 : 0)
         | (gs.f_94470987.m_70603120() ? 64 : 0)
         | (gs.f_50204069.m_70603120() ? 128 : 0)
         | (gs.f_89071996.m_70603120() ? 256 : 0)
         | (gs.f_34423269.m_70603120() ? 512 : 0);
   }

   static final class Session extends RecStream {
      final PlayerState state = new PlayerState();
      OtherSound sound;
      int pictures;
      final C_88708284[] slots = new C_88708284[41];
      private int guiScale = -1;
      final boolean[] slotKnown = new boolean[41];
      private C_46053237 container;
      private C_88708284[] contents;
      private boolean tabKnown;
      private C_95231345 tabHeader;
      private C_95231345 tabFooter;

      Session(Recording rec) {
         super(rec);
      }

      Session(RecStream.Sink sink) {
         super(sink);
      }

      @Override
      public void resetDeltas() {
         super.resetDeltas();
         Arrays.fill(this.slotKnown, false);
         Arrays.fill(this.slots, null);
         this.container = null;
         this.tabKnown = false;
         this.guiScale = -1;
      }

      void packet(byte[] bytes) {
         int id = bytes.length > 0 ? bytes[0] & 255 : -1;
         if (id != 63 && id != 72 && id != 70 && id != 64) {
            this.buf.u8(1).blob(bytes);
         }
      }

      void packs(int type, ServerPack pack) {
         List<String> own = ServerPack.own();
         this.later(() -> ServerPack.record(type, pack, own));
      }

      void tick(C_57778754 p) {
         this.state.capture(p);
         this.buf.u8(2);
         this.state.write(this.buf);
         this.ticks++;

         for (int i = 0; i < 41; i++) {
            C_88708284 cur = i < 40 ? p.f_29439708.m_87969967(i) : p.f_29439708.m_54140007();
            if (!this.slotKnown[i] || !C_88708284.m_43197284(cur, this.slots[i])) {
               this.slotKnown[i] = true;
               this.slots[i] = cur == null ? null : cur.m_73216943();
               this.writeSlot(i, cur);
            }
         }
      }

      void container(C_46053237 open, C_87542771 own) {
         int n = open.f_84566804.size();
         boolean all = open != this.container || this.contents.length != n;
         if (all) {
            this.container = open;
            this.contents = new C_88708284[n];
         }

         boolean changed = false;

         for (int i = 0; i < n; i++) {
            C_12356698 slot = open.f_84566804.get(i);
            if (slot.f_76989145 != own) {
               C_88708284 cur = slot.m_96527510();
               if (all || !C_88708284.m_43197284(cur, this.contents[i])) {
                  this.contents[i] = cur == null ? null : cur.m_73216943();
                  changed = true;
                  if (open.f_66294390 <= 127) {
                     this.written(new C_75191757(open.f_66294390, i, cur));
                  }
               }
            }
         }

         if (changed && open.f_66294390 > 127) {
            this.written(new C_78726810(open.f_66294390, open.m_11496191()));
         }
      }

      private void written(C_03562565 p) {
         byte[] bytes = WorldPackets.serialize(p);
         if (bytes != null) {
            this.packet(bytes);
         }
      }

      void tabList(C_95231345 header, C_95231345 footer) {
         if (!this.tabKnown
            || header != this.tabHeader && (header == null || !header.equals(this.tabHeader))
            || footer != this.tabFooter && (footer == null || !footer.equals(this.tabFooter))) {
            this.tabKnown = true;
            this.tabHeader = header;
            this.tabFooter = footer;
            byte[] bytes = WorldPackets.headerFooter(header, footer);
            if (bytes != null) {
               this.packet(bytes);
            }
         }
      }

      private void writeSlot(int slot, C_88708284 stack) {
         C_04635774 pb = new C_04635774(Unpooled.buffer(64));

         try {
            pb.m_68255848(stack);
            byte[] b = new byte[pb.readableBytes()];
            pb.readBytes(b);
            this.buf.u8(6).u8(slot).blob(b);
         } finally {
            pb.release();
         }
      }

      void frame(Minecraft mc, float pt) {
         long now = System.nanoTime();
         C_57778754 p = mc.f_28396371;
         C_76792751 gs = mc.f_58088711;
         C_85740840 gui = mc.f_70816363;
         this.display(mc.f_31800787, mc.f_74192110);
         if (gs.f_16434998 != this.guiScale && gs.f_16434998 >= 0) {
            this.guiScale = gs.f_16434998;
            this.buf.u8(1).blob(RecordedWindow.message(this.guiScale));
         }

         if (gs.f_63869242 && mc.f_97146310 != null) {
            this.debugText(mc.f_97146310);
         }

         if (gui instanceof C_63704535) {
            this.chatText(((GuiChatAccessor)gui).aetheris$input().m_79292215());
         }

         float yaw = p.f_74900774 + (p.f_80130373 - p.f_74900774) * pt;
         float pitch = p.f_45219594 + (p.f_03549461 - p.f_45219594) * pt;
         float fov = ((EntityRendererFovAccessor)mc.f_19113424).aetheris$fov(pt, true);
         int flags = gs.f_33865429 & 3 | (gs.f_06955029 ? 4 : 0) | (gs.f_63869242 ? 8 : 0) | (gui instanceof C_63704535 ? 16 : 0);
         AetherisCore core = AetherisCore.get();
         this.frame(
            now,
            pt,
            yaw,
            pitch,
            fov,
            flags,
            Recorder.screenKind(gui),
            Recorder.keys(gs),
            gui != null,
            gui == null ? 0 : Mouse.getX(),
            gui == null ? 0 : Mouse.getY(),
            core != null ? core.fpsCounter.getFps() : 0
         );
      }
   }

   private record TimedPack(long since, ServerPack pack) {
   }

   private static final class World implements ReplayBuffer.Source {
      private final Minecraft mc;
      private Recorder.Session stream;

      World(Minecraft mc) {
         this.mc = mc;
      }

      @Override
      public boolean ready() {
         return this.mc.f_26407825 != null && this.mc.f_28396371 != null;
      }

      @Override
      public ReplayBuffer.Snapshot begin(List<byte[]> out) {
         this.stream.packs(64, ServerPack.now());
         final Snapshot.Progressive p = Snapshot.Progressive.begin(this.mc, out);
         return p == null ? null : new ReplayBuffer.Snapshot() {
            @Override
            public boolean stale() {
               return p.stale(World.this.mc);
            }

            @Override
            public boolean step(List<byte[]> more, long budgetNanos) {
               return p.step(World.this.mc, more, budgetNanos);
            }
         };
      }
   }
}
