package dev.aetheris.mc189.mixin;

import java.util.List;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_24384787.class})
public interface RenderGlobalWaitingAccessor {
   @Accessor("chunksToUpdate")
   List<?> aetheris$waiting();
}
