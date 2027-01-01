package dev.aetheris.mc1710.like;

public interface PlayerLike {
   default boolean isSpectator() {
      return false;
   }

   default boolean hasReducedDebug() {
      return false;
   }
}
