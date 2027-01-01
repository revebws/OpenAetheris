package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_36550219;
import net.minecraft.unmapped.C_90932323.C_14718929;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_36550219.class})
public interface GuiKeyBindingListAccessor {
   @Accessor("listEntries")
   C_14718929[] aetheris$entries();
}
