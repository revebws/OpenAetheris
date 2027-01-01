package dev.aetheris.replay;

import dev.aetheris.core.RecordingSettings;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class VideoFiles {
   private VideoFiles() {
   }

   public static File newVideo(File dir, String base, Date now, File last) {
      String name = base + " " + new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(now);
      File out = new File(dir, name + ".mp4");

      for (int i = 2; out.exists() || out.equals(last); i++) {
         out = new File(dir, name + "_" + i + ".mp4");
      }

      return out;
   }

   public static File named(File chosen) {
      String name = chosen.getName();
      return name.toLowerCase(Locale.ROOT).endsWith(".mp4") ? chosen : new File(chosen.getParentFile(), name + ".mp4");
   }

   public static String fileName(String name, String fallback) {
      String s = name.replaceAll("§.", "").replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
      if (s.length() > 80) {
         s = s.substring(0, Character.isHighSurrogate(s.charAt(79)) ? 79 : 80).trim();
      }

      return s.isEmpty() ? fallback : s;
   }

   public static VideoEncoder.Config config(RecordingSettings s, File out) {
      VideoEncoder.Config c = new VideoEncoder.Config();
      c.out = out;
      c.fps = s.outputFps();
      c.codec = s.exportCodec() == RecordingSettings.Codec.HEVC ? "hevc" : "h264";
      c.hardware = s.encoder.get() == RecordingSettings.Encoder.AUTO;
      if (s.advanced.get()) {
         switch ((RecordingSettings.RateControl)s.rateControl.get()) {
            case VBR:
               c.rateControl = "vbr";
               break;
            case CBR:
               c.rateControl = "cbr";
               break;
            default:
               c.rateControl = "quality";
         }

         c.quality = s.qualityValue.getInt();
         c.keyframeFrames = Math.max(1, (int)Math.round(s.keyframes.get() * c.fps));
         c.audioKbps = s.audioBitrate.get().kbps;
      } else {
         c.rateControl = "vbr";
         c.quality = s.quality.get().quality;
         c.keyframeFrames = Math.max(1, 2 * c.fps);
         c.audioKbps = 192;
      }

      c.audio = s.exportAudio();
      ExportBlur blur = s.exportBlur();
      c.samples = blur.samples();
      c.weights = blur.weights();
      c.linearBlend = blur.linear();
      return c;
   }
}
