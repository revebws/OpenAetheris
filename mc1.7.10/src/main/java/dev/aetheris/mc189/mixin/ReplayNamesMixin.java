package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class ReplayNamesMixin {
   @ModifyReturnValue(
      method = {"isGuiEnabled"},
      at = {@At("RETURN")}
   )
   private static boolean aetheris$replayNames(boolean shown) {
      return shown && !Replay.noNames();
   }
}
