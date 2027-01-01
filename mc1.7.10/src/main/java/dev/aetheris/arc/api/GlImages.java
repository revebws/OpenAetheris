package dev.aetheris.arc.api;

public interface GlImages {
   String FACTORY_CLASS = "dev.aetheris.arc.GlImagesFactory";

   long adapter();

   boolean open(long var1, long[] var3, long var4, int var6, int var7);

   long imageTo(int var1, int var2);

   void close();

   String error();
}
