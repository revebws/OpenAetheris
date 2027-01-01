package dev.aetheris.replay;

import dev.aetheris.core.RecordingSettings;

public record ExportBlur(
   int samples, double length, RecordingSettings.Weighting weighting, double falloff, double amount, ExportBlur.Sharp sharp, boolean linear
) {
   public static final double MAX_LENGTH = 2.0;
   public static final ExportBlur NONE = new ExportBlur(1, 0.0, RecordingSettings.Weighting.EQUAL, 1.0, 1.0, ExportBlur.Sharp.AUTO, false);

   public ExportBlur(int samples, double length, RecordingSettings.Weighting weighting, double falloff, double amount, ExportBlur.Sharp sharp, boolean linear) {
      samples = Math.max(1, samples);
      length = Math.max(0.0, Math.min(2.0, length));
      amount = Math.max(0.0, Math.min(1.0, amount));
      this.samples = samples;
      this.length = length;
      this.weighting = weighting;
      this.falloff = falloff;
      this.amount = amount;
      this.sharp = sharp;
      this.linear = linear;
   }

   public boolean on() {
      return this.samples > 1;
   }

   public int images() {
      return this.on() && this.length > 1.0 ? (int)Math.ceil(this.length * this.samples - 1.0E-9) : this.samples;
   }

   public float shutter() {
      return this.on() ? (float)Math.min(1.0, this.length) : 0.0F;
   }

   public double gap() {
      return this.on() ? Math.min(1.0, this.length) / this.samples : 0.0;
   }

   public float[] weights() {
      if (!this.on()) {
         return null;
      } else {
         float[] w = new float[this.images()];
         double span = this.length > 1.0 ? this.length * this.samples : this.samples;

         for (int k = 0; k < w.length; k++) {
            double end = Math.min((double)(k + 1), span);
            w[k] = (float)((end - k) * this.shape((k + end) / 2.0 / span));
         }

         if (this.amount < 1.0) {
            double sum = 0.0;

            for (float f : w) {
               sum += f;
            }

            for (int k = 0; k < w.length; k++) {
               w[k] = (float)(this.amount * w[k] / sum);
            }

            w[this.sharpRender()] += (float)(1.0 - this.amount);
         }

         return w;
      }
   }

   public String toText() {
      return this.on() ? Math.round(this.amount * 100.0) + "%, " + Math.round(this.length * 100.0) + "%, " + this.weighting : "Off";
   }

   public String cost() {
      return this.on() ? this.samples + " renders per frame of the video. Without motion blur it is one." : "One render per frame, without motion blur.";
   }

   private double shape(double x) {
      double v;
      switch (this.weighting) {
         case SMOOTH:
            v = Math.exp(-0.5 * Math.pow((x - 0.5) / 0.25, 2.0));
            break;
         case TRAIL:
            v = x;
            break;
         default:
            return 1.0;
      }

      return this.falloff == 1.0 ? v : Math.pow(v, this.falloff);
   }

   int sharpRender() {
      int n = this.images();
      switch (this.sharp) {
         case START:
            return 0;
         case MIDDLE:
            return n / 2;
         case END:
            return n - 1;
         default:
            return this.weighting == RecordingSettings.Weighting.SMOOTH ? n / 2 : n - 1;
      }
   }

   public static enum Sharp {
      AUTO("Automatic"),
      START("Start of the blur"),
      MIDDLE("Middle of the blur"),
      END("End of the blur");

      private final String label;

      private Sharp(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
