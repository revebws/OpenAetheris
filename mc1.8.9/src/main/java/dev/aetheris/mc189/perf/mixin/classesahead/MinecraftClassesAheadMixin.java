package dev.aetheris.mc189.perf.mixin.classesahead;

import dev.aetheris.mc189.perf.boot.JoinAhead;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftClassesAheadMixin {
   @Inject(
      method = {"startGame"},
      at = {@At("RETURN")}
   )
   private void aetheris$readClasses(CallbackInfo ci) {
      JoinAhead.readClasses(Minecraft.class.getClassLoader());
   }
}
