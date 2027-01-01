package dev.aetheris.mc189.replay;

import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.render.blur.BlurTime;
import dev.aetheris.render.blur.MotionLook;
import dev.aetheris.replay.ExportBlur;
import dev.aetheris.replay.FrameBlend;
import dev.aetheris.replay.PreviewTimes;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_93187338;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class BlurPreview {
   private static final int LEAD = 30;
   private static final int MOST_LEADS = 24;
   private static final long MAX_WAIT_NANOS = 5000000000L;
   private final Minecraft mc = Minecraft.m_20213497();
   private final ReplaySession session;
   private final RecordingSettings settings;
   private final Runnable over;
   private final long at;
   private final ArcFrame.FrameSink sink = new ArcFrame.FrameSink() {
      @Override
      public void frame(byte[] rgba, int width, int height) {
         BlurPreview.this.add(rgba, width, height, false);
      }

      @Override
      public void notRendered() {
         BlurPreview.this.capturing = false;
      }

      @Override
      public void taken() {
         if (BlurPreview.this.capturing) {
            BlurPreview.this.over.run();
         }
      }
   };
   private ExportBlur blur;
   private double frameNanos;
   private int width;
   private int height;
   private PreviewTimes times;
   private MotionLook look;
   private int leads;
   private long leadStep;
   private long known;
   private long past;
   private boolean leading;
   private int led;
   private boolean bare;
   private float[] weights;
   private boolean working;
   private boolean capturing;
   private int render;
   private int lead;
   private long waited;
   private FrameBlend sum;
   private byte[] sharp;
   private BlurPreview.Picture picture;
   private ByteBuffer glBuffer;

   BlurPreview(ReplaySession session, RecordingSettings settings, long at, Runnable over) {
      this.session = session;
      this.settings = settings;
      this.at = at;
      this.over = over;
   }

   public BlurPreview.Picture picture() {
      return this.picture;
   }

   public boolean working() {
      return this.working;
   }

   public boolean capturing() {
      return this.capturing;
   }

   public long from() {
      return this.times.begin() - this.session.index.start();
   }

   public boolean cut() {
      return this.times != null && this.times.renders() < this.blur.images();
   }

   public void close() {
      this.rest();
      this.capturing = false;
      this.session.previewEnds(this, this.at);
   }

   long beforeFrame() {
      this.capturing = false;
      this.bare = false;
      this.led = this.led + (this.leading ? 1 : 0);
      this.leading = false;
      if (!this.working
         && (
            this.blur == null
               || !this.blur.equals(this.settings.exportBlur())
               || this.frameNanos != this.frameNanos()
               || !Objects.equals(this.look, this.look())
               || this.width != this.mc.f_31800787
               || this.height != this.mc.f_74192110
         )) {
         this.begin();
      }

      if (!this.working) {
         return this.times.at(0);
      } else {
         if (this.render == 0) {
            if (!this.session.packsReady() || Shaders.pending()) {
               this.lead = 30;
               return this.times.at(0);
            }

            if (this.lead > 0) {
               this.lead--;
               return this.times.at(0);
            }
         }

         if (this.led < this.leads) {
            this.leading = true;
            return this.times.begin() - (this.leads - this.led) * this.leadStep;
         } else {
            this.capturing = true;
            this.bare = this.look != null && this.sharp == null;
            return this.times.at(this.render);
         }
      }
   }

   private MotionLook look() {
      return this.settings.moduleLook(Features.MOTION_BLUR::look);
   }

   BlurTime blurTime() {
      long now = this.leading ? this.times.begin() - (this.leads - this.led) * this.leadStep : this.times.at(this.render);
      return new BlurTime(this.look, this.past, now, this.settings.exportSpeed(), this.known, this.leading || this.capturing && !this.bare);
   }

   void beforeTerrain(C_93187338 camera, float partialTicks) {
      long may = Math.min(250000000L, 5000000000L - this.waited);
      if ((this.capturing || this.leading) && may > 0L) {
         long begin = System.nanoTime();
         boolean whole = WholeTerrain.await(this.mc, camera, partialTicks, this.render == 0 && Shaders.active(), may);
         this.waited = this.waited + (System.nanoTime() - begin);
         whole |= this.waited >= 5000000000L;
         this.capturing &= whole;
         this.leading &= whole;
      }
   }

   private double frameNanos() {
      return this.settings.exportSpeed() * 1.0E9 / this.settings.outputFps();
   }

   private void begin() {
      this.blur = this.settings.exportBlur();
      this.frameNanos = this.frameNanos();
      this.width = this.mc.f_31800787;
      this.height = this.mc.f_74192110;
      long[] tick = this.session.appliedTick();
      this.look = this.look();
      this.past = BlurTime.another();
      this.led = this.leads = 0;
      this.known = 0L;
      if (this.look != null) {
         this.known = Math.min(Math.round(Math.max(this.look.reachNs() * this.settings.exportSpeed(), 1.6E7)), (tick[1] - tick[0]) / 2L);
         this.leadStep = Math.max(
            Math.min(Math.round((this.blur.on() ? this.blur.gap() : 1.0) * this.frameNanos), this.known / 2L), Math.max(1L, this.known / 24L)
         );
         this.leads = (int)(this.known / this.leadStep);
      }

      this.times = PreviewTimes.of(
         this.at, Math.round(this.blur.gap() * this.frameNanos), this.blur.images(), tick[0] + this.known, tick[1], this.session.index.end()
      );
      this.weights = this.blur.on() ? Arrays.copyOf(this.blur.weights(), this.times.renders()) : new float[]{1.0F};
      this.render = 0;
      this.sum = null;
      this.sharp = null;
      this.lead = Shaders.active() ? 30 : 0;
      this.waited = 0L;
      if (!this.working) {
         this.working = true;
         if (ArcFrame.full()) {
            ArcFrame.frameSink(this.sink);
         }
      }
   }

   private void rest() {
      if (this.working) {
         this.working = false;
         this.sum = null;
         if (ArcFrame.full()) {
            ArcFrame.frameSink(null);
         }
      }
   }

   private void add(byte[] rgba, int w, int h, boolean bottomUp) {
      if (this.capturing) {
         this.capturing = false;
         if (this.bare) {
            this.sharp = FrameBlend.upright(rgba, w, h, bottomUp);
         } else {
            if (this.sum == null) {
               this.sum = new FrameBlend(w, h, this.weights, this.blur.linear());
               this.sharp = this.sharp != null ? this.sharp : FrameBlend.upright(rgba, w, h, bottomUp);
            } else if (w != this.sum.width || h != this.sum.height) {
               this.begin();
               return;
            }

            this.sum.add(rgba, bottomUp);
            this.render++;
            if (this.sum.complete()) {
               this.picture = new BlurPreview.Picture(this.sum.result(), this.sharp, w, h);
               this.rest();
            }
         }
      }
   }

   void endGl() {
      if (!ArcFrame.full() && this.capturing) {
         C_06196994 fb = this.mc.m_17688331();
         boolean fbo = C_16155876.m_16091954() && fb != null;
         int w = fbo ? fb.f_18064323 : this.mc.f_31800787;
         int h = fbo ? fb.f_76989541 : this.mc.f_74192110;
         int bytes = w * h * 4;
         if (this.glBuffer == null || this.glBuffer.capacity() != bytes) {
            this.glBuffer = BufferUtils.createByteBuffer(bytes);
         }

         this.glBuffer.clear();
         if (fbo) {
            C_16155876.m_06725793(C_16155876.f_84571442, fb.f_51909452);
         }

         GL11.glPixelStorei(3333, 1);
         GL11.glReadPixels(0, 0, w, h, 6408, 5121, this.glBuffer);
         if (fbo) {
            C_16155876.m_06725793(C_16155876.f_84571442, 0);
         }

         byte[] rgba = new byte[bytes];
         this.glBuffer.get(rgba);
         this.add(rgba, w, h, true);
         this.over.run();
      }
   }

   public record Picture(byte[] blurred, byte[] sharp, int width, int height) {
   }
}
