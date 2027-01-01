package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_39943829.C_51567898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_51567898.class})
public interface GuiOptionsRowRowAccessor {
   @Accessor("f_02513961")
   C_85125467 aetheris$first();

   @Accessor("f_11694244")
   C_85125467 aetheris$second();
}
