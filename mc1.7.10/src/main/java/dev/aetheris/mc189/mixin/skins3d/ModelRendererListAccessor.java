package dev.aetheris.mc189.mixin.skins3d;

import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_94760802.class})
public interface ModelRendererListAccessor {
   @Accessor("compiled")
   boolean aetheris$compiled();

   @Accessor("compiled")
   void aetheris$compiled(boolean var1);

   @Accessor("displayList")
   int aetheris$list();
}
