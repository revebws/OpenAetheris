package dev.aetheris.mc189.perf.mixin.tebake;

import java.util.Map;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_58838815;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_24384787.class})
public interface RenderGlobalTebakeAccessor {
   @Accessor("damagedBlocks")
   Map<Integer, C_58838815> aetheris$damagedBlocks();
}
