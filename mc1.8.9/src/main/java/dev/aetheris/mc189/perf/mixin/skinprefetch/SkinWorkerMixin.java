package dev.aetheris.mc189.perf.mixin.skinprefetch;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import dev.aetheris.mc189.perf.skin.PreparedSkin;
import net.minecraft.unmapped.C_30227151;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
   targets = {"net.minecraft.client.resources.SkinManager$3"}
)
public abstract class SkinWorkerMixin {
   @Shadow
   @Final
   private C_30227151 f_72147832;

   @ModifyArg(
      method = {"run"},
      index = 0,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;addScheduledTask(Ljava/lang/Runnable;)Lcom/google/common/util/concurrent/ListenableFuture;"
      )}
   )
   private Runnable aetheris$prepareSkin(Runnable task) {
      if (!(task instanceof SkinTaskAccessor)) {
         return task;
      } else {
         MinecraftProfileTexture skin = ((SkinTaskAccessor)task).aetheris$textures().get(Type.SKIN);
         return skin == null ? task : PreparedSkin.prepare(task, ((SkinManagerAccessor)this.f_72147832).aetheris$cacheDir(), skin.getHash());
      }
   }
}
