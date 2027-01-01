package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.replay.ReplayPacks;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_67935091;
import net.minecraft.unmapped.C_81137139;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class ReplayPacksMixin {
   @WrapOperation(
      method = {"refreshResources"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/resources/IReloadableResourceManager;reloadResources(Ljava/util/List;)V"
      )}
   )
   private void aetheris$replayPacks(C_67935091 manager, List<C_81137139> packs, Operation<Void> original) {
      ReplayPacks.reload(list -> original.call(manager, list), packs);
   }
}
