package dev.aetheris.mc189.mixin.skins3d;

import dev.aetheris.mc189.skin3d.SolidSkin;
import net.minecraft.unmapped.C_23527099;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_23527099.class})
public abstract class SolidPlayerMixin implements SolidSkin.Wearer {
   @Unique
   private SolidSkin aetheris$solidSkin;

   @Override
   public SolidSkin aetheris$solid() {
      return this.aetheris$solidSkin;
   }

   @Override
   public void aetheris$solid(SolidSkin skin) {
      this.aetheris$solidSkin = skin;
   }
}
