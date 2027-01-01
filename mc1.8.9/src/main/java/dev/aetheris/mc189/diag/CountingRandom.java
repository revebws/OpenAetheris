package dev.aetheris.mc189.diag;

import java.util.Random;

public final class CountingRandom extends Random {
   private static final long serialVersionUID = 1L;
   private Random inner;
   private long draws;

   public CountingRandom of(Random random) {
      this.inner = random;
      this.draws = 0L;
      return this;
   }

   public long draws() {
      return this.draws;
   }

   private Random drawn() {
      this.draws++;
      return this.inner;
   }

   @Override
   public void setSeed(long seed) {
      if (this.inner != null) {
         this.drawn().setSeed(seed);
      }
   }

   @Override
   public int nextInt() {
      return this.drawn().nextInt();
   }

   @Override
   public int nextInt(int bound) {
      return this.drawn().nextInt(bound);
   }

   @Override
   public long nextLong() {
      return this.drawn().nextLong();
   }

   @Override
   public boolean nextBoolean() {
      return this.drawn().nextBoolean();
   }

   @Override
   public float nextFloat() {
      return this.drawn().nextFloat();
   }

   @Override
   public double nextDouble() {
      return this.drawn().nextDouble();
   }

   @Override
   public double nextGaussian() {
      return this.drawn().nextGaussian();
   }

   @Override
   public void nextBytes(byte[] bytes) {
      this.drawn().nextBytes(bytes);
   }
}
