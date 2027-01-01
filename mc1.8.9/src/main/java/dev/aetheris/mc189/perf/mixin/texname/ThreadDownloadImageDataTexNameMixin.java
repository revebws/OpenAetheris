package dev.aetheris.mc189.perf.mixin.texname;

import dev.aetheris.mc189.arc.TexNameUploaded;
import net.minecraft.unmapped.C_63022874;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_63022874.class})
public abstract class ThreadDownloadImageDataTexNameMixin implements TexNameUploaded {
   @Shadow
   private boolean f_00721077;

   @Override
   public boolean aetheris$texNameUploaded() {
      return this.f_00721077;
   }
}
