package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.NoWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class NoWorldMixin {
   @Shadow
   volatile boolean f_07565246;
   @Shadow
   private boolean f_17185879;

   @Inject(
      method = {"loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/storage/ISaveFormat;flushCache()V"
      )},
      require = 0
   )
   private void aetheris$noWorldFollows(C_34399650 world, String message, CallbackInfo ci) {
      if (this.f_07565246 && !this.f_17185879) {
         NoWorld.follows((Minecraft)(Object)this);
      }
   }
}
