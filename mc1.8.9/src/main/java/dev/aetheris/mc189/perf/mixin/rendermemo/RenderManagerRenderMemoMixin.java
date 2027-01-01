package dev.aetheris.mc189.perf.mixin.rendermemo;

import dev.aetheris.mc189.perf.render.RenderMemo;
import java.util.Map;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_32232284.class})
public abstract class RenderManagerRenderMemoMixin {
   @Redirect(
      method = {"getEntityRenderObject"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"
      )}
   )
   private Object aetheris$keptPlayerRender(Map<?, ?> skinMap, Object skinType, C_42232651 entity) {
      return RenderMemo.player(skinMap, skinType, entity);
   }

   @Redirect(
      method = {"getEntityRenderObject"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/RenderManager;getEntityClassRenderObject(Ljava/lang/Class;)Lnet/minecraft/client/renderer/entity/Render;"
      )}
   )
   private <T extends C_42232651> C_53593123<T> aetheris$keptClassRender(C_32232284 rm, Class<? extends C_42232651> cls, C_42232651 entity) {
      return RenderMemo.byClass(rm, cls, entity);
   }
}
