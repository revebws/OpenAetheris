package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.fixes.PausedSounds;
import java.util.Map;
import java.util.Set;
import net.minecraft.unmapped.C_03111506;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulscode.sound.SoundSystem;

@Mixin({C_03111506.class})
public abstract class SoundPauseMixin {
   @Unique
   private static final int KEPT = 20;
   @Shadow
   @Final
   private Map<String, Integer> f_45479654;
   @Shadow
   private int f_67487871;
   @Unique
   private final PausedSounds aetheris$paused = new PausedSounds();

   @WrapWithCondition(
      method = {"pauseAllSounds"},
      at = {@At(
         value = "INVOKE",
         target = "pause(Ljava/lang/String;)V",
         remap = false
      )}
   )
   private boolean aetheris$remember(@Coerce SoundSystem system, String source) {
      Integer until = this.f_45479654.get(source);
      this.aetheris$paused.pausing(source, system.playing(source), until != null && until - this.f_67487871 >= 19);
      return true;
   }

   @ModifyExpressionValue(
      method = {"resumeAllSounds"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Map;keySet()Ljava/util/Set;",
         remap = false
      )}
   )
   private Set<String> aetheris$onlyPaused(Set<String> known) {
      return this.aetheris$paused.resume(known);
   }

   @Inject(
      method = {"stopAllSounds"},
      at = {@At("HEAD")}
   )
   private void aetheris$forget(CallbackInfo ci) {
      this.aetheris$paused.clear();
   }
}
