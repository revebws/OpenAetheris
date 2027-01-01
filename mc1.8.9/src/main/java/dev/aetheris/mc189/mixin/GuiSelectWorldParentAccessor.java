package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_43588014;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_43588014.class})
public interface GuiSelectWorldParentAccessor {
   @Accessor("parentScreen")
   C_85740840 aetheris$getParent();
}
