package dev.aetheris.mc189.perf.mixin.sectionskip;

import dev.aetheris.mc189.perf.walk.SectionWalk;
import dev.aetheris.mc189.perf.walk.WalkStamp;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkWalkMixin implements WalkStamp {
   @Unique
   private int aetheris$walkStamp;
   @Unique
   private int aetheris$walkIndex;

   @Override
   public int aetheris$walkStamp() {
      return this.aetheris$walkStamp;
   }

   @Override
   public int aetheris$walkIndex() {
      return this.aetheris$walkIndex;
   }

   @Override
   public void aetheris$setWalk(int stamp, int index) {
      this.aetheris$walkStamp = stamp;
      this.aetheris$walkIndex = index;
   }

   @Inject(
      method = {"setCompiledChunk"},
      at = {@At("TAIL")}
   )
   private void aetheris$walkCompiled(C_78125257 compiled, CallbackInfo ci) {
      SectionWalk.markCompiledChanged();
   }

   @Inject(
      method = {"stopCompileTask"},
      at = {@At("TAIL")}
   )
   private void aetheris$walkStopped(CallbackInfo ci) {
      SectionWalk.markCompiledChanged();
   }
}
