package dev.aetheris.mc189.mixin;

import java.util.List;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_30731159;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_30731159.class})
public interface ChunkProviderClientAccessor {
   @Accessor("chunkListing")
   List<C_14917579> aetheris$chunks();
}
