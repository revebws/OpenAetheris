package dev.aetheris.mc189.replay;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.GlImages;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.gui.ExportPanel;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.render.blur.BlurTime;
import dev.aetheris.render.blur.MotionLook;
import dev.aetheris.replay.AudioMix;
import dev.aetheris.replay.ExportBlur;
import dev.aetheris.replay.ExportPace;
import dev.aetheris.replay.ExportTimes;
import dev.aetheris.replay.LateStart;
import dev.aetheris.replay.OtherSound;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import dev.aetheris.replay.TerrainWait;
import dev.aetheris.replay.VideoEncoder;
import dev.aetheris.replay.VideoFiles;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public final class ExportJob {
   private static final int MIN_WARM_FRAMES = 10;
   static final int SETTLE_FRAMES = 240;
   private static final long MAX_SETTLE_NANOS = 10000000000L;
   private static final int MIN_SETTLE_FRAMES = 60;
   private static final long BEHIND_MILLIS = 250L;
   private static final long TELL_WAIT_NANOS = 1000000000L;
   private static final long FIGURES_NANOS = 500000000L;
   private static final boolean CARD = !"false".equals(System.getProperty("aetheris.encoder.card"));
   private static final boolean TEXTURES = !"false".equals(System.getProperty("aetheris.encoder.textures"));
   private static final boolean TWO = !"false".equals(System.getProperty("aetheris.encoder.two"));
   private static volatile boolean plain;
   private static GlImages glImages;
   private static boolean glLooked;
   private static final long LATE_MILLIS = 5000L;
   private static final List<Thread> FINISHING = new CopyOnWriteArrayList<>();
   public static volatile Runnable testEnd;
   public static ObjIntConsumer<byte[]> testPixels;
   public static Consumer<short[]> testSound;
   public static Consumer<Runnable> testTerrain;
   public static boolean testUnsettled;
   public static long testRenderWait;
   private static int testFailCard;
   private static String testSecondFails;
   private final Minecraft mc;
   private final ReplaySession session;
   private final long start;
   private final long end;
   private final int fps;
   private final int samples;
   private final ExportTimes times;
   private final int total;
   final RecordingSettings.VideoSize size;
   private final RecordingSettings settings;
   private final MotionLook look;
   private final long video = BlurTime.another();
   private final ExportPace pace;
   private final TerrainWait terrain;
   ExportJob.Effects effects = new ExportJob.Packs();
   BooleanSupplier sized = () -> ExportSize.ready(this);
   ExportJob.Ground ground;
   Consumer<String> title = text -> Display.setTitle(text);
   private final VideoEncoder.Config config;
   private final AudioMix audio;
   private OtherSound.Reader others;
   private final float otherVolume;
   public final File out;
   private VideoEncoder enc;
   private long encoderAt;
   private long firstAt;
   private volatile ExportJob.State state = ExportJob.State.PREPARING;
   private volatile String error;
   private int index;
   private int sample;
   private int warmFrames;
   private int settleLeft = -1;
   private long settleStart;
   private int settles;
   private boolean fresh = true;
   private boolean captureThis;
   private boolean delivered;
   private boolean again;
   private int misses;
   private boolean wrongSize;
   private boolean paused;
   private boolean away;
   private long frameStart;
   private String figures = "";
   private long figuresAt;
   private volatile String result = "";
   private int renders;
   private int idleRenders;
   private long waitNanos;
   private long copyNanos;
   private long soundNanos;
   private long encoderNanos;
   private long terrainNow;
   private long terrainNanos;
   private int repeats;
   private long repeatNanos;
   private long[] sinkBefore = new long[2];
   private long lastTitle;
   private String savedTitle;
   private boolean settingsChanged;
   private boolean encodes;
   private VideoEncoder.Frame next;
   private int texture = -1;
   private VideoEncoder opened;
   private int textured;
   private String over;
   final LateStart late = new LateStart();
   private long leftAt;
   private byte[] tested;
   private volatile long fileBytes = -1L;

   public static void testCardFails(int image) {
      testFailCard = image;
      plain = false;
   }

   public static void testSecondFails(String how) {
      testSecondFails = how;
      plain = false;
   }

   ExportJob(Minecraft mc, ReplaySession session, long start, long end, RecordingSettings s, File out) {
      this.mc = mc;
      this.session = session;
      this.start = start;
      this.end = end;
      this.fps = s.outputFps();
      this.size = s.videoSize.get();
      ExportBlur blur = s.exportBlur();
      this.samples = blur.samples();
      this.times = new ExportTimes(start, s.exportSpeed(), this.fps, this.samples, blur.shutter());
      this.total = this.times.frames(end);
      this.out = out;
      this.settings = s;
      this.look = s.moduleLook(Features.MOTION_BLUR::look);
      this.pace = new ExportPace(this.total, this.fps, System.nanoTime());
      this.terrain = new TerrainWait(this.total * 1000000000L / this.fps, testRenderWait > 0L ? testRenderWait : 250000000L);
      this.ground = (camera, partialTicks, queued, nanos) -> WholeTerrain.await(mc, camera, partialTicks, queued, nanos);
      this.audio = s.exportAudio() ? new AudioMix(SoundFiles::decode) : null;
      this.otherVolume = (float)(s.otherVolume.get() / 100.0);
      this.config = VideoFiles.config(s, out);
   }

   static String videoName(Recording rec, boolean hideAddress) {
      return hideAddress && Servers.tells(rec.name, rec.address) ? "Recording" : rec.name;
   }

   static File suggested(ReplaySession session, File dir) {
      ExportJob last = session.lastExport();
      String name = videoName(session.rec, Minecraft.m_20213497().f_58088711.f_39380965);
      return VideoFiles.newVideo(dir, VideoFiles.fileName(name, session.rec.id()), new Date(), last == null ? null : last.out);
   }

   static String begin(ReplaySession session, long startPos, long endPos, File chosen) {
      Minecraft mc = Minecraft.m_20213497();
      AetherisCore core = AetherisCore.get();
      if (core == null) {
         return "The client is not ready.";
      } else if (!VideoEncoder.available()) {
         return "This build has no video encoder.";
      } else if (endPos - startPos < 50000000L) {
         return "The part to export is too short.";
      } else {
         File dir = chosen == null ? RecordingStore.videos() : chosen.getParentFile();
         if (!dir.isDirectory() && !dir.mkdirs()) {
            return "Could not create " + dir;
         } else {
            File out = chosen == null ? suggested(session, dir) : chosen;
            ExportJob job = new ExportJob(mc, session, session.index.start() + startPos, session.index.start() + endPos, core.modules.recording, out);
            session.seek(startPos);
            session.export = job;
            job.applySettings();
            job.startEarly();
            return null;
         }
      }
   }

   public ExportJob.State state() {
      return this.state;
   }

   public String error() {
      return this.error;
   }

   public int frames() {
      return this.index;
   }

   public int total() {
      return this.total;
   }

   public int repeats() {
      return this.repeats;
   }

   public float progress() {
      return this.state == ExportJob.State.PREPARING ? 0.0F : Math.min(1.0F, (this.index + (float)this.sample / this.samples) / this.total);
   }

   public long fileBytes() {
      return this.fileBytes;
   }

   public String figures() {
      return this.encodes ? this.pace.line(System.nanoTime()) : "";
   }

   public String line() {
      String doing = this.doing();
      if (doing != null) {
         this.figures = "";
         return doing;
      } else {
         long now = System.nanoTime();
         if (this.figures.isEmpty() || now - this.figuresAt >= 500000000L) {
            this.figures = this.figures();
            this.figuresAt = now;
         }

         return this.figures.isEmpty() ? "Exporting" : this.figures;
      }
   }

   private String doing() {
      switch (this.state) {
         case PREPARING:
            if (this.session.catchingUp()) {
               return "Loading the world";
            }

            return this.settleLeft > 0 && !this.effects.pending() ? "Letting the shader effects settle" : this.effects.doing();
         case FINISHING:
            return "Finishing the video";
         default:
            return this.effects.pending()
               ? this.effects.doing()
               : (
                  this.again && this.terrain.moment() >= 1000000000L
                     ? "Loading the world"
                     : (this.settleLeft > 0 ? "Letting the shader effects settle" : (this.enc != null && !this.encodes ? "Starting the video encoder" : null))
               );
      }
   }

   public String result() {
      return this.result;
   }

   public boolean panel() {
      return this.settings.showProgress.get()
         && !this.paused
         && (this.state == ExportJob.State.PREPARING || this.state == ExportJob.State.RUNNING || this.state == ExportJob.State.FINISHING);
   }

   public boolean active() {
      return this.state == ExportJob.State.PREPARING || this.state == ExportJob.State.RUNNING || this.state == ExportJob.State.PAUSED;
   }

   public void pause(boolean paused) {
      this.paused = paused;
      if (paused) {
         this.pace.hold(System.nanoTime());
      } else {
         this.pace.go(System.nanoTime());
      }

      if (paused && this.state == ExportJob.State.RUNNING) {
         this.state = ExportJob.State.PAUSED;
         this.captureThis = false;
      } else if (!paused && this.state == ExportJob.State.PAUSED) {
         this.state = ExportJob.State.RUNNING;
         if (!testUnsettled) {
            this.settleLeft = -1;
         }
      }
   }

   boolean drawing() {
      return !this.paused && (this.state == ExportJob.State.PREPARING || this.state == ExportJob.State.RUNNING);
   }

   boolean hevc() {
      return "hevc".equals(this.config.codec);
   }

   public int videoWidth() {
      return this.config.width;
   }

   public int videoHeight() {
      return this.config.height;
   }

   public boolean capturing() {
      return this.captureThis;
   }

   BlurTime blurTime() {
      boolean counts = this.state == ExportJob.State.RUNNING && this.captureThis && !this.again;
      return new BlurTime(this.look, this.video, counts ? this.times.at(this.index, this.sample) : 0L, this.times.speed(), 0L, counts);
   }

   boolean preparing() {
      return this.state == ExportJob.State.PREPARING;
   }

   void onTheWay() {
      this.frameStart = System.nanoTime();
      this.warmFrames = 0;
   }

   long beforeFrame(ReplaySession s) {
      if (this.captureThis && !this.delivered && !this.again) {
         if (++this.misses > 30) {
            this.fail(this.wrongSize ? "The window size changed during the export." : "Frames could not be read back from the renderer.");
            return -1L;
         }
      } else {
         this.misses = 0;
      }

      boolean built = !this.again;
      this.delivered = false;
      this.captureThis = false;
      this.again = false;
      this.terrainNow = 0L;
      this.frameStart = System.nanoTime();
      if (this.over == null && this.enc != null) {
         this.over = this.enc.again();
      }

      if (this.over != null && this.active()) {
         return this.state == ExportJob.State.PREPARING
            ? this.start
            : this.times.at(Math.min(this.index, this.total - 1), this.index < this.total ? this.sample : this.samples - 1);
      } else {
         switch (this.state) {
            case PREPARING:
               if (this.enc != null && this.enc.error() != null && ExportSize.applied()) {
                  this.fail(this.enc.error());
                  return -1L;
               }

               if (this.ready(built)) {
                  this.state = ExportJob.State.RUNNING;
                  this.pace.begin(this.frameStart);
                  this.sinkBefore = ArcFrame.sinkTimes();
                  this.captureThis = true;
               }

               return this.start;
            case RUNNING:
               if (this.index >= this.total) {
                  return -1L;
               } else {
                  if (!this.encodes && this.enc != null && this.enc.readyNanos() > 0L) {
                     this.encodes = true;
                     this.pace.anew(this.frameStart);
                  }

                  if (this.sized.getAsBoolean() && this.behind()) {
                     this.idleRenders++;
                  } else {
                     this.captureThis = this.ready(built);
                  }

                  return this.times.at(this.index, this.sample);
               }
            case PAUSED:
               return this.index < this.total ? this.times.at(this.index, this.sample) : this.times.at(this.total - 1, this.samples - 1);
            default:
               return -1L;
         }
      }
   }

   private boolean behind() {
      long begin = System.nanoTime();
      boolean behind = this.enc != null && this.enc.behind(250L);
      this.encoderNanos = this.encoderNanos + (System.nanoTime() - begin);
      return behind;
   }

   private boolean ready(boolean whole) {
      if (this.effects.pending() || !this.sized.getAsBoolean()) {
         this.warmFrames = 0;
         this.settleLeft = -1;
         return false;
      } else if (this.settleLeft == 0) {
         return true;
      } else if (this.state != ExportJob.State.PREPARING || ++this.warmFrames >= 10 && !this.paused) {
         long now = System.nanoTime();
         if (!whole) {
            this.settleStart = now;
            return false;
         } else {
            if (this.settleLeft < 0) {
               this.settleLeft = this.effects.active() ? 240 : 0;
               this.settleStart = now;
               if (this.settleLeft > 0) {
                  this.session.effectsJump();
               }
            } else if (now - this.settleStart > 10000000000L && this.settleLeft <= 180) {
               this.settleLeft = 0;
            } else {
               this.settleLeft--;
            }

            if (this.settleLeft == 0) {
               return true;
            } else {
               this.settles++;
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public int settles() {
      return this.settles;
   }

   void placed() {
      String changed = this.effects.changed();
      if (changed != null) {
         this.fail(changed);
      } else if (this.state == ExportJob.State.RUNNING && this.captureThis) {
         if (this.effects.pending()) {
            this.captureThis = false;
            this.settleLeft = -1;
            this.fresh = true;
         }
      }
   }

   void beforeTerrain(C_93187338 camera, float partialTicks) {
      if (this.captureThis) {
         if (testTerrain != null) {
            testTerrain.accept(() -> WholeTerrain.walk(this.mc, camera, partialTicks));
            return;
         }
      } else {
         boolean before = this.state == ExportJob.State.PREPARING
            ? !this.paused && !this.session.catchingUp()
            : this.state == ExportJob.State.RUNNING && this.settleLeft > 0;
         if (!before || this.effects.pending()) {
            return;
         }
      }

      long may = this.terrain.left();
      if (may != 0L) {
         long begin = System.nanoTime();
         boolean whole = this.ground.whole(camera, partialTicks, this.fresh, may);
         this.terrainNow = System.nanoTime() - begin;
         this.terrain.waited(this.terrainNow);
         this.again = !whole && this.terrain.left() > 0L;
         if (!whole && !this.again) {
            AetherisClient.LOGGER
               .warn(
                  "Export: frame {} of {} shows terrain that is not built after {}{}",
                  this.index + 1,
                  this.total,
                  ExportPace.time(this.terrain.moment()),
                  this.terrain.over()
                     ? "; the export waited " + ExportPace.time(this.terrain.all()) + " for terrain so far, and from here on it does not wait"
                     : ""
               );
         }
      }
   }

   long effectsBehind() {
      if (this.state == ExportJob.State.PREPARING) {
         return this.times.before(this.settleLeft < 0 ? 240 : this.settleLeft);
      } else {
         return this.state == ExportJob.State.RUNNING && this.settleLeft > 0 ? this.times.before(this.settleLeft) : 0L;
      }
   }

   void endGl() {
      if (!ArcFrame.full()) {
         if (ArcFrame.testBefore != null) {
            this.testBefore();
         }

         if (ArcFrame.testTakenEarly && this.panel()) {
            ExportPanel.into(this.mc, this, C_16155876.m_16091954() ? this.mc.m_17688331().f_51909452 : 0);
         }

         this.captureGl();
         this.taken();
         if (this.over != null && this.active()) {
            this.session.post(this::startOver);
         } else if (this.active()) {
            this.open((process, t) -> {
               boolean opens = gl().open(process, t.handles, t.fence, this.config.width, this.config.height);
               if (!opens) {
                  AetherisClient.LOGGER.warn("Export: the frames are read back ({})", gl().error());
               }

               return opens;
            });
         }
      }
   }

   private static GlImages gl() {
      if (!glLooked) {
         glLooked = true;
         String dll = System.getProperty("aetheris.arc.dll");

         try {
            glImages = (GlImages)Class.forName("dev.aetheris.arc.GlImagesFactory", true, ExportJob.class.getClassLoader())
               .getMethod("open", Path.class)
               .invoke(null, dll != null && !dll.isEmpty() ? Path.of(dll) : null);
         } catch (LinkageError | ReflectiveOperationException var2) {
            AetherisClient.LOGGER.info("[export] OpenGL's frames are read back: {}", (Throwable)(var2.getCause() == null ? var2 : var2.getCause()));
         }
      }

      return glImages;
   }

   private void testBefore() {
      byte[] pixels = this.glPixels();
      ArcFrame.testBefore.accept(pixels, pixels.length);
   }

   private byte[] glPixels() {
      C_06196994 fb = this.mc.m_17688331();
      boolean fbo = C_16155876.m_16091954() && fb != null;
      int w = fbo ? fb.f_18064323 : this.mc.f_31800787;
      int h = fbo ? fb.f_76989541 : this.mc.f_74192110;
      ByteBuffer b = BufferUtils.createByteBuffer(w * h * 4);
      if (fbo) {
         C_16155876.m_06725793(C_16155876.f_84571442, fb.f_51909452);
      }

      GL11.glPixelStorei(3333, 1);
      GL11.glReadPixels(0, 0, w, h, 6408, 5121, b);
      if (fbo) {
         C_16155876.m_06725793(C_16155876.f_84571442, 0);
      }

      byte[] pixels = new byte[w * h * 4];
      b.get(pixels);
      return pixels;
   }

   private int texture() {
      if (this.texture < 0 && this.over == null && this.wanted() && this.enc != null && this.enc == this.opened) {
         this.texture = this.enc.texture();
      }

      return this.wanted() ? this.texture : -1;
   }

   private void textured(long ready, boolean bottomUp) {
      if (this.wanted()) {
         int t = this.texture;
         this.texture = -1;
         this.textured++;
         this.first();
         this.accept(() -> this.enc.video(t, ready, bottomUp));
      }
   }

   private void between(ArcRenderer a) {
      if (this.over != null) {
         this.session.post(this::startOver);
      } else {
         this.open((process, t) -> a.openImages(process, t.handles, t.fence, this.config.width, this.config.height));
      }
   }

   private void open(BiPredicate<Long, VideoEncoder.Textures> renderer) {
      VideoEncoder.Textures offered = this.enc != null && this.enc != this.opened ? this.enc.offered() : null;
      if (offered != null) {
         if (renderer.test(this.enc.process(), offered)) {
            this.enc.use();
         }

         this.opened = this.enc;
      }
   }

   private void startOver() {
      if (this.active()) {
         AetherisClient.LOGGER
            .warn(
               "Export: the graphics card failed at frame {} of {} ({}). The video begins again, without its help",
               Math.min(this.index + 1, this.total),
               this.total,
               this.over
            );
         this.captureThis = false;
         this.restoreSettings();
         this.closeOthers();
         if (this.enc != null) {
            this.enc.discard();
         }

         this.begin();
      }
   }

   boolean asksToBegin() {
      return this.late.asked();
   }

   void beginLate(boolean free) {
      if (this.late.answer(free && this.untouched())) {
         AetherisClient.LOGGER.warn("Export: the graphics card failed after the last of {} frames. The video begins again, without its help", this.total);
         this.begin();
      }
   }

   boolean untouched() {
      return this.session.export == null && this.session.preview == null && !this.session.playing() && this.session.position() == this.leftAt;
   }

   private void begin() {
      plain = true;
      this.state = ExportJob.State.CANCELLED;
      ExportJob job = new ExportJob(this.mc, this.session, this.start, this.end, this.settings, this.out);
      this.session.export = null;
      this.session.seek(this.start - this.session.index.start());
      this.session.export = job;
      job.applySettings();
      job.startEarly();
      if (this.paused) {
         job.pause(true);
      }
   }

   void taken() {
      this.back();
      if (this.captureThis && this.again) {
         this.repeats++;
         this.repeatNanos = this.repeatNanos + (System.nanoTime() - this.frameStart);
      }

      if (this.panel()) {
         ExportPanel.over(this.mc, this);
      }
   }

   private boolean wanted() {
      return this.captureThis && !this.delivered && !this.again;
   }

   public List<Long> encoderSums() {
      return this.enc == null ? List.of() : this.enc.sums();
   }

   public static boolean sharesTextures() {
      return CARD && TEXTURES && !plain && adapter() != 0L;
   }

   private static long adapter() {
      return ArcFrame.full() ? ArcFrame.renderer().adapter() : (gl() == null ? 0L : gl().adapter());
   }

   public int textured() {
      return this.textured;
   }

   public boolean shares() {
      return this.enc != null && this.enc.shares();
   }

   private VideoEncoder.Frame next() {
      if (this.next == null) {
         this.next = this.enc.frame();
         if (this.next == null) {
            this.encoderFailed();
         }
      }

      return this.next;
   }

   private void captureGl() {
      if (this.wanted()) {
         C_06196994 fb = this.mc.m_17688331();
         boolean fbo = C_16155876.m_16091954() && fb != null;
         int w = fbo ? fb.f_18064323 : this.mc.f_31800787;
         int h = fbo ? fb.f_76989541 : this.mc.f_74192110;
         if (this.ensureEncoder(w, h)) {
            int t = this.texture();
            if (t >= 0) {
               long ready = gl().imageTo(t, fbo ? fb.f_51909452 : 0);
               if (ready == 0L) {
                  this.over = "OpenGL: " + gl().error();
               } else {
                  if (testPixels != null) {
                     byte[] pixels = this.glPixels();
                     testPixels.accept(pixels, pixels.length);
                  }

                  this.textured(ready, true);
               }
            } else {
               VideoEncoder.Frame to = this.next();
               if (to != null) {
                  if (fbo) {
                     C_16155876.m_06725793(C_16155876.f_84571442, fb.f_51909452);
                  }

                  GL11.glPixelStorei(3333, 1);
                  long start = System.nanoTime();
                  GL11.glReadPixels(0, 0, w, h, 6408, 5121, to.pixels);
                  this.waitNanos = this.waitNanos + (System.nanoTime() - start);
                  if (fbo) {
                     C_16155876.m_06725793(C_16155876.f_84571442, 0);
                  }

                  this.deliver(true);
               }
            }
         }
      }
   }

   private ByteBuffer room() {
      VideoEncoder.Frame to = this.wanted() && this.enc != null ? this.next() : null;
      return to == null ? null : to.pixels;
   }

   void captureArc(byte[] rgba, int w, int h) {
      VideoEncoder before = this.enc;
      if (this.wanted() && this.ensureEncoder(w, h)) {
         if (rgba != null || this.enc == before) {
            VideoEncoder.Frame to = this.next();
            if (to != null) {
               if (rgba != null) {
                  long start = System.nanoTime();
                  to.pixels.put(0, rgba, 0, w * h * 4);
                  this.copyNanos = this.copyNanos + (System.nanoTime() - start);
               }

               this.deliver(false);
            }
         }
      }
   }

   void notRendered() {
      if (this.captureThis) {
         this.captureThis = false;
         if (!this.away) {
            this.away = true;
            this.pace.hold(System.nanoTime());
            this.title.accept("Export waiting: the window is minimised");
            AetherisClient.LOGGER.info("Export waits at frame {} of {}: the window is minimised", this.index, this.total);
         }
      }
   }

   private void back() {
      if (this.away) {
         this.away = false;
         if (!this.paused) {
            this.pace.go(this.frameStart);
         }
      }
   }

   private void startEarly() {
      if (ArcFrame.full() || C_16155876.m_16091954()) {
         int[] size = ExportSize.of(this.settings);

         try {
            this.startEncoder(size[0], size[1]);
         } catch (IOException var3) {
            AetherisClient.LOGGER.warn("The video encoder did not start before the first frame", var3);
         }
      }
   }

   private void startEncoder(int w, int h) throws IOException {
      this.config.width = w;
      this.config.height = h;
      this.config.sums = testPixels != null;
      this.config.card = CARD && TEXTURES && !plain;
      this.config.two = TWO && !plain;
      this.config.failCard = testFailCard;
      this.config.secondFails = testSecondFails;
      this.config.secondFailsAt = this.total / 2;
      this.config.adapter = adapter();
      AetherisCore core = AetherisCore.get();
      if (core != null) {
         this.config.bitrateKbps = core.modules.recording.exportBitrateKbps(w, h, this.fps);
      }

      this.encoderAt = System.nanoTime();
      this.enc = new VideoEncoder(this.config);
   }

   private void first() {
      if (this.firstAt == 0L) {
         this.firstAt = System.nanoTime();
      }
   }

   private boolean ensureEncoder(int w, int h) {
      this.first();
      if (this.enc != null && this.renders == 0 && (w != this.config.width || h != this.config.height)) {
         this.enc.discard();
         this.enc = null;
         this.next = null;
         this.texture = -1;
      }

      if (this.enc != null) {
         if (w == this.config.width && h == this.config.height) {
            return true;
         } else {
            this.wrongSize = true;
            return false;
         }
      } else if (w >= 16 && h >= 16) {
         try {
            this.startEncoder(w, h);
            return true;
         } catch (IOException var4) {
            this.fail("The video encoder could not start: " + var4.getMessage());
            return false;
         }
      } else {
         this.fail("The window is too small to export.");
         return false;
      }
   }

   private void deliver(boolean bottomUp) {
      VideoEncoder.Frame frame = this.next;
      this.next = null;
      if (testPixels != null) {
         int bytes = frame.pixels.remaining();
         if (this.tested == null || this.tested.length != bytes) {
            this.tested = new byte[bytes];
         }

         frame.pixels.get(0, this.tested);
         testPixels.accept(this.tested, bytes);
      }

      this.accept(() -> this.enc.video(frame, bottomUp));
   }

   private void accept(BooleanSupplier send) {
      this.delivered = true;
      this.wrongSize = false;
      this.back();
      this.terrain.next();
      this.fresh = false;
      this.terrainNanos = this.terrainNanos + this.terrainNow;
      long start = System.nanoTime();
      boolean sent = send.getAsBoolean();
      this.encoderNanos = this.encoderNanos + (System.nanoTime() - start);
      this.renders++;
      if (!sent) {
         this.encoderFailed();
      } else if (++this.sample >= this.samples) {
         this.sample = 0;
         if (this.audio != null) {
            start = System.nanoTime();
            this.mixAudio(this.index);
            this.soundNanos = this.soundNanos + (System.nanoTime() - start);
         }

         this.index++;
         long now = System.nanoTime();
         this.pace.frame(now);
         if (now - this.lastTitle > 250000000L) {
            this.lastTitle = now;
            this.title.accept(String.format("Exporting %d%% (%d / %d)", (int)(this.progress() * 100.0F), this.index, this.total));
         }
      }
   }

   private void mixAudio(int frame) {
      short[] pcm = this.soundUntil(frame);
      if (pcm != null && !this.enc.audio(pcm, pcm.length / 2)) {
         this.encoderFailed();
      }
   }

   private void encoderFailed() {
      this.over = this.enc.again();
      if (this.over == null) {
         this.fail(this.enc.error());
      }
   }

   private short[] soundUntil(int frame) {
      long until = this.times.sound(frame);
      C_42232651 e = this.mc.getRenderViewEntity();
      double x = 0.0;
      double y = 0.0;
      double z = 0.0;
      float yaw = 0.0F;
      if (e != null) {
         float pt = ((MinecraftAccessor)this.mc).aetheris$timer().f_09102819;
         x = e.f_59999765 + (e.f_78826675 - e.f_59999765) * pt;
         y = e.f_90348373 + (e.f_31030949 - e.f_90348373) * pt + e.m_00612634();
         z = e.f_88346412 + (e.f_97691941 - e.f_88346412) * pt;
         yaw = e.f_74900774 + (e.f_80130373 - e.f_74900774) * pt;
      }

      if (this.others == null && this.otherVolume > 0.0F && OtherSound.in(this.session.rec)) {
         this.others = new OtherSound.Reader(this.session.rec, this.start, this.end - this.start, this.times.speed(), this.otherVolume);
         this.audio.others(this.others);
      }

      short[] pcm = this.audio.mix(until, x, y, z, yaw);
      if (testSound != null) {
         testSound.accept(pcm);
      }

      return pcm;
   }

   void sound(long time, String file, boolean stream, float x, float y, float z, int attenuation, float distance, float volume, float pitch) {
      if (this.audio != null && this.state != ExportJob.State.PREPARING && time >= this.start) {
         long frame = this.times.sound(time);
         this.audio.add(frame, file, stream, x, y, z, attenuation, distance, volume, pitch);
      }
   }

   void finish() {
      if (this.state != ExportJob.State.FAILED && this.state != ExportJob.State.CANCELLED) {
         this.restoreSettings();
         this.captureThis = false;
         if (this.enc == null) {
            this.fail("No frame was rendered.");
         } else {
            this.times();
            short[] rest = this.audio == null ? null : this.soundUntil(this.total);
            this.closeOthers();
            if (this.next != null) {
               this.enc.back(this.next);
               this.next = null;
            }

            if (this.texture >= 0) {
               this.enc.back(this.texture);
               this.texture = -1;
            }

            this.leftAt = this.session.position();
            this.state = ExportJob.State.FINISHING;
            VideoEncoder e = this.enc;
            finishing(() -> {
               Runnable test = testEnd;
               if (test != null) {
                  test.run();
               }

               if (rest != null) {
                  e.audio(rest, rest.length / 2);
               }

               String err = e.finish(120000L);
               if (err != null) {
                  boolean card = e.again() != null;
                  if (card) {
                     plain = true;
                     if (e.discard() && this.late.ask(5000L)) {
                        return;
                     }
                  }

                  AetherisClient.LOGGER.warn("Export failed: {}", err);
                  this.error = err;
                  this.state = ExportJob.State.FAILED;
                  if (!card) {
                     e.discard();
                  }
               } else {
                  this.fileBytes = this.out.length();
                  long now = System.nanoTime();
                  this.pace.hold(now);
                  this.result = "in " + ExportPace.time(this.pace.took(now)) + ", " + ExportPace.speed(this.pace.average(now)) + " on average";
                  this.state = ExportJob.State.DONE;
                  AetherisClient.LOGGER.info("Exported {} frames at {} fps {} to {}", this.total, this.fps, this.result, this.out);
               }
            });
         }
      }
   }

   private void times() {
      long[] sink = ArcFrame.sinkTimes();
      double ms = 1000000.0 * Math.max(1, this.renders);
      double whole = this.pace.since(System.nanoTime()) / ms;
      double wait = (this.waitNanos + sink[0] - this.sinkBefore[0]) / ms;
      double copy = (this.copyNanos + sink[1] - this.sinkBefore[1]) / ms;
      double encoder = this.encoderNanos / ms;
      double sound = this.soundNanos / ms;
      double built = (this.terrainNanos + this.repeatNanos) / ms;
      AetherisClient.LOGGER
         .info(
            String.format(
               Locale.ROOT,
               "Export times of %d renders of %dx%d, ms each: %.2f, of it drawing %.2f, waiting for terrain %.2f, waiting for the image %.2f, copying it %.2f, waiting for the encoder %.2f, sound %.2f. %d more renders while the encoder was behind, %d while terrain was missing. Beside the game: handing them over %.2f each (%s), the encoder's start %.0f ms, begun %.0f ms before the first image",
               this.renders,
               this.config.width,
               this.config.height,
               whole,
               whole - built - wait - copy - encoder - sound,
               built,
               wait,
               copy,
               encoder,
               sound,
               this.idleRenders,
               this.repeats,
               this.enc.pipeNanos() / ms,
               (this.textured > 0 ? this.textured + " in textures, " : "") + (this.enc.shares() ? "in shared memory" : "through the pipe"),
               this.enc.readyNanos() / 1000000.0,
               Math.max(0L, this.firstAt - this.encoderAt) / 1000000.0
            )
         );
   }

   static void finishing(Runnable end) {
      Thread t = new Thread(() -> {
         try {
            end.run();
         } finally {
            FINISHING.remove(Thread.currentThread());
         }
      }, "Aetheris export finish");
      t.setDaemon(true);
      FINISHING.add(t);
      t.start();
   }

   static boolean writing() {
      return !FINISHING.isEmpty();
   }

   static void awaitFinish(long millis) {
      long until = System.nanoTime() + millis * 1000000L;

      for (Thread t : FINISHING) {
         try {
            t.join(Math.max(1L, (until - System.nanoTime()) / 1000000L));
         } catch (InterruptedException var7) {
            Thread.currentThread().interrupt();
            return;
         }
      }
   }

   void cancel(String reason) {
      if (this.active()) {
         this.state = ExportJob.State.CANCELLED;
         this.error = reason;
         this.stop();
      }
   }

   void fail(String message) {
      if (this.active()) {
         this.error = message == null ? "The export failed." : message;
         this.state = ExportJob.State.FAILED;
         AetherisClient.LOGGER.warn("Export failed: {}", this.error);
         this.stop();
      }
   }

   private void closeOthers() {
      if (this.others != null) {
         this.others.close();
      }
   }

   private void stop() {
      this.captureThis = false;
      this.restoreSettings();
      this.closeOthers();
      if (this.enc != null) {
         this.enc.kill();
         Thread t = new Thread(this.enc::discard, "Aetheris export cleanup");
         t.setDaemon(true);
         t.start();
      }

      if (this.session.export == this) {
         this.session.export = null;
         this.session.exportEnded(this);
      }
   }

   private void applySettings() {
      this.savedTitle = Display.getTitle();
      this.session.own.exportStarts();
      if (!ArcFrame.full()) {
         Display.setVSyncEnabled(false);
      }

      ArcFrame.frameSink(new ArcFrame.FrameSink() {
         @Override
         public void frame(byte[] rgba, int width, int height) {
            ExportJob.this.captureArc(rgba, width, height);
         }

         @Override
         public ByteBuffer room() {
            return ExportJob.this.room();
         }

         @Override
         public void frame(int width, int height) {
            ExportJob.this.captureArc(null, width, height);
         }

         @Override
         public int texture() {
            return ExportJob.this.texture();
         }

         @Override
         public void textured(long ready) {
            ExportJob.this.textured(ready, false);
         }

         @Override
         public void texturesLost() {
            ExportJob.this.over = "the renderer lost its device";
         }

         @Override
         public ObjIntConsumer<byte[]> also() {
            return ExportJob.testPixels;
         }

         @Override
         public void between(ArcRenderer a) {
            ExportJob.this.between(a);
         }

         @Override
         public void notRendered() {
            ExportJob.this.notRendered();
         }

         @Override
         public void taken() {
            ExportJob.this.taken();
         }
      });
      this.settingsChanged = true;
   }

   private void restoreSettings() {
      if (this.settingsChanged) {
         this.settingsChanged = false;
         ArcFrame.frameSink(null);
         this.session.own.exportEnds();
         if (!ArcFrame.full()) {
            Display.setVSyncEnabled(this.mc.f_58088711.f_70387569);
            if (this.opened != null && gl() != null) {
               gl().close();
            }
         }

         if (this.savedTitle != null) {
            this.title.accept(this.savedTitle);
         }
      }
   }

   interface Effects {
      boolean pending();

      default String doing() {
         return "Loading the world";
      }

      boolean active();

      default String changed() {
         return null;
      }
   }

   interface Ground {
      boolean whole(C_93187338 var1, float var2, boolean var3, long var4);
   }

   private final class Packs implements ExportJob.Effects {
      private String shader;

      @Override
      public boolean pending() {
         return Shaders.pending() || !ExportJob.this.session.packsReady();
      }

      @Override
      public String doing() {
         return !ExportJob.this.session.packsReady()
            ? "Loading the resource packs"
            : (Shaders.pending() ? "Compiling the shader pack" : ExportJob.Effects.super.doing());
      }

      @Override
      public boolean active() {
         return Shaders.active();
      }

      @Override
      public String changed() {
         String failure = Shaders.failure();
         if (failure != null) {
            return failure + " Choose another one or Off under Packs and shaders.";
         } else {
            if (this.shader == null) {
               this.shader = Shaders.selected();
            }

            return this.shader.equals(Shaders.selected()) ? null : "The shader pack " + this.shader + " was turned off.";
         }
      }
   }

   public static enum State {
      PREPARING,
      RUNNING,
      PAUSED,
      FINISHING,
      DONE,
      FAILED,
      CANCELLED;
   }
}
