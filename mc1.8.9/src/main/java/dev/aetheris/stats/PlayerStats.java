package dev.aetheris.stats;

public record PlayerStats(String name, String rank, int level, PlayerStats.BedWars bedWars, PlayerStats.SkyWars skyWars) {
   public static final PlayerStats NICK = new PlayerStats("", "", -1, PlayerStats.BedWars.NONE, PlayerStats.SkyWars.NONE);

   public boolean isNick() {
      return this == NICK;
   }

   public static double ratio(long won, long lost) {
      return won < 0L && lost < 0L ? Double.NaN : (double)Math.max(0L, won) / Math.max(1L, lost);
   }

   public record BedWars(int stars, long finalKills, long finalDeaths, long kills, long deaths, long wins, long losses, long streak) {
      public static final PlayerStats.BedWars NONE = new PlayerStats.BedWars(-1, -1L, -1L, -1L, -1L, -1L, -1L, -1L);
   }

   public record SkyWars(int level, String shown, long kills, long deaths, long wins, long losses) {
      public static final PlayerStats.SkyWars NONE = new PlayerStats.SkyWars(-1, "", -1L, -1L, -1L, -1L);
   }
}
