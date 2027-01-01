package dev.aetheris.mc189.perf.mixin.diagcrowd;

import dev.aetheris.mc189.bench.CrowdLooks;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_30227151.C_70826231;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_97147141.class})
public abstract class NetworkPlayerInfoCrowdMixin {
   @ModifyArg(
      method = {"loadPlayerTextures"},
      index = 1,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/SkinManager;loadProfileTextures(Lcom/mojang/authlib/GameProfile;Lnet/minecraft/client/resources/SkinManager$SkinAvailableCallback;Z)V"
      )}
   )
   private C_70826231 aetheris$crowdLook(C_70826231 callback) {
      CrowdLooks.callback((C_97147141)(Object)this, callback);
      return callback;
   }
}
