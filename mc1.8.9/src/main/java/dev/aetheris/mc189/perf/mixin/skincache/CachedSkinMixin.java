package dev.aetheris.mc189.perf.mixin.skincache;

import dev.aetheris.mc189.perf.skin.PreparedSkin;
import java.awt.image.BufferedImage;
import java.io.File;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_90849090;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_63022874.class})
public abstract class CachedSkinMixin {
   @Shadow
   @Final
   private File f_34993787;
   @Shadow
   @Final
   private C_90849090 f_05112258;
   @Shadow
   private BufferedImage f_46931887;
   @Shadow
   private Thread f_60122030;

   @Shadow
   public abstract void m_78919778(BufferedImage var1);

   @Inject(
      method = {"loadTexture"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$cachedSkin(C_52500310 resources, CallbackInfo ci) {
      if (this.f_60122030 == null && this.f_46931887 == null && this.f_34993787 != null && this.f_05112258 != null) {
         BufferedImage image = PreparedSkin.take(this.f_34993787);
         if (image == null) {
            if (!this.f_34993787.isFile()) {
               return;
            }

            image = PreparedSkin.read(this.f_34993787);
         }

         if (image != null) {
            BufferedImage parsed = this.f_05112258.m_85174467(image);
            if (parsed != null) {
               this.m_78919778(parsed);
               ci.cancel();
            }
         }
      }
   }
}
