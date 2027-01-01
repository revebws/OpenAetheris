package dev.aetheris.mc189.replay;

import com.mojang.authlib.GameProfile;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ScenePackets;
import dev.aetheris.mc189.arc.TickScene;
import dev.aetheris.mc189.features.HitSignal;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.modules.PvpModules;
import dev.aetheris.mc189.perf.cull.EntityCuller;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.replay.LookChoice;
import dev.aetheris.replay.PackSet;
import dev.aetheris.replay.PackStore;
import dev.aetheris.replay.Playtime;
import dev.aetheris.replay.PreviewTimes;
import dev.aetheris.replay.RecIn;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.ReplayIndex;
import dev.aetheris.replay.ViewChoice;
import io.netty.buffer.Unpooled;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_62858513;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_93010634;

public final class ReplaySession {
   private static final long SEEK_BUDGET_NANOS = 35000000L;
   static final long EFFECTS_ORIGIN = 60000000000L;
   private static int runs;
   public final Recording rec;
   final ReplayIndex index;
   private final Minecraft mc;
   private final ReplaySounds sounds = new ReplaySounds();
   private final List<String> strings = new ArrayList<>();
   private final PlayerState scratch = new PlayerState();
   private InputStream raw;
   private RecIn in;
   private int peeked = -1;
   private boolean ended;
   private long applying = Long.MAX_VALUE;
   private boolean inSnapshot;
   private boolean again;
   private boolean joinAgain;
   private boolean snapshotBegins;
   private C_88014908 handler;
   private int framesConsumed;
   private int ticksApplied;
   private long t;
   private boolean playing;
   private double speed = 1.0;
   private long lastWall;
   private boolean catchingUp;
   private boolean caughtUp = true;
   private int run;
   private int packetErrors;
   private String error;
   private int frame;
   private float camYaw;
   private float camPitch;
   private float camFov;
   private float renderPt;
   String chatText;
   String debugText;
   private final RecordedWindow window;
   C_85740840 packetScreen;
   private final int savedView;
   private final boolean savedHide;
   private final boolean savedDebug;
   final OwnOptions own;
   private final LookChoice look;
   private final ReplayPacks packs;
   public final ReplayCamera camera;
   private boolean noHud;
   private boolean told;
   private boolean packsReady;
   ExportJob export;
   private ExportJob lastExport;
   BlurPreview preview;
   private final ArrayDeque<Runnable> posted;
   private int chatAge;

   ReplaySession(Minecraft mc, Recording rec, ReplayIndex index) {
      this.run = ++runs;
      this.camFov = 70.0F;
      this.chatText = "";
      this.debugText = "";
      this.packsReady = true;
      this.posted = new ArrayDeque<>();
      this.mc = mc;
      this.rec = rec;
      this.index = index;
      this.savedView = mc.f_58088711.f_33865429;
      this.savedHide = mc.f_58088711.f_06955029;
      this.savedDebug = mc.f_58088711.f_63869242;
      this.own = new OwnOptions(mc.f_58088711);
      this.look = LookChoice.of(rec.dir);
      this.packs = new ReplayPacks(mc, this.look, PackStore.beside(rec.dir.getAbsoluteFile().getParentFile()));
      this.camera = new ReplayCamera(mc);
      this.window = new RecordedWindow(mc.f_31800787, mc.f_74192110);
   }

   public long position() {
      return this.t - this.index.start();
   }

   public long duration() {
      return this.index.duration();
   }

   public boolean playing() {
      return this.playing;
   }

   public void setPlaying(boolean play) {
      if (play && this.position() >= this.duration()) {
         this.seek(0L);
      }

      if (!play) {
         this.sounds.stop();
      }

      this.playing = play;
      this.lastWall = System.nanoTime();
   }

   public double speed() {
      return this.speed;
   }

   public void setSpeed(double speed) {
      this.speed = Math.max(0.05, Math.min(8.0, speed));
      if (!this.heard()) {
         this.sounds.stop();
      }
   }

   private boolean heard() {
      return Math.abs(this.speed - 1.0) < 0.01;
   }

   public boolean catchingUp() {
      return !this.caughtUp;
   }

   public String error() {
      return this.error;
   }

   public LookChoice look() {
      return this.look;
   }

   public List<String> recordedPacks() {
      return this.packs.recorded();
   }

   public ViewChoice view() {
      return this.look.view();
   }

   public String viewLine() {
      return this.look.view().line(this.camera.wanted() == null ? null : this.camera.name());
   }

   public boolean menusShown() {
      return this.look.view().menus.get() && this.camera.now() == null;
   }

   boolean hudHidden() {
      return this.noHud || this.mc.f_58088711.f_06955029;
   }

   public void packsChosen() {
      this.look.saveLater();
      this.packs.choose();
      this.packsReady = false;
   }

   public boolean packsReady() {
      return this.packsReady;
   }

   public String packNotice() {
      return this.packsReady ? this.packs.notice() : "Loading the resource packs...";
   }

   public String takeNotice() {
      boolean tell = !this.told && (this.index.full || this.index.damaged || this.index.cut && this.rec.complete);
      this.told = true;
      if (!tell) {
         return null;
      } else {
         String until = RecordingIndicator.format(this.index.duration() / 1000000L);
         return this.index.full
            ? "This recording is too long for the game's memory. It is shown up to " + until + "."
            : "This recording is damaged after " + until + ". What was recorded before can be watched.";
      }
   }

   public int failedPackets() {
      return this.packetErrors;
   }

   public long[] bookmarks() {
      long[] b = (long[])this.index.bookmarks.clone();

      for (int i = 0; i < b.length; i++) {
         b[i] -= this.index.start();
      }

      return b;
   }

   public ExportJob export() {
      return this.export;
   }

   public ExportJob lastExport() {
      return this.export != null ? this.export : this.lastExport;
   }

   public void cancelExport() {
      ExportJob job = this.export;
      if (job != null) {
         job.cancel("Stopped.");
      }
   }

   void exportEnded(ExportJob job) {
      this.lastExport = job;
   }

   public File suggestedVideo(File dir) {
      return ExportJob.suggested(this, dir);
   }

   public String startExport(long from, long to) {
      return this.startExport(from, to, null);
   }

   public long begins() {
      return this.index.start();
   }

   public String startExport(long from, long to, File file) {
      if (this.export != null) {
         return "An export is already running.";
      } else {
         this.playing = false;
         if (this.preview != null) {
            this.preview.close();
         }

         return ExportJob.begin(this, from, to, file);
      }
   }

   public BlurPreview previewBlur(RecordingSettings settings, Runnable over) {
      this.setPlaying(false);
      this.preview = new BlurPreview(this, settings, this.t, over);
      return this.preview;
   }

   void previewEnds(BlurPreview p, long at) {
      if (this.preview == p) {
         this.preview = null;
         if (this.caughtUp) {
            long[] tick = this.appliedTick();
            this.t = Math.max(tick[0], Math.min(at, tick[1]));
         }
      }
   }

   long[] appliedTick() {
      long first = PreviewTimes.first(this.index.start(), this.t, m -> this.ticksDue(m) >= this.ticksApplied);
      return new long[]{first, PreviewTimes.first(this.t, this.index.end() + 1L, m -> this.ticksDue(m) > this.ticksApplied) - 1L};
   }

   int ticksApplied() {
      return this.ticksApplied;
   }

   public int recordedScreen() {
      return this.index.screen(this.frame);
   }

   long screenOpenFor(long cap) {
      int k = this.frame;

      for (byte kind = this.index.screen(k); k > 0 && this.index.screen(k - 1) == kind; k--) {
         if (this.t - this.index.time(k - 1) >= cap) {
            return cap;
         }
      }

      return k == 0 ? cap : Math.max(0L, Math.min(cap, this.t - this.index.time(k)));
   }

   int recordedKeys() {
      return this.index.keys(this.tickFrame());
   }

   int tickScreen() {
      return this.index.screen(this.tickFrame());
   }

   private int tickFrame() {
      return this.applying == Long.MAX_VALUE ? this.frame : Math.min(this.framesConsumed, this.index.count - 1);
   }

   boolean describing() {
      return this.snapshotBegins;
   }

   Playtime playtime(boolean session) {
      Playtime began = this.rec.playtime;
      if (began == null) {
         if (!session || this.index.midSession) {
            return null;
         }

         began = new Playtime(0L, 0L, 0L, 0L, 0L);
      }

      long now = this.moment();
      return began.after(now / 1000000L, this.rec.singleplayer ? this.index.paused(now) / 1000000L : 0L, !this.rec.singleplayer);
   }

   public int recordedMouseX() {
      return this.index.mouseX(this.frame);
   }

   public int recordedMouseY() {
      return this.index.mouseY(this.frame);
   }

   public double[] pointer() {
      return new double[]{
         this.window.x(this.mc, this.recordedMouseX()),
         this.mc.f_74192110 - this.window.y(this.mc, this.recordedMouseY() + 1),
         this.window.pixel(this.mc) * Math.max(1.0, this.window.height / 1080.0)
      };
   }

   public RecordedWindow window() {
      return this.window;
   }

   public String chatText() {
      return this.chatText;
   }

   public C_85740840 containerScreen() {
      return this.packetScreen;
   }

   public long frameStep(long pos, int dir) {
      int k = this.index.frameAt(this.index.start() + pos);
      int n = Math.max(0, Math.min(this.index.count - 1, k + dir));
      if (dir > 0 && this.index.time(k) > this.index.start() + pos) {
         n = k;
      }

      return this.index.time(n) - this.index.start();
   }

   public void post(Runnable r) {
      this.posted.add(r);
   }

   boolean recordedChatOpen() {
      return (this.index.flags(this.frame) & 16) != 0 && this.menusShown();
   }

   float fov() {
      return this.camera.now() != null ? this.mc.f_58088711.f_24379561 : this.camFov;
   }

   private long moment() {
      return this.applying != Long.MAX_VALUE ? this.applying : this.t;
   }

   long clockNanos() {
      return this.rec.started * 1000000L + this.moment();
   }

   long clockMillis() {
      return this.rec.started + this.moment() / 1000000L;
   }

   public long effectNanos() {
      return 60000000000L + this.t - this.index.start() - (this.export != null ? this.export.effectsBehind() : 0L);
   }

   public int run() {
      return this.run;
   }

   void effectsJump() {
      this.run = ++runs;
   }

   public void seek(long pos) {
      long target = this.index.start() + Math.max(0L, Math.min(this.duration(), pos));
      if (target < this.t || this.index.frameAt(target) < this.framesConsumed - 1) {
         this.restart();
      }

      this.sounds.stop();
      this.t = target;
      this.caughtUp = false;
      this.run = ++runs;
      this.lastWall = System.nanoTime();
   }

   void begin() throws IOException {
      Shaders.watch(this.look, this.rec.id(), this.look::saveLater);
      if (this.look.packs() != null) {
         this.mc.m_21067396().m_62580839();
      }

      this.packs.watch();
      this.mc.m_23936764(null);
      this.mc.m_08508000().m_51791170();
      this.clearTexts();
      this.openStream();
      this.t = this.index.start();
      this.advance(this.t, 0L);
      this.caughtUp = true;
      this.lastWall = System.nanoTime();
   }

   void openStream() throws IOException {
      this.closeStream();
      this.raw = ReplayIndex.open(this.rec.stream());
      this.in = new RecIn(this.raw);
      ReplayIndex.header(this.in);
      this.peeked = -1;
      this.ended = false;
      this.inSnapshot = false;
      this.again = false;
      this.framesConsumed = 0;
      this.ticksApplied = 0;
      this.frame = 0;
      this.strings.clear();
      this.packs.want(PackSet.EMPTY);
      this.packetScreen = null;
      this.chatText = "";
      this.debugText = "";
      ReplayNetworkManager nm = new ReplayNetworkManager();
      UUID id = this.rec.uuid != null ? this.rec.uuid : UUID.nameUUIDFromBytes(("OfflinePlayer:" + this.rec.player).getBytes());
      this.handler = Game.handler(this.mc, nm, new GameProfile(id, this.rec.player.isEmpty() ? "Player" : this.rec.player));
      nm.m_28862542(this.handler);
   }

   void closeStream() {
      if (this.raw != null) {
         try {
            this.raw.close();
         } catch (IOException var2) {
         }

         this.raw = null;
      }
   }

   private void restart() {
      this.error = null;
      if (this.mc.f_26407825 != null) {
         this.mc.m_85741928(null);
      }

      this.clearTexts();

      try {
         this.openStream();
      } catch (IOException var2) {
         this.error = "Could not read the recording: " + var2.getMessage();
         this.playing = false;
      }
   }

   private void clearTexts() {
      C_93010634.f_04281774 = null;
      C_93010634.f_91711528 = 0;
      if (this.mc.f_28235293 != null) {
         Game.clearTitles(this.mc);
         this.mc.f_28235293.m_62518566("", false);
         C_51094326 chat = this.mc.f_28235293.m_20387035();
         List<String> sent = new ArrayList<>(chat.m_89936002());
         chat.m_41669221();
         chat.m_89936002().addAll(sent);
      }
   }

   void end() {
      if (this.export != null) {
         this.export.cancel("closed");
         this.export = null;
      }

      if (this.lastExport != null) {
         this.lastExport.late.close();
      }

      if (this.preview != null) {
         this.preview.close();
      }

      this.closeStream();

      try {
         this.camera.release();
         if (this.mc.f_26407825 != null) {
            this.mc.m_85741928(null);
         }

         this.clearTexts();
      } finally {
         this.mc.f_58088711.f_33865429 = this.savedView;
         this.mc.f_58088711.f_06955029 = this.savedHide;
         this.mc.f_58088711.f_63869242 = this.savedDebug;
         this.own.restore();
         AetherisCore core = AetherisCore.get();
         if (core != null) {
            core.fpsCounter.setOverride(-1);
         }

         this.mc.m_08508000().m_51791170();
      }
   }

   void leaveLook() {
      try {
         this.packs.leave();
      } finally {
         Shaders.leave();
      }
   }

   float prepareFrame() {
      for (int i = this.posted.size(); i > 0 && Replay.session() == this; i--) {
         this.posted.poll().run();
      }

      if (Replay.session() != this) {
         return 0.0F;
      } else {
         if (this.export == null && this.lastExport != null && this.lastExport.asksToBegin()) {
            this.lastExport.beginLate(this.mc.f_70816363 instanceof ReplayScreen && ((ReplayScreen)this.mc.f_70816363).free());
         }

         long now = System.nanoTime();
         RecordingSettings settings = settings();
         ExportJob job = this.export;
         boolean onTheWay = job != null && !this.caughtUp && job.preparing();
         if (onTheWay) {
            job.onTheWay();
         } else if (job != null) {
            long target = job.beforeFrame(this);
            if (target < 0L) {
               if (this.export == job) {
                  this.export = null;
                  this.lastExport = job;
                  job.finish();
               }
            } else {
               this.t = target;
               this.caughtUp = false;
            }
         } else if (this.preview != null) {
            if (this.caughtUp) {
               this.t = this.preview.beforeFrame();
            }
         } else if (this.playing && this.caughtUp && this.packsReady) {
            this.t = this.t + (long)((now - this.lastWall) * this.speed);
            if (this.t >= this.index.end()) {
               this.t = this.index.end();
               this.playing = false;
            }
         }

         this.lastWall = now;
         if (!this.caughtUp) {
            this.caughtUp = this.advance(this.t, this.export != null && !onTheWay ? 0L : 35000000L);
            if (this.caughtUp) {
               this.lastWall = System.nanoTime();
               if (this.export == null || onTheWay) {
                  this.run = ++runs;
               }
            }
         } else {
            this.advance(this.t, 0L);
         }

         if (this.caughtUp) {
            boolean ready = this.packs.settle();
            if (!ready || !this.packsReady) {
               this.lastWall = System.nanoTime();
            }

            this.packsReady = ready;
         }

         if (this.export != null && this.error != null) {
            this.export.fail(this.error);
         }

         if (this.export != null) {
            this.export.placed();
         }

         boolean interpolate = this.interpolates(settings);
         long hitch = settings == null ? 250000000L : settings.exportHitchNanos();
         int k = this.index.frameAt(this.t);
         this.frame = Math.min(k, Math.max(0, this.framesConsumed - 1));
         double a = 0.0;
         if (this.caughtUp && k + 1 < this.index.count && this.t > this.index.time(k)) {
            long gap = this.index.time(k + 1) - this.index.time(k);
            if (interpolate && gap <= hitch && gap > 0L) {
               a = (double)(this.t - this.index.time(k)) / gap;
            }
         }

         double pos = this.index.tickPos(k);
         if (a > 0.0) {
            pos += Math.max(0.0, this.index.tickPos(k + 1) - pos) * a;
         }

         this.renderPt = (float)Math.max(0.0, Math.min(0.999999, pos - this.ticksApplied));
         if (!this.caughtUp) {
            this.renderPt = 0.0F;
         }

         this.camYaw = lerp(this.index.yaw(k), k + 1 < this.index.count ? this.index.yaw(k + 1) : this.index.yaw(k), a);
         this.camPitch = lerp(this.index.pitch(k), k + 1 < this.index.count ? this.index.pitch(k + 1) : this.index.pitch(k), a);
         this.camFov = lerp(this.index.fov(k), k + 1 < this.index.count ? this.index.fov(k + 1) : this.index.fov(k), a);
         int flags = this.index.flags(this.frame);
         boolean hideHud = (this.export != null || this.preview != null) && settings != null && settings.exportHudHidden();
         C_42232651 eyes = this.camera.now();
         this.camera.place();
         if (this.camera.now() != eyes) {
            this.run = ++runs;
         }

         boolean others = this.camera.now() != null;
         ViewChoice view = this.look.view();
         int perspective = view.perspective(flags & 3, others);
         if (this.camera.now() != eyes || perspective != this.mc.f_58088711.f_33865429) {
            EntityCuller.cameraMoved();
         }

         this.showView(perspective);
         this.noHud = others || view.hud.get() == RecordingSettings.Hud.HIDDEN;
         this.mc.f_58088711.f_06955029 = !others && (flags & 4) != 0 || hideHud;
         this.mc.f_58088711.f_63869242 = (flags & 8) != 0 && !hideHud && !this.noHud;
         AetherisCore core = AetherisCore.get();
         if (core != null) {
            core.fpsCounter.setOverride(this.index.fps(this.frame));
         }

         return this.renderPt;
      }
   }

   private void showView(int view) {
      if (view != this.mc.f_58088711.f_33865429) {
         this.mc.f_58088711.f_33865429 = view;
         if (view == 0) {
            this.mc.f_19113424.m_05856722(this.mc.m_67314413());
         } else if (view == 1) {
            this.mc.f_19113424.m_05856722(null);
         }

         this.mc.f_48619021.m_75387701();
      }
   }

   private static float lerp(float x, float y, double a) {
      return (float)(x + (y - x) * a);
   }

   void beforeRenderWorld() {
      C_57778754 p = this.mc.f_28396371;
      if (p != null && (this.mc.m_67314413() == p || this.camera.now() != null)) {
         p.f_74900774 = p.f_80130373 = this.camYaw;
         p.f_45219594 = p.f_03549461 = this.camPitch;
      }

      if (this.mc.f_58088711.f_63869242 && !this.debugText.isEmpty()) {
         this.mc.f_97146310 = this.debugText;
      }
   }

   private static RecordingSettings settings() {
      AetherisCore core = AetherisCore.get();
      return core == null ? null : core.modules.recording;
   }

   static boolean effectsSeen(boolean caughtUp, ExportJob.State export) {
      return export == null ? caughtUp : export != ExportJob.State.PREPARING;
   }

   private boolean effectsSeen() {
      return effectsSeen(this.caughtUp, this.export == null ? null : this.export.state());
   }

   private int peek() throws IOException {
      if (this.peeked < 0 && !this.ended) {
         this.peeked = this.in.peekType();
         if (this.peeked < 0) {
            this.ended = true;
         }
      }

      return this.peeked;
   }

   private boolean interpolates(RecordingSettings s) {
      return this.export == null && this.preview == null || s == null || s.exportInterpolate();
   }

   private int ticksDue(long at) {
      return (int)Math.floor(this.tickTarget(at) + 1.0E-6);
   }

   private double tickTarget(long target) {
      int k = this.index.frameAt(target);
      RecordingSettings s = settings();
      boolean interpolate = this.interpolates(s);
      long hitch = s == null ? 250000000L : s.exportHitchNanos();
      double pos = this.index.tickPos(k);
      if (k + 1 < this.index.count && target > this.index.time(k)) {
         long gap = this.index.time(k + 1) - this.index.time(k);
         if (interpolate && gap <= hitch && gap > 0L) {
            pos += Math.max(0.0, this.index.tickPos(k + 1) - pos) * ((double)(target - this.index.time(k)) / gap);
         }
      }

      return pos;
   }

   boolean advance(long target, long budgetNanos) {
      long deadline = budgetNanos > 0L ? System.nanoTime() + budgetNanos : Long.MAX_VALUE;
      int needTicks = this.ticksDue(target);

      while (true) {
         try {
            int type = this.peek();
            if (type < 0) {
               return true;
            }

            long groupTime = this.framesConsumed < this.index.count ? this.index.time(this.framesConsumed) : Long.MAX_VALUE;
            this.applying = this.framesConsumed == 0 && this.index.count > 0
               ? beforeFirstFrame(groupTime, (int)this.index.tickPos(0) - this.ticksApplied)
               : groupTime;
            if (type == 3) {
               if (groupTime <= target) {
                  this.peeked = -1;
                  this.skipFrame();
                  this.framesConsumed++;
                  this.snapshotBegins = false;
               } else {
                  return true;
               }
            } else if (type != 2) {
               if (groupTime <= target || this.ticksApplied < needTicks) {
                  this.peeked = -1;
                  this.apply(type, groupTime);
               } else {
                  return true;
               }
            } else {
               if (this.ticksApplied < needTicks) {
                  this.peeked = -1;
                  this.applyTick();
                  this.snapshotBegins = false;
                  if (System.nanoTime() <= deadline) {
                     continue;
                  }

                  return false;
               }

               return true;
            }
         } catch (RuntimeException | OutOfMemoryError | StackOverflowError | IOException var15) {
            if (!(var15 instanceof EOFException) && (!this.index.truncated || this.framesConsumed < this.index.count)) {
               AetherisClient.LOGGER.warn("Replay stopped reading {}", this.rec.dir.getName(), var15);
               this.error = "The recording could not be read further: " + var15;
            }

            this.ended = true;
            this.peeked = -1;
            return true;
         } finally {
            this.applying = Long.MAX_VALUE;
         }
      }
   }

   static long beforeFirstFrame(long first, int ticksLeft) {
      return first - Math.max(0, ticksLeft) * 50000000L;
   }

   private void skipFrame() throws IOException {
      this.in.varLong();
      this.in.skip(12);
      int mask = this.in.u8();
      if ((mask & 1) != 0) {
         this.in.skip(4);
      }

      if ((mask & 2) != 0) {
         this.in.var();
      }

      if ((mask & 4) != 0 && this.in.u8() != 3 && this.mc.f_28396371 != null) {
         this.packetScreen = null;
         this.mc.f_28396371.f_25936683 = this.mc.f_28396371.f_67740326;
      }

      if ((mask & 8) != 0) {
         this.in.var();
      }

      if ((mask & 16) != 0) {
         this.in.var();
         this.in.var();
      }

      if ((mask & 32) != 0) {
         this.in.var();
      }
   }

   private void applyTick() throws IOException {
      PlayerState s = new PlayerState();
      s.read(this.in);
      this.ticksApplied++;
      if (this.mc.f_26407825 != null) {
         if (this.mc.f_28396371 instanceof ReplayPlayer) {
            ((ReplayPlayer)this.mc.f_28396371).setPending(s);
         }

         this.mc.m_67975642();
      }
   }

   private void apply(int type, long groupTime) throws IOException {
      C_34399650 world = this.mc.f_26407825;
      switch (type) {
         case 1:
            this.packet(this.in.blob());
            break;
         case 2:
         case 3:
         default:
            throw new IOException("unknown record " + type);
         case 4:
            int idx = this.in.var();
            String file;
            if (idx == 0) {
               file = this.in.str();
               if (file.length() > 1000 || this.strings.size() >= 20000) {
                  throw new IOException("too many or too long names of sounds");
               }

               this.strings.add(file);
            } else {
               file = this.strings.get(idx - 1);
            }

            int fl = this.in.u8();
            float x = this.in.f32();
            float y = this.in.f32();
            float z = this.in.f32();
            float dist = this.in.f32();
            float vol = this.in.f32();
            float pitch = this.in.f32();
            float master = this.in.f32();
            boolean stream = (fl & 1) != 0;
            int att = fl >> 2;
            if (Float.isFinite(x + y + z + dist + vol + pitch + master)) {
               if (this.export != null) {
                  this.export.sound(groupTime, file, stream, x, y, z, att, dist, vol * master, pitch);
               } else if (this.playing && this.caughtUp && this.heard()) {
                  this.sounds.play(file, stream, x, y, z, att, dist, vol, pitch);
               }
            }
            break;
         case 5:
            C_32594356 posxxx = C_32594356.m_29871260(this.in.i64());
            int state = this.in.var();
            if (world != null) {
               world.m_38188749(posxxx, Game.state(state), 3);
            }
            break;
         case 6:
            int slot = this.in.u8();
            byte[] b = this.in.blob();
            C_88708284 stack = readItem(b);
            C_57778754 p = this.mc.f_28396371;
            if (p != null) {
               if (slot < p.f_29439708.f_35249023.length) {
                  p.f_29439708.f_35249023[slot] = changed(p.f_29439708.f_35249023[slot], stack);
               } else if (slot < 40) {
                  p.f_29439708.f_52412003[slot - 36] = changed(p.f_29439708.f_52412003[slot - 36], stack);
               } else {
                  p.f_29439708.m_74385138(changed(p.f_29439708.m_54140007(), stack));
               }
            }
            break;
         case 7:
            C_32594356 posxx = C_32594356.m_29871260(this.in.i64());
            int progress = this.in.svar();
            if (world != null && this.mc.f_28396371 != null) {
               world.m_97254881(this.mc.f_28396371.m_27036738(), posxx, progress);
            }
            break;
         case 8:
            PvpModules.replayClick(this.mc, this.in.u8());
            break;
         case 9:
            this.chatText = this.in.str();
            break;
         case 10:
            this.in.varLong();
            break;
         case 11:
            int kindx = this.in.var();
            long posx = this.in.i64();
            int data = this.in.svar();
            if (kindx == 16724) {
               C_42232651 target = world != null ? world.m_99124674((int)posx) : null;
               HitSignal.attacked(target);
               PvpModules.replayAttack(this.mc, target, data / 1000.0);
            } else if (world != null && this.effectsSeen()) {
               world.m_92696259(null, kindx, C_32594356.m_29871260(posx), data);
            }
            break;
         case 12:
            C_32594356 pos = C_32594356.m_29871260(this.in.i64());
            int side = this.in.u8();
            if (world != null && this.effectsSeen()) {
               Game.hitEffects(this.mc, pos, C_28786548.m_56354335(side));
            }
            break;
         case 13:
            int id = this.in.var();
            int particle = this.in.var();
            C_42232651 e = world != null ? world.m_99124674(id) : null;
            C_53395757 kind = C_53395757.m_30776500(particle);
            if (e != null && kind != null && this.effectsSeen()) {
               Game.emit(this.mc, e, kind);
            }
            break;
         case 14:
            this.debugText = this.in.str();
            break;
         case 15:
            this.window.width = this.in.var();
            this.window.height = this.in.var();
            break;
         case 16:
            this.inSnapshot = this.in.u8() != 0;
            this.again = this.inSnapshot && this.mc.f_26407825 != null;
            this.joinAgain = this.again;
            this.snapshotBegins = this.inSnapshot;
      }
   }

   static C_88708284 changed(C_88708284 now, C_88708284 next) {
      if (now != null && next != null && now.m_23235460() == next.m_23235460() && (now.m_30227787() == next.m_30227787() || next.m_47232453())) {
         now.f_60602012 = next.f_60602012;
         now.m_88755881(next.m_30227787());
         now.m_71422766(next.m_26390291());
         return now;
      } else {
         return next;
      }
   }

   private static C_88708284 readItem(byte[] b) {
      C_04635774 buf = new C_04635774(Unpooled.wrappedBuffer(b));

      try {
         return buf.m_46230597();
      } catch (OutOfMemoryError | StackOverflowError | Exception var3) {
         return null;
      }
   }

   private void packet(byte[] bytes) {
      C_04635774 buf = new C_04635774(Unpooled.wrappedBuffer(bytes));
      int id = -1;

      try {
         id = buf.m_28964917();
         if (id == 0 || id == 58 || id == 64 || id == 70 || id == 72) {
            return;
         }

         if (id == 63) {
            int gui = RecordedWindow.read(bytes);
            if (gui >= 0) {
               this.window.guiScale = gui;
               return;
            }

            int age = ChatAge.read(bytes);
            if (age >= 0) {
               this.chatAge = age;
               return;
            }

            PackSet set = ServerPack.read(bytes);
            if (set != null) {
               this.packs.want(set);
            }

            return;
         }

         C_03562565 p = WorldPackets.packet(id);
         if (p == null) {
            return;
         }

         int agex = this.chatAge;
         this.chatAge = 0;
         PacketLimits.read(p, id, buf);
         if (this.again && this.mc.f_26407825 != null) {
            if (p instanceof C_47909326 && !this.joinAgain) {
               this.again = false;
            } else if (p instanceof C_47909326
               || RepeatedSnapshot.known(
                  p, this.mc.f_26407825, this.handler, this.snapshotBegins ? ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$lines() : null
               )) {
               this.joinAgain = false;
               return;
            }
         }

         if (this.inSnapshot && p instanceof C_62858513 && RepeatedSnapshot.loadWithoutBlocks((C_62858513)p, this.mc.f_26407825)) {
            return;
         }

         try {
            ChatAge.aged(this.mc, agex, () -> p.m_04853589(this.handler));
         } finally {
            if (TickScene.ON) {
               ScenePackets.applied(p);
            }
         }

         if (p instanceof C_18608044 && this.mc.f_26407825 != null) {
            C_42232651 e = this.mc.f_26407825.m_99124674(((C_18608044)p).m_29878225());
            if (e instanceof C_23527099) {
               Game.keepsRow((C_23527099)e);
            }
         }
      } catch (Exception var11) {
         if (this.packetErrors++ < 5) {
            AetherisClient.LOGGER.warn("Replay: packet 0x{} could not be applied", Integer.toHexString(id), var11);
         }
      }
   }
}
