package dev.aetheris.mc189.perf.mixin.wholequads;

import dev.aetheris.mc189.perf.mesh.WholeQuads;
import java.nio.Buffer;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_93396801.class})
public abstract class WorldRendererWholeQuadsMixin implements WholeQuads.Buffer {
   @Shadow
   private IntBuffer f_50469851;
   @Shadow
   private int f_98982606;

   @Shadow
   protected abstract void m_56817724(int var1);

   @Override
   public IntBuffer aetheris$ints() {
      return this.f_50469851;
   }

   @Override
   public void aetheris$keepQuads(int quads) {
      this.f_98982606 = 4 * quads;
      ((Buffer)this.f_50469851).position(28 * quads);
   }

   @Override
   public void aetheris$addQuads(int[] data, int quads) {
      int at = 7 * this.f_98982606;
      ((Buffer)this.f_50469851).position(at);
      this.m_56817724(28 * quads);
      this.f_50469851.put(at, data, 0, 28 * quads);
      this.f_98982606 += 4 * quads;
      ((Buffer)this.f_50469851).position(at + 28 * quads);
   }
}
