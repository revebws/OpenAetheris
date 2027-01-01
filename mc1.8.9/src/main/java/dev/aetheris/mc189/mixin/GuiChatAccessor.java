package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_63704535;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_63704535.class})
public interface GuiChatAccessor {
   @Accessor("inputField")
   C_16178213 aetheris$input();
}
