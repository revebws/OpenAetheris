package dev.aetheris.mc1710.like;

public interface WorldInfoLike {
   default boolean isDifficultyLocked() {
      return false;
   }

   default void setDifficultyLocked(boolean locked) {
   }
}
