package dev.aetheris.mc189.arc;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.RendererChoice;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.RendererCheck;
import dev.aetheris.render.DisplayInfo;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public final class RendererStatus {
   static final String DRIVER_GONE = "The graphics driver stopped answering and did not come back for a minute, so the game had to close: please start it again.";
   private static boolean reported;
   private static String effective = "opengl";
   private static String reason = "default";
   private static DisplayInfo display;
   private static String rates = frameLine(0L, 0L, true);
   private static String stage;

   private RendererStatus() {
   }

   public static String frameLine(long frames, long presents, boolean markers) {
      return "Aetheris: " + frames + " fps rendered (GPU " + (markers ? "marker" : "fence") + "), " + presents + " presents/s";
   }

   static void updateRates(long frames, long presents) {
      rates = frameLine(frames, presents, true);
   }

   public static String frameLine() {
      return rates;
   }

   static void describeDevice(String description, boolean vulkan) {
      display = DisplayInfo.resolve(description, vulkan, GL11.glGetString(7936), GL11.glGetString(7937));
   }

   public static String displayProperty(int property) {
      if (!ArcFrame.full()) {
         return GL11.glGetString(property);
      } else {
         return switch (property) {
            case 7936 -> display.vendor();
            case 7937 -> display.adapter();
            case 7938 -> display.version();
            default -> throw new IllegalArgumentException("Unknown debug display property");
         };
      }
   }

   static String requested() {
      if (Opt.arcFullAsked()) {
         return Opt.vulkanFullAsked() ? "vulkan" : (Opt.autoAsked() ? "auto" : (Opt.d3d12Asked() ? "d3d12" : "d3d11"));
      } else {
         String r = System.getProperty("aetheris.renderer", "").trim();
         return r.isEmpty() ? "opengl" : r.toLowerCase(Locale.ROOT);
      }
   }

   public static RendererChoice.Renderer running() {
      RendererChoice.Renderer r = ArcFrame.full() ? RendererChoice.Renderer.byFlag(ArcFrame.rendererName()) : null;
      return r == null ? RendererChoice.Renderer.OPENGL : r;
   }

   public static String whyNot() {
      return reason.startsWith("fallback: ") ? reason.substring("fallback: ".length()) : null;
   }

   public static void report(Minecraft mc) {
      if (!reported) {
         reported = true;
         String req = requested();
         String early = RendererCheck.arcUnavailable();
         if (ArcFrame.full()) {
            effective = ArcFrame.rendererName();
            reason = !req.equals(effective) && !"auto".equals(req) ? "fallback: " + RendererCheck.withoutD3d12() : "ok";
         } else if (Opt.arcFullAsked()) {
            effective = "opengl";
            if (early != null) {
               stage = "start-up check";
               reason = "fallback: " + early;
            } else {
               stage = "window";
               String why = ArcFrame.fallbackReason();
               reason = "fallback: " + (why != null ? why : req + " renderer unavailable");
            }
         } else if ("opengl".equals(req)) {
            effective = "opengl";
            reason = "default";
         } else {
            effective = req;
            reason = "development mode";
         }

         AetherisClient.LOGGER
            .info(
               "[renderer] requested={} effective={} reason={}{} | OpenGL on {}{}",
               req,
               effective,
               reason,
               stage == null ? "" : " stage=" + stage,
               glRenderer(),
               RendererCheck.openGlWarm()
            );
         write(mc, req, null);
      }
   }

   private static String glRenderer() {
      try {
         String r = GL11.glGetString(7937);
         return r == null ? "unknown" : r;
      } catch (Throwable var1) {
         return "unknown";
      }
   }

   static void failedMidGame(Minecraft mc, String why) {
      effective = ArcFrame.rendererName();
      reason = "failed: " + why;
      write(mc, requested(), why);
   }

   static JsonObject record(String req, String effective, String reason, String stage, String failure) {
      JsonObject o = new JsonObject();
      o.addProperty("requested", req);
      o.addProperty("effective", effective);
      o.addProperty("reason", reason);
      o.addProperty(
         "fallback",
         "auto".equals(req) ? "opengl".equals(effective) : ("d3d11".equals(req) || "d3d12".equals(req) || "vulkan".equals(req)) && !req.equals(effective)
      );
      if (stage != null) {
         o.addProperty("stage", stage);
      }

      if (failure != null) {
         o.addProperty("failed", failure);
      }

      o.addProperty("version", AetherisClient.VERSION);
      o.addProperty("time", OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
      return o;
   }

   private static void write(Minecraft mc, String req, String failure) {
      JsonObject o = record(req, effective, reason, stage, failure);
      File dir = new File(mc.f_25803373, "aetheris");

      try {
         Files.createDirectories(dir.toPath());
         File tmp = new File(dir, "renderer.json.tmp");
         Files.write(tmp.toPath(), new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)o).getBytes(StandardCharsets.UTF_8));
         Files.move(tmp.toPath(), new File(dir, "renderer.json").toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (RuntimeException | IOException var6) {
         AetherisClient.LOGGER.warn("[renderer] could not write renderer.json: {}", var6.toString());
      }
   }
}
