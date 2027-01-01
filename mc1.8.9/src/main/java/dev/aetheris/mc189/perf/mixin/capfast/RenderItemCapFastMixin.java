package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.CapFastTextures;
import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_03832013;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_84615110.class})
public abstract class RenderItemCapFastMixin {
   @Shadow
   public abstract void m_86893883(C_88708284 var1, C_41102159 var2);

   @Redirect(
      method = {"shouldRenderItemIn3D", "preTransform", "renderItemModelForEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemModelMesher;getItemModel(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/client/resources/model/IBakedModel;"
      )}
   )
   private C_41102159 aetheris$capModel(C_03832013 mesher, C_88708284 stack) {
      EntityCapture c = EntityCapture.recording();
      if (c == null || c.isHelper()) {
         return mesher.m_24478184(stack);
      } else if (stack == CaptureFast.memoStack && CaptureFast.memoSerial == c.serial) {
         return CaptureFast.memoModel;
      } else {
         C_41102159 m = mesher.m_24478184(stack);
         CaptureFast.memoStack = stack;
         CaptureFast.memoModel = m;
         CaptureFast.memoSerial = c.serial;
         return m;
      }
   }

   @Redirect(
      method = {"renderItemModelTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"
      )}
   )
   private void aetheris$capBind(C_82920792 textures, C_22168528 location) {
      if (!CaptureFast.bind(textures, location)) {
         textures.m_69671809(location);
      }
   }

   @Redirect(
      method = {"renderItemModelTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/RenderItem;renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/resources/model/IBakedModel;)V"
      )}
   )
   private void aetheris$capItem(C_84615110 self, C_88708284 stack, C_41102159 model) {
      if (!EntityCapture.recordItem(self, stack, model)) {
         this.m_86893883(stack, model);
      }
   }

   @Redirect(
      method = {"renderItemModelTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;getTexture(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/client/renderer/texture/ITextureObject;"
      )}
   )
   private C_65241354 aetheris$capTexture(C_82920792 textures, C_22168528 location) {
      if (EntityCapture.clientRecording()) {
         C_65241354 t = CaptureFast.texture(location, ((CapFastTextures)textures).aetheris$capTextures());
         if (t != null) {
            return t;
         }
      }

      return textures.m_17123242(location);
   }

   @Redirect(
      method = {"renderItemModelTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;pushMatrix()V"
      )}
   )
   private void aetheris$capPush() {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.push();
      } else {
         C_37925375.m_55305366();
      }
   }

   @Redirect(
      method = {"renderItemModelTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;popMatrix()V"
      )}
   )
   private void aetheris$capPop() {
      EntityCapture c = EntityCapture.recording();
      if (c != null) {
         c.pop();
      } else {
         C_37925375.m_23590488();
      }
   }
}
