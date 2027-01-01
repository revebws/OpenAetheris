package dev.aetheris.mc189.mixin.fixes;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import dev.aetheris.mc189.fixes.OldSkins;
import java.io.File;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_30227151;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_30227151.C_70826231;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_30227151.class})
public abstract class SkinManagerMixin implements OldSkins.Loader {
   @Shadow
   @Final
   private C_82920792 f_60604205;
   @Shadow
   @Final
   private File f_92981704;

   @Override
   public File aetheris$folder() {
      return this.f_92981704;
   }

   @Inject(
      method = {"loadSkin(Lcom/mojang/authlib/minecraft/MinecraftProfileTexture;Lcom/mojang/authlib/minecraft/MinecraftProfileTexture$Type;Lnet/minecraft/client/resources/SkinManager$SkinAvailableCallback;)Lnet/minecraft/util/ResourceLocation;"},
      at = {@At("RETURN")}
   )
   private void aetheris$handedOut(MinecraftProfileTexture texture, Type type, C_70826231 callback, CallbackInfoReturnable<C_22168528> cir) {
      C_22168528 location = cir.getReturnValue();
      OldSkins.GAME.handedOut(location, this.f_60604205.m_17123242(location), texture.getUrl(), type == Type.CAPE, this.f_92981704);
   }
}
