package dev.aetheris.mc189.perf.mixin.diagprof;

import java.util.List;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_24384787.class})
public interface RenderGlobalDiagAccessor {
   @Accessor("renderInfos")
   List<?> aetheris$diagRenderInfos();
}
