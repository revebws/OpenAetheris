package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import dev.aetheris.mc189.fixes.HeadNames;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_50148095;
import net.minecraft.unmapped.C_74087615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {C_50148095.class},
   priority = 10000
)
public abstract class HeadWornNameMixin {
   @WrapOperation(
      method = {"doRenderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/nbt/NBTTagCompound;hasKey(Ljava/lang/String;I)Z"
      )},
      require = 0
   )
   private boolean aetheris$ownerKnown(C_74087615 tag, String key, int type, Operation<Boolean> original) {
      return original.call(tag, key, type) && HeadNames.answered(tag.m_47517355(key), C_44755940::m_51116130);
   }

   @WrapOperation(
      method = {"doRenderLayer(Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/tileentity/TileEntitySkull;updateGameprofile(Lcom/mojang/authlib/GameProfile;)Lcom/mojang/authlib/GameProfile;"
      )},
      require = 0
   )
   private GameProfile aetheris$owner(GameProfile named, Operation<GameProfile> original) {
      GameProfile answer = HeadNames.answer(named);
      return answer != null ? answer : original.call(named);
   }
}
