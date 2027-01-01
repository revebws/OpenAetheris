package dev.aetheris.mc189.perf.mixin.headprofile;

import com.mojang.authlib.GameProfile;
import dev.aetheris.mc189.perf.skin.HeadProfiles;
import net.minecraft.unmapped.C_50148095;
import net.minecraft.unmapped.C_74087615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_50148095.class})
public abstract class LayerCustomHeadProfileMixin {
   @Redirect(
      method = {"doRenderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/nbt/NBTUtil;readGameProfileFromNBT(Lnet/minecraft/nbt/NBTTagCompound;)Lcom/mojang/authlib/GameProfile;"
      )}
   )
   private GameProfile aetheris$keptProfile(C_74087615 tag) {
      return HeadProfiles.read(tag);
   }
}
