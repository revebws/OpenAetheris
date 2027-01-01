package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.StartPicture;
import dev.aetheris.mc189.startup.StartupTimeline;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95462098;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class StartupMixin {
   @Shadow
   public C_85740840 f_70816363;
   @Shadow
   public C_34399650 f_26407825;
   @Unique
   private static boolean aetheris$worldSeen;
   @Unique
   private static boolean aetheris$loopSeen;

   @Inject(
      method = {"startGame"},
      at = {@At("HEAD")}
   )
   private void aetheris$startGame(CallbackInfo ci) {
      StartupTimeline.mark("startGame");
   }

   @Inject(
      method = {"startGame"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/OpenGlHelper;initializeTextures()V"
      )}
   )
   private void aetheris$window(CallbackInfo ci) {
      StartupTimeline.mark("window");
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At("HEAD")}
   )
   private void aetheris$loopStart(CallbackInfo ci) {
      if (!aetheris$loopSeen) {
         aetheris$loopSeen = true;
         StartupTimeline.mark("loopStart");
      }
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At("TAIL")}
   )
   private void aetheris$loopEnd(CallbackInfo ci) {
      if (!aetheris$worldSeen) {
         if (!StartupTimeline.has("firstFrame")) {
            StartPicture.started(StartupTimeline.sinceProcess());
         }

         boolean inWorld = this.f_26407825 != null && this.f_70816363 == null;
         StartupTimeline.onLoopEnd(this.f_70816363 instanceof C_95462098, inWorld);
         aetheris$worldSeen = inWorld;
      }
   }

   @Inject(
      method = {"loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$worldLoad(C_34399650 world, String message, CallbackInfo ci) {
      if (world != null) {
         StartupTimeline.mark("worldLoad");
      }
   }
}
