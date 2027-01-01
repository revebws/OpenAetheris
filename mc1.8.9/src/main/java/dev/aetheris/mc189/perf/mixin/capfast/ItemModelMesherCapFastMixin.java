package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_03832013;
import net.minecraft.unmapped.C_28560296;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_98888256;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03832013.class})
public abstract class ItemModelMesherCapFastMixin {
   @Shadow
   protected abstract C_41102159 m_03591047(C_98888256 var1, int var2);

   @Redirect(
      method = {"getItemModel(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/client/resources/model/IBakedModel;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemModelMesher;getItemModel(Lnet/minecraft/item/Item;I)Lnet/minecraft/client/resources/model/IBakedModel;"
      )}
   )
   private C_41102159 aetheris$capShape(C_03832013 self, C_98888256 item, int meta) {
      EntityCapture c = EntityCapture.recording();
      if (c != null && !c.isHelper()) {
         C_41102159 m = CaptureFast.itemModel(item, meta);
         if (m == null) {
            m = this.m_03591047(item, meta);
            CaptureFast.rememberItemModel(item, meta, m);
         }

         return m;
      } else {
         return this.m_03591047(item, meta);
      }
   }

   @Inject(
      method = {"register(Lnet/minecraft/item/Item;ILnet/minecraft/client/resources/model/ModelResourceLocation;)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$capRegister(C_98888256 item, int meta, C_28560296 location, CallbackInfo ci) {
      CaptureFast.forgetItemModels();
   }

   @Inject(
      method = {"rebuildCache"},
      at = {@At("RETURN")}
   )
   private void aetheris$capRebuild(CallbackInfo ci) {
      CaptureFast.forgetItemModels();
   }
}
