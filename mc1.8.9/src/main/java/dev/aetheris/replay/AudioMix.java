package dev.aetheris.replay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class AudioMix {
   public static final int RATE = 48000;
   private static final int CACHE_BYTES = 201326592;
   private static final int MOST_VOICES = 4096;
   private final AudioMix.Decoder decoder;
   private final Map<String, AudioMix.Clip> cache = new LinkedHashMap<>(64, 0.75F, true);
   private long cacheBytes;
   private final List<AudioMix.Voice> voices = new ArrayList<>();
   private final Map<Integer, AudioMix.Voice> going = new HashMap<>();
   private long mixed;
   private float[] acc = new float[0];
   private AudioMix.Others others;

   public AudioMix(AudioMix.Decoder decoder) {
      this.decoder = decoder;
   }

   public void others(AudioMix.Others o) {
      this.others = o;
   }

   public void add(long frame, String file, boolean stream, float x, float y, float z, int attenuation, float distance, float volume, float pitch) {
      if (volume > 0.0F && placed(x, y, z, distance) && this.voices.size() < 4096) {
         AudioMix.Clip c = this.clip(file);
         if (c != null) {
            this.voices
               .add(new AudioMix.Voice(c, step(c, pitch), loud(volume), x, y, z, distance, attenuation != 0 && c.channels == 1, Math.max(frame, this.mixed)));
         }
      }
   }

   public void begin(
      long frame,
      int number,
      String file,
      boolean loop,
      float x,
      float y,
      float z,
      boolean attenuated,
      float distance,
      float volume,
      float pitch,
      int ageMillis
   ) {
      this.end(frame, number);
      if (placed(x, y, z, distance) && this.voices.size() < 4096) {
         AudioMix.Clip c = this.clip(file);
         if (c != null && c.frames != 0) {
            double step = step(c, pitch);
            AudioMix.Voice v = new AudioMix.Voice(c, step, loud(volume), x, y, z, distance, attenuated && c.channels == 1, Math.max(frame, this.mixed));
            v.loop = loop;
            v.smooth = true;
            v.pos = Math.max(0, ageMillis) / 1000.0 * 48000.0 * step;
            if (loop) {
               v.pos = v.pos % c.frames;
            } else if (v.pos >= c.frames) {
               return;
            }

            this.voices.add(v);
            this.going.put(number, v);
         }
      }
   }

   public void change(int number, float x, float y, float z, float volume, float pitch) {
      AudioMix.Voice v = this.going.get(number);
      if (v != null) {
         if (placed(x, y, z, 0.0F)) {
            v.x = x;
            v.y = y;
            v.z = z;
         }

         v.gain = loud(volume);
         v.step = step(v.clip, pitch);
      }
   }

   public void end(long frame, int number) {
      AudioMix.Voice v = this.going.remove(number);
      if (v != null) {
         v.endFrame = Math.max(frame, this.mixed);
      }
   }

   private static boolean placed(float x, float y, float z, float distance) {
      return Float.isFinite(x) && Float.isFinite(y) && Float.isFinite(z) && Float.isFinite(distance);
   }

   private static float loud(float volume) {
      return volume > 0.0F ? Math.min(volume, 1000000.0F) : 0.0F;
   }

   private static double step(AudioMix.Clip c, float pitch) {
      return (double)c.rate * (pitch > 0.01F ? Math.min(16.0F, pitch) : 0.01F) / 48000.0;
   }

   public short[] mix(long untilFrame, double lx, double ly, double lz, float yaw) {
      int n = (int)Math.max(0L, untilFrame - this.mixed);
      if (n == 0) {
         return null;
      } else {
         if (this.acc.length < n * 2) {
            this.acc = new float[n * 2];
         }

         Arrays.fill(this.acc, 0, n * 2, 0.0F);
         double r = Math.toRadians(yaw);
         double rightX = -Math.cos(r);
         double rightZ = -Math.sin(r);
         Iterator<AudioMix.Voice> it = this.voices.iterator();

         while (it.hasNext()) {
            AudioMix.Voice v = it.next();
            float gl = v.clip.channels == 1 ? v.gain * 0.70710677F : v.gain;
            float gr = gl;
            if (v.positional) {
               double dx = v.x - lx;
               double dy = v.y - ly;
               double dz = v.z - lz;
               double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
               double fade = Math.max(0.0, 1.0 - d / Math.max(0.001, (double)v.distance));
               double pan = d > 0.001 ? (dx * rightX + dz * rightZ) / d : 0.0;
               double a = (pan + 1.0) * Math.PI / 4.0;
               gl = (float)(v.gain * fade * Math.cos(a));
               gr = (float)(v.gain * fade * Math.sin(a));
            }

            int from = (int)Math.min((long)n, Math.max(0L, v.startFrame - this.mixed));
            int to = (int)Math.min((long)n, v.endFrame - this.mixed);
            boolean done = false;
            float stepL = 0.0F;
            float stepR = 0.0F;
            if (v.smooth && from < to) {
               if (v.lastLeft >= 0.0F) {
                  stepL = (gl - v.lastLeft) / (to - from);
                  stepR = (gr - v.lastRight) / (to - from);
                  float l = gl;
                  float rr = gr;
                  gl = v.lastLeft;
                  gr = v.lastRight;
                  v.lastLeft = l;
                  v.lastRight = rr;
               } else {
                  v.lastLeft = gl;
                  v.lastRight = gr;
               }
            }

            float[] d = v.clip.data;
            int frames = v.clip.frames;

            for (int i = from; i < to; i++) {
               gl += stepL;
               gr += stepR;
               double p = v.pos;
               if (p >= frames && v.loop) {
                  p %= frames;
               }

               int i0 = (int)p;
               if (i0 >= frames) {
                  done = true;
                  break;
               }

               float f = (float)(p - i0);
               int i1 = i0 + 1 < frames ? i0 + 1 : (v.loop ? 0 : frames - 1);
               if (v.clip.channels == 1) {
                  float s = d[i0] + (d[i1] - d[i0]) * f;
                  this.acc[i * 2] = this.acc[i * 2] + s * gl;
                  this.acc[i * 2 + 1] = this.acc[i * 2 + 1] + s * gr;
               } else {
                  float sl = d[i0 * 2] + (d[i1 * 2] - d[i0 * 2]) * f;
                  float sr = d[i0 * 2 + 1] + (d[i1 * 2 + 1] - d[i0 * 2 + 1]) * f;
                  this.acc[i * 2] = this.acc[i * 2] + sl * gl;
                  this.acc[i * 2 + 1] = this.acc[i * 2 + 1] + sr * gr;
               }

               v.pos = p + v.step;
            }

            if (done || v.pos >= frames && !v.loop || v.endFrame <= this.mixed + n) {
               it.remove();
               if (v.smooth) {
                  this.going.values().remove(v);
               }
            }
         }

         if (this.others != null) {
            this.others.add(this.acc, n);
         }

         this.mixed += n;
         short[] out = new short[n * 2];

         for (int i = 0; i < n * 2; i++) {
            float s = this.acc[i];
            out[i] = (short)Math.max(-32768, Math.min(32767, Math.round(s * 32767.0F)));
         }

         return out;
      }
   }

   public long mixedFrames() {
      return this.mixed;
   }

   private AudioMix.Clip clip(String file) {
      AudioMix.Clip c = this.cache.get(file);
      if (c != null) {
         return c;
      } else {
         try {
            c = this.decoder.decode(file);
         } catch (LinkageError | Exception var5) {
            ReplayHost.get().warn("Export: sound " + file + " could not be decoded", var5);
            c = null;
         }

         if (c == null) {
            return null;
         } else {
            this.cache.put(file, c);
            this.cacheBytes = this.cacheBytes + c.data.length * 4L;
            Iterator<Entry<String, AudioMix.Clip>> it = this.cache.entrySet().iterator();

            while (this.cacheBytes > 201326592L && it.hasNext()) {
               Entry<String, AudioMix.Clip> e = it.next();
               if (e.getValue() != c) {
                  this.cacheBytes = this.cacheBytes - e.getValue().data.length * 4L;
                  it.remove();
               }
            }

            return c;
         }
      }
   }

   public static final class Clip {
      final float[] data;
      final int channels;
      final int rate;
      final int frames;

      public Clip(float[] data, int channels, int rate) {
         this.data = data;
         this.channels = channels;
         this.rate = rate;
         this.frames = data.length / channels;
      }
   }

   public interface Decoder {
      AudioMix.Clip decode(String var1) throws Exception;
   }

   public interface Others {
      void add(float[] var1, int var2);
   }

   private static final class Voice {
      final AudioMix.Clip clip;
      final float distance;
      final boolean positional;
      double step;
      float gain;
      float x;
      float y;
      float z;
      long startFrame;
      long endFrame = Long.MAX_VALUE;
      double pos;
      boolean loop;
      boolean smooth;
      float lastLeft = -1.0F;
      float lastRight = -1.0F;

      Voice(AudioMix.Clip clip, double step, float gain, float x, float y, float z, float distance, boolean positional, long start) {
         this.clip = clip;
         this.step = step;
         this.gain = gain;
         this.x = x;
         this.y = y;
         this.z = z;
         this.distance = distance;
         this.positional = positional;
         this.startFrame = start;
      }
   }
}
