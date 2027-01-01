package dev.aetheris.mc189.mixin.fixes;

import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_97147141.class})
public interface PlayerSkinsAccessor {
   @Accessor("locationSkin")
   C_22168528 aetheris$skin();

   @Accessor("locationCape")
   C_22168528 aetheris$cape();
}
