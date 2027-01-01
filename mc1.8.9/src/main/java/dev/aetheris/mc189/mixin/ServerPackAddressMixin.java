package dev.aetheris.mc189.mixin;

import dev.aetheris.core.ServerPackAddress;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_80703883;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_89996999;
import net.minecraft.unmapped.C_80703883.C_40300666;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_88014908.class})
public abstract class ServerPackAddressMixin {
   @Shadow
   @Final
   private C_05587068 f_62887500;
   @Shadow
   private Minecraft f_19313046;

   @Inject(
      method = {"handleResourcePack"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$checkPackAddress(C_89996999 packet, CallbackInfo ci) {
      C_29144146 own = this.f_62887500.m_66517083() ? this.f_19313046.m_37046522() : null;
      if (!ServerPackAddress.allowed(packet.m_90327797(), own == null ? null : own.m_70179823())) {
         this.f_62887500.m_48086380(new C_80703883(packet.m_87194810(), C_40300666.f_62351637));
         ci.cancel();
      }
   }
}
