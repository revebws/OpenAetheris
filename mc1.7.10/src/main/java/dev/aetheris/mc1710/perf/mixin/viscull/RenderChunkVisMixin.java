package dev.aetheris.mc1710.perf.mixin.viscull;

import dev.aetheris.mc1710.perf.vis.SectionVisibility;
import dev.aetheris.mc1710.perf.vis.VisChunk;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkVisMixin implements VisChunk {
   @Shadow
   public C_64041439 f_34233742;
   @Shadow
   public int f_15776200;
   @Shadow
   public int f_87776890;
   @Shadow
   public int f_10751561;
   @Shadow
   public boolean f_09460685;
   @Shadow
   public boolean f_51933456;
   @Shadow
   private boolean f_86457436;
   @Unique
   private long aetheris$conn = 68719476735L;
   @Unique
   private boolean aetheris$reached = true;
   @Unique
   private boolean aetheris$compiling;
   @Unique
   private long aetheris$before;

   @Override
   public long aetheris$connectivity() {
      return this.f_86457436 ? this.aetheris$conn : 68719476735L;
   }

   @Override
   public boolean aetheris$reached() {
      return this.aetheris$reached;
   }

   @Override
   public void aetheris$setReached(boolean reached) {
      this.aetheris$reached = reached;
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At("HEAD")}
   )
   private void aetheris$compileStart(C_74425583 camera, CallbackInfo ci) {
      this.aetheris$compiling = this.f_51933456;
      this.aetheris$before = this.aetheris$connectivity();
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At("RETURN")}
   )
   private void aetheris$compiled(C_74425583 camera, CallbackInfo ci) {
      if (this.aetheris$compiling) {
         this.aetheris$compiling = false;
         this.aetheris$conn = SectionVisibility.connectivity(this.f_34233742, this.f_15776200, this.f_87776890, this.f_10751561);
         if (this.aetheris$connectivity() != this.aetheris$before) {
            SectionVisibility.changed();
         }
      }
   }

   @Inject(
      method = {"stopCompileTask"},
      at = {@At("HEAD")}
   )
   private void aetheris$resetStart(CallbackInfo ci) {
      this.aetheris$before = this.aetheris$connectivity();
   }

   @Inject(
      method = {"stopCompileTask"},
      at = {@At("RETURN")}
   )
   private void aetheris$reset(CallbackInfo ci) {
      this.aetheris$conn = 68719476735L;
      if (this.aetheris$connectivity() != this.aetheris$before) {
         SectionVisibility.changed();
      }
   }

   @Inject(
      method = {"setPosition"},
      at = {@At("RETURN")}
   )
   private void aetheris$moved(int x, int y, int z, CallbackInfo ci) {
      SectionVisibility.changed();
   }

   @Inject(
      method = {"cull"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$unreached(C_93187338 culler, CallbackInfo ci) {
      if (!this.aetheris$reached) {
         this.f_09460685 = false;
         ci.cancel();
      }
   }
}
