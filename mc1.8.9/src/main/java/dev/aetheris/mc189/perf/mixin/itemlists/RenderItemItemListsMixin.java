package dev.aetheris.mc189.perf.mixin.itemlists;

import dev.aetheris.mc189.perf.items.ItemLists;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_84615110.class})
public abstract class RenderItemItemListsMixin implements ItemLists.Compiler {
   @Shadow
   private void m_31699015(C_41102159 model, int color, C_88708284 stack) {
      throw new AssertionError();
   }

   @Inject(
      method = {"renderModel(Lnet/minecraft/client/resources/model/IBakedModel;ILnet/minecraft/item/ItemStack;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$fromList(C_41102159 model, int color, C_88708284 stack, CallbackInfo ci) {
      if (ItemLists.draw(this, model, color, stack)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"onResourceManagerReload"},
      at = {@At("HEAD")}
   )
   private void aetheris$dropLists(C_52500310 manager, CallbackInfo ci) {
      ItemLists.clear();
   }

   @Override
   public void aetheris$compile(C_41102159 model, int color, C_88708284 stack) {
      this.m_31699015(model, color, stack);
   }
}
