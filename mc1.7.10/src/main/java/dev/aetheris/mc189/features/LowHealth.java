package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.replay.ReplayClock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

public final class LowHealth extends Module {
   private static final int BANDS = 6;
   private static final float EASE = 9.0F;
   private static final float WEAKEST = 0.45F;
   public final SliderSetting hearts = this.add(new SliderSetting("hearts", "Show at", 3.0, 0.5, 10.0, 0.5).suffix(" hearts"))
      .describe("Your own hearts, without the golden ones.");
   public final ColorSetting color = this.add(new ColorSetting("color", "Color", -1327491048, true).fixed()).describe("The opacity is that at the very edge.");
   public final SliderSetting size = this.add(new SliderSetting("size", "Size", 35.0, 10.0, 80.0, 5.0).suffix("%"))
      .describe("How far it reaches from the edge towards the middle.");
   public final BooleanSetting deeper = this.add(new BooleanSetting("deeper", "Stronger when lower", true));
   public final BooleanSetting pulse = this.add(new BooleanSetting("pulse", "Pulse", false)).describe("The tint slowly swells once a second.");
   private float target;
   private float shown;
   private long lastNanos;

   public LowHealth() {
      super("lowhealth", "Low Health", "Tint the edges of the screen when your health is low.", Category.VISUAL, false);
   }

   public void tick(Minecraft mc) {
      if (this.isEnabled()) {
         boolean counts = mc.f_28396371 != null && mc.f_17639899 != null && mc.f_17639899.m_20190380();
         this.target = counts ? strength(mc.f_28396371.m_09697920(), this.hearts.getFloat() * 2.0F, this.deeper.get()) : 0.0F;
      }
   }

   static float strength(float health, float limit, boolean deeper) {
      if (!(health <= 0.0F) && !(health > limit)) {
         return deeper ? 0.45F + 0.55F * (1.0F - health / limit) : 1.0F;
      } else {
         return 0.0F;
      }
   }

   @Override
   protected void onDisable() {
      this.target = 0.0F;
      this.shown = 0.0F;
   }

   public float shown() {
      return this.shown;
   }

   public void draw(Minecraft mc) {
      if (this.isEnabled() && (this.target != 0.0F || this.shown != 0.0F)) {
         long now = ReplayClock.nanos();
         float dt = this.lastNanos == 0L ? 0.0F : Math.max(0.0F, Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F));
         this.lastNanos = now;
         this.shown = this.shown + (this.target - this.shown) * (1.0F - (float)Math.exp(-dt * 9.0F));
         if (Math.abs(this.target - this.shown) < 0.004F) {
            this.shown = this.target;
         }

         if (this.shown != 0.0F) {
            float swell = this.pulse.get() ? 0.8F + 0.2F * (float)Math.cos(now % 1000000000L / 1.0E9 * 2.0 * Math.PI) : 1.0F;
            ScaledResolution screen = AetherisClient.hud().resolution(mc);
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            this.paint((float)screen.m_31221441(), (float)screen.m_98453558(), -90.0F, this.shown * swell);
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
         }
      } else {
         this.lastNanos = 0L;
      }
   }

   public void paint(float w, float h, float z, float strength) {
      int argb = this.color.get();
      float alpha = (argb >>> 24) * strength;
      float reach = Math.min(w, h) / 2.0F * this.size.getFloat() / 100.0F;
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.disableTexture2D();
      GlStateManager.disableAlpha();
      GlStateManager.shadeModel(7425);
      Tessellator t = Tessellator.getInstance();
      WorldRenderer r = t.getWorldRenderer();
      r.begin(7, DefaultVertexFormats.POSITION_COLOR);

      for (int i = 0; i < 6; i++) {
         float a = reach * i / 6.0F;
         float b = reach * (i + 1) / 6.0F;
         int outer = argb & 16777215 | Math.round(alpha * falloff(i)) << 24;
         int inner = argb & 16777215 | Math.round(alpha * falloff(i + 1)) << 24;
         side(r, z, a, a, b, b, b, h - b, a, h - a, outer, inner);
         side(r, z, a, h - a, b, h - b, w - b, h - b, w - a, h - a, outer, inner);
         side(r, z, w - a, h - a, w - b, h - b, w - b, b, w - a, a, outer, inner);
         side(r, z, w - a, a, w - b, b, b, b, a, a, outer, inner);
      }

      t.draw();
      GlStateManager.shadeModel(7424);
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static float falloff(int band) {
      float t = 1.0F - band / 6.0F;
      return t * t;
   }

   private static void side(WorldRenderer r, float z, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int outer, int inner) {
      vertex(r, x0, y0, z, outer);
      vertex(r, x3, y3, z, outer);
      vertex(r, x2, y2, z, inner);
      vertex(r, x1, y1, z, inner);
   }

   private static void vertex(WorldRenderer r, float x, float y, float z, int argb) {
      r.pos(x, y, z).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).endVertex();
   }
}
