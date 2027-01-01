package dev.aetheris.mc189.perf.mixin.assetsahead;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.boot.AssetsAhead;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_34530577;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_83717615.class})
public abstract class TextureMapAheadMixin {
   @Shadow
   @Final
   private Map<String, C_74688326> f_24984935;
   @Unique
   private AssetsAhead.Sprite aetheris$sprite;

   @Shadow
   private C_22168528 m_58991035(C_22168528 location, int level) {
      throw new AssertionError();
   }

   @Inject(
      method = {"loadTextureAtlas"},
      at = {@At("HEAD")}
   )
   private void aetheris$all(C_52500310 manager, CallbackInfo ci) {
      List<C_22168528> files = new ArrayList<>(this.f_24984935.size());

      for (C_74688326 sprite : this.f_24984935.values()) {
         files.add(this.m_58991035(new C_22168528(sprite.m_27627210()), 0));
      }

      AssetsAhead.sprites(manager, files);
   }

   @WrapOperation(
      method = {"loadTextureAtlas"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/IResourceManager;getResource(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/client/resources/IResource;"
      )}
   )
   private C_34530577 aetheris$open(C_52500310 manager, C_22168528 file, Operation<C_34530577> original) {
      this.aetheris$sprite = AssetsAhead.take(manager, AssetsAhead.Kind.SPRITE, file, AssetsAhead.Sprite.class);
      return this.aetheris$sprite == null ? original.call(manager, file) : this.aetheris$sprite.resource();
   }

   @WrapOperation(
      method = {"loadTextureAtlas"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureUtil;readBufferedImage(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"
      )}
   )
   private BufferedImage aetheris$decode(InputStream in, Operation<BufferedImage> original) {
      AssetsAhead.Sprite ready = this.aetheris$sprite;
      this.aetheris$sprite = null;
      return ready != null && ready.resource().m_96038928() == in ? ready.image() : original.call(in);
   }
}
