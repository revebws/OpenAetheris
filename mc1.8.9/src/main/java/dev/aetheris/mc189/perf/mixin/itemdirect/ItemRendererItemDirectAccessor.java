package dev.aetheris.mc189.perf.mixin.itemdirect;

import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_35412243.class})
public interface ItemRendererItemDirectAccessor {
   @Accessor("itemRenderer")
   C_84615110 aetheris$itemDirectRenderItem();
}
