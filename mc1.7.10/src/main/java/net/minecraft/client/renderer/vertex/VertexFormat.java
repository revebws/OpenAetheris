package net.minecraft.client.renderer.vertex;

import java.util.ArrayList;
import java.util.List;

public final class VertexFormat {
   public int color = -1;
   public int uv = -1;
   public int light = -1;
   public int normal = -1;
   private final List<VertexFormatElement> parts = new ArrayList<>();
   private int size;

   public VertexFormat addElement(VertexFormatElement part) {
      this.parts.add(part);
      switch (part) {
         case COLOR:
            this.color = this.size;
            break;
         case UV:
            this.uv = this.size;
            break;
         case LIGHT:
            this.light = this.size;
            break;
         case NORMAL:
            this.normal = this.size;
      }

      this.size = this.size + part.size;
      return this;
   }

   public int getNextOffset() {
      return this.size;
   }

   @Override
   public boolean equals(Object other) {
      return other instanceof VertexFormat f && this.parts.equals(f.parts);
   }

   @Override
   public int hashCode() {
      return this.parts.hashCode();
   }
}
