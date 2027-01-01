package dev.aetheris.mc189.shaders;

import dev.aetheris.arc.api.ArcShaders;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.mixin.arcterrain.ActiveRenderInfoAccessor;
import dev.aetheris.mc189.perf.mixin.arcterrain.EntityRendererFogAccessor;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.shaders.CustomUniforms;
import dev.aetheris.shaders.FrameLayout;
import dev.aetheris.shaders.KeptValues;
import dev.aetheris.shaders.PackConfig;
import dev.aetheris.shaders.StandardUniforms;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;

final class FrameUniforms implements CustomUniforms.Params {
   private final Map<String, double[]> values = new HashMap<>();
   private final FrameLayout layout;
   private final CustomUniforms custom;
   private final PackConfig cfg;
   private final int[] data;
   private final double[][] sources;
   private final FrameLayout.Entry[] entries;
   final PackClock clock = new PackClock();
   private final long startNanos = System.nanoTime();
   static volatile boolean benchFreeze;
   static volatile double benchClock = Double.NaN;
   private final KeptValues prev = new KeptValues();
   private final KeptValues found = new KeptValues();
   final float[] shadowProjection = new float[16];
   final float[] shadowModelView = new float[16];
   private static final double[] skySun = new double[3];
   private static final double[] skyMoon = new double[3];
   private static final double[] skyLight = new double[3];
   private static final double[] skyUp = new double[3];
   private static boolean skyKept;
   private final ShadersItems items;
   private static final boolean DUMP = Boolean.getBoolean("aetheris.shaders.dump");
   private static final double[] ZERO = new double[16];

   FrameUniforms(FrameLayout layout, CustomUniforms custom, PackConfig cfg, ShadersItems items) {
      this.items = items;
      this.layout = layout;
      this.custom = custom;
      this.cfg = cfg;
      this.data = new int[Math.max(4, layout.words())];
      List<FrameLayout.Entry> list = layout.entries();
      this.entries = list.toArray(new FrameLayout.Entry[0]);
      this.sources = new double[this.entries.length][];
   }

   int[] data() {
      return this.data;
   }

   int words() {
      return this.layout.words();
   }

   private double[] v(String name, int size) {
      double[] a = this.values.get(name);
      if (a == null) {
         a = new double[size];
         this.values.put(name, a);
      }

      return a;
   }

   private void set(String name, double x) {
      this.v(name, 1)[0] = x;
   }

   private void set(String name, double x, double y) {
      double[] a = this.v(name, 2);
      a[0] = x;
      a[1] = y;
   }

   private void set(String name, double x, double y, double z) {
      double[] a = this.v(name, 3);
      a[0] = x;
      a[1] = y;
      a[2] = z;
   }

   private void set(String name, double x, double y, double z, double w) {
      double[] a = this.v(name, 4);
      a[0] = x;
      a[1] = y;
      a[2] = z;
      a[3] = w;
   }

   private void setMatrix(String name, double[] m) {
      System.arraycopy(m, 0, this.v(name, 16), 0, 16);
   }

   @Override
   public double get(String name) {
      double[] a = this.values.get(name);
      if (a != null) {
         return a[0];
      } else {
         int dot = name.indexOf(46);
         if (dot < 0) {
            return Double.NaN;
         } else {
            double[] b = this.values.get(name.substring(0, dot));
            if (b == null) {
               return Double.NaN;
            } else {
               String rest = name.substring(dot + 1);
               if (b.length == 16) {
                  String[] cr = rest.split("\\.");
                  if (cr.length != 2) {
                     return Double.NaN;
                  } else {
                     try {
                        int c = Integer.parseInt(cr[0]);
                        int r = Integer.parseInt(cr[1]);
                        return c >= 0 && c < 4 && r >= 0 && r < 4 ? b[c * 4 + r] : Double.NaN;
                     } catch (NumberFormatException var9) {
                        return Double.NaN;
                     }
                  }
               } else {
                  int i = rest.length() == 1 ? "xyzw".indexOf(rest.charAt(0)) : -1;
                  if (i < 0 && rest.length() == 1) {
                     i = "rgba".indexOf(rest.charAt(0));
                  }

                  return i >= 0 && i < b.length ? b[i] : Double.NaN;
               }
            }
         }
      }
   }

   void update(Minecraft mc, float pt, int width, int height) {
      C_64041439 w = mc.f_26407825;
      C_42232651 e = mc.m_67314413();
      if (w != null && e != null) {
         ReplaySession replay = Replay.session();
         if (benchFreeze && this.clock.started()) {
            this.clock.frozen();
         } else if (replay != null) {
            this.clock.next(replay.effectNanos(), replay.run(), replay.export() != null);
         } else {
            this.clock.next(System.nanoTime() - this.startNanos, 0, false);
         }

         double frameTime = this.clock.frameTime;
         boolean first = this.clock.fresh;
         if (this.clock.again) {
            this.prev.set(this.found);
         } else {
            this.found.set(this.prev);
         }

         long worldTime = Features.AMBIENCE.timeIn(w);
         this.set("worldTime", (int)(worldTime % 24000L));
         this.set("worldDay", (int)(worldTime / 24000L));
         this.set("moonPhase", w.m_29794890());
         boolean fixed = benchFreeze && !Double.isNaN(benchClock);
         this.set("frameCounter", fixed ? 0.0 : this.clock.frame);
         this.set("frameTime", frameTime);
         this.set("frameTimeCounter", fixed ? benchClock : this.clock.counter());
         float celestial = w.m_15038091(pt);
         double sunAngle = celestial < 0.75F ? celestial + 0.25 : celestial - 0.75;
         this.set("sunAngle", sunAngle);
         this.set("shadowAngle", sunAngle < 0.5 ? sunAngle : sunAngle - 0.5);
         double rain = w.m_77661568(pt);
         this.set("rainStrength", StandardUniforms.unit(rain));
         this.set("thunderStrength", StandardUniforms.unit(w.m_10970845(pt)));
         this.set("wetness", this.prev.wetness(rain, first, frameTime, this.cfg));
         this.set("viewWidth", width);
         this.set("viewHeight", height);
         this.set("aspectRatio", height == 0 ? 1.0 : (double)width / height);
         this.set("near", 0.05);
         this.set("far", mc.f_58088711.f_97289845 * 16.0);
         double cx = this.prev.coordinate(0, e.f_09368719 + (e.f_78826675 - e.f_09368719) * pt);
         double cy = this.prev.coordinate(1, e.f_93723721 + (e.f_31030949 - e.f_93723721) * pt);
         double cz = this.prev.coordinate(2, e.f_84066837 + (e.f_97691941 - e.f_84066837) * pt);
         if (first) {
            this.prev.camera[0] = cx;
            this.prev.camera[1] = cy;
            this.prev.camera[2] = cz;
         }

         this.set("previousCameraPosition", this.prev.camera[0], this.prev.camera[1], this.prev.camera[2]);
         this.set("cameraPosition", cx, cy, cz);
         this.prev.camera[0] = cx;
         this.prev.camera[1] = cy;
         this.prev.camera[2] = cz;
         this.set("eyeAltitude", cy);
         double[] mv = KeptValues.matrix(read(ActiveRenderInfoAccessor.aetheris$modelview()), this.prev.modelView);
         double[] proj = KeptValues.matrix(read(ActiveRenderInfoAccessor.aetheris$projection()), this.prev.projection);
         if (first) {
            System.arraycopy(mv, 0, this.prev.modelView, 0, 16);
            System.arraycopy(proj, 0, this.prev.projection, 0, 16);
         }

         this.setMatrix("gbufferPreviousModelView", this.prev.modelView);
         this.setMatrix("gbufferPreviousProjection", this.prev.projection);
         this.setMatrix("gbufferModelView", mv);
         this.setMatrix("gbufferModelViewInverse", Mat.inverse(mv));
         this.setMatrix("gbufferProjection", proj);
         this.setMatrix("gbufferProjectionInverse", Mat.inverse(proj));
         System.arraycopy(mv, 0, this.prev.modelView, 0, 16);
         System.arraycopy(proj, 0, this.prev.projection, 0, 16);
         boolean surface = w.f_00524883.m_30674582();
         if (surface || !skyKept) {
            skyKept = surface;
            double[] sky = Mat.mul(mv, Mat.rotate(-90.0, 0.0, 1.0, 0.0));
            sky = Mat.mul(sky, Mat.rotate(this.cfg.sunPathRotation, 0.0, 0.0, 1.0));
            sky = Mat.mul(sky, Mat.rotate(celestial * 360.0, 1.0, 0.0, 0.0));
            double[] sun = Mat.transformDir(sky, 0.0, 100.0, 0.0);
            double[] moon = Mat.transformDir(sky, 0.0, -100.0, 0.0);
            System.arraycopy(sun, 0, skySun, 0, 3);
            System.arraycopy(moon, 0, skyMoon, 0, 3);
            System.arraycopy(sunAngle <= 0.5 ? sun : moon, 0, skyLight, 0, 3);
            System.arraycopy(Mat.transformDir(mv, 0.0, 100.0, 0.0), 0, skyUp, 0, 3);
         }

         this.set("sunPosition", skySun[0], skySun[1], skySun[2]);
         this.set("moonPosition", skyMoon[0], skyMoon[1], skyMoon[2]);
         this.set("shadowLightPosition", skyLight[0], skyLight[1], skyLight[2]);
         this.set("upPosition", skyUp[0], skyUp[1], skyUp[2]);
         boolean perspective = this.cfg.shadowMapFov > 0.0F;
         double[] sp = perspective
            ? Mat.perspective(this.cfg.shadowMapFov, 1.0, 0.05, 256.0)
            : Mat.ortho(-this.cfg.shadowDistance, this.cfg.shadowDistance, -this.cfg.shadowDistance, this.cfg.shadowDistance, 0.05, 256.0);
         double[] smv = Mat.mul(Mat.translate(0.0, 0.0, -100.0), Mat.rotate(90.0, 1.0, 0.0, 0.0));
         double angle = celestial * -360.0;
         smv = Mat.mul(smv, Mat.rotate(sunAngle <= 0.5 ? angle : angle + 180.0, 0.0, 0.0, 1.0));
         smv = Mat.mul(smv, Mat.rotate(this.cfg.sunPathRotation, 1.0, 0.0, 0.0));
         double interval = this.cfg.shadowIntervalSize;
         if (interval > 0.0 && !perspective) {
            smv = Mat.mul(smv, Mat.translate(cx % interval - interval / 2.0, cy % interval - interval / 2.0, cz % interval - interval / 2.0));
         }

         this.setMatrix("shadowProjection", sp);
         this.setMatrix("shadowProjectionInverse", Mat.inverse(sp));
         this.setMatrix("shadowModelView", smv);
         this.setMatrix("shadowModelViewInverse", Mat.inverse(smv));

         for (int i = 0; i < 16; i++) {
            this.shadowProjection[i] = (float)sp[i];
            this.shadowModelView[i] = (float)smv[i];
         }

         EntityRendererFogAccessor fog = (EntityRendererFogAccessor)mc.f_19113424;
         this.set(
            "fogColor",
            StandardUniforms.unit(fog.aetheris$fogRed()),
            StandardUniforms.unit(fog.aetheris$fogGreen()),
            StandardUniforms.unit(fog.aetheris$fogBlue())
         );
         C_94584382 skyColor = w.m_22745506(e, pt);
         this.set(
            "skyColor", StandardUniforms.unit(skyColor.f_96140729), StandardUniforms.unit(skyColor.f_95060918), StandardUniforms.unit(skyColor.f_88390642)
         );
         C_32594356 eye = new C_32594356(cx, cy + e.m_75246573(), cz);
         int light2 = w.m_72193523(eye, 0);
         int bx = light2 & 65535;
         int by = light2 >> 16 & 65535;
         this.set("eyeBrightness", bx, by);
         this.prev.eyeLight(bx, by, first, frameTime, this.cfg);
         this.set("eyeBrightnessSmooth", Math.round(this.prev.eyeBlockLight), Math.round(this.prev.eyeSkyLight));
         this.set("isEyeInWater", e.m_52586232(C_89604096.f_99458234) ? 1.0 : (e.m_52586232(C_89604096.f_70482856) ? 2.0 : 0.0));
         double nightVision = 0.0;
         double blindness = 0.0;
         if (e instanceof C_74425583 l) {
            C_30281404 nv = l.m_71815087(C_26934808.f_03016022);
            if (nv != null) {
               int d = nv.m_58936292();
               nightVision = d > 200 ? 1.0 : 0.7 + Math.sin((d - pt) * Math.PI * 0.2) * 0.3;
            }

            C_30281404 bl = l.m_71815087(C_26934808.f_80991810);
            if (bl != null) {
               blindness = Math.min(1.0, bl.m_58936292() / 20.0);
            }
         }

         this.set("nightVision", nightVision);
         this.set("blindness", StandardUniforms.unit(blindness));
         this.set("screenBrightness", mc.f_58088711.f_38408446);
         this.set("hideGUI", mc.f_58088711.f_06955029 ? 1.0 : 0.0);
         ArcShaders arc = ArcFrame.shaders();
         this.set("centerDepthSmooth", this.prev.centerDepth(arc != null ? arc.centerDepth() : Double.NaN, first, frameTime, this.cfg));
         this.set("playerMood", 0.0);
         this.set("darknessFactor", 0.0);
         this.set("darknessLightFactor", 0.0);
         this.set("bossBattle", 0.0);
         this.set("fogShape", 0.0);
         this.set("aet_DepthRange.near", 0.0);
         this.set("aet_DepthRange.far", 1.0);
         this.set("aet_DepthRange.diff", 1.0);
         int held = 0;
         int heldId = -1;
         if (mc.f_28396371 != null) {
            C_88708284 s = mc.f_28396371.m_68650840();
            if (s != null && s.m_23235460() != null) {
               C_81592558 b = C_81592558.m_39854697(s.m_23235460());
               held = b == null ? 0 : b.m_27425159();
            }

            heldId = this.items.id(s);
         }

         this.set("heldItemId", heldId);
         this.set("heldItemId2", -1.0);
         this.set("heldBlockLightValue", held);
         this.set("heldBlockLightValue2", 0.0);
         C_83717615 atlas = mc.m_62864302();
         this.set("atlasSize", ShadersAtlas.width(atlas), ShadersAtlas.height(atlas));
         this.set("terrainTextureSize", ShadersAtlas.width(atlas), ShadersAtlas.height(atlas));
         this.set("terrainIconSize", 16.0);
         C_28105876 biome = w.m_25174963(eye);
         this.set("biome", biome == null ? 0.0 : biome.f_37435859);
         this.set("biome_category", 0.0);
         this.set("biome_precipitation", biome == null ? 0.0 : (biome.m_38014392() ? 2.0 : (biome.m_07177229() ? 1.0 : 0.0)));
         this.set("temperature", biome == null ? 0.0 : biome.m_72889265(eye));
         this.set("rainfall", biome == null ? 0.0 : biome.m_01072171());
         boolean living = e instanceof C_74425583;
         this.set("is_alive", e.m_48190713() ? 1.0 : 0.0);
         this.set("is_burning", e.m_52552341() ? 1.0 : 0.0);
         this.set("is_child", living && ((C_74425583)e).m_44255174() ? 1.0 : 0.0);
         this.set("is_glowing", 0.0);
         this.set("is_hurt", living && ((C_74425583)e).f_51635995 > 0 ? 1.0 : 0.0);
         this.set("is_in_lava", e.m_16897760() ? 1.0 : 0.0);
         this.set("is_in_water", e.m_26067036() ? 1.0 : 0.0);
         this.set("is_invisible", e.m_69151229() ? 1.0 : 0.0);
         this.set("is_on_ground", e.f_47825615 ? 1.0 : 0.0);
         this.set("is_ridden", e.f_31600557 != null ? 1.0 : 0.0);
         this.set("is_riding", e.m_38054694() ? 1.0 : 0.0);
         this.set("is_sneaking", e.m_40164672() ? 1.0 : 0.0);
         this.set("is_sprinting", e.m_27780286() ? 1.0 : 0.0);
         this.set("is_wet", e.m_48886985() ? 1.0 : 0.0);
         if (first) {
            this.custom.reset();
         }

         this.custom.update(this, this.clock.seconds);
         this.fill();
         if (DUMP && this.clock.frame == 299) {
            this.dump();
         }
      }
   }

   private void dump() {
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < this.entries.length; i++) {
         FrameLayout.Entry e = this.entries[i];
         sb.append(e.offset).append(' ').append(e.type).append(' ').append(e.name).append(" =");
         int base = e.offset >> 2;

         for (int k = 0; k < e.words; k++) {
            int w = this.data[base + k];
            sb.append(' ').append(e.integer ? String.valueOf(w) : String.valueOf(Float.intBitsToFloat(w)));
         }

         sb.append('\n');
      }

      try {
         Files.write(Shaders.folder().resolve("frame-uniforms.txt"), sb.toString().getBytes(StandardCharsets.UTF_8));
      } catch (IOException var7) {
      }
   }

   private void fill() {
      int[] d = this.data;

      for (int i = 0; i < this.entries.length; i++) {
         FrameLayout.Entry e = this.entries[i];
         double[] src = this.sources[i];
         if (src == null) {
            src = this.resolve(i);
         }

         int base = e.offset >> 2;
         if (!e.matrix()) {
            int n = e.words;

            for (int k = 0; k < n; k++) {
               double x = k < src.length ? src[k] : 0.0;
               d[base + k] = e.integer ? (int)Math.round(x) : Float.floatToRawIntBits((float)x);
            }
         } else {
            int n = e.components();

            for (int c = 0; c < n; c++) {
               for (int r = 0; r < n; r++) {
                  d[base + c * 4 + r] = Float.floatToRawIntBits((float)(src.length == 16 ? src[c * 4 + r] : 0.0));
               }
            }
         }
      }
   }

   private double[] resolve(int i) {
      FrameLayout.Entry e = this.entries[i];
      CustomUniforms.Uniform u = this.custom.get(e.name);
      double[] src = u != null && u.uniform ? u.value : this.values.get(e.name);
      if (src == null) {
         return e.fallback != null ? e.fallback : ZERO;
      } else {
         this.sources[i] = src;
         return src;
      }
   }

   private static double[] read(FloatBuffer b) {
      double[] m = new double[16];

      for (int i = 0; i < 16; i++) {
         m[i] = b.get(i);
      }

      return m;
   }
}
