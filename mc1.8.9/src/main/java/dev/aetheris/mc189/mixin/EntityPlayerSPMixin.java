package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.input.SneakToggle;
import dev.aetheris.mc189.input.SprintToggle;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_57778754.class})
public abstract class EntityPlayerSPMixin {
   @Inject(
      method = {"onLivingUpdate"},
      at = {@At("HEAD")}
   )
   private void aetheris$holdKeys(CallbackInfo ci) {
      SprintToggle.beforeLocalPlayerUpdate();
      SneakToggle.update(Minecraft.m_20213497(), Features.TOGGLE_SNEAK);
   }
}
