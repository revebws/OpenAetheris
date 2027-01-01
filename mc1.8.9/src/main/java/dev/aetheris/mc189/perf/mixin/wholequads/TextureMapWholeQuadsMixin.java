package dev.aetheris.mc189.perf.mixin.wholequads;

import dev.aetheris.mc189.perf.mesh.WholeAtlas;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_83717615.class})
public abstract class TextureMapWholeQuadsMixin {
   @Shadow
   @Final
   private Map<String, C_74688326> f_25351237;

   @Inject(
      method = {"loadTextureAtlas"},
      at = {@At("HEAD")}
   )
   private void aetheris$wholeQuadsStitching(C_52500310 resources, CallbackInfo ci) {
      if (this.aetheris$ofBlocks()) {
         WholeAtlas.stitching();
      }
   }

   @Inject(
      method = {"loadTextureAtlas"},
      at = {@At("RETURN")}
   )
   private void aetheris$wholeQuadsStitched(C_52500310 resources, CallbackInfo ci) {
      if (this.aetheris$ofBlocks()) {
         WholeAtlas.stitched(this.f_25351237.values());
      }
   }

   @Unique
   private boolean aetheris$ofBlocks() {
      return (Object)this == Minecraft.m_20213497().m_62864302();
   }
}
