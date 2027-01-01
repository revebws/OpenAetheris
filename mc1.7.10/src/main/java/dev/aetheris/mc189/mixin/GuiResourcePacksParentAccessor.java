package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_80955943;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_80955943.class})
public interface GuiResourcePacksParentAccessor {
   @Accessor("parentScreen")
   C_85740840 aetheris$getParent();
}
