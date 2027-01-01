package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.input.FullbrightKey;
import dev.aetheris.mc189.input.MenuKey;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_76792751;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_76792751.class})
public abstract class GameSettingsMixin {
   @Inject(
      method = {"<init>(Lnet/minecraft/client/Minecraft;Ljava/io/File;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/settings/GameSettings;loadOptions()V"
      )}
   )
   private void aetheris$registerKeys(Minecraft mc, File dataDir, CallbackInfo ci) {
      C_76792751 self = (C_76792751)(Object)this;
      aetheris$addKey(self, MenuKey.create());
      aetheris$addKey(self, FullbrightKey.create());
   }

   private static void aetheris$addKey(C_76792751 self, C_23708450 key) {
      if (!ArrayUtils.contains(self.f_41636781, key)) {
         self.f_41636781 = ArrayUtils.add(self.f_41636781, key);
      }
   }
}
