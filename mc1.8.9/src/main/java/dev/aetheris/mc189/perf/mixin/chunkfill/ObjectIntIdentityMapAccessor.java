package dev.aetheris.mc189.perf.mixin.chunkfill;

import java.util.List;
import net.minecraft.unmapped.C_53094504;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_53094504.class})
public interface ObjectIntIdentityMapAccessor {
   @Accessor("objectList")
   List<?> aetheris$objects();
}
