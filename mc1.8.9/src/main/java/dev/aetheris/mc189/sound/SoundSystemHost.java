package dev.aetheris.mc189.sound;

import java.util.function.Consumer;

public interface SoundSystemHost {
   boolean loaded();

   boolean connected();

   void unload(Consumer<Runnable> var1);

   void load();

   boolean opens();

   boolean wanted();
}
