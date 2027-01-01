package dev.aetheris.mc189.perf.mixin.assetsahead;

import dev.aetheris.mc189.perf.boot.AssetsAhead;
import java.util.List;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_79160967;
import net.minecraft.unmapped.C_81137139;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_79160967.class})
public abstract class ResourceManagerAheadMixin {
   @Inject(
      method = {"reloadResources"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/SimpleReloadableResourceManager;notifyReloadListeners()V"
      )}
   )
   private void aetheris$packsReady(List<C_81137139> packs, CallbackInfo ci) {
      AssetsAhead.start((C_52500310)this, packs);
   }
}
