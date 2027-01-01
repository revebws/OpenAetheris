package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_36550219;
import net.minecraft.unmapped.C_67645866;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_67645866.class})
public interface GuiControlsAccessor {
   @Accessor("keyBindingList")
   C_36550219 aetheris$keyBindingList();
}
