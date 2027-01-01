package dev.aetheris.mc189.perf.mixin.soundpredecode;

import java.util.List;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_29682944;
import net.minecraft.unmapped.C_86074376;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_86074376.class})
public interface SoundEventAccessorCompositeAccessor {
   @Accessor("soundPool")
   List<C_29682944<C_13152511>> aetheris$pool();
}
