package dev.aetheris.mc1710.like;

public interface ServerDataLike {
   default boolean isOnLAN() {
      return false;
   }
}
