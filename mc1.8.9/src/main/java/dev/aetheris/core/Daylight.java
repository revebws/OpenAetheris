package dev.aetheris.core;

public final class Daylight {
   private static final Daylight.Part[] DAY = new Daylight.Part[]{
      new Daylight.Part(0, ClientSettings.MenuView.NIGHT, 270),
      new Daylight.Part(390, ClientSettings.MenuView.MORNING, 540),
      new Daylight.Part(660, ClientSettings.MenuView.DAY, 900),
      new Daylight.Part(1020, ClientSettings.MenuView.EVENING, 1110),
      new Daylight.Part(1230, ClientSettings.MenuView.NIGHT, 1440)
   };

   private Daylight() {
   }

   public static Daylight.Moment at(int minute) {
      for (int i = DAY.length - 1; i >= 0; i--) {
         Daylight.Part p = DAY[i];
         if (minute >= p.minute) {
            int share = minute < p.turns ? 0 : (minute - p.turns) * 12 / (DAY[i + 1].minute - p.turns);
            return share == 0 ? Daylight.Moment.of(p.view) : new Daylight.Moment(p.view, DAY[i + 1].view, share);
         }
      }

      return Daylight.Moment.of(ClientSettings.MenuView.NIGHT);
   }

   public static float dawn(double ms, double usual) {
      double most = 0.92;
      double x = Math.max(0.0, ms) / Math.max(500.0, usual);
      return (float)(x < 1.0 ? 0.92 * Math.pow(x, 1.25) : 0.92 + 0.07199999999999997 * (1.0 - Math.exp((1.0 - x) * 14.0)));
   }

   public record Moment(ClientSettings.MenuView from, ClientSettings.MenuView to, int share) {
      public static final int STEPS = 12;

      public static Daylight.Moment of(ClientSettings.MenuView view) {
         return new Daylight.Moment(view, view, 0);
      }

      public float mix(float ofFrom, float ofTo) {
         return ofFrom + (ofTo - ofFrom) * this.share / 12.0F;
      }

      public boolean dark() {
         return this.from == ClientSettings.MenuView.NIGHT || this.to == ClientSettings.MenuView.NIGHT && this.share * 2 >= 12;
      }
   }

   private record Part(int minute, ClientSettings.MenuView view, int turns) {
   }
}
