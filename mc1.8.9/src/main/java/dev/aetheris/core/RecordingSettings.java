package dev.aetheris.core;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.render.blur.BlurQuality;
import dev.aetheris.render.blur.BlurStyle;
import dev.aetheris.render.blur.MotionLook;
import dev.aetheris.replay.ExportBlur;
import dev.aetheris.replay.OtherSound;
import java.util.List;
import java.util.function.Supplier;

public final class RecordingSettings extends SettingsGroup {
   public static final String RECORD = "Recording";
   public static final String EXPORT = "Export";
   public static final String BUFFER = "Replay buffer";
   public static boolean moduleInVideos;
   public final EnumSetting<RecordingSettings.Mode> mode = this.add(new EnumSetting<>("mode", "Record", RecordingSettings.Mode.MANUAL))
      .describe(
         "With a key: the key starts and stops it. Every session: from joining until you leave. It holds all the server sends you, chat included, your messages, the names of your commands, your player name and the server's address."
      )
      .section("Recording");
   public final KeySetting key = this.add(new KeySetting("key", "Start or stop key", 67))
      .visibleWhen(() -> this.mode.get() == RecordingSettings.Mode.MANUAL)
      .section("Recording");
   public final KeySetting bookmarkKey = this.add(new KeySetting("bookmarkKey", "Bookmark key", 0))
      .describe("Marks a moment of the recording so you can find it on the timeline.")
      .section("Recording");
   public final BooleanSetting singleplayer = this.add(new BooleanSetting("singleplayer", "Record singleplayer", true)).section("Recording");
   public final BooleanSetting indicator = this.add(new BooleanSetting("indicator", "Recording indicator", true))
      .describe("A red dot and the time in the corner while recording. It is not part of the recording.")
      .section("Recording");
   public final BooleanSetting otherSound = this.add(new BooleanSetting("otherSound", "Record other apps' sound", false))
      .describe(
         "Keeps what your other programs play while you record, for example music or a voice chat, so that it can be in the video. You hear it in exported videos, not when you watch the recording. It stays on this PC. Tell the people you talk to that they are recorded."
      )
      .visibleWhen(OtherSound::possible)
      .section("Recording");
   public final SliderSetting storage = this.add(new SliderSetting("storage", "Storage limit", 20.0, 1.0, 200.0, 1.0).suffix(" GB"))
      .describe("The oldest recordings are removed when they take more space than this. Starred ones stay and do not count.")
      .section("Recording");
   public final BooleanSetting buffer = this.add(new BooleanSetting("buffer", "Replay buffer", false))
      .describe("Keeps the last moments of play in memory while you are in a world. The save key turns them into a recording after they happened.")
      .section("Replay buffer");
   public final SliderSetting bufferSeconds = this.add(new SliderSetting("bufferSeconds", "Keep the last", 30.0, 5.0, 300.0, 5.0).suffix(" s"))
      .describe("How far back a save reaches. Longer takes more memory.")
      .visibleWhen(this.buffer::get)
      .section("Replay buffer");
   public final KeySetting bufferKey = this.add(new KeySetting("bufferKey", "Save key", 0))
      .describe("Saves the kept seconds as a recording in the library.")
      .visibleWhen(this.buffer::get)
      .section("Replay buffer");
   public final BooleanSetting advanced = this.add(new BooleanSetting("advanced", "Advanced export settings", false)).section("Export");
   public final EnumSetting<RecordingSettings.VideoSize> videoSize = this.add(new EnumSetting<>("videoSize", "Video size", RecordingSettings.VideoSize.SCREEN))
      .describe(
         "Screen: as large as your whole screen, even with a small or minimised window. Window: as large as the game's window when the export starts. A larger video takes more time and space. 8K is always H.265, which not every graphics card can make that large."
      )
      .section("Export");
   public final EnumSetting<RecordingSettings.Quality> quality = this.add(new EnumSetting<>("quality", "Quality", RecordingSettings.Quality.HIGH))
      .visibleWhen(() -> !this.advanced.get())
      .section("Export");
   public final EnumSetting<RecordingSettings.FrameRate> frameRate = this.add(new EnumSetting<>("frameRate", "Frame rate", RecordingSettings.FrameRate.FPS60))
      .describe("Frames between the recorded ones are rendered from the recording, so the video can have more frames per second than the game had.")
      .visibleWhen(() -> !this.advanced.get())
      .section("Export");
   public final EnumSetting<RecordingSettings.Blur> blur = this.add(
         new EnumSetting<>("blur", "Motion blur", RecordingSettings.Blur.OFF)
            .alias("LIGHT", RecordingSettings.Blur.X4)
            .alias("MEDIUM", RecordingSettings.Blur.X8)
            .alias("STRONG", RecordingSettings.Blur.X16)
      )
      .describe(
         "Blends several renders into each video frame, so fast movement looks smooth. At 60 FPS, 4x blends 240 pictures a second and 16x blends 960. More take longer to export."
      )
      .visibleWhen(() -> !this.advanced.get())
      .section("Export");
   public final SliderSetting customFps = this.add(
         new SliderSetting("customFps", "Frame rate", 60.0, 10.0, 4096.0, 1.0)
            .suffix(" FPS")
            .logarithmic()
            .snaps(
               24.0,
               25.0,
               30.0,
               48.0,
               50.0,
               60.0,
               72.0,
               90.0,
               100.0,
               120.0,
               144.0,
               165.0,
               180.0,
               200.0,
               240.0,
               300.0,
               360.0,
               480.0,
               600.0,
               720.0,
               960.0,
               1200.0,
               1440.0,
               1920.0,
               2048.0,
               2400.0,
               2880.0,
               3840.0,
               4096.0
            )
      )
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final EnumSetting<RecordingSettings.BlurMode> blurMode = this.add(new EnumSetting<>("blurMode", "Motion blur", RecordingSettings.BlurMode.OFF))
      .describe(
         "Motion blur blends renders over part of each frame's time, like a camera shutter. Frame blend blends all frames of a higher frame rate into each video frame, like blending a high frame rate screen recording in a video editor."
      )
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final SliderSetting blurAmount = this.add(new SliderSetting("blurAmount", "Blur amount", 100.0, 5.0, 100.0, 5.0).suffix("%"))
      .describe("How much of the blur is in the picture. Below 100% one sharp frame shows through.")
      .visibleWhen(this::blurChosen)
      .section("Export");
   public final SliderSetting blurLength = this.add(new SliderSetting("blurLength", "Blur length", 100.0, 10.0, 200.0, 5.0).suffix("%"))
      .describe(
         "How much of each frame's time is blurred. 50% looks like a film camera. Above 100% the blur reaches into the next frame, which looks smoother and takes no more renders."
      )
      .visibleWhen(() -> !this.advanced.get() && this.blurChosen())
      .section("Export");
   public final EnumSetting<RecordingSettings.Weighting> blurFalloff = this.add(
         new EnumSetting<>("blurFalloff", "Blur falloff", RecordingSettings.Weighting.EQUAL)
      )
      .describe("Equal weighs every render the same. Smooth fades the blur out at both ends. Trail leaves a fading trail behind moving things.")
      .visibleWhen(() -> !this.advanced.get() && this.blurChosen())
      .section("Export");
   public final SliderSetting shutter = this.add(
         new SliderSetting("shutter", "Shutter", 50.0, 5.0, 200.0, 1.0).suffix("%").snaps(25.0, 50.0, 75.0, 100.0, 150.0)
      )
      .describe(
         "How much of each frame's time is blended. 50% looks like a film camera, 100% blends all of it. Above 100% the blur reaches into the next frame, which takes no more renders."
      )
      .visibleWhen(() -> this.advanced.get() && this.blurMode.get() == RecordingSettings.BlurMode.MOTION_BLUR)
      .section("Export");
   public final SliderSetting blurSamples = this.add(new SliderSetting("blurSamples", "Renders per frame", 12.0, 2.0, 128.0, 1.0))
      .describe("More renders make a smoother blur and take longer to export.")
      .visibleWhen(() -> this.advanced.get() && this.blurMode.get() == RecordingSettings.BlurMode.MOTION_BLUR)
      .section("Export");
   public final SliderSetting blendFps = this.add(
         new SliderSetting("blendFps", "Blend from", 960.0, 60.0, 7680.0, 1.0)
            .suffix(" FPS")
            .logarithmic()
            .snaps(120.0, 144.0, 240.0, 360.0, 480.0, 600.0, 720.0, 960.0, 1200.0, 1440.0, 1920.0, 2400.0, 2880.0, 3840.0, 4800.0, 5760.0, 7680.0)
      )
      .describe("The frame rate whose frames go into each video frame: 960 FPS into a 60 FPS video blends 16 renders per frame (at most 128).")
      .visibleWhen(() -> this.advanced.get() && this.blurMode.get() == RecordingSettings.BlurMode.FRAME_BLEND)
      .section("Export");
   public final EnumSetting<RecordingSettings.Weighting> weighting = this.add(
         new EnumSetting<>("weighting", "Blend weighting", RecordingSettings.Weighting.EQUAL)
      )
      .describe(
         "Equal weighs every render the same. Smooth fades the blur out at both ends. Trail makes the latest render the strongest and leaves a fading trail behind moving things."
      )
      .visibleWhen(() -> this.advanced.get() && this.blurMode.get() != RecordingSettings.BlurMode.OFF)
      .section("Export");
   public final SliderSetting falloffAmount = this.add(new SliderSetting("falloffAmount", "Falloff", 100.0, 25.0, 300.0, 5.0).suffix("%"))
      .describe("How much weaker the ends of the blur are. Lower is closer to Equal.")
      .visibleWhen(
         () -> this.advanced.get() && this.blurMode.get() != RecordingSettings.BlurMode.OFF && this.weighting.get() != RecordingSettings.Weighting.EQUAL
      )
      .section("Export");
   public final EnumSetting<ExportBlur.Sharp> sharpFrame = this.add(new EnumSetting<>("sharpFrame", "Sharp frame", ExportBlur.Sharp.AUTO))
      .describe(
         "Where in the blur the sharp frame is that shows through when Blur amount is below 100%. Automatic takes the strongest part of the blur, or its end."
      )
      .visibleWhen(() -> this.advanced.get() && this.blurMode.get() != RecordingSettings.BlurMode.OFF && this.blurAmount.get() < 100.0)
      .section("Export");
   public final EnumSetting<RecordingSettings.BlendSpace> blendSpace = this.add(
         new EnumSetting<>("blendSpace", "Blend colors", RecordingSettings.BlendSpace.EDITOR)
      )
      .describe(
         "Like video editors averages the pixel values themselves, as frame blending in an editor does: with 4 renders each counts for 25%. Linear light averages the light, so bright things that move leave brighter trails, as in a camera."
      )
      .visibleWhen(() -> this.advanced.get() && this.blurMode.get() != RecordingSettings.BlurMode.OFF)
      .section("Export");
   public final EnumSetting<RecordingSettings.ModuleBlur> moduleBlur = this.add(
         new EnumSetting<>("moduleBlur", "Motion Blur module", RecordingSettings.ModuleBlur.OFF)
      )
      .describe(
         "Puts the blur of the Motion Blur module into videos too, also when the module is off while you play. It takes one render for each frame. Own settings are for videos only."
      )
      .visibleWhen(() -> moduleInVideos)
      .section("Export");
   public final EnumSetting<BlurStyle> moduleStyle = this.add(new EnumSetting<>("moduleStyle", "Module style", BlurStyle.CAMERA))
      .describe(
         "Camera blurs the camera's turning and moving. Frame blend is the average of the last frames, Trail lets older frames fade out: with them everything that moves blurs."
      )
      .visibleWhen(this::ownBlur)
      .section("Export");
   public final SliderSetting moduleLength = this.add(new SliderSetting("moduleLength", "Module length", 16.0, 2.0, 100.0, 1.0).suffix(" ms"))
      .describe("How much time of the video one picture shows. Longer smears more.")
      .visibleWhen(this::ownBlur)
      .section("Export");
   public final SliderSetting moduleAmount = this.add(new SliderSetting("moduleAmount", "Module amount", 100.0, 10.0, 100.0, 5.0).suffix("%"))
      .describe("How much of the module's blur shows over the sharp picture.")
      .visibleWhen(this::ownBlur)
      .section("Export");
   public final SliderSetting moduleTurning = this.add(new SliderSetting("moduleTurning", "Module turning", 100.0, 0.0, 200.0, 5.0).suffix("%"))
      .describe("Blur while the camera turns.")
      .visibleWhen(this::ownCameraBlur)
      .section("Export");
   public final SliderSetting moduleMoving = this.add(new SliderSetting("moduleMoving", "Module moving", 100.0, 0.0, 200.0, 5.0).suffix("%"))
      .describe("Blur while the camera moves.")
      .visibleWhen(this::ownCameraBlur)
      .section("Export");
   public final SliderSetting moduleLongest = this.add(new SliderSetting("moduleLongest", "Module longest blur", 25.0, 5.0, 50.0, 1.0).suffix("%"))
      .describe("The most a fast turn can smear, in parts of the picture's height.")
      .visibleWhen(this::ownCameraBlur)
      .section("Export");
   public final SliderSetting moduleCentre = this.add(
         new SliderSetting("moduleCentre", "Module sharp centre", 0.0, 0.0, 50.0, 1.0).suffix("%").valueText(v -> v == 0.0 ? "Off" : (int)v + "%")
      )
      .describe("Keeps the middle of the picture sharp. The radius in parts of the picture's height.")
      .visibleWhen(this::ownBlur)
      .section("Export");
   public final SliderSetting moduleCentreEdge = this.add(new SliderSetting("moduleCentreEdge", "Module centre softness", 10.0, 0.0, 50.0, 1.0).suffix("%"))
      .describe("How wide the change from sharp to blurred is.")
      .visibleWhen(() -> this.ownBlur() && this.moduleCentre.get() > 0.0)
      .section("Export");
   public final EnumSetting<BlurQuality> moduleQuality = this.add(new EnumSetting<>("moduleQuality", "Module quality", BlurQuality.HIGH))
      .describe("Higher quality makes long smears finer and takes a little longer to export.")
      .visibleWhen(this::ownBlur)
      .section("Export");
   public final BooleanSetting moduleSharpHand = this.add(new BooleanSetting("moduleSharpHand", "Module keeps the hand sharp", true))
      .describe("Leaves the hand and what it holds out of the blur.")
      .visibleWhen(() -> this.ownBlur() && this.moduleStyle.get() != BlurStyle.CAMERA)
      .section("Export");
   public final EnumSetting<RecordingSettings.Codec> codec = this.add(new EnumSetting<>("codec", "Codec", RecordingSettings.Codec.H264))
      .describe("H.265 makes smaller files but needs the HEVC extension and newer players.")
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final EnumSetting<RecordingSettings.Encoder> encoder = this.add(new EnumSetting<>("encoder", "Encoder", RecordingSettings.Encoder.AUTO))
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final EnumSetting<RecordingSettings.RateControl> rateControl = this.add(
         new EnumSetting<>("rateControl", "Rate control", RecordingSettings.RateControl.VBR)
      )
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final SliderSetting bitrate = this.add(
         new SliderSetting("bitrate", "Bitrate", 40.0, 2.0, 1000.0, 1.0)
            .suffix(" Mbit/s")
            .logarithmic()
            .snaps(5.0, 10.0, 15.0, 20.0, 25.0, 30.0, 40.0, 50.0, 60.0, 80.0, 100.0, 120.0, 150.0, 200.0, 250.0, 300.0, 400.0, 500.0, 600.0, 800.0, 1000.0)
      )
      .visibleWhen(() -> this.advanced.get() && this.rateControl.get() != RecordingSettings.RateControl.QUALITY)
      .section("Export");
   public final SliderSetting qualityValue = this.add(new SliderSetting("qualityValue", "Quality", 80.0, 1.0, 100.0, 1.0))
      .visibleWhen(() -> this.advanced.get() && this.rateControl.get() == RecordingSettings.RateControl.QUALITY)
      .section("Export");
   public final SliderSetting keyframes = this.add(new SliderSetting("keyframes", "Keyframe interval", 2.0, 0.5, 10.0, 0.5).suffix(" s"))
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final BooleanSetting interpolate = this.add(new BooleanSetting("interpolate", "Render in-between frames", true))
      .describe("Renders new frames between the recorded ones. Off repeats the last recorded frame, like a screen capture of the game would.")
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final SliderSetting hitch = this.add(new SliderSetting("hitch", "Smooth stutters up to", 250.0, 50.0, 2000.0, 50.0).suffix(" ms"))
      .describe("Longer gaps between recorded frames are shown as the freeze they were.")
      .visibleWhen(() -> this.advanced.get() && this.interpolate.get())
      .section("Export");
   public final EnumSetting<RecordingSettings.Hud> hud = this.add(new EnumSetting<>("hud", "HUD", RecordingSettings.Hud.AS_RECORDED))
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final BooleanSetting audio = this.add(new BooleanSetting("audio", "Sound", true)).visibleWhen(this.advanced::get).section("Export");
   public final EnumSetting<RecordingSettings.AudioBitrate> audioBitrate = this.add(
         new EnumSetting<>("audioBitrate", "Sound bitrate", RecordingSettings.AudioBitrate.K192)
      )
      .visibleWhen(() -> this.advanced.get() && this.audio.get())
      .section("Export");
   public final SliderSetting otherVolume = this.add(new SliderSetting("otherVolume", "Other apps' volume", 100.0, 0.0, 200.0, 5.0).suffix("%"))
      .describe("How loud your other programs are in the video, in recordings that have their sound.")
      .visibleWhen(() -> this.exportAudio() && OtherSound.possible())
      .section("Export");
   public final SliderSetting speed = this.add(new SliderSetting("speed", "Speed", 1.0, 0.25, 4.0, 0.25).suffix("x"))
      .visibleWhen(this.advanced::get)
      .section("Export");
   public final BooleanSetting showProgress = this.add(new BooleanSetting("showProgress", "Show progress while exporting", true))
      .describe("How many percent are done, the speed and the time left, in the middle of the window. It is not part of the video.")
      .section("Export");
   public final TextSetting saveAsFolder = this.add(new TextSetting("saveAsFolder", "Save as folder", "", 1000)).visibleWhen(() -> false).section("Export");
   public static final int MAX_FPS = 4096;
   public static final int MAX_SAMPLES = 128;

   public RecordingSettings() {
      super("recording", "Recordings", "Recording and video export.");
   }

   public int outputFps() {
      return this.advanced.get() ? this.customFps.getInt() : this.frameRate.get().fps;
   }

   public RecordingSettings.Codec exportCodec() {
      return this.videoSize.get() == RecordingSettings.VideoSize.P4320 ? RecordingSettings.Codec.HEVC : this.codec.get();
   }

   public double exportSpeed() {
      return this.advanced.get() ? this.speed.get() : 1.0;
   }

   public List<Setting<?>> blurSettings() {
      return List.of(
         this.blur,
         this.blurMode,
         this.blurAmount,
         this.blurLength,
         this.blurFalloff,
         this.shutter,
         this.blurSamples,
         this.blendFps,
         this.weighting,
         this.falloffAmount,
         this.sharpFrame,
         this.blendSpace,
         this.moduleBlur,
         this.moduleStyle,
         this.moduleLength,
         this.moduleAmount,
         this.moduleTurning,
         this.moduleMoving,
         this.moduleLongest,
         this.moduleCentre,
         this.moduleCentreEdge,
         this.moduleQuality,
         this.moduleSharpHand
      );
   }

   private boolean ownBlur() {
      return moduleInVideos && this.moduleBlur.get() == RecordingSettings.ModuleBlur.OWN;
   }

   private boolean ownCameraBlur() {
      return this.ownBlur() && this.moduleStyle.get() == BlurStyle.CAMERA;
   }

   public MotionLook moduleLook(Supplier<MotionLook> played) {
      MotionLook look = switch ((RecordingSettings.ModuleBlur)this.moduleBlur.get()) {
         case OFF -> null;
         case GAME -> (MotionLook)played.get();
         case OWN -> new MotionLook(
            this.moduleStyle.get(),
            this.moduleLength.getInt() * 1000000L,
            this.moduleAmount.getFloat() / 100.0F,
            this.moduleTurning.get() / 100.0,
            this.moduleMoving.get() / 100.0,
            this.moduleLongest.getFloat(),
            this.moduleCentre.getFloat(),
            this.moduleCentreEdge.getFloat(),
            this.moduleQuality.get(),
            this.moduleSharpHand.get()
         );
      };
      return moduleInVideos && look != null && look.acts() ? look : null;
   }

   private boolean moduleChosen() {
      return moduleInVideos && this.moduleBlur.get() != RecordingSettings.ModuleBlur.OFF;
   }

   public boolean blursVideos() {
      return this.exportBlur().on() || this.moduleChosen();
   }

   public String blurCost() {
      return !this.exportBlur().on() && this.moduleChosen() ? "One render per frame, which the Motion Blur module blurs." : this.exportBlur().cost();
   }

   private boolean blurChosen() {
      return this.advanced.get() ? this.blurMode.get() != RecordingSettings.BlurMode.OFF : this.blur.get() != RecordingSettings.Blur.OFF;
   }

   public int exportSamples() {
      if (!this.advanced.get()) {
         return this.blur.get().samples;
      } else {
         switch ((RecordingSettings.BlurMode)this.blurMode.get()) {
            case MOTION_BLUR:
               return this.blurSamples.getInt();
            case FRAME_BLEND:
               return Math.max(1, Math.min(128, (int)Math.round(this.blendFps.get() / this.outputFps())));
            default:
               return 1;
         }
      }
   }

   public ExportBlur exportBlur() {
      int samples = this.exportSamples();
      if (samples <= 1) {
         return ExportBlur.NONE;
      } else {
         double amount = this.blurAmount.get() / 100.0;
         if (!this.advanced.get()) {
            return new ExportBlur(samples, this.blurLength.get() / 100.0, this.blurFalloff.get(), 1.0, amount, ExportBlur.Sharp.AUTO, false);
         } else {
            double length = this.blurMode.get() == RecordingSettings.BlurMode.MOTION_BLUR ? this.shutter.get() / 100.0 : 1.0;
            return new ExportBlur(
               samples,
               length,
               this.weighting.get(),
               this.falloffAmount.get() / 100.0,
               amount,
               this.sharpFrame.get(),
               this.blendSpace.get() == RecordingSettings.BlendSpace.LINEAR
            );
         }
      }
   }

   public double exportShutter() {
      return Math.min(1.0, this.exportBlur().length());
   }

   public boolean exportInterpolate() {
      return !this.advanced.get() || this.interpolate.get();
   }

   public long exportHitchNanos() {
      return (long)((this.advanced.get() ? this.hitch.get() : 250.0) * 1000000.0);
   }

   public boolean exportHudHidden() {
      return this.advanced.get() && this.hud.get() == RecordingSettings.Hud.HIDDEN;
   }

   public boolean exportAudio() {
      return !this.advanced.get() || this.audio.get();
   }

   public int exportBitrateKbps(int width, int height, int fps) {
      if (this.advanced.get()) {
         return (int)Math.round(this.bitrate.get() * 1000.0);
      } else {
         double pixels = (double)width * height / 2073600.0;
         double rate = fps <= 240 ? Math.pow(fps / 60.0, 0.75) : Math.pow(4.0, 0.75) * Math.sqrt(fps / 240.0);
         return (int)Math.max(1000L, Math.round(this.quality.get().mbps1080p60 * 1000 * pixels * rate));
      }
   }

   public static enum AudioBitrate {
      K128(128),
      K160(160),
      K192(192);

      public final int kbps;

      private AudioBitrate(int kbps) {
         this.kbps = kbps;
      }

      @Override
      public String toString() {
         return this.kbps + " kbit/s";
      }
   }

   public static enum BlendSpace {
      EDITOR("Like video editors"),
      LINEAR("Linear light");

      private final String label;

      private BlendSpace(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum Blur {
      OFF("Off", 1),
      X4("4x", 4),
      X8("8x", 8),
      X16("16x", 16),
      X20("20x", 20),
      X32("32x", 32);

      private final String label;
      public final int samples;

      private Blur(String label, int samples) {
         this.label = label;
         this.samples = samples;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum BlurMode {
      OFF("Off"),
      MOTION_BLUR("Motion blur"),
      FRAME_BLEND("Frame blend");

      private final String label;

      private BlurMode(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum Codec {
      H264("H.264"),
      HEVC("H.265");

      private final String label;

      private Codec(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum Encoder {
      AUTO("Hardware if available"),
      SOFTWARE("Software");

      private final String label;

      private Encoder(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum FrameRate {
      FPS30(30),
      FPS60(60),
      FPS120(120),
      FPS144(144),
      FPS240(240),
      FPS480(480),
      FPS960(960),
      FPS1920(1920),
      FPS3840(3840),
      FPS4096(4096);

      public final int fps;

      private FrameRate(int fps) {
         this.fps = fps;
      }

      @Override
      public String toString() {
         return Integer.toString(this.fps);
      }
   }

   public static enum Hud {
      AS_RECORDED("As recorded"),
      HIDDEN("Hidden");

      private final String label;

      private Hud(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum Mode {
      OFF("Off"),
      MANUAL("With a key"),
      ALWAYS("Every session");

      private final String label;

      private Mode(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum ModuleBlur {
      OFF("Off"),
      GAME("On, as in the game"),
      OWN("On, own settings");

      private final String label;

      private ModuleBlur(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum Quality {
      SMALL("Small", 12, 55),
      BALANCED("Balanced", 30, 70),
      HIGH("High", 60, 82),
      BEST("Best", 120, 92);

      private final String label;
      public final int mbps1080p60;
      public final int quality;

      private Quality(String label, int mbps1080p60, int quality) {
         this.label = label;
         this.mbps1080p60 = mbps1080p60;
         this.quality = quality;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum RateControl {
      QUALITY("Constant quality"),
      VBR("Variable bitrate"),
      CBR("Constant bitrate");

      private final String label;

      private RateControl(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum VideoSize {
      SCREEN("Screen"),
      P720("720p"),
      P1080("1080p"),
      P1440("1440p"),
      P2160("4K"),
      P4320("8K"),
      WINDOW("Window");

      private final String label;

      private VideoSize(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum Weighting {
      EQUAL("Equal"),
      SMOOTH("Smooth"),
      TRAIL("Trail");

      private final String label;

      private Weighting(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
