package dev.aetheris.mc189.perf.mixin.skullskin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import dev.aetheris.mc189.perf.skin.SkullSkins;
import java.util.Map;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_30227151;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_29751036.class})
public abstract class TileEntitySkullRendererSkinMixin {
   @Redirect(
      method = {"renderSkull"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/SkinManager;loadSkinFromCache(Lcom/mojang/authlib/GameProfile;)Ljava/util/Map;"
      )}
   )
   private Map<Type, MinecraftProfileTexture> aetheris$textures(C_30227151 skins, GameProfile profile) {
      return SkullSkins.textures(skins, profile);
   }

   @Redirect(
      method = {"renderSkull"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/SkinManager;loadSkin(Lcom/mojang/authlib/minecraft/MinecraftProfileTexture;Lcom/mojang/authlib/minecraft/MinecraftProfileTexture$Type;)Lnet/minecraft/util/ResourceLocation;"
      )}
   )
   private C_22168528 aetheris$skin(C_30227151 skins, MinecraftProfileTexture texture, Type type) {
      return SkullSkins.skin(skins, texture, type);
   }
}
