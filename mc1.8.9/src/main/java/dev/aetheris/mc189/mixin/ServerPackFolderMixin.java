package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.packs.ServerPackFolder;
import java.io.File;
import net.minecraft.unmapped.C_02398648;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_02398648.class})
public abstract class ServerPackFolderMixin {
   @Shadow
   @Final
   private File f_75460354;

   @Inject(
      method = {"deleteOldServerResourcesPacks"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/apache/commons/io/FileUtils;listFiles(Ljava/io/File;Lorg/apache/commons/io/filefilter/IOFileFilter;Lorg/apache/commons/io/filefilter/IOFileFilter;)Ljava/util/Collection;",
         remap = false
      )},
      cancellable = true
   )
   private void aetheris$makeFolder(CallbackInfo ci) {
      if (!ServerPackFolder.make(this.f_75460354)) {
         ci.cancel();
      }
   }
}
