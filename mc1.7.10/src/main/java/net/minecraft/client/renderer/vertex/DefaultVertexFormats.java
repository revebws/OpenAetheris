package net.minecraft.client.renderer.vertex;

public final class DefaultVertexFormats {
   public static final VertexFormatElement POSITION_3F = VertexFormatElement.POSITION;
   public static final VertexFormatElement COLOR_4UB = VertexFormatElement.COLOR;
   public static final VertexFormatElement TEX_2F = VertexFormatElement.UV;
   public static final VertexFormatElement TEX_2S = VertexFormatElement.LIGHT;
   public static final VertexFormatElement NORMAL_3B = VertexFormatElement.NORMAL;
   public static final VertexFormatElement PADDING_1B = VertexFormatElement.PADDING;
   public static final VertexFormat BLOCK = of(POSITION_3F, COLOR_4UB, TEX_2F, TEX_2S);
   public static final VertexFormat ITEM = of(POSITION_3F, COLOR_4UB, TEX_2F, NORMAL_3B, PADDING_1B);
   public static final VertexFormat POSITION = of(POSITION_3F);
   public static final VertexFormat POSITION_COLOR = of(POSITION_3F, COLOR_4UB);
   public static final VertexFormat POSITION_TEX = of(POSITION_3F, TEX_2F);
   public static final VertexFormat POSITION_NORMAL = of(POSITION_3F, NORMAL_3B, PADDING_1B);
   public static final VertexFormat POSITION_TEX_COLOR = of(POSITION_3F, TEX_2F, COLOR_4UB);
   public static final VertexFormat POSITION_TEX_NORMAL = of(POSITION_3F, TEX_2F, NORMAL_3B, PADDING_1B);
   public static final VertexFormat POSITION_TEX_LMAP_COLOR = of(POSITION_3F, TEX_2F, TEX_2S, COLOR_4UB);
   public static final VertexFormat POSITION_TEX_COLOR_NORMAL = of(POSITION_3F, TEX_2F, COLOR_4UB, NORMAL_3B, PADDING_1B);
   public static final VertexFormat PARTICLE_POSITION_TEX_COLOR_LMAP = of(POSITION_3F, TEX_2F, COLOR_4UB, TEX_2S);
   public static final VertexFormat OLDMODEL_POSITION_TEX_NORMAL = of(POSITION_3F, TEX_2F, NORMAL_3B, PADDING_1B);

   private DefaultVertexFormats() {
   }

   private static VertexFormat of(VertexFormatElement... parts) {
      VertexFormat f = new VertexFormat();

      for (VertexFormatElement p : parts) {
         f.addElement(p);
      }

      return f;
   }
}
