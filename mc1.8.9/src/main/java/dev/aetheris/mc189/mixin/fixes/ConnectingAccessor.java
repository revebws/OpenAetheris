package dev.aetheris.mc189.mixin.fixes;

import net.minecraft.unmapped.C_43496149;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_43496149.class})
public interface ConnectingAccessor {
   @Accessor("cancel")
   boolean aetheris$cancelled();
}
