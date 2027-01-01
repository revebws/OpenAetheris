package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.ArcModelPart;
import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_94760802.class})
public abstract class ModelRendererArcEntityMixin implements ArcModelPart {
   @Unique
   private int aetheris$arcModel;
   @Unique
   private int aetheris$arcGen;

   @Override
   public int aetheris$arcModel() {
      return this.aetheris$arcModel;
   }

   @Override
   public int aetheris$arcGen() {
      return this.aetheris$arcGen;
   }

   @Override
   public void aetheris$setArcModel(int handle, int gen) {
      this.aetheris$arcModel = handle;
      this.aetheris$arcGen = gen;
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcRender(float scale, CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.part((C_94760802)(Object)this, scale);
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderWithRotation"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcRenderWithRotation(float scale, CallbackInfo ci) {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.partWithRotation((C_94760802)(Object)this, scale);
         ci.cancel();
      }
   }

   @Inject(
      method = {"compileDisplayList"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$arcCompileStart(float scale, CallbackInfo ci) {
      EntityCapture c = EntityCapture.ctx();
      if (!EntityCapture.glOff && !c.isHelper()) {
         c.suspend();
      } else {
         ci.cancel();
      }
   }

   @Inject(
      method = {"compileDisplayList"},
      at = {@At("RETURN")}
   )
   private void aetheris$arcCompileEnd(float scale, CallbackInfo ci) {
      EntityCapture.MAIN.resume();
   }
}
