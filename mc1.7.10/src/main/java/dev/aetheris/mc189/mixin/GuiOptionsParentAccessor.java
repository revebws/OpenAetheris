package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88528069;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_88528069.class})
public interface GuiOptionsParentAccessor {
   @Accessor("f_71098334")
   C_85740840 aetheris$getParent();
}
