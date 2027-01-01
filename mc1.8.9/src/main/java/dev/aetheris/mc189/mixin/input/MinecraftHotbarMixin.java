package dev.aetheris.mc189.mixin.input;

import dev.aetheris.mc189.input.HotbarKeys;
import dev.aetheris.mc189.input.WaitingInput;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftHotbarMixin {
   @Inject(
      method = {"runGameLoop"},
      at = {@At("HEAD")}
   )
   private void aetheris$arrived(CallbackInfo ci) {
      WaitingInput.frame();
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
         args = {"ldc=mouse"}
      )}
   )
   private void aetheris$beforeEvents(CallbackInfo ci) {
      HotbarKeys.beforeEvents((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "FIELD",
         opcode = 180,
         ordinal = 0,
         target = "Lnet/minecraft/client/settings/GameSettings;chatVisibility:Lnet/minecraft/entity/player/EntityPlayer$EnumChatVisibility;"
      )}
   )
   private void aetheris$afterKeys(CallbackInfo ci) {
      HotbarKeys.afterKeys((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/Minecraft;sendClickBlockToController(Z)V"
      )}
   )
   private void aetheris$afterClicks(CallbackInfo ci) {
      HotbarKeys.afterClicks((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runTick"},
      at = {@At("TAIL")}
   )
   private void aetheris$taken(CallbackInfo ci) {
      WaitingInput.tickEnd();
   }
}
