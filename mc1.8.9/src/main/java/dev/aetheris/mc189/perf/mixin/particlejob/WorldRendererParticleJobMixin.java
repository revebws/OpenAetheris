package dev.aetheris.mc189.perf.mixin.particlejob;

import dev.aetheris.mc189.perf.particle.ParticleJob;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_93396801.class})
public abstract class WorldRendererParticleJobMixin implements ParticleJob.Ints {
   @Shadow
   private IntBuffer f_50469851;
   @Shadow
   private int f_98982606;
   @Shadow
   private C_26773790 f_47856750;

   @Shadow
   protected abstract void m_56817724(int var1);

   @Override
   public void aetheris$appendInts(int[] data, int length) {
      int end = this.f_98982606 * this.f_47856750.m_56270704();
      this.f_50469851.position(end);
      this.m_56817724(length);
      this.f_50469851.position(end);
      this.f_50469851.put(data, 0, length);
      this.f_98982606 = this.f_98982606 + length / this.f_47856750.m_56270704();
   }

   @Override
   public void aetheris$copyInts(int[] out, int length) {
      this.f_50469851.get(0, out, 0, length);
   }
}
