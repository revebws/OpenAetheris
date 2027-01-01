package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_84978437.class})
public interface GuiMultiplayerParentAccessor {
   @Accessor("parentScreen")
   C_85740840 aetheris$getParent();
}
