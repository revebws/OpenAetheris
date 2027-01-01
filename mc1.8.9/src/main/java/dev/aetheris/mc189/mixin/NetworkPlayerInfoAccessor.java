package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_97147141.class})
public interface NetworkPlayerInfoAccessor {
   @Accessor("playerTexturesLoaded")
   void aetheris$setTexturesLoaded(boolean var1);

   @Accessor("locationSkin")
   void aetheris$setSkin(C_22168528 var1);

   @Accessor("locationCape")
   void aetheris$setCape(C_22168528 var1);

   @Accessor("skinType")
   void aetheris$setSkinType(String var1);
}
