package dev.aetheris.mc189.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({C_57778754.class})
public abstract class EntityPlayerSPAimMixin extends C_23527099 {
   private EntityPlayerSPAimMixin(C_64041439 world, GameProfile profile) {
      super(world, profile);
   }

   @Override
   public C_94584382 m_95361306(float partialTicks) {
      return this.m_17149604(
         this.f_45219594 + (this.f_03549461 - this.f_45219594) * partialTicks, this.f_74900774 + (this.f_80130373 - this.f_74900774) * partialTicks
      );
   }
}
