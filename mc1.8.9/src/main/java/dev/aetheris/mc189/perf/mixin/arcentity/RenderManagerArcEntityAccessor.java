package dev.aetheris.mc189.perf.mixin.arcentity;

import java.util.Map;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_32232284.class})
public interface RenderManagerArcEntityAccessor {
   @Accessor("entityRenderMap")
   Map<Class<? extends C_42232651>, C_53593123<? extends C_42232651>> aetheris$arcRenderers();

   @Accessor("skinMap")
   Map<String, C_34859172> aetheris$arcSkins();
}
