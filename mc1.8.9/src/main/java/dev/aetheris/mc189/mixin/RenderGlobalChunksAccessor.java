package dev.aetheris.mc189.mixin;

import java.util.Set;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_24384787.class})
public interface RenderGlobalChunksAccessor {
   @Accessor("chunksToUpdate")
   Set<C_68333747> aetheris$chunksToUpdate();

   @Accessor("displayListEntitiesDirty")
   boolean aetheris$terrainDirty();
}
