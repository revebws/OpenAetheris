package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_36550219.C_66337664;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_66337664.class})
public interface KeyEntryAccessor {
   @Accessor("keybinding")
   C_23708450 aetheris$keyBinding();

   @Accessor("btnChangeKeyBinding")
   C_85125467 aetheris$changeButton();
}
