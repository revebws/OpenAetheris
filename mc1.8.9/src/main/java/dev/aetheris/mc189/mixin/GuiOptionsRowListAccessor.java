package dev.aetheris.mc189.mixin;

import java.util.List;
import net.minecraft.unmapped.C_39943829;
import net.minecraft.unmapped.C_39943829.C_51567898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_39943829.class})
public interface GuiOptionsRowListAccessor {
   @Accessor("f_58969307")
   List<C_51567898> aetheris$rows();
}
