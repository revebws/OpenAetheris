package dev.aetheris.mc189.mixin;

import java.util.Set;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_61390454;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_24384787.class})
public interface RenderGlobalAccessor {
   @Accessor("chunksToUpdate")
   Set<?> aetheris$getChunksToUpdate();

   @Accessor("viewFrustum")
   C_61390454 aetheris$viewFrustum();

   @Invoker("isRenderEntityOutlines")
   boolean aetheris$isRenderEntityOutlines();
}
