package net.minecraft.client.renderer;

import dev.aetheris.mc189.compat.CompatRecorder;

public final class Tessellator {
   private static final Tessellator INSTANCE = new Tessellator();
   private final WorldRenderer vertices = new WorldRenderer(65536);

   private Tessellator() {
   }

   public static Tessellator getInstance() {
      return INSTANCE;
   }

   public WorldRenderer getWorldRenderer() {
      return this.vertices;
   }

   public void draw() {
      if (!CompatRecorder.full() || !CompatRecorder.tessellator(this.vertices)) {
         this.vertices.draw();
      }
   }
}
