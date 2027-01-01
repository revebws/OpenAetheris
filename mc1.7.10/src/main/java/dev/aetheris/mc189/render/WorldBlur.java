package dev.aetheris.mc189.render;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.mixin.ActiveRenderInfoViewAccessor;
import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.render.blur.BlurQuality;
import dev.aetheris.render.blur.BlurStyle;
import dev.aetheris.render.blur.BlurTime;
import dev.aetheris.render.blur.CameraPath;
import dev.aetheris.render.blur.FrameMix;
import dev.aetheris.render.blur.MotionLook;
import dev.aetheris.render.blur.Reprojection;
import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.BufferUtils;

public final class WorldBlur {
   private static final float SHORTEST = 0.75F;
   private static final double NEAR = 1.5;
   private static final float[] NONE = new float[16];
   private static final CameraPath path = new CameraPath();
   private static final FrameMix mix = new FrameMix();
   private static boolean running;
   private static BlurStyle style;
   private static MotionLook look;
   private static long video;
   private static long known;
   private static String told;
   private static boolean afterHand;
   private static final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
   private static final float[] shaken = new float[16];
   private static boolean shakenKnown;
   private static final float[] projection = new float[16];
   private static final float[] view = new float[16];
   private static final float[] seen = new float[16];
   private static final double[] steady = new double[16];
   private static final float[] before = new float[16];
   private static final float[] still = new float[16];
   private static final double[] viewThen = new double[16];
   private static final double[] way = new double[3];
   public static long motions;
   public static long means;
   public static long starts;
   public static long captured;
   public static int lastSamples;
   public static float lastWay;
   public static float longestWay;

   private WorldBlur() {
   }

   public static void beforeHand(Minecraft mc, float partialTicks) {
      afterHand = false;
      BlurTime time = Replay.blurTime();
      if (time == null || time.look() == null || time.counts()) {
         look = time != null ? time.look() : (Features.MOTION_BLUR.isEnabled() ? Features.MOTION_BLUR.look() : null);
         if (look != null && look.acts() && wanted(mc, time != null)) {
            long now = time == null ? System.nanoTime() : time.now();
            double pace = time == null ? 1.0 : time.pace();
            known = time == null ? 0L : time.known();
            path.pace(pace);
            mix.pace(pace);
            C_42232651 e = mc.getRenderViewEntity();
            BlurStyle s = look.style();
            boolean cut = path.scene(mc.f_26407825, e, mc.f_58088711.f_33865429, RenderScale.worldWidth(mc), RenderScale.worldHeight(mc));
            long of = time == null ? 0L : time.video();
            if (cut || !running || style != s || video != of) {
               path.cut();
               mix.cut();
               running = true;
               style = s;
               video = of;
            }

            FloatBuffer p = ActiveRenderInfoViewAccessor.aetheris$viewProjection();
            FloatBuffer m = ActiveRenderInfoViewAccessor.aetheris$viewModelview();

            for (int i = 0; i < 16; i++) {
               projection[i] = p.get(i);
               view[i] = m.get(i);
            }

            if (!shakenKnown) {
               identity(shaken);
            }

            shakenKnown = false;
            Reprojection.steady(projection, view, shaken, seen, steady);
            path.add(
               now,
               steady,
               e.f_09368719 + (e.f_78826675 - e.f_09368719) * partialTicks,
               e.f_93723721 + (e.f_31030949 - e.f_93723721) * partialTicks,
               e.f_84066837 + (e.f_97691941 - e.f_84066837) * partialTicks,
               e.m_00612634(),
               e.f_41909716
            );
            if (!path.known()) {
               mix.cut();
            }

            long length = Math.round(look.lengthNs() * pace);
            if (s == BlurStyle.CAMERA) {
               camera(mc, e, partialTicks, length, -0.5F, 0.5F, look.amount());
            } else {
               mix.frame(now, length, s == BlurStyle.TRAIL);
               boolean shows = mix.add || look.amount() < 1.0F || look.centre() > 0.0F;
               camera(mc, e, partialTicks, shows ? Math.min(mix.way, length) : 0L, 0.0F, 1.0F, 1.0F);
               if (look.sharpHand()) {
                  mean(mc);
               } else {
                  afterHand = true;
               }
            }
         } else {
            stop();
         }
      }
   }

   public static void beforeOrient() {
      if (running || Features.MOTION_BLUR.isEnabled() || Replay.blurTime() != null) {
         if (!MatrixMirror.fill(2982, matrix)) {
            GlStateManager.getFloat(2982, matrix);
         }

         for (int i = 0; i < 16; i++) {
            shaken[i] = matrix.get(i);
         }

         shakenKnown = true;
      }
   }

   public static void teleported(Minecraft mc) {
      if (running && mc.f_28396371 != null) {
         path.moved(mc.f_28396371.f_41909716);
      }
   }

   private static void identity(float[] m) {
      for (int i = 0; i < 16; i++) {
         m[i] = i % 5 == 0 ? 1.0F : 0.0F;
      }
   }

   static void afterWorld(Minecraft mc) {
      if (afterHand) {
         afterHand = false;
         mean(mc);
      }
   }

   private static boolean wanted(Minecraft mc, boolean video) {
      if (mc.f_26407825 != null && mc.getRenderViewEntity() != null && !mc.f_58088711.f_20573908) {
         String pack = Shaders.blursMotion();
         if (pack != null) {
            if (!video) {
               tell(mc, pack);
            }

            return false;
         } else if (Replay.active()) {
            return true;
         } else {
            C_85740840 s = mc.f_70816363;
            return (s == null || s instanceof C_63704535) && !(s instanceof HudEditorScreen);
         }
      } else {
         return false;
      }
   }

   private static void tell(Minecraft mc, String pack) {
      if (!pack.equals(told) && mc.f_70816363 == null && mc.f_28235293 != null) {
         told = pack;
         C_69136080 line = new C_69136080("The shader pack blurs motion itself, so Motion Blur is paused. Turn that option of the pack off to use the module.");
         line.m_07293437().m_28212849(C_49122968.f_33915063);
         mc.f_28235293.m_20387035().m_01836522(line);
      }
   }

   private static void stop() {
      if (running) {
         running = false;
         path.scene(null, null, 0, 0, 0);
         path.cut();
         mix.cut();
         if (!CompatRecorder.full()) {
            MotionBlurGl.release();
         }
      }
   }

   private static void mean(Minecraft mc) {
      int w = RenderScale.worldWidth(mc);
      int h = RenderScale.worldHeight(mc);
      boolean scaled = w != mc.f_31800787 || h != mc.f_74192110;
      float unit = h / 100.0F;
      float centre = look.centre() * unit;
      float edge = centre > 0.0F ? look.centreEdge() * unit : 0.0F;
      boolean done = CompatRecorder.full()
         ? CompatRecorder.frames(mix, look.amount(), centre, edge, scaled ? w : 0, scaled ? h : 0)
         : MotionBlurGl.frames(mc, mix, look.amount(), centre, edge, scaled ? w : 0, scaled ? h : 0);
      if (done) {
         means++;
         captured = captured + (Replay.capturing() ? 1L : 0L);
         starts = starts + (mix.fresh ? 1L : 0L);
      } else {
         mix.cut();
      }
   }

   private static void camera(Minecraft mc, C_42232651 e, float partialTicks, long span, float begin, float end, float amount) {
      int w = RenderScale.worldWidth(mc);
      int h = RenderScale.worldHeight(mc);
      boolean scaled = w != mc.f_31800787 || h != mc.f_74192110;
      float longest = look.longest() * h / 100.0F;
      int samples = 0;
      if (span > 0L && path.earlier(span, look.turning(), look.moving(), known, viewThen, way)) {
         Reprojection.between(seen, viewThen, path.view(), way[0], way[1], way[2], before);
         float pixels = Math.min(longest, Reprojection.longestWay(before, projection, 1.5, w, h));
         lastWay = pixels;
         longestWay = Math.max(longestWay, pixels);
         if (pixels >= 0.75F) {
            samples = moments(look.quality(), pixels * (end - begin));
            follow(mc, e, partialTicks);
         }
      }

      lastSamples = samples;
      float unit = h / 100.0F;
      boolean own = look.style() == BlurStyle.CAMERA;
      float centre = own ? look.centre() * unit : 0.0F;
      float edge = centre > 0.0F ? look.centreEdge() * unit : 0.0F;
      boolean done = CompatRecorder.full()
         ? CompatRecorder.motion(before, still, begin, end, longest, amount, centre, edge, samples, scaled ? w : 0, scaled ? h : 0)
         : MotionBlurGl.motion(mc, before, still, begin, end, longest, amount, centre, edge, samples, scaled ? w : 0, scaled ? h : 0);
      if (done && samples > 0) {
         motions++;
         captured = captured + (Replay.capturing() ? 1L : 0L);
      }
   }

   private static int moments(BlurQuality quality, float pixels) {
      float step = quality == BlurQuality.LOW ? 6.0F : (quality == BlurQuality.HIGH ? 1.0F : 2.5F);
      int most = quality == BlurQuality.LOW ? 5 : (quality == BlurQuality.HIGH ? 16 : 8);
      return Math.max(3, Math.min(most, (int)Math.ceil(Math.sqrt(pixels / step))));
   }

   private static void follow(Minecraft mc, C_42232651 e, float partialTicks) {
      boolean self = mc.f_58088711.f_33865429 != 0;
      C_42232651 ridden = e.f_03824457;
      if (!self && ridden == null) {
         System.arraycopy(NONE, 0, still, 0, 16);
      } else {
         double side = self ? e.f_89295741 / 2.0F + 0.6 : 0.0;
         double feet = -Game.overFeet(e);
         double low = feet + 0.03;
         double high = self ? feet + e.f_80245663 + 0.35 : feet + 0.03;
         if (ridden != null) {
            side = Math.max(side, ridden.f_89295741 / 2.0F + 0.3);
            double y = ridden.f_93723721
               + (ridden.f_31030949 - ridden.f_93723721) * partialTicks
               - (e.f_93723721 + (e.f_31030949 - e.f_93723721) * partialTicks);
            low = Math.min(low, y + 0.03);
            high = Math.max(high, y + ridden.f_80245663 + 0.1);
         }

         Reprojection.box(seen, path.view(), -side, low, -side, side, high, side, still);
      }
   }

   public static void resetForTest() {
      stop();
      clearForTest();
   }

   public static void clearForTest() {
      starts = 0L;
      means = 0L;
      motions = 0L;
      lastSamples = 0;
      longestWay = 0.0F;
      lastWay = 0.0F;
   }
}
