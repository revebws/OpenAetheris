package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_66554568;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_03140863.class})
public interface EntityRendererAccessor {
   @Accessor("lightmapUpdateNeeded")
   void aetheris$setLightmapUpdateNeeded(boolean var1);

   @Accessor("lightmapTexture")
   C_66554568 aetheris$lightmapTexture();

   @Accessor("pointedEntity")
   void aetheris$pointedEntity(C_42232651 var1);
}
