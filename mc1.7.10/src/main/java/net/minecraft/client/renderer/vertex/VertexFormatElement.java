package net.minecraft.client.renderer.vertex;

public enum VertexFormatElement {
   POSITION(12),
   COLOR(4),
   UV(8),
   LIGHT(4),
   NORMAL(3),
   PADDING(1);

   final int size;

   private VertexFormatElement(int size) {
      this.size = size;
   }
}
