package dev.aetheris.mc189.perf.mixin.nativemesh;

import dev.aetheris.mc189.perf.mesh.NativeMeshHooks;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_93396801.class})
public abstract class WorldRendererNativeMeshMixin implements NativeMeshHooks.Sink {
   @Shadow
   private ByteBuffer f_70189976;
   @Shadow
   private IntBuffer f_50469851;
   @Shadow
   private int f_98982606;

   @Shadow
   protected abstract void m_56817724(int var1);

   @Override
   public void aetheris$appendVertices(ByteBuffer src, int srcOffset, int vertices) {
      int ints = vertices * 7;
      int at = this.f_98982606 * 7;
      ((Buffer)this.f_50469851).position(at);
      this.m_56817724(ints);
      this.f_70189976.put(at * 4, src, srcOffset, ints * 4);
      this.f_98982606 += vertices;
      ((Buffer)this.f_50469851).position(at + ints);
   }
}
